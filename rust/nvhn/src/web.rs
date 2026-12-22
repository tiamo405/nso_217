//! `nso-nvhn web`: the dashboard, served by the same process that plays the accounts.
//!
//! No Java counterpart (the Java workers are driven by the Python `web_control`,
//! which starts JVMs and reads their logs). Here the HTTP server shares the thread
//! and the memory of the workers, so it reads their state directly. Plain
//! HTTP/1.1, one request per connection, no dependencies.
//!
//! Safety: it only listens where it is told (127.0.0.1 by default), never returns a
//! password, only touches the fixed files it is configured with, and refuses any
//! state-changing request that lacks the `X-NSO` header (a page on another site
//! cannot add it without a CORS preflight, which is never granted).

use std::fmt::Write as _;
use std::io::{Read, Seek, SeekFrom};
use std::time::{Duration, Instant};

use tokio::io::{AsyncReadExt, AsyncWriteExt};
use tokio::net::{TcpListener, TcpStream};

use crate::config;
use crate::hub::{self, Phase};
use crate::runner::{self, Handle};

const PAGE: &str = include_str!("../web/index.html");
const MAX_BODY: usize = 4 * 1024 * 1024;

struct Req {
    method: String,
    path: String,
    query: Vec<(String, String)>,
    body: Vec<u8>,
    trusted: bool,
}

impl Req {
    fn q(&self, k: &str) -> Option<&str> {
        self.query.iter().find(|(a, _)| a == k).map(|(_, v)| v.as_str())
    }
}

pub fn url_decode(s: &str) -> String {
    let b = s.as_bytes();
    let mut out = Vec::with_capacity(b.len());
    let mut i = 0;
    while i < b.len() {
        match b[i] {
            b'+' => out.push(b' '),
            b'%' => {
                let hex = b.get(i + 1..i + 3).and_then(|h| std::str::from_utf8(h).ok()).and_then(|h| u8::from_str_radix(h, 16).ok());
                match hex {
                    Some(v) => {
                        out.push(v);
                        i += 2;
                    }
                    None => out.push(b'%'),
                }
            }
            c => out.push(c),
        }
        i += 1;
    }
    String::from_utf8_lossy(&out).into_owned()
}

pub fn parse_pairs(s: &str) -> Vec<(String, String)> {
    s.split('&')
        .filter(|p| !p.is_empty())
        .map(|p| match p.split_once('=') {
            Some((k, v)) => (url_decode(k), url_decode(v)),
            None => (url_decode(p), String::new()),
        })
        .collect()
}

/// A JSON string literal.
pub fn js(s: &str) -> String {
    let mut o = String::with_capacity(s.len() + 2);
    o.push('"');
    for ch in s.chars() {
        match ch {
            '"' => o.push_str("\\\""),
            '\\' => o.push_str("\\\\"),
            '\n' => o.push_str("\\n"),
            '\r' => o.push_str("\\r"),
            '\t' => o.push_str("\\t"),
            c if (c as u32) < 0x20 => {
                let _ = write!(o, "\\u{:04x}", c as u32);
            }
            c => o.push(c),
        }
    }
    o.push('"');
    o
}

async fn read_request(s: &mut TcpStream) -> Option<Req> {
    let mut buf: Vec<u8> = Vec::with_capacity(2048);
    let mut tmp = [0u8; 4096];
    let head_end = loop {
        if let Some(p) = buf.windows(4).position(|w| w == b"\r\n\r\n") {
            break p;
        }
        if buf.len() > 32 * 1024 {
            return None;
        }
        let n = s.read(&mut tmp).await.ok()?;
        if n == 0 {
            return None;
        }
        buf.extend_from_slice(&tmp[..n]);
    };
    let head = String::from_utf8_lossy(&buf[..head_end]).into_owned();
    let mut lines = head.split("\r\n");
    let mut first = lines.next()?.split(' ');
    let method = first.next()?.to_string();
    let target = first.next()?.to_string();
    let mut len = 0usize;
    let mut trusted = false;
    for l in lines {
        let Some((k, v)) = l.split_once(':') else { continue };
        match k.trim().to_ascii_lowercase().as_str() {
            "content-length" => len = v.trim().parse().ok()?,
            "x-nso" => trusted = v.trim() == "1",
            _ => {}
        }
    }
    if len > MAX_BODY {
        return None;
    }
    let mut body = buf[head_end + 4..].to_vec();
    while body.len() < len {
        let n = s.read(&mut tmp).await.ok()?;
        if n == 0 {
            return None;
        }
        body.extend_from_slice(&tmp[..n]);
    }
    body.truncate(len);
    let (path, query) = match target.split_once('?') {
        Some((p, q)) => (p.to_string(), parse_pairs(q)),
        None => (target, Vec::new()),
    };
    Some(Req { method, path, query, body, trusted })
}

async fn respond(s: &mut TcpStream, code: u16, ctype: &str, extra: &str, body: &[u8]) {
    let reason = match code {
        200 => "OK",
        400 => "Bad Request",
        403 => "Forbidden",
        404 => "Not Found",
        _ => "Error",
    };
    let head = format!(
        "HTTP/1.1 {} {}\r\nContent-Type: {}\r\nContent-Length: {}\r\nCache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\n{}Connection: close\r\n\r\n",
        code,
        reason,
        ctype,
        body.len(),
        extra
    );
    let _ = s.write_all(head.as_bytes()).await;
    let _ = s.write_all(body).await;
    let _ = s.shutdown().await;
}

fn ok_json(msg: &str) -> (u16, String) {
    (200, format!("{{\"ok\":true,\"msg\":{}}}", js(msg)))
}
fn err_json(msg: &str) -> (u16, String) {
    (400, format!("{{\"ok\":false,\"error\":{}}}", js(msg)))
}

fn clk_tck() -> u64 {
    #[cfg(unix)]
    return unsafe { libc::sysconf(libc::_SC_CLK_TCK) }.max(1) as u64;
    // shortcut: no /proc on Windows, so proc_sample reads zeros and the web shows RAM/CPU as 0.
    #[cfg(not(unix))]
    100
}

/// Process figures from /proc: (rss kB, threads, cpu ticks).
fn proc_sample() -> (u64, u64, u64) {
    let status = std::fs::read_to_string("/proc/self/status").unwrap_or_default();
    let field = |k: &str| -> u64 {
        status.lines().find(|l| l.starts_with(k)).and_then(|l| l.split_whitespace().nth(1)).and_then(|v| v.parse().ok()).unwrap_or(0)
    };
    let stat = std::fs::read_to_string("/proc/self/stat").unwrap_or_default();
    // Fields after the command name (which may contain spaces): utime and stime are 14 and 15.
    let ticks = stat
        .rsplit_once(')')
        .map(|(_, rest)| {
            let f: Vec<&str> = rest.split_whitespace().collect();
            f.get(11).and_then(|v| v.parse::<u64>().ok()).unwrap_or(0) + f.get(12).and_then(|v| v.parse::<u64>().ok()).unwrap_or(0)
        })
        .unwrap_or(0);
    (field("VmRSS:"), field("Threads:"), ticks)
}

pub struct WebState {
    started: Instant,
    cpu_at: Instant,
    cpu_ticks: u64,
    cpu_pct: f64,
}

fn cfg_path(h: &Handle) -> std::path::PathBuf {
    h.borrow().base.run_dir.join("web-config.txt")
}

fn save_cfg(h: &Handle) {
    let c = h.borrow();
    let _ = std::fs::create_dir_all(&c.base.run_dir);
    let _ = std::fs::write(c.base.run_dir.join("web-config.txt"), c.cfg.encode());
}

fn state_json(h: &Handle, ws: &mut WebState, since: u64) -> String {
    let c = h.borrow();
    let now = hub::epoch();
    if ws.cpu_at.elapsed() >= Duration::from_secs(2) {
        let (_, _, ticks) = proc_sample();
        let hz = clk_tck() as f64;
        let dt = ws.cpu_at.elapsed().as_secs_f64();
        ws.cpu_pct = (ticks.saturating_sub(ws.cpu_ticks)) as f64 / hz / dt * 100.0;
        ws.cpu_ticks = ticks;
        ws.cpu_at = Instant::now();
    }
    let (rss, threads, ticks) = proc_sample();
    let hz = clk_tck();
    let mut o = String::with_capacity(64 * 1024);
    let _ = write!(
        o,
        "{{\"now\":{},\"rev\":{},\"gen\":{},\"today\":{},\"server\":{},\"pid\":{},",
        now,
        hub::cur_rev(),
        c.gen,
        hub::game_day(),
        js(&format!("{}:{}", c.host, c.port)),
        std::process::id()
    );
    let _ = write!(
        o,
        "\"proc\":{{\"rss_kb\":{},\"threads\":{},\"cpu_pct\":{:.2},\"cpu_secs\":{},\"uptime\":{}}},",
        rss,
        threads,
        ws.cpu_pct,
        ticks / hz,
        ws.started.elapsed().as_secs()
    );
    let _ = write!(
        o,
        "\"run\":{{\"active\":{},\"kind\":{},\"started\":{},\"ended\":{},\"watchdog_hits\":{}}},",
        c.run_active,
        js(&c.run_kind),
        c.run_started,
        c.run_ended,
        c.watchdog_hits
    );
    let g = &c.cfg;
    let next = runner::next_scheduled(g, now).map(|t| t.to_string()).unwrap_or_else(|| "null".into());
    let _ = write!(
        o,
        "\"cfg\":{{\"workers\":{},\"stagger_ms\":{},\"delete_items\":{},\"buy_hat\":{},\"buy_reindeer\":{},\"checkin\":{},\"gift\":{},\"gift_code\":{},\"no_exp\":{},\"farm\":{},\"farm_map\":{},\"farm_buy\":{},\"farm_noexp_level\":{},\"lanh\":{},\"hp_on\":{},\"hp_item\":{},\"hp_pct\":{},\"mp_on\":{},\"mp_item\":{},\"mp_pct\":{},\"pot_stock\":{},\"use_proxy\":{},\"proxy_use_local\":{},\"watchdog_secs\":{},\"sched_enabled\":{},\"sched_start\":{},\"sched_hours\":{},\"sched_last\":{},\"next_run\":{},\"desired\":{}}},",
        g.workers,
        g.stagger_ms,
        g.delete_items,
        g.buy_hat,
        g.buy_reindeer,
        g.checkin,
        g.gift,
        js(&g.gift_code),
        g.no_exp,
        js(g.farm.key()),
        g.farm_map,
        g.farm_buy,
        g.farm_noexp_level,
        js(g.lanh.key()),
        g.hp_on,
        g.hp_item,
        g.hp_pct,
        g.mp_on,
        g.mp_item,
        g.mp_pct,
        g.pot_stock,
        g.use_proxy,
        g.proxy_use_local,
        g.watchdog_secs,
        g.sched_enabled,
        js(&g.sched_start),
        g.sched_hours,
        g.sched_last,
        next,
        g.desired
    );
    let _ = write!(
        o,
        "\"files\":{{\"accounts\":{},\"proxy\":{},\"run_dir\":{}}},\"proxy_note\":{},\"proxies\":[",
        js(&c.base.accounts_file.display().to_string()),
        js(&c.base.proxy_file.display().to_string()),
        js(&c.base.run_dir.display().to_string()),
        js(&c.proxy_note)
    );
    for (i, p) in c.proxies.iter().enumerate() {
        let lanes = c.lanes.iter().filter(|l| l.proxy == Some(i)).count();
        let _ = write!(o, "{}{{\"label\":{},\"ok\":{},\"err\":{},\"lanes\":{}}}", if i > 0 { "," } else { "" }, js(&p.proxy.masked()), p.ok, js(&p.err), lanes);
    }
    let local_lanes = c.lanes.iter().filter(|l| l.proxy.is_none()).count();
    let _ = write!(
        o,
        "],\"lanes\":{},\"lanes_alive\":{},\"lanes_local\":{},\"total\":{},\"msgs\":[",
        c.lanes.len(),
        c.lanes.iter().filter(|l| l.alive).count(),
        local_lanes,
        c.accounts.len()
    );
    let skip = c.msgs.len().saturating_sub(40);
    for (i, (t, m)) in c.msgs.iter().skip(skip).enumerate() {
        let _ = write!(o, "{}[{},{}]", if i > 0 { "," } else { "" }, t, js(m));
    }
    o.push_str("],\"accounts\":[");
    let mut first = true;
    for (i, st) in c.stats.iter().enumerate() {
        let s = st.lock().unwrap();
        if s.rev <= since {
            continue;
        }
        if !first {
            o.push(',');
        }
        first = false;
        let (pc, pm) = s.progress.unwrap_or((-1, -1));
        let _ = write!(
            o,
            "{{\"i\":{},\"u\":{},\"ph\":\"{}\",\"lane\":{},\"lp\":{},\"ll\":{},\"px\":{},\"cur\":{},\"lv\":{},\"map\":{},\"mapn\":{},\"st\":{},\"pc\":{},\"pm\":{},\"hp\":{},\"mhp\":{},\"yen\":{},\"xu\":{},\"lg\":{},\"ev\":{},\"evt\":{},\"seen\":{},\"prog\":{},\"t0\":{},\"t1\":{},\"tr\":{},\"dc\":{},\"gift\":{},\"warn\":{},\"farm\":{},\"fi\":[{}],\"chars\":[",
            i,
            js(&s.username),
            s.phase.key(),
            s.lane,
            s.lane_pos,
            s.lane_len,
            js(&s.proxy),
            s.cur.map(|v| v as i64).unwrap_or(-1),
            s.level,
            s.map_id,
            js(&s.map_name),
            js(&s.state),
            pc,
            pm,
            s.hp,
            s.max_hp,
            s.yen,
            s.xu,
            s.luong,
            js(&s.last_event),
            s.last_event_at,
            s.seen_at,
            s.progress_at,
            s.started_at,
            s.ended_at,
            s.tasks_run,
            s.disconnects,
            js(&s.gift),
            js(&s.warn),
            js(&s.farm),
            s.farm_items.iter().map(|(id, n, st)| format!("[{},{},{}]", id, n, st)).collect::<Vec<_>>().join(",")
        );
        for (k, ch) in s.chars.iter().enumerate() {
            let _ = write!(
                o,
                "{}{{\"n\":{},\"lv\":{},\"ph\":{},\"day\":{},\"c\":{},\"ex\":{},\"dn\":{},\"note\":{},\"up\":{},\"act\":{},\"left\":{},\"boss\":{},\"cave\":{},\"it\":{},\"ck\":{},\"nx\":{},\"nxt\":{}}}",
                if k > 0 { "," } else { "" },
                js(&ch.name),
                ch.level,
                js(&ch.phai),
                ch.day,
                ch.count,
                ch.exact,
                ch.done,
                js(&ch.note),
                ch.updated,
                ch.activity,
                ch.daily_left,
                ch.boss_left,
                ch.cave_left,
                ch.info_at,
                ch.checkin_day,
                js(&ch.noexp),
                ch.noexp_at
            );
        }
        o.push_str("]}");
    }
    o.push_str("]}");
    o
}

/// A slice of a log file as JSON: `{size, from, next, text}`.
fn log_json(path: &std::path::Path, from: Option<u64>, max: u64) -> String {
    let Ok(mut f) = std::fs::File::open(path) else {
        return "{\"size\":0,\"from\":0,\"next\":0,\"text\":\"\"}".to_string();
    };
    let size = f.metadata().map(|m| m.len()).unwrap_or(0);
    let max = max.clamp(1024, 512 * 1024);
    let tail = from.is_none();
    let mut start = match from {
        Some(v) if v <= size => v,
        // The file was replaced by a shorter one: start over at its tail.
        _ => size.saturating_sub(max),
    };
    let mut buf = vec![0u8; (size - start).min(max) as usize];
    let _ = f.seek(SeekFrom::Start(start));
    let n = f.read(&mut buf).unwrap_or(0);
    buf.truncate(n);
    let mut skip = 0;
    if (tail || from.map(|v| v > size).unwrap_or(false)) && start > 0 {
        // Do not begin in the middle of a line.
        skip = buf.iter().position(|b| *b == b'\n').map(|p| p + 1).unwrap_or(0);
    }
    // Nor end in the middle of one (or of a UTF-8 character).
    let mut end = buf.len();
    if start + (end as u64) < size || !buf.ends_with(b"\n") {
        end = buf.iter().rposition(|b| *b == b'\n').map(|p| p + 1).unwrap_or(if start + (end as u64) < size { end } else { 0 });
    }
    if end < skip {
        end = skip;
    }
    let text = String::from_utf8_lossy(&buf[skip..end]);
    start += skip as u64;
    format!("{{\"size\":{},\"from\":{},\"next\":{},\"text\":{}}}", size, start, start + (end - skip) as u64, js(&text))
}

fn log_path(h: &Handle, u: &str) -> Option<std::path::PathBuf> {
    let c = h.borrow();
    if u == "@controller" {
        return Some(c.base.run_dir.join("controller.log"));
    }
    // Only names from account.csv: never a path taken from the request.
    c.index_of(u).map(|_| c.base.run_dir.join(u).join("stdout.log"))
}

/// account.csv holds passwords: owner-only on Unix (Windows keeps the folder's ACL).
fn owner_only(p: &std::path::Path) {
    #[cfg(unix)]
    {
        use std::os::unix::fs::PermissionsExt;
        let _ = std::fs::set_permissions(p, std::fs::Permissions::from_mode(0o600));
    }
    #[cfg(not(unix))]
    let _ = p;
}

/// Replace account.csv with an upload (the old file is kept in the run directory).
fn store_accounts(h: &Handle, body: &[u8]) -> Result<String, String> {
    if h.borrow().any_alive() {
        return Err("đang chạy: hãy Dừng tất cả trước khi thay account.csv".into());
    }
    let text = std::str::from_utf8(body).map_err(|_| "file phải là văn bản UTF-8")?;
    let text = text.strip_prefix('\u{feff}').unwrap_or(text);
    let (accounts, bad) = config::parse_accounts(text);
    if accounts.is_empty() {
        return Err("không tìm thấy dòng username,password nào".into());
    }
    let (path, run_dir) = {
        let c = h.borrow();
        (c.base.accounts_file.clone(), c.base.run_dir.clone())
    };
    let _ = std::fs::create_dir_all(&run_dir);
    if path.is_file() {
        let bak = run_dir.join("account.csv.bak");
        let _ = std::fs::copy(&path, &bak);
        owner_only(&bak);
    }
    let tmp = run_dir.join("account.csv.upload");
    std::fs::write(&tmp, text.as_bytes()).map_err(|e| e.to_string())?;
    owner_only(&tmp);
    if std::fs::rename(&tmp, &path).is_err() {
        // Another filesystem: copy instead.
        std::fs::copy(&tmp, &path).map_err(|e| format!("không ghi được {}: {}", path.display(), e))?;
        let _ = std::fs::remove_file(&tmp);
    }
    let n = h.borrow_mut().reload_accounts()?;
    let mut c = h.borrow_mut();
    c.say(format!("Đã nạp account.csv mới: {} tài khoản{}", n, if bad > 0 { format!(", bỏ qua {} dòng sai định dạng", bad) } else { String::new() }));
    Ok(format!("Đã nạp {} tài khoản{}", n, if bad > 0 { format!(" (bỏ qua {} dòng sai định dạng)", bad) } else { String::new() }))
}

/// The farm's pickup lists (view only: edit `item-vdmq.txt` / `item-nlsk.txt`) with item
/// names, and the map names, read from the cached server data (`run/cache`).
fn farm_info_json(h: &Handle) -> String {
    let (root, cache) = {
        let c = h.borrow();
        (c.base.root.clone(), c.base.run_dir.join("cache"))
    };
    let (items, maps) = crate::data::cached_names(&cache);
    let list = |mode: config::Farm| -> String {
        let file = crate::farm::item_file(&root, mode);
        let ids = crate::farm::item_list(&root, mode);
        let rows: Vec<String> = ids
            .iter()
            .map(|id| format!("[{},{}]", id, js(items.get(*id as usize).map(|s| s.as_str()).unwrap_or(""))))
            .collect();
        format!("{{\"file\":{},\"exists\":{},\"items\":[{}]}}", js(&file.display().to_string()), file.is_file(), rows.join(","))
    };
    let map_rows: Vec<String> = maps.iter().enumerate().map(|(i, n)| format!("[{},{}]", i, js(n))).collect();
    format!(
        "{{\"vdmq\":{},\"nlsk\":{},\"maps\":[{}],\"names\":{}}}",
        list(config::Farm::Vdmq),
        list(config::Farm::Nlsk),
        map_rows.join(","),
        !items.is_empty()
    )
}

async fn route(h: &Handle, ws: &std::rc::Rc<std::cell::RefCell<WebState>>, req: Req) -> (u16, &'static str, String, Vec<u8>) {
    const JSON: &str = "application/json; charset=utf-8";
    let j = |(code, body): (u16, String)| (code, JSON, String::new(), body.into_bytes());
    match (req.method.as_str(), req.path.as_str()) {
        ("GET", "/") | ("GET", "/index.html") => (200, "text/html; charset=utf-8", String::new(), PAGE.as_bytes().to_vec()),
        ("GET", "/api/state") => {
            let since = req.q("since").and_then(|v| v.parse().ok()).unwrap_or(0);
            let body = state_json(h, &mut ws.borrow_mut(), since);
            (200, JSON, String::new(), body.into_bytes())
        }
        ("GET", "/api/farm-info") => (200, JSON, String::new(), farm_info_json(h).into_bytes()),
        ("GET", "/api/log") => {
            let Some(path) = req.q("u").and_then(|u| log_path(h, u)) else { return j(err_json("không có tài khoản này")) };
            let from = req.q("from").and_then(|v| v.parse().ok());
            let max = req.q("max").and_then(|v| v.parse().ok()).unwrap_or(96 * 1024);
            (200, JSON, String::new(), log_json(&path, from, max).into_bytes())
        }
        ("GET", "/api/log/download") => {
            let u = req.q("u").unwrap_or("");
            let Some(path) = log_path(h, u) else { return j(err_json("không có tài khoản này")) };
            let data = std::fs::read(&path).unwrap_or_default();
            let name: String = u.chars().filter(|c| c.is_ascii_alphanumeric() || *c == '_' || *c == '-').collect();
            (200, "text/plain; charset=utf-8", format!("Content-Disposition: attachment; filename=\"{}.log\"\r\n", name), data)
        }
        ("POST", _) if !req.trusted => (403, JSON, String::new(), b"{\"ok\":false,\"error\":\"thieu header X-NSO\"}".to_vec()),
        ("POST", "/api/start") => {
            let form = parse_pairs(&String::from_utf8_lossy(&req.body));
            let fresh = form.iter().any(|(k, v)| k == "fresh" && v == "1");
            let kind = if fresh { "Chạy lại từ đầu" } else { "Chạy tiếp" };
            match runner::start(h, fresh, None, kind).await {
                Ok(m) => {
                    h.borrow_mut().cfg.desired = true;
                    save_cfg(h);
                    j(ok_json(&m))
                }
                Err(e) => j(err_json(&e)),
            }
        }
        ("POST", "/api/stop") => {
            {
                let mut c = h.borrow_mut();
                c.stop_all("theo lệnh từ web");
                c.cfg.desired = false;
            }
            save_cfg(h);
            j(ok_json("Đã dừng tất cả"))
        }
        ("POST", "/api/account") => {
            let form = parse_pairs(&String::from_utf8_lossy(&req.body));
            let get = |k: &str| form.iter().find(|(a, _)| a == k).map(|(_, v)| v.as_str()).unwrap_or("");
            let op = get("op").to_string();
            let idx: Vec<usize> = {
                let c = h.borrow();
                get("u").split(',').filter_map(|u| c.index_of(u.trim())).collect()
            };
            if idx.is_empty() {
                return j(err_json("không có tài khoản nào được chọn"));
            }
            if op == "stop" {
                let mut c = h.borrow_mut();
                for &i in &idx {
                    c.stop_account(i);
                }
            }
            let mut idx = idx;
            if op == "restart" {
                // Accounts that are playing keep their place: their worker logs them
                // in again next. The others are simply started.
                let mut c = h.borrow_mut();
                let mut n = 0;
                idx.retain(|&i| {
                    if c.relogin(i, "RUST: đăng nhập lại theo lệnh từ web") {
                        n += 1;
                        false
                    } else {
                        true
                    }
                });
                if n > 0 {
                    c.say(format!("Đăng nhập lại {} tài khoản theo lệnh từ web", n));
                }
                if idx.is_empty() {
                    return j(ok_json(&format!("Đang đăng nhập lại {} tài khoản", n)));
                }
            }
            if op == "start" || op == "restart" {
                return match runner::start(h, false, Some(idx), "Chạy tài khoản đã chọn").await {
                    Ok(m) => j(ok_json(&m)),
                    Err(e) => j(err_json(&e)),
                };
            }
            if op == "stop" {
                j(ok_json("Đã dừng tài khoản đã chọn"))
            } else {
                j(err_json("op phải là start, stop hoặc restart"))
            }
        }
        ("POST", "/api/config") => {
            let form = parse_pairs(&String::from_utf8_lossy(&req.body));
            let mut c = h.borrow_mut();
            let mut cfg = c.cfg.clone();
            // Unticked checkboxes are simply absent from a form: the page always sends all of them.
            if let Err(e) = cfg.apply(form.iter().filter(|(k, _)| k != "desired" && k != "sched_last").map(|(k, v)| (k.as_str(), v.as_str()))) {
                return j(err_json(&e));
            }
            let layout_changed = cfg.workers != c.cfg.workers || cfg.use_proxy != c.cfg.use_proxy || cfg.proxy_use_local != c.cfg.proxy_use_local;
            if layout_changed && c.any_alive() {
                return j(err_json("Đổi số luồng / proxy cần Dừng tất cả trước rồi Chạy lại"));
            }
            if cfg.sched_start != c.cfg.sched_start || cfg.sched_enabled != c.cfg.sched_enabled || cfg.sched_hours != c.cfg.sched_hours {
                // A changed schedule starts over from its "first run at".
                cfg.sched_last = 0;
            }
            c.cfg = cfg;
            if layout_changed {
                // Show the new split right away; proxies are probed at the next start.
                let valid: Vec<usize> = if c.cfg.use_proxy { c.proxies.iter().enumerate().filter(|(_, p)| p.ok).map(|(i, _)| i).collect() } else { Vec::new() };
                // Don't leave a stale "Proxy: tắt" on screen after ticking the box.
                c.proxy_note = if !c.cfg.use_proxy {
                    "Proxy: tắt, mọi luồng chạy mạng của máy".into()
                } else if valid.is_empty() {
                    "Proxy: đã bật, chưa kiểm tra → bấm \"Kiểm tra proxy & chia lại\" (hoặc Chạy) để thử proxy và chia luồng".into()
                } else {
                    c.proxy_note.clone()
                };
                if !c.accounts.is_empty() {
                    c.layout(&valid);
                }
            }
            c.say("Đã lưu cấu hình");
            drop(c);
            save_cfg(h);
            j(ok_json("Đã lưu cấu hình"))
        }
        ("POST", "/api/accounts") => match store_accounts(h, &req.body) {
            Ok(m) => j(ok_json(&m)),
            Err(e) => j(err_json(&e)),
        },
        ("POST", "/api/proxy-check") => match runner::check_proxies(h).await {
            Ok(m) => j(ok_json(&m)),
            Err(e) => j(err_json(&e)),
        },
        _ => (404, JSON, String::new(), b"{\"ok\":false,\"error\":\"not found\"}".to_vec()),
    }
}

async fn handle(h: Handle, ws: std::rc::Rc<std::cell::RefCell<WebState>>, mut s: TcpStream) {
    let Ok(Some(req)) = tokio::time::timeout(Duration::from_secs(15), read_request(&mut s)).await else { return };
    let (code, ctype, extra, body) = route(&h, &ws, req).await;
    respond(&mut s, code, ctype, &extra, &body).await;
}

/// Watchdog, end-of-run bookkeeping and the "run again every N hours" schedule.
async fn ticker(h: Handle) {
    loop {
        tokio::time::sleep(Duration::from_secs(5)).await;
        let due = {
            let mut c = h.borrow_mut();
            c.tick();
            let now = hub::epoch();
            match runner::next_scheduled(&c.cfg, now) {
                Some(t) if now >= t => {
                    c.cfg.sched_last = now;
                    c.cfg.desired = true;
                    true
                }
                _ => false,
            }
        };
        if due {
            save_cfg(&h);
            if let Err(e) = runner::start(&h, true, None, "Chạy lại theo lịch").await {
                h.borrow_mut().say(format!("Chạy lại theo lịch thất bại: {}", e));
            }
        }
    }
}

pub async fn serve(h: Handle) -> std::io::Result<()> {
    let (host, port) = {
        let c = h.borrow();
        (c.base.web_host.clone(), c.base.web_port)
    };
    let listener = TcpListener::bind((host.as_str(), port)).await?;
    // Settings saved by an earlier session win over the command line defaults.
    if let Ok(text) = std::fs::read_to_string(cfg_path(&h)) {
        let mut c = h.borrow_mut();
        let mut cfg = c.cfg.clone();
        if cfg.apply(text.lines().filter_map(|l| l.split_once('='))).is_ok() {
            c.cfg = cfg;
        }
    }
    {
        let mut c = h.borrow_mut();
        if let Err(e) = c.reload_accounts() {
            c.say(e);
        }
        let n = c.accounts.len();
        c.say(format!("Web điều khiển NVHN (Rust) tại http://{}:{} — {} tài khoản trong account.csv", host, port, n));
    }
    println!("{} Web điều khiển NVHN (Rust): http://{}:{}", crate::logx::date_time(), host, port);
    if h.borrow().cfg.desired {
        // The operator had workers running when the process went away: carry on.
        if let Err(e) = runner::start(&h, false, None, "Chạy tiếp sau khi khởi động lại").await {
            h.borrow_mut().say(format!("Không tự chạy tiếp được: {}", e));
        }
    }
    tokio::task::spawn_local(ticker(h.clone()));
    let (_, _, ticks) = proc_sample();
    let ws = std::rc::Rc::new(std::cell::RefCell::new(WebState { started: Instant::now(), cpu_at: Instant::now(), cpu_ticks: ticks, cpu_pct: 0.0 }));
    loop {
        let (s, _) = listener.accept().await?;
        tokio::task::spawn_local(handle(h.clone(), ws.clone(), s));
    }
}

/// How many accounts are in each phase (for tests and the command line summary).
#[allow(dead_code)]
pub fn count_phase(h: &Handle, p: Phase) -> usize {
    h.borrow().stats.iter().filter(|s| s.lock().unwrap().phase == p).count()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn form_and_json_helpers() {
        assert_eq!(url_decode("a%20b+c%C3%A9%zz%4"), "a b cé%zz%4");
        assert_eq!(parse_pairs("u=lc1%2Clc2&op=stop&flag"), vec![("u".into(), "lc1,lc2".into()), ("op".into(), "stop".into()), ("flag".into(), "".into())]);
        assert_eq!(js("a\"b\\c\nd\u{1}é"), "\"a\\\"b\\\\c\\nd\\u0001é\"");
    }

    #[test]
    fn log_slices_keep_whole_lines() {
        let dir = std::env::temp_dir().join(format!("nso-weblog-{}", std::process::id()));
        let _ = std::fs::create_dir_all(&dir);
        let p = dir.join("stdout.log");
        std::fs::write(&p, "một\nhai\nba\nbốn chưa xong").unwrap();
        // From the start: everything up to the last complete line.
        let j = log_json(&p, Some(0), 4096);
        assert!(j.contains("\"text\":\"một\\nhai\\nba\\n\""), "{}", j);
        let next: u64 = j.split("\"next\":").nth(1).unwrap().split(',').next().unwrap().parse().unwrap();
        assert_eq!(next, "một\nhai\nba\n".len() as u64);
        // Nothing new yet.
        assert!(log_json(&p, Some(next), 4096).contains("\"text\":\"\""));
        // The line gets finished: only the new line comes back.
        std::fs::write(&p, "một\nhai\nba\nbốn chưa xong rồi\n").unwrap();
        assert!(log_json(&p, Some(next), 4096).contains("\"text\":\"bốn chưa xong rồi\\n\""));
        // A missing file is an empty log, not an error.
        assert!(log_json(&dir.join("none"), None, 4096).contains("\"size\":0"));
        let _ = std::fs::remove_dir_all(&dir);
    }
}
