//! Not in the Java bot: two optional steps run right after a character enters the
//! game, before the daily tasks.
//!
//! * **Điểm danh** (`--checkin`): open the activity panel, find the "Hàng ngày" tab
//!   whose content is the attendance calendar, claim every day the server marks
//!   claimable, read the calendar again to verify. Every character, once per game day
//!   (the day is remembered in `nvhn-state.tsv`; the server's own status decides
//!   what is claimable, so a wrong day boundary can only skip or repeat a *check*).
//! * **Gift code** (`--gift-code CODE`): once per account, on its highest-level
//!   character: go to Làng Tone, open Okanechan, pick "Mã quà tặng", answer the text
//!   box with the code, then open the mail box and claim the gift mail into the bag.
//!   When the bag has too few free slots (or the server says it is full) nothing is
//!   claimed: the account gets a warning on the web and the mail stays where it is.
//!
//! Sources: `hoatdong.py` (cmd -46 layouts), `mail_client.py` (cmd -40 layouts,
//! full-bag messages), `nhangiftcode.py` / `nhanexp_and_doiyenquaxu.py` (Okanechan
//! flow, gift answers). The text box answer is `Service.textBoxId` (Service.java:514).

use std::time::Duration;
use tokio::time::Instant;

use crate::auto::{Client, Res};
use crate::config::StopAfter;
use crate::game::SIG_ANY;
use crate::hub::{self, GiftState};
use crate::lg;
use crate::proto::Rd;
use crate::route;
use crate::svc;

const TONE_MAP: i32 = 22;
const OKANECHAN: i32 = 24;
const CONTENT_ATTENDANCE: i32 = 4;

/// Lower-case, Vietnamese marks removed, `đ` → `d` (like `normalize_text` of the Python tools).
pub fn fold(s: &str) -> String {
    const GROUPS: [(&str, char); 12] = [
        ("àáảãạăằắẳẵặâầấẩẫậ", 'a'),
        ("èéẻẽẹêềếểễệ", 'e'),
        ("ìíỉĩị", 'i'),
        ("òóỏõọôồốổỗộơờớởỡợ", 'o'),
        ("ùúủũụưừứửữự", 'u'),
        ("ỳýỷỹỵ", 'y'),
        ("đ", 'd'),
        ("\u{300}", '\0'),
        ("\u{301}", '\0'),
        ("\u{303}", '\0'),
        ("\u{309}", '\0'),
        ("\u{323}", '\0'),
    ];
    let mut out = String::with_capacity(s.len());
    for c in s.chars().flat_map(|c| c.to_lowercase()) {
        match GROUPS.iter().find(|(set, _)| set.contains(c)) {
            Some((_, '\0')) => {}
            Some((_, b)) => out.push(*b),
            None => out.push(c),
        }
    }
    out.split_whitespace().collect::<Vec<_>>().join(" ")
}

/// The server says the bag has no room (`mail_client.py` `_wait_mail_packet`).
pub fn is_bag_full(text: &str) -> bool {
    let t = fold(text);
    ["hanh trang khong du cho", "hanh trang day", "khong du cho trong hanh trang", "tui do khong du cho", "ruong day", "chat ruong"]
        .iter()
        .any(|k| t.contains(k))
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum GiftAnswer {
    Success,
    AlreadyUsed,
    Failed,
    Unknown,
}

/// `GiftCodeClient._classify_gift_message` (nhangiftcode.py).
pub fn classify_gift(text: &str) -> GiftAnswer {
    let t = fold(text);
    if t.contains("chi duoc su dung 1 lan") {
        return GiftAnswer::AlreadyUsed;
    }
    if ["khong ton tai", "khong hop le", "da duoc su dung", "da su dung", "het han", "sai ma", "that bai", "khong duoc phep"]
        .iter()
        .any(|k| t.contains(k))
    {
        return GiftAnswer::Failed;
    }
    if ["thu moi", "thanh cong", "nhan duoc", "da nhan", "qua tang", "gift code", "giftcode"].iter().any(|k| t.contains(k)) {
        return GiftAnswer::Success;
    }
    GiftAnswer::Unknown
}

/// A mail that came from a gift code (`is_giftcode_mail`, nhangiftcode.py), or that names the code.
pub fn is_gift_mail(title: &str, content: &str, code: &str) -> bool {
    let t = fold(&format!("{} {}", title, content));
    let c = fold(code);
    ["ma qua tang", "gift code", "giftcode", "trung thu"].iter().any(|k| t.contains(k)) || (!c.is_empty() && t.contains(&c))
}

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct Tab {
    pub main_name: String,
    pub sub_id: i32,
    pub sub_name: String,
    pub content: i32,
}

/// cmd -46 action 0 (`_parse_categories`).
pub fn parse_tabs(p: &[u8]) -> Option<Vec<Tab>> {
    let mut r = Rd::new(p);
    if r.u8().ok()? != 0 {
        return None;
    }
    let mut v = Vec::new();
    for _ in 0..r.u8().ok()? {
        r.i32().ok()?;
        let main_name = r.utf().ok()?;
        for _ in 0..r.u8().ok()? {
            let sub_id = r.i32().ok()?;
            let sub_name = r.utf().ok()?;
            let content = r.i32().ok()?;
            r.bool().ok()?;
            v.push(Tab { main_name: main_name.clone(), sub_id, sub_name, content });
        }
    }
    Some(v)
}

/// cmd -46 action 1 with an attendance calendar (`_parse_attendance`):
/// `(activityId, [(day, status)])`, status 1 = claimable, 2 = claimed.
pub fn parse_attendance(p: &[u8]) -> Option<(i32, Vec<(i8, u8)>)> {
    let mut r = Rd::new(p);
    if r.u8().ok()? != 1 {
        return None;
    }
    let activity = r.i32().ok()?;
    r.utf().ok()?;
    if r.i32().ok()? != CONTENT_ATTENDANCE {
        return None;
    }
    let n = r.i8().ok()?;
    let mut days = Vec::new();
    for _ in 0..n.max(0) {
        let day = r.i8().ok()?;
        r.u8().ok()?; // reward type
        r.i32().ok()?; // value
        r.i32().ok()?; // item id
        days.push((day, r.u8().ok()?));
    }
    Some((activity, days))
}

#[derive(Debug, Clone)]
pub struct MailHead {
    pub id: i32,
    pub title: String,
    pub received: bool,
    pub attach: bool,
}

/// cmd -40 action 0 (`_parse_mail_list`).
pub fn parse_mail_list(p: &[u8]) -> Option<Vec<MailHead>> {
    let mut r = Rd::new(p);
    if r.u8().ok()? != 0 {
        return None;
    }
    let mut v = Vec::new();
    for _ in 0..r.u8().ok()? {
        let id = r.i32().ok()?;
        r.utf().ok()?; // sender
        let title = r.utf().ok()?;
        r.bool().ok()?; // read
        let received = r.bool().ok()?;
        r.i64().ok()?;
        r.i64().ok()?;
        let attach = r.bool().ok()?;
        v.push(MailHead { id, title, received, attach });
    }
    Some(v)
}

/// cmd -40 action 1 (`_parse_mail_read`): `(content, number of attached items)`.
pub fn parse_mail_read(p: &[u8]) -> Option<(String, usize)> {
    let mut r = Rd::new(p);
    if r.u8().ok()? != 1 {
        return None;
    }
    r.i32().ok()?;
    r.utf().ok()?;
    r.utf().ok()?;
    let content = r.utf().ok()?;
    r.i64().ok()?;
    let mut items = 0;
    if r.bool().ok()? {
        r.i32().ok()?;
        r.i32().ok()?;
        r.i32().ok()?;
        r.i64().ok()?;
        items = r.u8().ok()? as usize;
    }
    Some((content, items))
}

fn frame_id(p: &[u8]) -> Option<i32> {
    p.get(1..5).map(|b| i32::from_be_bytes([b[0], b[1], b[2], b[3]]))
}

/// How far entering the code got.
enum Submit {
    /// The server never judged the code (travel, NPC, timeout): try again next login.
    Retry(String),
    Answer(GiftAnswer, String),
}

#[derive(Debug, Clone, PartialEq, Eq)]
enum Claim {
    Taken,
    BagFull,
    NoMail,
    Error(String),
}

/// `(status, msg)` to save once the mail box was checked. `done` needs a claimed mail,
/// or a server that says the code was already used with nothing left to claim.
fn after_claim(answer: GiftAnswer, claim: Claim) -> (String, String) {
    let (s, m) = match claim {
        Claim::Taken => ("done", String::new()),
        Claim::BagFull => ("bagfull", String::new()),
        Claim::NoMail if answer == GiftAnswer::AlreadyUsed => ("done", String::new()),
        Claim::NoMail if answer == GiftAnswer::Unknown => ("retry", "server không trả lời mã, không thấy thư quà".into()),
        Claim::NoMail => ("used", "chưa thấy thư quà trong hộp thư".into()),
        Claim::Error(e) if answer == GiftAnswer::Unknown => ("retry", e),
        Claim::Error(e) => ("used", e),
    };
    (s.to_string(), m)
}

fn ms_left(dl: Instant) -> u64 {
    dl.saturating_duration_since(Instant::now()).as_millis() as u64
}

enum Got {
    Frame(Vec<u8>),
    /// A -24/-26 message arrived first.
    Info(String),
    Timeout,
}

impl Client {
    /// Run the enabled steps for the character that just entered the game.
    pub(crate) async fn extras(&mut self) -> Res<()> {
        if !matches!(self.sh.opts.stop_after, StopAfter::Never | StopAfter::Extras) || self.g.hp <= 0 {
            return Ok(());
        }
        let checkin = self.sh.opts.checkin;
        let code = self.sh.opts.gift_code.clone();
        if !checkin && code.is_empty() {
            return Ok(());
        }
        self.g.capture = true;
        self.g.raw.clear();
        self.g.infos.clear();
        let r = self.extras_inner(checkin, &code).await;
        self.g.capture = false;
        self.g.raw.clear();
        self.g.infos.clear();
        self.g.want_menu_text = false;
        r
    }

    async fn extras_inner(&mut self, checkin: bool, code: &str) -> Res<()> {
        if checkin {
            self.checkin().await?;
        }
        if !code.is_empty() {
            let top = self.g.roster.as_ref().and_then(|r| {
                let max = r.iter().map(|c| c.level).max()?;
                r.iter().find(|c| c.level == max).map(|c| c.name.clone())
            });
            if top.as_deref() == Some(self.g.name.as_str()) {
                self.gift(code).await?;
            }
        }
        Ok(())
    }

    /// Wait for a captured frame of `cmd` whose payload passes `pred`; with
    /// `stop_on_info`, a -24/-26 message ends the wait first.
    async fn wait_frame(&mut self, cmd: i8, ms: u64, stop_on_info: bool, pred: impl Fn(&[u8]) -> bool) -> Res<Got> {
        let dl = Instant::now() + Duration::from_millis(ms);
        loop {
            if let Some(i) = self.g.raw.iter().position(|(c, p)| *c == cmd && pred(p)) {
                return Ok(Got::Frame(self.g.raw.remove(i).1));
            }
            if stop_on_info && !self.g.infos.is_empty() {
                return Ok(Got::Info(self.g.infos.remove(0)));
            }
            if Instant::now() >= dl {
                return Ok(Got::Timeout);
            }
            self.g.sig &= !SIG_ANY;
            self.pump(dl, SIG_ANY).await?;
        }
    }

    fn set_checkin_day(&mut self, day: i64) {
        let dir = self.log.dir.clone();
        let name = self.g.name.clone();
        self.stat_edit(|st| {
            if let Some(c) = st.chars.iter_mut().find(|c| c.name == name) {
                c.checkin_day = day;
                hub::save_chars(&dir, &st.chars);
            }
        });
    }

    fn set_warn(&mut self, warn: String) {
        self.stat_edit(|st| st.warn = warn);
    }

    async fn request_attendance(&mut self, sub_id: i32) -> Res<Option<(i32, Vec<(i8, u8)>)>> {
        svc::activity(&mut self.out, 1, &[sub_id]);
        match self.wait_frame(-46, 12_000, true, |p| p.first() == Some(&1) && frame_id(p) == Some(sub_id)).await? {
            Got::Frame(p) => Ok(parse_attendance(&p)),
            Got::Info(t) => {
                lg!(self.log, "RUST ĐIỂM DANH: server trả [{}]", t);
                Ok(None)
            }
            Got::Timeout => Ok(None),
        }
    }

    async fn checkin(&mut self) -> Res<()> {
        let today = hub::game_day();
        let name = self.g.name.clone();
        let done = self.stat.lock().unwrap().chars.iter().any(|c| c.name == name && c.checkin_day == today);
        if done {
            lg!(self.log, "RUST ĐIỂM DANH: {} đã điểm danh hôm nay, bỏ qua", name);
            return Ok(());
        }
        self.g.infos.clear();
        svc::activity(&mut self.out, 0, &[]);
        let tabs = match self.wait_frame(-46, 12_000, true, |p| p.first() == Some(&0)).await? {
            Got::Frame(p) => parse_tabs(&p),
            Got::Info(t) => {
                lg!(self.log, "RUST ĐIỂM DANH: không mở được Hoạt Động, server trả [{}]", t);
                return Ok(());
            }
            Got::Timeout => {
                lg!(self.log, "RUST ĐIỂM DANH: server không trả danh mục Hoạt Động (cmd -46), bỏ qua");
                return Ok(());
            }
        };
        let Some(tabs) = tabs else {
            lg!(self.log, "RUST ĐIỂM DANH: không đọc được danh mục Hoạt Động, bỏ qua");
            return Ok(());
        };
        let Some(tab) = tabs.iter().find(|t| t.content == CONTENT_ATTENDANCE && fold(&t.main_name) == "hang ngay").cloned() else {
            let all: Vec<String> = tabs.iter().map(|t| format!("{}/{}:{}", t.main_name, t.sub_name, t.content)).collect();
            lg!(self.log, "RUST ĐIỂM DANH: không thấy mục Điểm Danh, server trả: {}", all.join(", "));
            return Ok(());
        };
        let Some((activity, days)) = self.request_attendance(tab.sub_id).await? else {
            lg!(self.log, "RUST ĐIỂM DANH: không đọc được lịch {}", tab.sub_name);
            return Ok(());
        };
        let targets: Vec<i8> = days.iter().filter(|d| d.1 == 1).map(|d| d.0).collect();
        let claimed: Vec<i8> = days.iter().filter(|d| d.1 == 2).map(|d| d.0).collect();
        lg!(self.log, "RUST ĐIỂM DANH: {} nhận được={:?} đã nhận={:?}", name, targets, claimed);
        if targets.is_empty() {
            self.set_checkin_day(today);
            return Ok(());
        }
        let mut bag_full = false;
        for day in &targets {
            self.g.infos.clear();
            svc::activity(&mut self.out, 3, &[activity, *day as i32]);
            match self.wait_frame(-46, 5_000, true, |p| p.first() == Some(&3)).await? {
                Got::Frame(_) => lg!(self.log, "RUST ĐIỂM DANH: đã gửi nhận ngày {}", day),
                Got::Info(t) => {
                    lg!(self.log, "RUST ĐIỂM DANH: ngày {}: server trả [{}]", day, t);
                    if is_bag_full(&t) {
                        bag_full = true;
                        break;
                    }
                }
                Got::Timeout => lg!(self.log, "RUST ĐIỂM DANH: ngày {}: chưa thấy trả lời", day),
            }
            self.sleep(300).await?;
        }
        // Like hoatdong.py: only the calendar read again says whether it worked.
        let after = self.request_attendance(tab.sub_id).await?;
        let left: Vec<i8> = match &after {
            Some((_, d)) => targets.iter().copied().filter(|t| !d.iter().any(|x| x.0 == *t && x.1 == 2)).collect(),
            None => targets.clone(),
        };
        if left.is_empty() {
            lg!(self.log, "RUST ĐIỂM DANH: {} đã nhận xong ngày {:?}", name, targets);
            self.stat_note("đã điểm danh hôm nay");
            self.set_checkin_day(today);
        } else if bag_full {
            lg!(self.log, "RUST ĐIỂM DANH: {} hành trang đầy, chưa nhận được ngày {:?}", name, left);
            self.set_warn(format!("Điểm danh {}: hành trang đầy, chưa nhận được quà", name));
            // Do not keep trying today; the warning stays on the web.
            self.set_checkin_day(today);
        } else {
            lg!(self.log, "RUST ĐIỂM DANH: {} chưa chuyển sang đã nhận: ngày {:?} (sẽ thử lại lần đăng nhập sau)", name, left);
        }
        Ok(())
    }

    fn save_gift_state(&mut self, g: &GiftState) {
        hub::save_gift(&self.log.dir, g);
        let (gift, warn) = g.web();
        self.stat_edit(|st| {
            st.gift = gift;
            if !warn.is_empty() || st.warn.starts_with("Giftcode") {
                st.warn = warn;
            }
        });
    }

    async fn gift(&mut self, code: &str) -> Res<()> {
        let today = hub::game_day();
        let mut st = hub::load_gift(&self.log.dir);
        if st.code != code {
            st = GiftState { code: code.to_string(), ..Default::default() };
        }
        match st.status.as_str() {
            "done" => {
                lg!(self.log, "RUST GIFTCODE: mã {} đã nhận trước đó, bỏ qua", code);
                return Ok(());
            }
            "bagfull" | "failed" if st.day == today => {
                lg!(self.log, "RUST GIFTCODE: mã {} hôm nay đã thử ({}), không thử lại", code, st.status);
                return Ok(());
            }
            _ => {}
        }
        st.day = today;
        let mut answer = GiftAnswer::Success;
        if st.status != "used" && st.status != "bagfull" {
            match self.submit_gift(code).await? {
                Submit::Retry(msg) => {
                    lg!(self.log, "RUST GIFTCODE: chưa nhập được mã {}: {} (lần đăng nhập sau thử lại)", code, msg);
                    st.status = "retry".into();
                    st.msg = msg;
                    self.save_gift_state(&st);
                    return Ok(());
                }
                Submit::Answer(GiftAnswer::Failed, msg) => {
                    lg!(self.log, "RUST GIFTCODE: mã {} thất bại: {}", code, msg);
                    st.status = "failed".into();
                    st.msg = msg;
                    self.save_gift_state(&st);
                    return Ok(());
                }
                Submit::Answer(a, _) => {
                    answer = a;
                    st.status = if a == GiftAnswer::Unknown { "retry" } else { "used" }.into();
                    st.msg.clear();
                    self.save_gift_state(&st);
                }
            }
        }
        // The mail may arrive a little after the answer.
        let mut claim = Claim::NoMail;
        for _ in 0..3 {
            self.sleep(1500).await?;
            claim = self.claim_gift_mail(code).await?;
            if claim != Claim::NoMail {
                break;
            }
        }
        (st.status, st.msg) = after_claim(answer, claim);
        lg!(self.log, "RUST GIFTCODE: mã {} → {} {}", code, st.status, st.msg);
        self.save_gift_state(&st);
        Ok(())
    }

    /// Go to Làng Tone. Outside a village or a school the character first kills itself
    /// and revives at its save point, then travels from there.
    async fn go_tone(&mut self) -> Res<bool> {
        let safe = |m: i32| route::is_lang(m) || route::is_truong(m);
        let mut kills = 0;
        let mut tries = 0;
        while self.g.map_id != TONE_MAP && tries < 40 {
            tries += 1;
            if self.g.hp <= 0 {
                lg!(self.log, "RUST GIFTCODE: nhân vật chết ở map {}, hồi sinh", self.g.map_id);
                self.revive().await?;
                continue;
            }
            if !safe(self.g.map_id) && kills < 3 {
                kills += 1;
                lg!(self.log, "RUST GIFTCODE: đang ở map {} (không phải làng/trường), tự sát để về điểm lưu", self.g.map_id);
                self.zone_refresh().await?;
                continue;
            }
            self.go(TONE_MAP).await?;
            self.sleep(100).await?;
        }
        Ok(self.g.map_id == TONE_MAP)
    }

    /// Okanechan → "Mã quà tặng" → text box → server answer.
    async fn submit_gift(&mut self, code: &str) -> Res<Submit> {
        self.g.auto_active = true;
        let there = self.go_tone().await?;
        self.g.auto_active = false;
        if !there {
            return Ok(Submit::Retry(format!("không về được Làng Tone (đang ở map {})", self.g.map_id)));
        }
        lg!(self.log, "RUST GIFTCODE: đã ở Làng Tone, mở Okanechan");
        self.g.want_menu_text = true;
        self.menu_entries.clear();
        let seq = self.menu_seq;
        if !self.npc_open(OKANECHAN).await? {
            return Ok(Submit::Retry("không thấy Okanechan ở Làng Tone".into()));
        }
        self.poll_until(12_000, |c| !c.menu_entries.is_empty() || c.menu_seq > seq).await?;
        self.g.want_menu_text = false;
        let entries = self.menu_entries.clone();
        lg!(self.log, "RUST GIFTCODE: menu Okanechan: [{}]", entries.iter().enumerate().map(|(i, e)| format!("{}:{}", i, e)).collect::<Vec<_>>().join(" | "));
        let Some(idx) = entries.iter().position(|e| fold(e).contains("ma qua tang")) else {
            return Ok(Submit::Retry("menu Okanechan không có mục Mã quà tặng".into()));
        };
        self.sleep(500).await?;
        self.g.raw.clear();
        self.g.infos.clear();
        svc::menu(&mut self.out, 0, OKANECHAN, idx as i32, 0);
        let dl = Instant::now() + Duration::from_secs(12);
        let (prompt, id) = loop {
            match self.wait_frame(92, ms_left(dl), true, |_| true).await? {
                Got::Frame(p) => {
                    let mut r = Rd::new(&p);
                    match (r.utf(), r.i16()) {
                        (Ok(t), Ok(id)) => break (t, id),
                        _ => return Ok(Submit::Retry("hộp nhập mã không hợp lệ".into())),
                    }
                }
                Got::Info(t) => {
                    lg!(self.log, "RUST GIFTCODE: server trả [{}]", t);
                    let a = classify_gift(&t);
                    if matches!(a, GiftAnswer::Failed | GiftAnswer::AlreadyUsed) {
                        return Ok(Submit::Answer(a, t));
                    }
                }
                Got::Timeout => return Ok(Submit::Retry("server không mở hộp nhập mã".into())),
            }
        };
        lg!(self.log, "RUST GIFTCODE: hộp nhập [{}] id={}, gửi mã {}", prompt, id, code);
        self.sleep(500).await?;
        self.g.infos.clear();
        svc::text_box_id(&mut self.out, id as i32, code);
        let dl = Instant::now() + Duration::from_secs(8);
        while let Got::Info(t) = self.wait_frame(127, ms_left(dl), true, |_| false).await? {
            lg!(self.log, "RUST GIFTCODE: server trả [{}]", t);
            let a = classify_gift(&t);
            if a != GiftAnswer::Unknown {
                return Ok(Submit::Answer(a, t));
            }
        }
        // No clear answer: the mail box decides (as nhangiftcode.py does).
        Ok(Submit::Answer(GiftAnswer::Unknown, String::new()))
    }

    /// Claim the gift mails into the bag; nothing is forced when the bag is too full.
    async fn claim_gift_mail(&mut self, code: &str) -> Res<Claim> {
        self.g.raw.clear();
        self.g.infos.clear();
        svc::mail(&mut self.out, 0, None);
        let list = match self.wait_frame(-40, 12_000, false, |p| p.first() == Some(&0)).await? {
            Got::Frame(p) => parse_mail_list(&p),
            _ => None,
        };
        let Some(list) = list else {
            return Ok(Claim::Error("server không trả danh sách thư (cmd -40)".into()));
        };
        lg!(self.log, "RUST GIFTCODE: hộp thư có {} thư", list.len());
        let (mut taken, mut full, mut error) = (0, false, None);
        for m in list.iter().filter(|m| m.attach && !m.received) {
            let id = m.id;
            svc::mail(&mut self.out, 1, Some(id));
            let read = match self.wait_frame(-40, 12_000, false, |p| p.first() == Some(&1) && frame_id(p) == Some(id)).await? {
                Got::Frame(p) => parse_mail_read(&p),
                _ => None,
            };
            let Some((content, items)) = read else {
                error = Some(format!("không đọc được thư {} ({})", id, m.title));
                continue;
            };
            if !is_gift_mail(&m.title, &content, code) {
                lg!(self.log, "RUST GIFTCODE: bỏ qua thư {} ({}): không phải thư giftcode", id, m.title);
                continue;
            }
            let free = self.g.free_slots();
            if !self.g.bag.is_empty() && (free as usize) < items.max(1) {
                lg!(self.log, "RUST GIFTCODE: thư {} ({}) có {} vật phẩm, hành trang còn {} ô: KHÔNG nhận, giữ thư", id, m.title, items, free);
                full = true;
                continue;
            }
            self.g.infos.clear();
            svc::mail(&mut self.out, 3, Some(id));
            let dl = Instant::now() + Duration::from_secs(15);
            loop {
                match self.wait_frame(-40, ms_left(dl), true, |p| p.first() == Some(&3) && frame_id(p) == Some(id)).await? {
                    Got::Frame(p) if p.get(5) == Some(&1) => {
                        lg!(self.log, "RUST GIFTCODE: đã nhận quà thư {} ({}) về hành trang", id, m.title);
                        taken += 1;
                    }
                    Got::Frame(_) => error = Some(format!("nhận thư {} ({}) không thành công", id, m.title)),
                    Got::Info(t) => {
                        lg!(self.log, "RUST GIFTCODE: thư {} ({}): server trả [{}]", id, m.title, t);
                        if is_bag_full(&t) {
                            return Ok(Claim::BagFull);
                        }
                        // Any other message ("nhận được ...") is not the result.
                        continue;
                    }
                    Got::Timeout => error = Some(format!("thư {} ({}): server không trả lời nhận quà", id, m.title)),
                }
                break;
            }
            self.sleep(500).await?;
        }
        Ok(match error {
            _ if full => Claim::BagFull,
            Some(e) => Claim::Error(e),
            None if taken > 0 => Claim::Taken,
            None => Claim::NoMail,
        })
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::proto::Out;

    fn payload(o: &Out) -> Vec<u8> {
        o.b[3..].to_vec()
    }

    #[test]
    fn fold_and_classify() {
        assert_eq!(fold("Mã Quà  Tặng"), "ma qua tang");
        assert_eq!(fold("Hàng ngày"), "hang ngay");
        assert_eq!(fold("Đã nhận"), "da nhan");
        assert_eq!(classify_gift("Mỗi người chỉ được sử dụng 1 lần"), GiftAnswer::AlreadyUsed);
        assert_eq!(classify_gift("Mã quà tặng không tồn tại"), GiftAnswer::Failed);
        assert_eq!(classify_gift("Bạn có thư mới"), GiftAnswer::Success);
        assert_eq!(classify_gift("xin chào"), GiftAnswer::Unknown);
        assert!(is_bag_full("Hành trang không đủ chỗ trống"));
        assert!(!is_bag_full("Bạn có thư mới"));
        assert!(is_gift_mail("Quà Giftcode", "", "tanthu"));
        assert!(is_gift_mail("Quà", "Nhận mã TANTHU", "tanthu"));
        assert!(!is_gift_mail("Quà đấu trường", "hạng 1", "tanthu"));
    }

    #[test]
    fn done_only_when_claimed() {
        let st = |a, c| after_claim(a, c).0;
        assert_eq!(st(GiftAnswer::Success, Claim::Taken), "done");
        assert_eq!(st(GiftAnswer::Success, Claim::NoMail), "used");
        assert_eq!(st(GiftAnswer::Success, Claim::Error("x".into())), "used");
        assert_eq!(st(GiftAnswer::Success, Claim::BagFull), "bagfull");
        assert_eq!(st(GiftAnswer::AlreadyUsed, Claim::NoMail), "done");
        assert_eq!(st(GiftAnswer::AlreadyUsed, Claim::Error("x".into())), "used");
        assert_eq!(st(GiftAnswer::Unknown, Claim::NoMail), "retry");
        assert_eq!(st(GiftAnswer::Unknown, Claim::Taken), "done");
    }

    #[test]
    fn packets_like_the_python_tools() {
        let mut o = Out::default();
        svc::activity(&mut o, 3, &[7, 2]);
        assert_eq!(o.b, vec![0xd2, 0, 9, 3, 0, 0, 0, 7, 0, 0, 0, 2]);
        let mut o = Out::default();
        svc::mail(&mut o, 0, None);
        assert_eq!(o.b, vec![0xd8, 0, 1, 0]);
        let mut o = Out::default();
        svc::text_box_id(&mut o, 5, "ab");
        assert_eq!(o.b, vec![92, 0, 6, 0, 5, 0, 2, b'a', b'b']);
    }

    #[test]
    fn parse_activity_and_mail() {
        let mut o = Out::default();
        o.begin(-46).byte(0).byte(1).int(1).utf("Hàng ngày").byte(2);
        o.int(10).utf("Hoạt động").int(1).bool(false);
        o.int(11).utf("Điểm danh").int(4).bool(true).end();
        let tabs = parse_tabs(&payload(&o)).unwrap();
        assert_eq!(tabs.len(), 2);
        assert_eq!(tabs[1], Tab { main_name: "Hàng ngày".into(), sub_id: 11, sub_name: "Điểm danh".into(), content: 4 });

        let mut o = Out::default();
        o.begin(-46).byte(1).int(11).utf("Điểm danh").int(4).byte(2);
        o.byte(1).byte(0).int(100).int(0).byte(2);
        o.byte(2).byte(1).int(0).int(12).byte(1).end();
        assert_eq!(parse_attendance(&payload(&o)), Some((11, vec![(1, 2), (2, 1)])));

        let mut o = Out::default();
        o.begin(-40).byte(0).byte(1).int(42).utf("Admin").utf("Giftcode").bool(false).bool(false);
        o.b.extend_from_slice(&[0; 16]);
        o.bool(true).end();
        let m = parse_mail_list(&payload(&o)).unwrap();
        assert_eq!((m[0].id, m[0].title.as_str(), m[0].attach, m[0].received), (42, "Giftcode", true, false));

        let mut o = Out::default();
        o.begin(-40).byte(1).int(42).utf("Admin").utf("Giftcode").utf("Quà tân thủ");
        o.b.extend_from_slice(&[0; 8]);
        o.bool(true).int(0).int(0).int(0);
        o.b.extend_from_slice(&[0; 8]);
        o.byte(3).end();
        assert_eq!(parse_mail_read(&payload(&o)), Some(("Quà tân thủ".into(), 3)));
    }
}
