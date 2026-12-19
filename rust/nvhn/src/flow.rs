//! Account runner and the three autos of the daily-mission flow.
//!
//! Sources: `src/AccountAutoManager.java`, `optimized-runtime/overrides/AutoPrepareNvhn.java`,
//! `src/AutoNvhn.java`, `src/AutoEnterCave.java`, and the bot hooks inside
//! `src/Controller.java` (cmd -26 at 217, cmd 38 at 1526, cmd 40 at 1606, cmd 63 at 2009).

use std::io::Write;
use std::sync::Arc;
use std::time::Duration;
use tokio::time::Instant;

use crate::auto::{AutoKind, Client, Res, Stop};
use crate::config::StopAfter;
use crate::data::{kind_name, GameData};
use crate::game::{Ev, TaskOrder, SIG_MAP, SIG_TASK};
use crate::hub::{self, Phase};
use crate::lg;
use crate::logx::now_secs;
use crate::net::{self, Conn};
use crate::route::{is_hang, is_truong, school_of};
use crate::svc;

const MAX_CONNECT_RETRIES: u32 = 3;
const OKAZA_MAP: i32 = 72;

// ---- NPC 25 message classifiers (AutoNvhn.java:44-69) ----
pub fn is_daily_limit(m: &str) -> bool {
    m.contains("Hôm nay con đã làm hết nhiệm vụ ta giao")
}
pub fn is_below_level30(m: &str) -> bool {
    m.contains("cấp 30") && (m.contains("luyện tập") || m.contains("quay lại đây"))
}
pub fn is_task_unavailable(m: &str) -> bool {
    m.contains("không có nhiệm vụ phù hợp với cấp độ và tiến trình") && m.contains("hoàn thành nhiệm vụ chính tuyến")
}
pub fn is_acceptance_required(m: &str) -> bool {
    m.contains("Hãy nhận nhiệm vụ mỗi ngày từ ta") && m.contains("sử dụng tính năng này")
}
/// "Đây là lần nhận nhiệm vụ thứ N trong ngày hôm nay." → N (AutoNvhn.java:31-36).
pub fn parse_accept_count(m: &str) -> Option<i32> {
    const A: &str = "Đây là lần nhận nhiệm vụ thứ ";
    const B: &str = " trong ngày hôm nay. Mỗi ngày được nhận tối đa 20 lần con nhé.";
    let s = m.find(A)? + A.len();
    let e = m.find(B)?;
    if e < s {
        return None;
    }
    m[s..e].trim().parse().ok()
}
/// `Controller.isCaveOutOfTurnsMessage`.
pub fn is_cave_out_of_turns(m: &str) -> bool {
    let l = m.to_lowercase();
    l.contains("hang") && (l.contains("hết lượt") || l.contains("het luot") || l.contains("số lần") || l.contains("so lan"))
}

fn task_sig(t: &TaskOrder) -> String {
    format!("{}:{}:{}", t.kill_id, t.map_id, t.max)
}

fn fmt_delta(v: i32) -> String {
    if v > 0 {
        format!("(+{})", v)
    } else if v < 0 {
        format!("({})", v)
    } else {
        String::new()
    }
}

fn csv_field(v: &str) -> String {
    format!("\"{}\"", v.replace(['\r', '\n'], " ").replace('"', "\"\""))
}

/// Twelve random digits, like `SelectServerScr.gameAH()`; kept per account the way
/// each Java worker keeps its own RMS `random`.
fn load_or_make_random(dir: &std::path::Path) -> String {
    let p = dir.join("random");
    if let Ok(s) = std::fs::read_to_string(&p) {
        let s = s.trim().to_string();
        if s.len() == 12 && s.bytes().all(|b| b.is_ascii_digit()) {
            return s;
        }
    }
    let mut seed = std::time::SystemTime::now()
        .duration_since(std::time::UNIX_EPOCH)
        .map(|d| d.as_nanos() as u64)
        .unwrap_or(1)
        ^ ((std::process::id() as u64) << 32)
        ^ (dir.as_os_str().len() as u64).wrapping_mul(0x9E37_79B9_7F4A_7C15);
    for b in dir.as_os_str().as_encoded_bytes() {
        seed = seed.wrapping_mul(0x100_0000_01B3) ^ *b as u64;
    }
    let mut s = String::with_capacity(12);
    for _ in 0..12 {
        seed ^= seed << 13;
        seed ^= seed >> 7;
        seed ^= seed << 17;
        s.push((b'0' + (seed % 10) as u8) as char);
    }
    let _ = std::fs::write(&p, &s);
    s
}

/// Run one account to completion: every character in the original roster order.
pub async fn run_account(mut c: Client, idx: usize, total: usize) -> bool {
    let mut names: Option<Vec<String>> = None;
    let mut ci = 0usize;
    let mut connect_retry = 0u32;
    let mut disc_retry = 0u32;
    let user = c.acct.username.clone();
    let mut finished_all = true;
    if c.farm.direct {
        lg!(c.log, "RUST FARM: tài khoản đã xong NVHN (có worker.done), vào farm luôn");
    }
    while !c.farm.direct {
        let stop = match c.session(&mut names, &mut ci, idx, total, &mut connect_retry, &mut disc_retry).await {
            Ok(()) => Stop::NextAccount,
            Err(s) => s,
        };
        match stop {
            Stop::NextChar => {
                // skipCurrentCharacter(): the socket stays up for 1.5 s (the client keeps
                // ticking meanwhile), then the next login closes it.
                let until = Instant::now() + Duration::from_millis(1500);
                if c.pump(until, 0).await.is_err() {
                    tokio::time::sleep_until(until).await;
                }
                c.absorb_stats();
                c.conn = None;
                c.blocked.clear();
                ci += 1;
                let n = names.as_ref().map(|v| v.len()).unwrap_or(0);
                while ci < n && names.as_ref().unwrap()[ci].is_empty() {
                    ci += 1;
                }
                if ci >= n {
                    break;
                }
            }
            Stop::NextAccount => {
                c.conn = None;
                break;
            }
            Stop::Finished => {
                c.conn = None;
                finished_all = false;
                lg!(c.log, "AUTO NVHN: dừng theo --stop-after");
                break;
            }
            Stop::ConnectFailed(e) => {
                c.conn = None;
                connect_retry += 1;
                if connect_retry <= MAX_CONNECT_RETRIES {
                    lg!(
                        c.log,
                        "AUTO NVHN: kết nối thất bại, thử lại tài khoản {} sau 10 giây (lần {}/{}). [{}]",
                        user,
                        connect_retry,
                        MAX_CONNECT_RETRIES,
                        e
                    );
                    tokio::time::sleep(Duration::from_secs(10)).await;
                } else {
                    lg!(
                        c.log,
                        "AUTO NVHN: kết nối tài khoản {} vẫn thất bại sau {} lần thử lại, chuyển tài khoản tiếp theo.",
                        user,
                        MAX_CONNECT_RETRIES
                    );
                    finished_all = false;
                    break;
                }
            }
            Stop::Disc(e) => {
                c.conn = None;
                c.stat_edit(|st| {
                    st.disconnects += 1;
                    st.phase = Phase::Reconnecting;
                });
                lg!(c.log, "AUTO LOGIN SOCKET CLOSED: {}", e);
                lg!(c.log, "Disconnected");
                disc_retry += 1;
                let delay = (5000 * disc_retry as u64).min(30_000);
                lg!(
                    c.log,
                    "AUTO LOGIN: mất kết nối, đăng nhập lại tài khoản hiện tại sau {} giây (lần {})",
                    delay / 1000,
                    disc_retry
                );
                tokio::time::sleep(Duration::from_millis(delay)).await;
            }
        }
    }
    if finished_all && !c.farm.direct {
        lg!(c.log, "AUTO NVHN: đã xử lý hết toàn bộ tài khoản và nhân vật, dừng worker.");
        let marker = c.log.dir.join("worker.done");
        match std::fs::write(&marker, b"completed\n") {
            Ok(()) => lg!(c.log, "AUTO NVHN: đã tạo marker hoàn tất {}", marker.display()),
            Err(e) => lg!(c.log, "AUTO NVHN: không thể tạo marker hoàn tất: {}", e),
        }
    }
    // Not in Java: the last account of the worker farms once its tasks are done (farm.rs).
    if finished_all && c.farm.after && c.sh.opts.stop_after == StopAfter::Never {
        if !c.farm.direct {
            let _ = std::fs::remove_file(c.log.dir.join("farm-start.tsv"));
        }
        crate::farm::run(&mut c, idx, total).await;
    }
    c.stat_edit(|st| {
        st.phase = if finished_all { Phase::Done } else { Phase::Failed };
        st.ended_at = hub::epoch();
        st.cur = None;
        st.state.clear();
        st.progress = None;
    });
    let (fin, skipped, bin, bout) = c.stats;
    lg!(c.log, "RUST STATS: frames_parsed={} frames_skipped={} bytes_in={} bytes_out={}", fin, skipped, bin, bout);
    finished_all
}

impl Client {
    /// Fold the connection's counters into the account totals (and zero them).
    pub(crate) fn absorb_stats(&mut self) {
        if let Some(conn) = self.conn.as_mut() {
            let k = &mut conn.codec;
            self.stats.0 += std::mem::take(&mut k.frames_in);
            self.stats.1 += std::mem::take(&mut k.frames_skipped);
            self.stats.2 += std::mem::take(&mut k.bytes_in);
            self.stats.3 += std::mem::take(&mut k.bytes_out);
        }
    }

    /// `AccountAutoManager.loginCurrentAccount()` through to the auto loop.
    pub(crate) async fn session(
        &mut self,
        names: &mut Option<Vec<String>>,
        ci: &mut usize,
        idx: usize,
        total: usize,
        connect_retry: &mut u32,
        disc_retry: &mut u32,
    ) -> Res<()> {
        let r = self.session_inner(names, ci, idx, total, connect_retry, disc_retry).await;
        self.absorb_stats();
        self.set_auto(AutoKind::None);
        r
    }

    async fn session_inner(
        &mut self,
        names: &mut Option<Vec<String>>,
        ci: &mut usize,
        idx: usize,
        total: usize,
        connect_retry: &mut u32,
        disc_retry: &mut u32,
    ) -> Res<()> {
        self.conn = None;
        self.reset_for_login();
        let again = *disc_retry > 0;
        self.stat_edit(|st| {
            st.phase = if again { Phase::Reconnecting } else { Phase::Connecting };
            st.seen_at = hub::epoch();
            st.state.clear();
            st.progress = None;
        });
        let user = self.acct.username.clone();
        lg!(self.log, "AUTO NVHN: server={}", self.sh.server_label);
        lg!(self.log, "AUTO NVHN: đăng nhập tài khoản {} ({}/{})", user, idx + 1, total);

        // Connect + key exchange within 20 s.
        let dl = Instant::now() + Duration::from_secs(20);
        let stream = match tokio::time::timeout_at(dl, net::open_stream(&self.ep)).await {
            Ok(Ok(s)) => s,
            Ok(Err(e)) => return Err(Stop::ConnectFailed(e.to_string())),
            Err(_) => return Err(Stop::ConnectFailed("quá 20 giây".into())),
        };
        self.conn = Some(Conn::new(stream));
        svc::handshake(&mut self.out);
        loop {
            if self.g.key.is_some() {
                break;
            }
            if Instant::now() >= dl {
                return Err(Stop::ConnectFailed("không nhận được khóa".into()));
            }
            self.g.sig &= !crate::game::SIG_ANY;
            match self.pump(dl, crate::game::SIG_ANY).await {
                Ok(_) => {}
                Err(Stop::Disc(e)) => return Err(Stop::ConnectFailed(e)),
                Err(e) => return Err(e),
            }
        }
        let key = self.g.key.take().unwrap();
        self.conn.as_mut().unwrap().codec.install_key(key);
        self.g.key = Some(Vec::new());
        *connect_retry = 0;

        let random = load_or_make_random(&self.log.dir);
        let pass = self.acct.password.clone();
        svc::login(&mut self.out, &user, &pass, &random);
        self.wait_until("phiên bản dữ liệu (-123)", 60_000, |c| c.g.srv_ver.is_some()).await?;
        self.sync_data().await?;
        lg!(self.log, "AUTO LOGIN TRACE: Service.clientOk command=-101");
        svc::client_ok(&mut self.out);

        self.wait_until("danh sách nhân vật", 60_000, |c| c.g.roster.is_some()).await?;
        let roster = self.g.roster.clone().unwrap();
        let line: Vec<String> = roster.iter().map(|r| format!("{}:{}:{}", r.name, r.level, r.phai)).collect();
        lg!(self.log, "AUTO ROSTER: chars={}", line.join("|"));
        self.stat_roster(&roster);
        if self.sh.opts.stop_after == StopAfter::Roster {
            return Err(Stop::Finished);
        }

        // Farm (farm.rs): the highest-level character, like uplevelnlsk.
        if self.farm.active {
            let top = roster.iter().max_by_key(|r| r.level).map(|r| r.name.clone()).unwrap_or_default();
            *names = Some(vec![top]);
            *ci = 0;
        }
        // onCharacterList(): keep the first roster order for the whole account.
        if names.is_none() {
            *names = Some(roster.iter().map(|r| r.name.clone()).collect());
        }
        let list = names.as_ref().unwrap();
        while *ci < list.len() && list[*ci].is_empty() {
            *ci += 1;
        }
        if *ci >= list.len() {
            return Err(Stop::NextAccount);
        }
        let name = list[*ci].clone();
        self.char_index = *ci;
        self.char_total = list.len();
        self.stat_edit(|st| st.cur = st.chars.iter().position(|c| c.name == name));
        if !roster.iter().any(|r| r.name == name) {
            lg!(self.log, "AUTO NVHN: nhân vật {} không còn trong danh sách server", name);
            self.stat_note("không còn trong danh sách server");
            return Err(Stop::NextChar);
        }
        self.switching = false;
        lg!(self.log, "AUTO NVHN: chọn nhân vật {}", name);
        svc::select_char(&mut self.out, &name);

        self.wait_until("vào game", 60_000, |c| c.game_ready && c.g.in_game).await?;
        if self.g.name != name {
            lg!(self.log, "AUTO LOGIN: nhân vật vào game không khớp tên đang chờ, đăng nhập lại");
            return Err(Stop::Disc("sai nhân vật".into()));
        }
        *disc_retry = 0;
        self.stat_edit(|st| st.phase = Phase::Running);
        self.stat_sync();
        // The Java auto thread picks the new auto up on its next 100 ms tick, after
        // the canvas tick has already run once; give our own tick that head start.
        self.sleep(50).await?;
        if let Some((u, secs)) = self.sh.opts.kill_after.clone() {
            if u == user && self.kill_once {
                self.kill_once = false;
                self.kill_at = Some(Instant::now() + Duration::from_secs(secs));
            }
        }
        self.refresh_info().await?;
        if self.sh.opts.stop_after == StopAfter::Game {
            self.nv_init();
            self.log_status(true);
            self.log_inventory();
            return Err(Stop::Finished);
        }
        if self.farm.active {
            return self.farm_session().await;
        }
        // Not in Java: optional daily check-in / gift code before the tasks (extras.rs).
        self.extras().await?;
        // Not in Java: "Không nhận kinh nghiệm" for every character (noexp.rs).
        self.noexp_before_tasks().await?;
        if self.sh.opts.stop_after == StopAfter::Extras {
            return Err(Stop::Finished);
        }
        if self.g.level < 30 {
            lg!(self.log, "AUTO NVHN: nhân vật {} level={} < 30, bỏ qua", name, self.g.level);
            self.stat_note(&format!("level {} < 30, bỏ qua", self.g.level));
            return Err(Stop::NextChar);
        }
        if self.sh.opts.stop_after == StopAfter::Probe {
            return self.probe().await;
        }
        lg!(self.log, "AUTO NVHN: chuẩn bị nhân vật {}", name);
        lg!(self.log, "RUST EXP: lúc vào nhân vật level={} exp={}", self.g.level, self.g.exp);
        self.prepare_init();
        self.set_auto(AutoKind::Prepare);
        self.auto_loop().await
    }

    /// Version handshake (`Controller.java:3411-3606`). The client alone decides
    /// whether to download: with a matching cache it goes straight to `clientOk`.
    async fn sync_data(&mut self) -> Res<()> {
        let sv = self.g.srv_ver.unwrap();
        let sh = self.sh.clone();
        // Later accounts wait here while the first one downloads.
        let mut slot = sh.data.cur.lock().await;
        if let Some(d) = slot.as_ref() {
            if d.ver == sv {
                self.g.data = Some(d.clone());
                lg!(
                    self.log,
                    "AUTO LOGIN TRACE: version server={}/{}/{}/{} khớp dữ liệu dùng chung, không tải lại",
                    sv[0],
                    sv[1],
                    sv[2],
                    sv[3]
                );
                return Ok(());
            }
        }
        let mut blobs: [Option<Vec<u8>>; 4] = [None, None, None, None];
        let mut need = Vec::new();
        for k in 0..4 {
            match sh.data.cache.load(k, sv[k]) {
                Some(b) => blobs[k] = Some(b),
                None => need.push(k),
            }
        }
        lg!(
            self.log,
            "AUTO LOGIN TRACE: version server={}/{}/{}/{} cần tải={}",
            sv[0],
            sv[1],
            sv[2],
            sv[3],
            if need.is_empty() { "không (cache đĩa)".to_string() } else { need.iter().map(|k| kind_name(*k)).collect::<Vec<_>>().join(",") }
        );
        for &k in &need {
            svc::update_blob(&mut self.out, k);
        }
        if !need.is_empty() {
            let want = need.clone();
            self.wait_until("dữ liệu game", 120_000, move |c| want.iter().all(|k| c.g.blobs[*k].is_some())).await?;
            for &k in &need {
                let b = self.g.blobs[k].take().unwrap();
                lg!(self.log, "GET UPDATE_{} {} bytes", kind_name(k).to_uppercase(), b.len());
                if b.first().map(|v| *v as i8) != Some(sv[k]) {
                    return Err(Stop::Disc(format!("{} version lệch", kind_name(k))));
                }
                sh.data.cache.store(k, sv[k], &b);
                blobs[k] = Some(b);
            }
        }
        let arr = [blobs[0].take().unwrap(), blobs[1].take().unwrap(), blobs[2].take().unwrap(), blobs[3].take().unwrap()];
        let d = GameData::parse(&arr).map_err(|_| Stop::Disc("không parse được dữ liệu game".into()))?;
        let d = Arc::new(d);
        *slot = Some(d.clone());
        self.g.data = Some(d);
        Ok(())
    }

    /// React to what the packet handlers reported (the Java handlers call the
    /// account runner and the autos directly at these points).
    pub fn process_events(&mut self) {
        if self.g.events.is_empty() {
            return;
        }
        let evs: Vec<Ev> = std::mem::take(&mut self.g.events);
        for ev in evs {
            match ev {
                Ev::Alert(text) => self.on_alert(&text),
                Ev::NpcChat { tpl, text } => self.on_npc_chat(tpl, &text),
                Ev::NpcMenu { items } => {
                    if self.auto == AutoKind::Cave {
                        lg!(self.log, "AUTO NVHN HANG SERVER COMMAND: 40 (menu NPC)");
                        for (i, s) in items.iter().enumerate() {
                            lg!(self.log, "AUTO NVHN HANG SERVER MENU[{}]: {}", i, s);
                        }
                    } else if !items.is_empty() {
                        self.menu_entries = items;
                    }
                }
                Ev::DynMenu(items) => {
                    if self.auto == AutoKind::Cave {
                        lg!(self.log, "AUTO NVHN HANG SERVER COMMAND: 63 (menu động)");
                        for (i, s) in items.iter().enumerate() {
                            lg!(self.log, "AUTO NVHN HANG SERVER DYNAMIC MENU[{}]: {}", i, s);
                        }
                        self.menu_entries = items;
                        self.menu_seq += 1;
                    } else {
                        self.menu_entries = items;
                        self.menu_seq += 1;
                    }
                }
                Ev::MapLoaded => {
                    if !self.routing || self.route_target == self.g.map_id {
                        self.game_ready = true;
                    }
                }
                Ev::TaskReceived { id, name, desc } => {
                    if let Some(t) = self.g.task(id) {
                        lg!(
                            self.log,
                            "RUST TASK: id={} tên=[{}] mô tả=[{}] tiến độ={}/{} quái={} map={}",
                            id,
                            name,
                            desc.replace('\n', " | "),
                            t.count,
                            t.max,
                            t.kill_id,
                            t.map_id
                        );
                    }
                    if id == 0 && self.auto == AutoKind::Nvhn {
                        self.nv_recovery_used = false;
                    }
                }
            }
        }
    }

    /// cmd -26 (`Controller.java:217-265`).
    fn on_alert(&mut self, text: &str) {
        if self.switching {
            // onServerMessage(): any dialog before a character is chosen = login failed.
            lg!(self.log, "AUTO NVHN: đăng nhập không thành công, chuyển tài khoản. {}", text);
            self.pending = Some(Stop::NextAccount);
            return;
        }
        lg!(self.log, "AUTO SERVER: [{}]", text.replace(['\r', '\n'], " "));
        if text.starts_with("Bạn chỉ có thể vào lại game sau ") {
            self.pending = Some(Stop::Disc(text.to_string()));
            return;
        }
        // The original wording, and the one this server sends.
        if self.walk_edge.is_some()
            && (text == "Bạn chưa thể đi đến khu vực này.Hãy hoàn thành nhiệm vụ trước."
                || text.starts_with("Bạn chưa thể đến khu vực này"))
        {
            self.area_refused = true;
        }
        if self.g.wait_map
            && (text == "Bạn chưa thể đi đến khu vực này.Hãy hoàn thành nhiệm vụ trước."
                || text == "Cửa này vẫn chưa được mở."
                || text == "Cửa này chỉ chứa được tối đa 2 người."
                || text == "Khu vực này đã đầy."
                || text.starts_with("Số nhóm của khu vực này"))
        {
            if self.routing {
                self.routing = false;
            }
            self.g.wait_map = false;
            self.g.sig |= SIG_MAP;
        }
    }

    /// cmd 38 (`Controller.java:1526-1586`).
    fn on_npc_chat(&mut self, tpl: i16, text: &str) {
        match tpl {
            0 => {
                if self.auto == AutoKind::Cave {
                    lg!(self.log, "AUTO NVHN HANG NPC0: [{}]", text);
                }
                if text == "Số lần vào trong hang hôm nay của con đã hết." || is_cave_out_of_turns(text) {
                    if self.auto == AutoKind::Cave {
                        lg!(self.log, "AUTO NVHN HANG: hôm nay đã hết lượt vào hang, chuyển nhân vật: {}", text);
                        self.on_cave_entered();
                    }
                    self.g.wait_map = false;
                    self.g.sig |= SIG_MAP;
                }
            }
            25 => {
                if self.auto == AutoKind::Nvhn && is_acceptance_required(text) {
                    // onDailyTaskRequiresAcceptance(): recover once, then give up on this character.
                    if !self.nv_recovery_used {
                        self.nv_recovery_used = true;
                        self.g.tasks.retain(|t| !(t.task_id == 0 && t.count < t.max));
                        self.nv_task = None;
                        self.nv_waiting_new = false;
                        self.g.task_progress = false;
                        self.g.sig |= SIG_TASK;
                        lg!(self.log, "AUTO NVHN: server yêu cầu nhận lại NVHN, đã xóa task cục bộ và sẽ nhận lại. {}", text);
                    } else {
                        self.skip_char(&format!("NPC25 vẫn yêu cầu nhận NVHN sau khi phục hồi, chuyển nhân vật. {}", text));
                    }
                    return;
                }
                if self.auto == AutoKind::Nvhn && is_task_unavailable(text) {
                    self.write_unavailable_csv(text);
                    self.skip_char("NPC25 không có NVHN phù hợp với tiến trình, chuyển nhân vật.");
                    return;
                }
                lg!(self.log, "AUTO NVHN NPC25: [{}]", text);
                if is_below_level30(text) && !self.switching {
                    self.skip_char(&format!("NPC báo chưa đạt cấp 30, bỏ qua nhân vật. {}", text));
                }
                if is_daily_limit(text) {
                    self.mark_daily_done();
                    self.start_post_daily();
                }
                // Evaluated after onDailyLimitReached() may have switched to the cave auto,
                // exactly like `Code.fieldAB == Code.fieldAD` in the Java handler.
                if self.auto == AutoKind::Nvhn {
                    // AutoNvhn.fieldAA(String)
                    if is_daily_limit(text) {
                        self.nv_count = 21;
                        self.g.sig |= SIG_TASK;
                        self.start_post_daily();
                    } else if let Some(n) = parse_accept_count(text) {
                        self.nv_count = n;
                        // The server's own number: from here on the count is exact.
                        self.nv_exact = true;
                        self.nv_day = hub::game_day();
                    }
                }
            }
            _ => {}
        }
    }

    /// `AccountAutoManager.skipCurrentCharacter(reason)`.
    fn skip_char(&mut self, reason: &str) {
        self.switching = true;
        self.set_auto(AutoKind::None);
        lg!(self.log, "AUTO NVHN: {}", reason);
        self.stat_note(reason);
        if self.pending.is_none() {
            self.pending = Some(Stop::NextChar);
        }
    }

    /// `startPostDailyActions()` + `startCaveEntry()`.
    fn start_post_daily(&mut self) {
        if self.switching || self.post_daily {
            return;
        }
        self.post_daily = true;
        self.want_info = true;
        lg!(self.log, "AUTO NVHN LAT HINH: tạm tắt lật thẻ, đi hang luôn");
        if self.entering_cave {
            return;
        }
        self.entering_cave = true;
        lg!(self.log, "AUTO NVHN: nhân vật đã hết nhiệm vụ, bắt đầu vào hang trước khi đổi nhân vật.");
        self.cave_init();
        self.set_auto(AutoKind::Cave);
    }

    /// `AccountAutoManager.onCaveEntered()`.
    fn on_cave_entered(&mut self) {
        if self.switching {
            return;
        }
        self.skip_char("đã xử lý hang động, chuyển nhân vật");
    }

    /// One CSV row per "no suitable daily task" answer (`writeDailyTaskUnavailableCsv`).
    fn write_unavailable_csv(&mut self, message: &str) {
        let dir = self.sh.opts.run_dir.join("nvhn-errors");
        let file = dir.join(format!("{}.csv", self.acct.username));
        let res = (|| -> std::io::Result<()> {
            std::fs::create_dir_all(&dir)?;
            let new = !file.exists() || std::fs::metadata(&file)?.len() == 0;
            let mut f = std::fs::OpenOptions::new().create(true).append(true).open(&file)?;
            if new {
                writeln!(f, "timestamp,server,worker,username,character,character_index,character_total,level,map_id,map_name,error_code,message,pass")?;
            }
            let row = [
                crate::logx::date_time(),
                self.sh.server_label.clone(),
                "rust".to_string(),
                self.acct.username.clone(),
                self.g.name.clone(),
                (self.char_index + 1).to_string(),
                self.char_total.to_string(),
                self.g.level.to_string(),
                self.g.map_id.to_string(),
                self.g.map_name.clone(),
                "daily_task_unavailable".to_string(),
                message.to_string(),
                "1".to_string(),
            ];
            writeln!(f, "{}", row.iter().map(|v| csv_field(v)).collect::<Vec<_>>().join(","))
        })();
        match res {
            Ok(()) => lg!(
                self.log,
                "AUTO NVHN: đã ghi lỗi tiến trình vào {} ({}/{})",
                file.display(),
                self.acct.username,
                self.g.name
            ),
            Err(e) => lg!(self.log, "AUTO NVHN: không ghi được CSV lỗi tiến trình: {}", e),
        }
    }

    /// `Code.run()`: one auto step, the shared upkeep, then pad the tick to 100 ms.
    pub(crate) async fn auto_loop(&mut self) -> Res<()> {
        loop {
            let t = Instant::now();
            if self.want_info {
                self.want_info = false;
                self.refresh_info().await?;
            }
            match self.auto {
                AutoKind::Prepare => self.prepare_tick().await?,
                AutoKind::Nvhn => self.nvhn_tick().await?,
                AutoKind::Cave => self.cave_tick().await?,
                AutoKind::Farm => self.farm_tick().await?,
                AutoKind::None => {}
            }
            if self.auto != AutoKind::None && self.g.auto_skill.is_some() {
                self.common_tick().await?;
            }
            if self.g.captcha {
                lg!(self.log, "AUTO NVHN: server yêu cầu captcha, chờ tới khi được gỡ");
                while self.g.captcha {
                    self.wait_sig(crate::game::SIG_CAPTCHA, 60_000).await?;
                }
            }
            let el = t.elapsed().as_millis() as u64;
            self.sleep(if el < 100 { 100 - el } else { 0 }).await?;
        }
    }

    // ------------------------------------------------------------------
    // AutoPrepareNvhn
    // ------------------------------------------------------------------

    /// `Auto.fieldAD()` as called for the prepare auto.
    fn prepare_init(&mut self) {
        self.pr_saving = false;
        self.pr_at_okaza = false;
        self.pr_basic = false;
        self.pr_box_cleaned = false;
        self.pr_last_okaza_log = 0;
        self.auto_base_init();
    }

    pub(crate) fn auto_base_init(&mut self) {
        self.zone_target = -1;
        self.auto_is_human = self.g.is_human;
        self.g.auto_skill = self.g.myskill;
        self.g.no_mp = false;
    }

    async fn prepare_tick(&mut self) -> Res<()> {
        // Not in Java: AutoPrepareNvhn has no death check, so a character that logs in
        // dead (the server went down while it lay dead) never leaves its map. Same
        // call as AutoNvhn.java:97-98.
        if self.g.hp <= 0 {
            lg!(self.log, "RUST PREP: nhân vật đang chết ở map {}, về làng trước khi chuẩn bị", self.g.map_id);
            return self.revive().await;
        }
        if !self.pr_at_okaza {
            if !self.pr_basic {
                self.pr_basic = true;
                self.auto_ppoint = true;
                self.auto_spoint = true;
                lg!(
                    self.log,
                    "AUTO NVHN POINT: bật tự cộng tiềm năng và kỹ năng pPoint={} sPoint={}",
                    self.g.ppoint,
                    self.g.spoint
                );
                self.select_level_skill();
                let lv = (self.g.level / 10 * 10).clamp(10, 50);
                self.food_level = lv;
                self.is_afood = true;
                self.auto_buy_food = true;
                lg!(self.log, "AUTO NVHN FOOD: bật tự dùng + tự mua lại thức ăn level={}", lv);
            }
            if !self.pr_box_cleaned {
                lg!(self.log, "AUTO NVHN BOX CLEAN: dọn rương ngay sau khi vào nhân vật, trước khi mua đồ");
                self.pr_box_cleaned = true;
                if !self.clean_bag_and_box().await? {
                    lg!(self.log, "AUTO NVHN BOX CLEAN: không dọn được rương, bỏ qua lần này để tránh lặp; tiếp tục chuẩn bị");
                    return Ok(());
                }
            }
            if self.g.map_id != OKAZA_MAP {
                let now = self.now();
                if now - self.pr_last_okaza_log >= 30_000 {
                    self.pr_last_okaza_log = now;
                    lg!(
                        self.log,
                        "AUTO NVHN PREP: đang tới Okaza để mua thức ăn và Mũ Noel map={}({})",
                        self.g.map_id,
                        self.g.map_name
                    );
                }
                return self.go(OKAZA_MAP).await;
            }
            self.pr_at_okaza = true;
            self.buy_and_use_food().await?;
            self.ensure_noel_hat().await?;
            self.ensure_reindeer().await?;
            return Ok(());
        }

        let school = school_of(self.g.class_id);
        if self.g.map_id != school {
            lg!(self.log, "AUTO NVHN: đang về trường map {} để lưu tọa độ", school);
            return self.go(school).await;
        }
        if self.pr_saving {
            return Ok(());
        }
        self.pr_saving = true;
        lg!(self.log, "AUTO NVHN: đã tới trường, đang lưu tọa độ tại Kamakura");
        self.npc_open(5).await?;
        svc::open_menu(&mut self.out, 5);
        svc::menu(&mut self.out, 0, 5, 1, 0);
        self.sleep(1500).await?;
        lg!(self.log, "AUTO NVHN: lưu tọa độ xong, bắt đầu nhiệm vụ hàng ngày");
        if self.sh.opts.stop_after == StopAfter::Prepare {
            self.nv_init();
            self.log_status(true);
            self.log_inventory();
            return Err(Stop::Finished);
        }
        // Code.fieldAD(): start the daily-mission auto.
        self.nv_init();
        self.set_auto(AutoKind::Nvhn);
        Ok(())
    }

    pub(crate) fn select_level_skill(&mut self) {
        let d = self.g.data.clone().unwrap();
        let lv = self.g.level;
        let Some(cls) = d.classes.get(self.g.class_id as usize).filter(|c| !c.tpls.is_empty()) else {
            lg!(self.log, "AUTO NVHN SKILL: không có bảng kỹ năng, dùng skill hiện tại nếu có charLv={}", lv);
            return;
        };
        // RUST (khác Java): lv > 55 mà đã học skill bảng index=8 (skill lv50, hồi ~0.35s, đánh 4 quái) thì
        // dùng nó; còn lại như Java. Skill lv40 hồi 15-21s nên không dùng để đánh quái.
        if lv > 55 && cls.tpls.len() > 8 && self.use_combat_skill(cls.tpls[8], "skill bảng index=8 (lv50)") {
            return;
        }
        if lv >= 30 && cls.tpls.len() > 4 {
            let t = cls.tpls[4];
            if self.use_combat_skill(t, "skill bảng index=4 (thứ 5)") {
                return;
            }
            let st = &d.skill_tpls[t as usize];
            lg!(
                self.log,
                "AUTO NVHN SKILL: skill thứ 5 chưa học/cộng điểm, fallback skill thứ 1 templateId={} name={} charLv={}",
                st.id,
                st.name,
                lv
            );
        } else {
            lg!(
                self.log,
                "AUTO NVHN SKILL: không đủ điều kiện dùng skill thứ 5, fallback skill thứ 1 charLv={} templateCount={}",
                lv,
                cls.tpls.len()
            );
        }
        let t = cls.tpls[0];
        if !self.use_combat_skill(t, "skill bảng index=0 (thứ 1)") {
            let st = &d.skill_tpls[t as usize];
            lg!(
                self.log,
                "AUTO NVHN SKILL: skill thứ 1 cũng chưa học/cộng điểm, giữ skill hiện tại templateId={} name={} charLv={}",
                st.id,
                st.name,
                lv
            );
        }
    }

    fn use_combat_skill(&mut self, tpl: u16, label: &str) -> bool {
        let d = self.g.data.clone().unwrap();
        let Some(id) = self.g.skill_of_tpl(tpl) else { return false };
        let Some(s) = d.skill(id) else { return false };
        if s.point <= 0 {
            return false;
        }
        let t = &d.skill_tpls[tpl as usize];
        self.g.myskill = Some(id);
        self.g.auto_skill = Some(id);
        svc::select_skill(&mut self.out, t.id as i32);
        lg!(
            self.log,
            "AUTO NVHN SKILL: dùng {} {} skillId={} unlockLv={} skillPoint={} charLv={}",
            label,
            t.name,
            t.id,
            s.level,
            s.point,
            self.g.level
        );
        true
    }

    /// `deleteConfiguredBoxItems()`: bag first, then (if the server returns it) the box.
    async fn clean_bag_and_box(&mut self) -> Res<bool> {
        let ids = match &self.sh.del_ids {
            Ok(v) => {
                lg!(self.log, "AUTO NVHN BOX CLEAN: đã đọc {} ID cần xóa", v.len());
                v.clone()
            }
            Err(e) => {
                lg!(self.log, "AUTO NVHN BOX CLEAN: lỗi đọc danh sách: {}", e);
                Vec::new()
            }
        };
        if ids.is_empty() {
            lg!(self.log, "AUTO NVHN BOX CLEAN: danh sách ID rỗng hoặc không đọc được");
            return Ok(true);
        }
        let delete = self.sh.opts.delete_items;

        let mut deleted = 0;
        let mut i = self.g.bag.len();
        while i > 0 {
            i -= 1;
            let Some(it) = self.g.bag.get(i).copied().flatten() else { continue };
            if !ids.contains(&(it.tpl as i32)) {
                continue;
            }
            if !delete {
                lg!(
                    self.log,
                    "AUTO NVHN BAG CLEAN: [--no-delete] giữ lại item id={} bagIndex={} quantity={} locked={}",
                    it.tpl,
                    i,
                    it.qty,
                    it.lock
                );
                continue;
            }
            lg!(
                self.log,
                "AUTO NVHN BAG CLEAN: Del đồ item id={} bagIndex={} quantity={} locked={}",
                it.tpl,
                i,
                it.qty,
                it.lock
            );
            svc::sale_item(&mut self.out, i as i32, it.qty);
            if self.poll_until(1500, |c| c.g.bag.get(i).map(|s| s.is_none()).unwrap_or(true)).await? {
                deleted += 1;
            } else {
                lg!(self.log, "AUTO NVHN BAG CLEAN: server không cho xóa item id={}", it.tpl);
            }
        }
        let free = self.g.free_slots();
        lg!(self.log, "AUTO NVHN BAG CLEAN: hoàn tất, đã xóa={} ôTrống={}/{}", deleted, free, self.g.bag.len());
        if free < 3 {
            lg!(self.log, "AUTO NVHN BAG CLEAN: cần ít nhất 3 ô trống để mua thức ăn/Mũ Noel/vé");
            return Ok(false);
        }

        // refreshBoxOnce(): the headless server often does not answer; do not block on it.
        self.g.boxx = None;
        svc::request_item(&mut self.out, 4);
        self.poll_until(2000, |c| c.g.boxx.is_some()).await?;
        let Some(bx) = self.g.boxx.clone() else {
            lg!(self.log, "AUTO NVHN BOX CLEAN: server không trả kho; hành trang đã đủ ô, tiếp tục chuẩn bị");
            return Ok(true);
        };
        lg!(self.log, "AUTO NVHN BOX CLEAN: server trả dữ liệu rương slots={}", bx.len());
        let occupied = bx.iter().filter(|s| s.is_some()).count();
        lg!(self.log, "AUTO NVHN BOX CLEAN: đã mở rương, đang dùng={}/{}", occupied, bx.len());
        let mut deleted = 0;
        let mut i = bx.len();
        while i > 0 {
            i -= 1;
            let Some(it) = bx[i] else { continue };
            let tpl = it.tpl as i32;
            if !ids.contains(&tpl) {
                continue;
            }
            if !delete {
                lg!(self.log, "AUTO NVHN BOX CLEAN: [--no-delete] giữ lại item id={} boxIndex={} quantity={}", tpl, i, it.qty);
                continue;
            }
            lg!(self.log, "AUTO NVHN BOX CLEAN: lấy item id={} boxIndex={} quantity={}", tpl, i, it.qty);
            svc::item_box_to_bag(&mut self.out, i as i32);
            self.poll_until(1800, |c| c.g.bag_find(tpl).is_some()).await?;
            let Some(bi) = self.g.bag_find(tpl) else {
                lg!(self.log, "AUTO NVHN BOX CLEAN: không chuyển được item id={} sang hành trang (có thể hành trang đầy)", tpl);
                continue;
            };
            let b = self.g.bag[bi].unwrap();
            lg!(self.log, "AUTO NVHN BOX CLEAN: Del đồ item id={} bagIndex={} locked={}", tpl, bi, b.lock);
            svc::sale_item(&mut self.out, bi as i32, b.qty);
            self.sleep(500).await?;
            if self.g.bag_find(tpl).is_none() {
                deleted += 1;
            } else {
                lg!(self.log, "AUTO NVHN BOX CLEAN: server chưa xóa item id={} (item khóa hoặc còn stack khác)", tpl);
            }
        }
        lg!(self.log, "AUTO NVHN BOX CLEAN: hoàn tất, đã xóa={}", deleted);
        Ok(true)
    }

    async fn buy_and_use_food(&mut self) -> Res<()> {
        let lv = self.food_level;
        let missing = 2 - self.g.food_count(lv).1;
        if missing > 0 {
            self.npc_menu(4, 0, 0).await?;
            let shop = if lv == 50 { 7 } else { lv / 10 };
            lg!(self.log, "AUTO NVHN FOOD: mua {} thức ăn level={} shopIndex={}", missing, lv, shop);
            svc::buy_item(&mut self.out, 9, shop, missing);
            self.sleep(1200).await?;
        }
        match self.g.food_slot(lv) {
            Some(i) => {
                svc::use_item(&mut self.out, i as i32);
                lg!(self.log, "AUTO NVHN FOOD: đã sử dụng thức ăn level={} bagIndex={}", lv, i);
                self.sleep(700).await?;
            }
            None => lg!(self.log, "AUTO NVHN FOOD: chưa tìm thấy thức ăn level={} sau khi mua", lv),
        }
        Ok(())
    }

    /// `refreshBox()`: three attempts of 5 s each.
    async fn refresh_box(&mut self) -> Res<bool> {
        for attempt in 1..=3 {
            self.g.boxx = None;
            lg!(self.log, "AUTO NVHN BOX CLEAN: yêu cầu dữ liệu rương lần={}", attempt);
            svc::request_item(&mut self.out, 4);
            if self.poll_until(5000, |c| c.g.boxx.is_some()).await? {
                lg!(
                    self.log,
                    "AUTO NVHN BOX CLEAN: server trả dữ liệu rương slots={}",
                    self.g.boxx.as_ref().map(|b| b.len()).unwrap_or(0)
                );
                return Ok(true);
            }
        }
        Ok(false)
    }

    async fn ensure_noel_hat(&mut self) -> Res<()> {
        let d = self.g.data.clone().unwrap();
        let gender = self.g.gender;
        let hat_id = match (d.item(351), d.item(352)) {
            (Some(m), _) if m.gender == gender => 351,
            (_, Some(f)) if f.gender == gender => 352,
            _ => {
                lg!(self.log, "AUTO NVHN NOEL: không khớp gender template, dùng fallback charGender={}", gender);
                if gender == 0 {
                    351
                } else {
                    352
                }
            }
        };
        self.ensure_worn("NOEL", "Mũ noel", hat_id, 32, 0, self.sh.opts.buy_hat, "--no-hat").await
    }

    /// Tuần lộc (742, type 10, hạn 1 tháng) ở Goosho -> Cửa hàng (shop 14), 1000 lượng.
    async fn ensure_reindeer(&mut self) -> Res<()> {
        self.ensure_worn("TUAN LOC", "Tuần lộc", 742, 14, 1000, self.sh.opts.buy_reindeer, "--reindeer tắt").await
    }

    /// Đang dùng -> xong; hành trang/rương có -> dùng; không -> mua ở Goosho shop `shop` rồi dùng.
    /// `price_luong` > 0: không mua khi thiếu lượng.
    #[allow(clippy::too_many_arguments)]
    async fn ensure_worn(&mut self, tag: &str, name: &str, hat_id: i32, shop: i8, price_luong: i32, buy: bool, off: &str) -> Res<()> {
        let d = self.g.data.clone().unwrap();
        let gender = self.g.gender;
        if let Some(b) = self.g.body_find(hat_id) {
            lg!(self.log, "AUTO NVHN {}: {} đang được sử dụng id={} bodyIndex={}, không mua", tag, name, hat_id, b);
            return Ok(());
        }
        let mut hat = self.g.bag_find(hat_id);
        if let Some(i) = hat {
            lg!(self.log, "AUTO NVHN {}: đã có {} trong hành trang id={} bagIndex={}, không mua", tag, name, hat_id, i);
        }
        if hat.is_none() {
            self.refresh_box().await?;
            if let Some(bi) = self.g.box_find(hat_id) {
                lg!(self.log, "AUTO NVHN {}: tìm thấy {} trong rương, boxIndex={}", tag, name, bi);
                svc::item_box_to_bag(&mut self.out, bi as i32);
                self.poll_until(2000, |c| c.g.bag_find(hat_id).is_some()).await?;
                hat = self.g.bag_find(hat_id);
            }
        }
        if hat.is_none() {
            if !buy {
                lg!(self.log, "AUTO NVHN {}: [{}] chưa có {} id={}, không mua", tag, off, name, hat_id);
                return Ok(());
            }
            if self.g.luong < price_luong {
                lg!(self.log, "AUTO NVHN {}: thiếu lượng mua {} id={} luong={} cần={}", tag, name, hat_id, self.g.luong, price_luong);
                return Ok(());
            }
            self.g.shop = None;
            if !self.npc_menu(30, 0, 0).await? {
                lg!(self.log, "AUTO NVHN {}: không thấy NPC Goosho ở map {}, không mua {}", tag, self.g.map_id, name);
                return Ok(());
            }
            svc::request_item(&mut self.out, shop as i32);
            self.poll_until(4000, |c| matches!(&c.g.shop, Some((t, _)) if *t == shop)).await?;
            let found = match &self.g.shop {
                Some((t, v)) if *t == shop => v.iter().find(|e| e.1 as i32 == hat_id).copied(),
                _ => None,
            };
            let Some((shop_index, _)) = found else {
                lg!(self.log, "AUTO NVHN {}: không tìm thấy {} id={} trong shop {} Goosho (đã tải={})", tag, name, hat_id, shop, self.g.shop.is_some());
                return Ok(());
            };
            lg!(self.log, "AUTO NVHN {}: mua {} id={} shop={} shopIndex={} gender={} luong={}", tag, name, hat_id, shop, shop_index, gender, self.g.luong);
            svc::buy_item(&mut self.out, shop as i32, shop_index as i32, 1);
            self.poll_until(3000, |c| c.g.bag_find(hat_id).is_some()).await?;
            hat = self.g.bag_find(hat_id);
            if hat.is_none() {
                self.refresh_box().await?;
                if let Some(bi) = self.g.box_find(hat_id) {
                    lg!(self.log, "AUTO NVHN {}: lấy {} mới mua từ rương, boxIndex={}", tag, name, bi);
                    svc::item_box_to_bag(&mut self.out, bi as i32);
                    self.poll_until(2500, |c| c.g.bag_find(hat_id).is_some()).await?;
                    hat = self.g.bag_find(hat_id);
                }
            }
        }
        let Some(bi) = hat else {
            lg!(self.log, "AUTO NVHN {}: chưa lấy được {} id={} vào hành trang luong={}", tag, name, hat_id, self.g.luong);
            return Ok(());
        };
        let it = self.g.bag[bi].unwrap();
        let t = d.item(hat_id as i16).copied().unwrap_or_default();
        lg!(
            self.log,
            "AUTO NVHN {}: sử dụng {} id={} bagIndex={} part={} type={} itemGender={} charGender={} requiredLv={} charLv={} locked={}",
            tag,
            name,
            hat_id,
            bi,
            t.part,
            t.typ,
            t.gender,
            gender,
            t.level,
            self.g.level,
            it.lock
        );
        svc::use_item(&mut self.out, bi as i32);
        self.poll_until(4000, |c| c.g.body_find(hat_id).is_some() || c.g.bag.get(bi).map(|s| s.is_none()).unwrap_or(true))
            .await?;
        let active = self.g.body_find(hat_id).is_some();
        let consumed = self.g.bag.get(bi).map(|s| s.is_none()).unwrap_or(true);
        lg!(
            self.log,
            "AUTO NVHN {}: xác nhận sử dụng={} expectedPart={} itemRoiTui={}",
            tag,
            active || consumed,
            t.part,
            consumed
        );
        Ok(())
    }

    // ------------------------------------------------------------------
    // AutoNvhn
    // ------------------------------------------------------------------

    /// `AutoNvhn.fieldAD()`.
    fn nv_init(&mut self) {
        self.nv_count = 0;
        self.nv_task = self.g.task(0);
        self.nv_exact = false;
        self.nv_day = hub::game_day();
        self.nv_saved = (-1, false, (0, 0, 0));
        // Not in Java, which always starts again at 0: pick the counter up where
        // the last run left it (rules in `hub::restore_count`).
        let sig = self.nv_task.map(|t| task_sig(&t));
        let saved = {
            let st = self.stat.lock().unwrap();
            st.cur.and_then(|i| st.chars.get(i).cloned())
        };
        if let Some(i) = self.g.info {
            // The server's figure, read at login: accepts left today. With a task in
            // hand that makes it number `20 - left`; without one, the next accept
            // states its own number as before.
            self.nv_count = (20 - i.daily_left).clamp(0, 20);
            self.nv_exact = true;
            if self.nv_task.is_some() {
                lg!(self.log, "RUST NVHN: nhiệm vụ đang làm là lần thứ {}/20 trong ngày (server báo còn {} lượt)", self.nv_count, i.daily_left);
            } else {
                lg!(self.log, "RUST NVHN: hôm nay đã nhận {}/20 nhiệm vụ (server báo còn {} lượt)", self.nv_count, i.daily_left);
            }
        } else if let (Some(saved), None) = (saved, self.g.info) {
            let (n, exact) = hub::restore_count(&saved, self.nv_day, sig.as_deref());
            if n > 0 {
                self.nv_count = n;
                self.nv_exact = exact;
                lg!(
                    self.log,
                    "RUST NVHN: khôi phục bộ đếm {}{}/20 từ lần chạy trước ({})",
                    if exact { "" } else { "≥" },
                    n,
                    if exact { "đúng theo số server báo" } else { "ước lượng, là mức tối thiểu" }
                );
            }
        }
        self.nv_last_status = 0;
        self.nv_last_money = (self.g.yen, self.g.xu, self.g.luong);
        self.nv_waiting_new = false;
        self.nv_recovery_used = false;
        self.nv_last_return_log = 0;
        self.nv_did_work = self.nv_task.is_some();
        self.auto_base_init();
    }

    /// The Java auto holds a reference to the live `TaskOrder`; mirror its counter.
    fn nv_refresh(&mut self) {
        if let Some(t) = self.nv_task.as_mut() {
            if let Some(cur) = self.g.task_by_uid(t.uid) {
                t.count = cur.count;
            }
        }
    }

    /// `AutoNvhn`'s status text and `count/max` of the task in hand.
    fn nv_state(&self) -> (String, Option<(i32, i32)>) {
        let g = &self.g;
        if is_truong(g.map_id) {
            match self.nv_task {
                None => ("đang nhận nhiệm vụ".to_string(), None),
                Some(t) if t.count >= t.max => ("đang trả nhiệm vụ".to_string(), None),
                Some(t) => ("đang tới map nhiệm vụ".to_string(), Some((t.count, t.max))),
            }
        } else {
            match self.nv_task {
                None => ("đang về trường".to_string(), None),
                Some(t) => {
                    let st = if g.map_id != t.map_id {
                        format!("đang di chuyển tới map {}", t.map_id)
                    } else {
                        format!("đang đánh {}", g.data.as_ref().map(|d| d.mob_name(t.kill_id)).unwrap_or("?"))
                    };
                    (st, Some((t.count, t.max)))
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Dashboard status and saved counters (not in Java; see hub.rs)
    // ------------------------------------------------------------------

    pub(crate) fn stat_edit(&mut self, f: impl FnOnce(&mut hub::AcctStat)) {
        let mut st = self.stat.lock().unwrap();
        f(&mut st);
        st.rev = hub::next_rev();
    }

    /// Merge the server's roster into the saved characters, in roster order.
    fn stat_roster(&mut self, roster: &[crate::game::RosterChar]) {
        let dir = self.log.dir.clone();
        self.stat_edit(|st| {
            let old = std::mem::take(&mut st.chars);
            st.chars = roster
                .iter()
                .map(|r| {
                    let mut c = old.iter().find(|o| o.name == r.name).cloned().unwrap_or_default();
                    c.name = r.name.clone();
                    c.level = r.level;
                    c.phai = r.phai.clone();
                    c
                })
                .collect();
            hub::save_chars(&dir, &st.chars);
        });
    }

    /// Why the current character was left.
    pub(crate) fn stat_note(&mut self, note: &str) {
        let dir = self.log.dir.clone();
        let note: String = note.chars().take(160).collect();
        self.stat_edit(|st| {
            if let Some(c) = st.cur.and_then(|i| st.chars.get_mut(i)) {
                c.note = note;
                c.updated = hub::epoch();
                hub::save_chars(&dir, &st.chars);
            }
        });
    }

    /// Ask the server for this character's own "Thông tin" panel and wait briefly
    /// for it. Not part of the Java bot's flow: the Java client sends this only when
    /// the player opens that tab (`GameScr.java:1349-1351`). It is the one place
    /// the server states the day's figures outright.
    pub(crate) async fn refresh_info(&mut self) -> Res<()> {
        if self.sh.opts.no_view_info {
            return Ok(());
        }
        let seq = self.g.info_seq;
        let name = self.g.name.clone();
        svc::view_info(&mut self.out, &name);
        let dl = Instant::now() + Duration::from_secs(3);
        while self.g.info_seq == seq && Instant::now() < dl {
            self.g.sig &= !crate::game::SIG_ANY;
            self.pump(dl, crate::game::SIG_ANY).await?;
        }
        if self.g.info_seq == seq {
            lg!(self.log, "RUST INFO: server không trả thông tin nhân vật trong 3 giây");
            return Ok(());
        }
        let i = self.g.info.unwrap();
        lg!(
            self.log,
            "RUST INFO: nhân vật {} điểm hoạt động={} NV mỗi ngày còn={}/20 tà thú còn={} hang còn={}",
            name,
            i.activity,
            i.daily_left,
            i.boss_left,
            i.cave_left
        );
        let has_task = self.g.task(0).is_some();
        let n = (20 - i.daily_left).clamp(0, 20);
        let today = hub::game_day();
        if self.auto == AutoKind::Nvhn && has_task && self.nv_count <= 20 {
            if self.nv_count != n {
                lg!(self.log, "RUST NVHN: bộ đếm theo server là {}/20 (đang đếm {}/20)", n, self.nv_count);
                self.nv_count = n;
            }
            self.nv_exact = true;
            self.nv_day = today;
        }
        let dir = self.log.dir.clone();
        let now = hub::epoch();
        self.stat_edit(|st| {
            if let Some(c) = st.cur.and_then(|k| st.chars.get_mut(k)) {
                c.activity = i.activity;
                c.daily_left = i.daily_left;
                c.boss_left = i.boss_left;
                c.cave_left = i.cave_left;
                c.info_at = now;
                // Accepts used today; with a task in hand that is the task's number.
                c.day = today;
                c.count = n;
                c.exact = true;
                c.done = i.daily_left <= 0 && !has_task;
                c.updated = now;
                hub::save_chars(&dir, &st.chars);
            }
        });
        Ok(())
    }

    /// NPC 25 said today's tasks are used up: the one number the server always states.
    fn mark_daily_done(&mut self) {
        let dir = self.log.dir.clone();
        self.nv_saved = (21, true, (0, 0, 0));
        self.stat_edit(|st| {
            if let Some(c) = st.cur.and_then(|i| st.chars.get_mut(i)) {
                c.day = hub::game_day();
                c.done = true;
                c.count = 20;
                c.exact = true;
                c.sig.clear();
                c.updated = hub::epoch();
                hub::save_chars(&dir, &st.chars);
            }
        });
    }

    /// Write the task counter to the state file when it, or the task, changed.
    fn count_sync(&mut self) {
        let sig = self.nv_task.or_else(|| self.g.task(0)).map(|t| (t.kill_id, t.map_id, t.max)).unwrap_or((0, 0, 0));
        let now = (self.nv_count, self.nv_exact, sig);
        if now == self.nv_saved || self.nv_count > 20 {
            return;
        }
        // An accept is only complete once its task is here; until then keep the old record.
        if sig == (0, 0, 0) {
            return;
        }
        self.nv_saved = now;
        let dir = self.log.dir.clone();
        let (count, exact, day) = (self.nv_count, self.nv_exact, self.nv_day);
        self.stat_edit(|st| {
            if let Some(c) = st.cur.and_then(|i| st.chars.get_mut(i)) {
                c.day = day;
                c.done = false;
                c.count = count.clamp(0, 20);
                c.exact = exact;
                c.sig = format!("{}:{}:{}", sig.0, sig.1, sig.2);
                c.updated = hub::epoch();
                hub::save_chars(&dir, &st.chars);
            }
        });
    }

    /// Copy what the character is doing into the shared status (every 2 s from `pump`).
    pub(crate) fn stat_sync(&mut self) {
        let (state, progress) = match self.auto {
            AutoKind::Prepare => ("đang chuẩn bị".to_string(), None),
            AutoKind::Cave => ("đang vào hang".to_string(), None),
            AutoKind::Nvhn => self.nv_state(),
            AutoKind::Farm => (format!("{}{}", self.farm.label(), if self.farm.in_map { "" } else { " (đang đi)" }), None),
            AutoKind::None => (String::new(), None),
        };
        let g = &self.g;
        let mut st = self.stat.lock().unwrap();
        let now = hub::epoch();
        st.seen_at = now;
        if !g.in_game {
            return;
        }
        let moved = st.state != state || st.progress != progress || st.map_id != g.map_id;
        let changed = moved
            || st.hp != g.hp
            || st.max_hp != g.max_hp
            || st.yen != g.yen
            || st.xu != g.xu
            || st.luong != g.luong
            || st.level != g.level;
        if !changed {
            return;
        }
        if moved {
            st.progress_at = now;
        }
        if st.map_id != g.map_id {
            st.map_name = g.map_name.to_string();
        }
        st.state = state;
        st.progress = progress;
        st.map_id = g.map_id;
        st.level = g.level;
        st.hp = g.hp;
        st.max_hp = g.max_hp;
        st.yen = g.yen;
        st.xu = g.xu;
        st.luong = g.luong;
        st.rev = hub::next_rev();
    }

    fn log_status(&mut self, force: bool) {
        let now = self.now();
        if !force && now - self.nv_last_status < 30_000 {
            return;
        }
        self.nv_last_status = now;
        let g = &self.g;
        let (ly, lx, ll) = self.nv_last_money;
        let (dy, dx, dl) = (g.yen.wrapping_sub(ly), g.xu.wrapping_sub(lx), g.luong.wrapping_sub(ll));
        let (state, prog) = self.nv_state();
        let progress = prog.map(|(c, m)| format!("{}/{}", c, m)).unwrap_or_else(|| "-".to_string());
        let bag = if g.bag.is_empty() { "-".to_string() } else { format!("{}/{}", g.free_slots(), g.bag.len()) };
        let eff = g
            .effs
            .iter()
            .find(|e| g.eff_type(e) == 0)
            .map(|e| format!("{}s", e.len - (now_secs().wrapping_sub(e.start))))
            .unwrap_or_else(|| "none".to_string());
        let line = format!(
            "AUTO NVHN STATUS: username={} nv={} level={} map={}({}) state={} nvhn={}/20 progress={} hp={}/{} yen={}{} xu={}{} luong={}{} bag={} food={}/eff={}/autoBuy={}",
            self.acct.username,
            g.name,
            g.level,
            g.map_id,
            g.map_name,
            state,
            self.nv_count,
            progress,
            g.hp,
            g.max_hp,
            g.yen,
            fmt_delta(dy),
            g.xu,
            fmt_delta(dx),
            g.luong,
            fmt_delta(dl),
            bag,
            g.food_count(self.food_level).1,
            eff,
            self.auto_buy_food
        );
        self.nv_last_money = (self.g.yen, self.g.xu, self.g.luong);
        self.log.line(&line);
    }

    /// Diagnostic dump used by the early milestones to compare with the Java log.
    fn log_inventory(&mut self) {
        let g = &self.g;
        let d = g.d();
        let bag: Vec<String> = g
            .bag
            .iter()
            .enumerate()
            .filter_map(|(i, s)| s.map(|it| format!("{}:{}x{}{}", i, it.tpl, it.qty, if it.lock { "L" } else { "" })))
            .collect();
        let body: Vec<String> =
            g.body.iter().enumerate().filter_map(|(i, s)| s.map(|it| format!("{}:{}", i, it.tpl))).collect();
        let skills: Vec<String> = g
            .skills
            .iter()
            .filter_map(|id| d.skill(*id).map(|s| format!("{}(tpl={} pt={})", id, d.skill_tpls[s.tpl as usize].id, s.point)))
            .collect();
        let tasks: Vec<String> =
            g.tasks.iter().map(|t| format!("id={} {}/{} kill={} map={}", t.task_id, t.count, t.max, t.kill_id, t.map_id)).collect();
        let sk = g.myskill.and_then(|id| d.skill(id)).map(|s| format!("id={} mana={} cool={}ms dx={} dy={} maxFight={}", s.id, s.mana, s.cool, s.dx, s.dy, s.max_fight)).unwrap_or_default();
        self.log.line(&format!("RUST SKILL: myskill {} | mp={}/{} hp={}/{}", sk, g.mp, g.max_mp, g.hp, g.max_hp));
        let g = &self.g;
        let line = format!(
            "RUST CHAR: id={} class={} gender={} ctaskId={} human={} pos=({},{}) zone={} mobs={} npcs=[{}] waypoints={} effs={} | bag[{}] | body[{}] | skills[{}] | tasks[{}]",
            g.char_id,
            g.class_id,
            g.gender,
            g.ctask_id,
            g.is_human,
            g.x,
            g.y,
            g.zone_id,
            g.mobs.len(),
            g.npcs.iter().map(|n| n.tpl.to_string()).collect::<Vec<_>>().join(","),
            g.waypoints.len(),
            g.effs.len(),
            bag.join(" "),
            body.join(" "),
            skills.join(" "),
            tasks.join("; ")
        );
        self.log.line(&line);
    }

    /// `AutoNvhn.fieldAA()`.
    async fn nvhn_tick(&mut self) -> Res<()> {
        self.nv_refresh();
        self.count_sync();
        self.log_status(false);
        if self.nv_count > 20 {
            // "Hoàn thành!": Code.fieldAC() + onDailyTasksFinished().
            self.start_post_daily();
            return Ok(());
        }
        if self.g.hp <= 0 {
            return self.revive().await;
        }
        // Not in Java: Lãnh dược between 18:00 and 06:00 (lanh.rs).
        if self.lanh_needed(false) && !self.ensure_lanh().await? {
            return Ok(());
        }
        // Not in Java: restock potions while standing in a school / village (potion.rs).
        self.restock_potions().await?;
        let gh = self.g.gh;
        if is_truong(self.g.map_id) {
            let Some(t) = self.nv_task else {
                // Nhận: NPC 25, menu fieldGH, action 0.
                self.npc_menu(25, gh, 0).await?;
                self.wait_sig(SIG_TASK, 2000).await?;
                if self.auto != AutoKind::Nvhn {
                    return Ok(());
                }
                self.nv_task = self.g.task(0);
                if self.nv_waiting_new {
                    if let Some(t) = self.nv_task {
                        if t.count < t.max {
                            self.nv_did_work = true;
                            self.nv_waiting_new = false;
                            let today = hub::game_day();
                            if today != self.nv_day {
                                // Past midnight the server counts from one again; how it
                                // counts the task carried over is not known.
                                self.nv_day = today;
                                self.nv_count = 1;
                                self.nv_exact = false;
                            } else if self.nv_count < 20 {
                                self.nv_count += 1;
                            }
                            lg!(self.log, "AUTO NVHN: server đã cấp nhiệm vụ mới, bộ đếm={}/20", self.nv_count);
                            // Not in Java: shows whether "Không nhận kinh nghiệm" holds through the rewards.
                            lg!(self.log, "RUST EXP: sau khi trả nhiệm vụ level={} exp={}", self.g.level, self.g.exp);
                            self.tasks_granted += 1;
                            self.stat_edit(|st| st.tasks_run += 1);
                            // The server's own count (and the new activity points).
                            self.want_info = true;
                            if let StopAfter::Tasks(n) = self.sh.opts.stop_after {
                                if self.tasks_granted >= n {
                                    self.log_status(true);
                                    return Err(Stop::Finished);
                                }
                            }
                        }
                    }
                }
                return Ok(());
            };
            if t.count >= t.max {
                self.nv_did_work = true;
                if self.g.free_slots() <= 0 {
                    return Ok(()); // "Hành trang đầy"
                }
                // Hoàn thành: action 2.
                self.npc_menu(25, gh, 2).await?;
                self.nv_waiting_new = true;
                self.nv_task = None;
                return Ok(());
            }
            // Đi làm NV: action 3, then wait for the map change.
            self.npc_menu(25, gh, 3).await?;
            self.wait_map().await?;
            let z = self.zone_target;
            return self.change_zone(z).await;
        }

        let Some(t) = self.nv_task else {
            let school = school_of(self.g.class_id);
            return self.go(school).await;
        };
        if self.g.map_id != t.map_id {
            return self.go(t.map_id).await;
        }
        if t.count >= t.max {
            let school = school_of(self.g.class_id);
            let now = self.now();
            if now - self.nv_last_return_log >= 30_000 {
                self.nv_last_return_log = now;
                lg!(
                    self.log,
                    "AUTO NVHN: đã đủ mục tiêu {}/{}, về trường map {} để trả nhiệm vụ",
                    t.count,
                    t.max,
                    school
                );
            }
            return self.go(school).await;
        }
        self.attack(t.kill_id, 1).await?;
        self.nv_did_work = true;
        self.pick_items().await?;
        if self.g.task_progress {
            self.g.task_progress = false;
        }
        Ok(())
    }

    // ------------------------------------------------------------------
    // AutoEnterCave
    // ------------------------------------------------------------------

    fn cave_init(&mut self) {
        let lv = self.g.level;
        let (map, cave) = if lv < 40 {
            (91, 35)
        } else if lv < 50 {
            (94, 45)
        } else if lv < 60 {
            (105, 55)
        } else if lv < 70 {
            (114, 65)
        } else if lv < 90 {
            (125, 75)
        } else {
            (157, 95)
        };
        self.cv_target = map;
        self.cv_level = cave;
        self.auto_base_init();
        self.cv_last_req = 0;
        self.cv_req_count = 0;
        lg!(self.log, "AUTO NVHN HANG: chuẩn bị vào hang qua Kanata, charLv={} caveLevel={} targetMap={}", lv, cave, map);
    }

    async fn wait_server_menu(&mut self, prev_seq: u32, caption: &str, ms: u64) -> Res<Option<usize>> {
        let dl = self.now() + ms;
        while self.now() < dl {
            if self.menu_seq > prev_seq {
                if let Some(i) = self.menu_entries.iter().position(|e| e == caption) {
                    return Ok(Some(i));
                }
            }
            self.sleep(100).await?;
        }
        Ok(None)
    }

    async fn cave_tick(&mut self) -> Res<()> {
        if self.g.map_id == self.cv_target || is_hang(self.g.map_id) {
            lg!(self.log, "AUTO NVHN HANG: đã vào hang map={}({}), thoát nhân vật", self.g.map_id, self.g.map_name);
            self.on_cave_entered();
            return Ok(());
        }
        if !is_truong(self.g.map_id) {
            let school = school_of(self.g.class_id);
            return self.go(school).await;
        }
        let now = self.now();
        if now - self.cv_last_req < 5000 {
            return Ok(());
        }
        self.cv_last_req = now;
        self.cv_req_count += 1;
        if self.cv_req_count > 3 {
            lg!(self.log, "AUTO NVHN HANG: thử vào hang quá 3 lần nhưng chưa vào được, bỏ qua hang và chuyển nhân vật");
            self.on_cave_entered();
            return Ok(());
        }
        lg!(
            self.log,
            "AUTO NVHN HANG: mở Kanata -> Hang động sau trường -> Cấp {} targetMap={} lần={}",
            self.cv_level,
            self.cv_target,
            self.cv_req_count
        );
        let seq0 = self.menu_seq;
        self.npc_open(0).await?;
        let focused = self.g.npc_focus.and_then(|i| self.g.npcs.get(i)).map(|n| n.tpl == 0).unwrap_or(false);
        if !focused {
            lg!(self.log, "AUTO NVHN HANG: chưa focus được NPC Kanata, sẽ thử lại");
            return Ok(());
        }
        let Some(top) = self.wait_server_menu(seq0, "Hang động sau trường", 3000).await? else {
            lg!(self.log, "AUTO NVHN HANG: server chưa trả menu có nút Hang động sau trường");
            return Ok(());
        };
        self.sleep(700).await?;
        let seq1 = self.menu_seq;
        lg!(self.log, "AUTO NVHN HANG PACKET: mở menu hang npcId=0 menuIndex={} subMenuIndex=0", top);
        svc::menu(&mut self.out, 0, 0, top as i32, 0);
        let button = format!("Cấp {}", self.cv_level);
        let Some(bi) = self.wait_server_menu(seq1, &button, 3000).await? else {
            lg!(self.log, "AUTO NVHN HANG: server chưa trả nút {}, sẽ thử lại", button);
            return Ok(());
        };
        self.sleep(700).await?;
        lg!(self.log, "AUTO NVHN HANG PACKET: chọn {} npcId=0 menuIndex={} subMenuIndex=0", button, bi);
        svc::menu(&mut self.out, 0, 0, bi as i32, 0);
        Ok(())
    }

    // ------------------------------------------------------------------
    // Milestone 3 probe: travel + NPC 25 menu, no purchases, no task actions.
    // ------------------------------------------------------------------

    async fn probe(&mut self) -> Res<()> {
        self.nv_init();
        self.set_auto(AutoKind::None);
        self.g.auto_active = true;
        self.log_status(true);
        self.log_inventory();
        let school = school_of(self.g.class_id);
        for target in [school, OKAZA_MAP, school] {
            let t0 = Instant::now();
            let mut tries = 0;
            while self.g.map_id != target && tries < 40 {
                tries += 1;
                lg!(self.log, "RUST PROBE: đi tới map {} từ map={}({}) lượt={}", target, self.g.map_id, self.g.map_name, tries);
                self.go(target).await?;
                self.sleep(100).await?;
            }
            lg!(
                self.log,
                "RUST PROBE: {} map {} sau {} ms: map={}({}) zone={} pos=({},{}) npcs=[{}] waypoints={}",
                if self.g.map_id == target { "đã tới" } else { "KHÔNG tới được" },
                target,
                t0.elapsed().as_millis(),
                self.g.map_id,
                self.g.map_name,
                self.g.zone_id,
                self.g.x,
                self.g.y,
                self.g.npcs.iter().map(|n| n.tpl.to_string()).collect::<Vec<_>>().join(","),
                self.g.waypoints.len()
            );
            if self.g.map_id != target {
                return Err(Stop::Finished);
            }
        }
        // Open NPC 25 and count the server-sent entries in front of the static menu.
        self.menu_entries.clear();
        self.g.npc25_dyn = None;
        if !self.npc_open(25).await? {
            lg!(self.log, "RUST PROBE: không thấy NPC 25 ở map {}", self.g.map_id);
            return Err(Stop::Finished);
        }
        let seq = self.menu_seq;
        self.poll_until(3000, |c| c.g.npc25_dyn.is_some() || c.menu_seq > seq).await?;
        lg!(
            self.log,
            "RUST PROBE: NPC25 trả lời: cmd40 số mục động={:?}, cmd63 menu=[{}]; fieldGH đang dùng={} (Java: khởi tạo 1, không bao giờ cập nhật)",
            self.g.npc25_dyn,
            self.menu_entries.iter().enumerate().map(|(i, e)| format!("{}:{}", i, e)).collect::<Vec<_>>().join(" | "),
            self.g.gh
        );
        let t = self.g.task(0);
        lg!(self.log, "RUST PROBE: TaskOrder(0)={:?}", t);
        self.log_status(true);
        Err(Stop::Finished)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn npc25_messages() {
        assert!(is_daily_limit("Hôm nay con đã làm hết nhiệm vụ ta giao. Hãy quay lại vào ngày hôm sau."));
        assert_eq!(
            parse_accept_count("Đây là lần nhận nhiệm vụ thứ 7 trong ngày hôm nay. Mỗi ngày được nhận tối đa 20 lần con nhé."),
            Some(7)
        );
        assert_eq!(parse_accept_count("Con hãy hoàn thành nhiệm vụ rồi quay lại đây."), None);
        assert!(is_acceptance_required("Hãy nhận nhiệm vụ mỗi ngày từ ta rồi mới sử dụng tính năng này."));
        assert!(is_task_unavailable(
            "Hiện tại không có nhiệm vụ phù hợp với cấp độ và tiến trình của con, hãy hoàn thành nhiệm vụ chính tuyến trước."
        ));
        assert!(is_below_level30("Con cần đạt cấp 30, hãy luyện tập thêm"));
        assert!(!is_below_level30("cấp 30"));
        assert!(is_cave_out_of_turns("Số lần vào hang hôm nay đã hết"));
        assert!(!is_cave_out_of_turns("Con chưa đủ cấp"));
    }

    #[test]
    fn formatting_helpers() {
        assert_eq!(fmt_delta(5), "(+5)");
        assert_eq!(fmt_delta(-3), "(-3)");
        assert_eq!(fmt_delta(0), "");
        assert_eq!(csv_field("a\"b\nc"), "\"a\"\"b c\"");
    }

    #[test]
    fn random_id_is_stable_per_directory() {
        let dir = std::env::temp_dir().join(format!("nso-rand-{}", std::process::id()));
        std::fs::create_dir_all(&dir).unwrap();
        let a = load_or_make_random(&dir);
        let b = load_or_make_random(&dir);
        assert_eq!(a, b);
        assert_eq!(a.len(), 12);
        assert!(a.bytes().all(|c| c.is_ascii_digit()));
        let _ = std::fs::remove_dir_all(&dir);
    }
}
