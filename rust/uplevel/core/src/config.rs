//! `server.conf`, the account CSV, `delllllllllll.txt` and command-line options shared by
//! every uplevel program. A program describes itself with [`App`].

use std::net::{SocketAddr, ToSocketAddrs};
use std::path::{Path, PathBuf};

#[derive(Clone)]
pub struct Account {
    pub username: String,
    pub password: String,
    /// Class to take at main task 9, 1..=6 (`PHAI`); `None` = the common one (`Opts::phai`).
    pub phai: Option<i32>,
    /// Parts of the road (`LEGS` bits) ticked for this account; `None` = the common ones.
    pub legs: Option<u8>,
}

/// What describes a program built on this library.
pub struct App {
    /// Executable name, also the pid file name.
    pub bin: &'static str,
    /// Shown on the dashboard and in the logs.
    pub title: &'static str,
    /// Account file in the repo root.
    pub accounts: &'static str,
    pub web_port: u16,
    /// Run directory under `rust/uplevel/run/`.
    pub run: &'static str,
    /// The dashboard page.
    pub page: &'static str,
}

/// Parts of the road an account can be asked to play, lowest first; bit `1 << index` in a set.
pub const LEGS: [(&str, &str); 3] = [("1to35", "1 → 35"), ("35to49", "35 → 49"), ("49to6x", "49 → 6x")];
pub const LEG_1TO35: u8 = 1;
pub const LEG_35TO49: u8 = 2;
pub const LEG_49TO6X: u8 = 4;

/// `1to35,35to49` → bits; `None` when a name is unknown or nothing is named.
pub fn parse_legs(v: &str) -> Option<u8> {
    let mut set = 0;
    for name in v.split(',').map(str::trim).filter(|s| !s.is_empty()) {
        set |= 1 << LEGS.iter().position(|l| l.0 == name)?;
    }
    (set > 0).then_some(set)
}

fn legs_join(set: u8, sep: &str, label: impl Fn(&(&'static str, &'static str)) -> &'static str) -> String {
    let on: Vec<&str> = LEGS.iter().enumerate().filter(|(i, _)| set & (1 << i) != 0).map(|(_, l)| label(l)).collect();
    on.join(sep)
}

/// The form `parse_legs` reads.
pub fn legs_key(set: u8) -> String {
    legs_join(set, ",", |l| l.0)
}

pub fn legs_name(set: u8) -> String {
    legs_join(set, " + ", |l| l.1)
}

/// Classes by `-Dnso.as20.mode` number (1..=6): key (CSV, command line), name.
pub const PHAI: [(&str, &str); 6] =
    [("kiem", "Kiếm"), ("tieu", "Phi tiêu"), ("kunai", "Kunai"), ("cung", "Cung"), ("dao", "Đao"), ("quat", "Quạt")];

/// `kiem`, `Tiêu`, `phi tiêu`… → 1..=6. Digits are only accepted where no password can be
/// meant (`digits`: the command line and the web).
pub fn parse_phai(v: &str, digits: bool) -> Option<i32> {
    let f = crate::text::fold(v.trim());
    let f = f.strip_prefix("ninja ").unwrap_or(&f);
    let f = if f == "phi tieu" { "tieu" } else { f };
    if let Some(i) = PHAI.iter().position(|p| p.0 == f) {
        return Some(i as i32 + 1);
    }
    f.parse::<i32>().ok().filter(|n| digits && (1..=6).contains(n))
}

pub fn phai_name(p: i32) -> &'static str {
    PHAI.get((p - 1) as usize).map(|p| p.1).unwrap_or("?")
}

// Never print passwords, not even through `{:?}`.
impl std::fmt::Debug for Account {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        write!(f, "Account({})", self.username)
    }
}

/// `AccountAutoManager.loadAccounts/addAccount`: `username,password` per line; blank
/// lines, `#` comments, the header row and malformed rows are skipped. Not in Java: an
/// optional third column with the class. A password may contain commas, so the last field
/// only counts as the class when it is a class name.
pub fn parse_accounts(content: &str) -> (Vec<Account>, usize) {
    let mut out = Vec::new();
    let mut bad = 0;
    for line in content.split('\n') {
        let line = line.trim();
        if line.is_empty() || line.starts_with('#') {
            continue;
        }
        let Some(comma) = line.find(',') else {
            bad += 1;
            continue;
        };
        if comma == 0 || comma == line.len() - 1 {
            bad += 1;
            continue;
        }
        let u = line[..comma].trim();
        let mut p = line[comma + 1..].trim();
        if (u.eq_ignore_ascii_case("username") || u.eq_ignore_ascii_case("account"))
            && p.split(',').next().unwrap_or("").trim().eq_ignore_ascii_case("password")
        {
            continue;
        }
        let mut phai = None;
        if let Some((a, b)) = p.rsplit_once(',') {
            if !a.trim().is_empty() {
                if let Some(n) = parse_phai(b, false) {
                    phai = Some(n);
                    p = a.trim();
                } else if b.trim().is_empty() {
                    // `user,pass,`: the class column left empty.
                    p = a.trim();
                }
            }
        }
        if !u.is_empty() && !p.is_empty() {
            out.push(Account { username: u.to_string(), password: p.to_string(), phai, legs: None });
        }
    }
    (out, bad)
}

/// `AutoPrepareNvhn.loadDeleteIds`: `;`-separated ids, duplicates removed, order kept.
pub fn parse_delete_ids(content: &str) -> Result<Vec<i32>, String> {
    let mut ids: Vec<i32> = Vec::new();
    for part in content.split(';') {
        let v = part.trim();
        if v.is_empty() {
            continue;
        }
        let id: i32 = v.parse().map_err(|_| format!("java.lang.NumberFormatException: For input string: \"{}\"", v))?;
        if !ids.contains(&id) {
            ids.push(id);
        }
    }
    Ok(ids)
}

/// `NSO_SERVER=host:port` from the environment, else from `server.conf`.
pub fn server_spec(root: &Path) -> Option<String> {
    if let Ok(v) = std::env::var("NSO_SERVER") {
        if !v.trim().is_empty() {
            return Some(v.trim().to_string());
        }
    }
    parse_server_conf(&std::fs::read_to_string(root.join("server.conf")).ok()?)
}

pub fn parse_server_conf(content: &str) -> Option<String> {
    for line in content.lines() {
        let l = line.trim();
        if let Some(v) = l.strip_prefix("NSO_SERVER=") {
            if !v.trim().is_empty() {
                return Some(v.trim().to_string());
            }
        }
    }
    None
}

pub fn resolve(spec: &str) -> Option<(String, u16, SocketAddr)> {
    let (h, p) = spec.rsplit_once(':')?;
    let port: u16 = p.parse().ok()?;
    let addr = (h, port).to_socket_addrs().ok()?.next()?;
    Some((h.to_string(), port, addr))
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum StopAfter {
    Never,
    Roster,
    Game,
}

#[derive(Clone)]
pub struct Opts {
    pub app: &'static App,
    pub root: PathBuf,
    pub run_dir: PathBuf,
    pub accounts_file: PathBuf,
    pub only: Vec<String>,
    pub limit: usize,
    pub stagger_ms: u64,
    pub workers: usize,
    /// Common class, 1..=6; an account's own CSV column wins.
    pub phai: i32,
    /// Common parts of the road (`LEGS` bits); an account's own ticks win.
    pub legs: u8,
    /// Enter the newbie gift code, take its mail, open and use what it gives.
    pub gift: bool,
    /// Sell to the shop: gift leftovers, the bag clean-up list, gear taken off (irreversible).
    pub sell: bool,
    /// Buy: food, potions, gift items, Noel hat, mushroom, task-12 gear (irreversible).
    pub buy: bool,
    /// Upgrade equipment for task 12 (spends stones, yên and lượng, irreversible).
    pub upgrade: bool,
    /// Use a "Lệnh bài hoàn thành" (item 663) to finish task 29 at once (irreversible).
    pub token: bool,
    /// Buy the Noel hat / the reindeer (1000 lượng, one month) from level 21 on (irreversible).
    pub hat: bool,
    pub reindeer: bool,
    /// Lãnh dược at night from level 21 on (50 lượng each, irreversible); the second is a test hook.
    pub lanh: bool,
    pub lanh_any_hour: bool,
    /// Daily check-in of every character.
    pub checkin: bool,
    /// The operator's own potion settings; `None` = like Java (HP < 50 %, MP < 20 %, level 30).
    pub auto_hp: Option<Pump>,
    pub auto_mp: Option<Pump>,
    /// Potions of each kind to buy up to.
    pub pot_stock: i32,
    /// Leg 49 → 6x, one per level `MAP6X_FIRST..=MAP6X_LAST`.
    pub maps6x: Vec<Ground>,
    /// Same rows: pick up drops at that level. Yên is always taken.
    pub pick6x: Vec<bool>,
    pub stop_after: StopAfter,
    pub request_mob_tpl: bool,
    pub echo: bool,
    pub trace: bool,
    /// Test hook: close the socket of this account after N seconds in game.
    pub kill_after: Option<(String, u64)>,
    /// Keep retrying a waypoint the server refuses, as the Java client does.
    pub no_reroute: bool,
    /// Never die on purpose to get out of a map without an exit.
    pub no_ts: bool,
    /// Skip accounts that already have their `worker.done` marker.
    pub resume: bool,
    /// Send workers through the SOCKS5 proxies of `proxy_file` (see `proxy.rs`).
    pub use_proxy: bool,
    pub proxy_file: PathBuf,
    /// With proxies, also give the machine's own network a share of the workers.
    pub proxy_use_local: bool,
    /// Log an account in again when it shows no progress for this long (0 = never).
    pub watchdog_secs: u64,
    /// Serve the dashboard instead of running once.
    pub web: bool,
    pub web_host: String,
    pub web_port: u16,
}

/// Leg 49 → 6x: where to hunt at each level from `MAP6X_FIRST` to `MAP6X_LAST` (that one and above).
pub const MAP6X_FIRST: i32 = 49;
pub const MAP6X_LAST: i32 = 70;

/// A map and the mob templates hunted on it; no mobs = every mob of the map.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct Ground {
    pub map: i32,
    pub mobs: Vec<i32>,
}

/// The table used until the operator changes it on the web (live-checked 2026-12-13).
/// Map 18 (levels 60–61) is only reached through village 17, closed before task 38: map 44 instead.
pub fn default_maps6x() -> Vec<Ground> {
    #[rustfmt::skip]
    const ROWS: [(i32, i32, [i32; 2]); 6] = [
        (50, 68, [48, 49]), (52, 41, [51, 52]), (55, 42, [53, 55]),
        (57, 62, [56, 57]), (61, 44, [58, 59]), (MAP6X_LAST, 24, [62, 65]),
    ];
    (MAP6X_FIRST..=MAP6X_LAST)
        .map(|lv| ROWS.iter().find(|r| lv <= r.0).unwrap())
        .map(|r| Ground { map: r.1, mobs: r.2.to_vec() })
        .collect()
}

/// `68` or `68:48,49` (spaces allowed).
pub fn parse_ground(v: &str) -> Option<Ground> {
    let (m, mobs) = v.split_once(':').unwrap_or((v, ""));
    let map = m.trim().parse().ok().filter(|n| (0..=255).contains(n))?;
    let mobs = mobs.split(',').map(str::trim).filter(|s| !s.is_empty()).map(|s| s.parse().ok().filter(|n| (0..=2000).contains(n))).collect::<Option<Vec<i32>>>()?;
    Some(Ground { map, mobs })
}

/// The form `parse_ground` reads.
pub fn ground_key(g: &Ground) -> String {
    let mobs: Vec<String> = g.mobs.iter().map(|m| m.to_string()).collect();
    if mobs.is_empty() { g.map.to_string() } else { format!("{}:{}", g.map, mobs.join(",")) }
}

/// Drink below `pct` %, and which potion to keep in the bag.
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub struct Pump {
    pub pct: i32,
    pub item: i32,
}

/// Potions sold for yên at Kiriko: level 30, level 50.
pub const HP_POTIONS: [i32; 2] = [15, 16];
pub const MP_POTIONS: [i32; 2] = [20, 21];

impl Pump {
    /// The potion a character can drink: the chosen one, the level-30 one below level 50, none
    /// below 30.
    pub fn usable(self, level: i32) -> Option<i32> {
        let small = if HP_POTIONS.contains(&self.item) { HP_POTIONS[0] } else { MP_POTIONS[0] };
        (level >= 30).then_some(if level >= 50 { self.item } else { small })
    }
}

pub fn usage(app: &App) -> String {
    format!(
        "\
{bin} [tùy chọn]          chạy một lượt rồi thoát
{bin} web [tùy chọn]      mở web điều khiển (mặc định http://127.0.0.1:{port})
  --root DIR            gốc repo (mặc định: thư mục chứa server.conf)
  --accounts FILE       mặc định <root>/{csv}: username,password[,phái]
  --phai X              phái chung: kiem | tieu | kunai | cung | dao | quat hoặc 1..6 (mặc định kiem);
                        cột thứ 3 của CSV ghi tên phái thì tài khoản đó theo cột này
  --legs A,B            chặng chạy, một hoặc nhiều: 1to35, 35to49, 49to6x (mặc định 1to35); tích riêng từng tài
                        khoản trên web thì theo phần tích riêng
  --only u1,u2          chỉ chạy các username này
  --limit N             chỉ chạy N account đầu
  --workers N           số luồng: CSV chia thành N khối liên tiếp, mỗi luồng chạy lần lượt các
                        account của nó (0 = mỗi account một luồng)
  --stagger-ms MS       giãn cách đăng nhập giữa các luồng (mặc định 3000)
  --resume              bỏ qua account đã có marker worker.done
  --no-gift             không nhập giftcode tân thủ, không nhận thư và mở quà
  --no-sell             không bán bất cứ thứ gì
  --no-buy              không mua bất cứ thứ gì (thức ăn, bình, mũ Noel, nấm, đồ nhiệm vụ 12)
  --no-upgrade          không nâng cấp trang bị cho nhiệm vụ 12 (nhân vật sẽ dừng ở nhiệm vụ này)
  --no-token            không dùng Lệnh bài hoàn thành (663) ở nhiệm vụ 29
  --no-hat              không mua mũ Noel (có sẵn vẫn đội). Mũ và tuần lộc chỉ xét từ level 21
  --reindeer            mua Tuần lộc khi chưa có (1000 lượng, hạn 1 tháng)
  --lanh                từ 18h đến 6h (GMT+7) mua và dùng lãnh dược khi chưa có hiệu ứng (50 lượng, 6 tiếng)
  --lanh-any-hour       (test) lãnh dược không xét giờ
  --checkin             điểm danh hằng ngày, mỗi nhân vật một lần
  --auto-hp N           uống bình HP khi máu dưới N % (từ level 30; không đặt = 50, bình lv30)
  --hp-item 15|16       bình HP mua và uống: 15 = lv30, 16 = lv50 (mặc định 15)
  --auto-mp N           như trên cho MP (không đặt = 20)
  --mp-item 20|21       bình MP: 20 = lv30, 21 = lv50 (mặc định 20)
  --pot-stock N         mua tới N bình mỗi loại khi còn dưới 10 (mặc định 50)
  --proxy               dùng proxy SOCKS5 trong proxy-tk.txt, chia đều luồng cho các proxy + mạng máy
  --proxy-file FILE     mặc định $PROXY_TK_FILE hoặc <root>/proxy-tk.txt (mỗi dòng host:port:user:password)
  --no-proxy-local      không chia luồng nào cho mạng máy (giống NSO_PROXY_USE_LOCAL=0)
  --watchdog-secs N     đăng nhập lại account không có tiến triển sau N giây (mặc định 1800, 0 = tắt)
  --host H, --port P    (web) địa chỉ nghe, mặc định 127.0.0.1:{port}
  --stop-after X        roster | game
  --no-mob-tpl          không gửi requestModTemplate như client Java
  --no-reroute          cổng bị server từ chối thì cứ thử lại mãi như client Java
  --no-ts               không tự sát về điểm lưu khi không tìm được đường
  --echo                in log mọi account ra stdout
  --trace               ghi cmd gửi/nhận vào log (không ghi payload đăng nhập)
  --kill-after U:SEC    (test) đóng socket của account U sau SEC giây trong game
  --run-dir DIR         mặc định <root>/rust/uplevel/run/{run}
",
        bin = app.bin,
        port = app.web_port,
        csv = app.accounts,
        run = app.run
    )
}

impl Opts {
    pub fn parse(app: &'static App, args: &[String]) -> Result<Opts, String> {
        let mut root: Option<PathBuf> = None;
        let (mut pct_hp, mut pct_mp) = (None, None);
        let (mut item_hp, mut item_mp) = (HP_POTIONS[0], MP_POTIONS[0]);
        let mut o = Opts {
            app,
            root: PathBuf::new(),
            run_dir: PathBuf::new(),
            accounts_file: PathBuf::new(),
            only: Vec::new(),
            limit: 0,
            stagger_ms: 3000,
            workers: 0,
            phai: 1,
            legs: LEG_1TO35,
            gift: true,
            sell: true,
            buy: true,
            upgrade: true,
            token: true,
            hat: true,
            reindeer: false,
            lanh: false,
            lanh_any_hour: false,
            checkin: false,
            auto_hp: None,
            auto_mp: None,
            pot_stock: 50,
            maps6x: default_maps6x(),
            pick6x: vec![true; (MAP6X_LAST - MAP6X_FIRST + 1) as usize],
            stop_after: StopAfter::Never,
            request_mob_tpl: true,
            echo: false,
            trace: false,
            kill_after: None,
            no_reroute: false,
            no_ts: false,
            resume: false,
            use_proxy: false,
            proxy_file: PathBuf::new(),
            proxy_use_local: !matches!(
                std::env::var("NSO_PROXY_USE_LOCAL").unwrap_or_default().trim().to_lowercase().as_str(),
                "0" | "false" | "no"
            ),
            watchdog_secs: 1800,
            web: false,
            web_host: "127.0.0.1".to_string(),
            web_port: app.web_port,
        };
        let mut proxy_file = None;
        let mut run_dir = None;
        let mut accounts = None;
        let mut i = 0;
        let val = |i: &mut usize| -> Result<String, String> {
            *i += 1;
            args.get(*i).cloned().ok_or_else(|| format!("thiếu giá trị cho {}", args[*i - 1]))
        };
        while i < args.len() {
            match args[i].as_str() {
                "web" if i == 0 => o.web = true,
                "--root" => root = Some(PathBuf::from(val(&mut i)?)),
                "--run-dir" => run_dir = Some(PathBuf::from(val(&mut i)?)),
                "--accounts" => accounts = Some(PathBuf::from(val(&mut i)?)),
                "--phai" => o.phai = parse_phai(&val(&mut i)?, true).ok_or("--phai phải là kiem, tieu, kunai, cung, dao, quat hoặc 1..6")?,
                "--only" => o.only = val(&mut i)?.split(',').map(|s| s.trim().to_string()).filter(|s| !s.is_empty()).collect(),
                "--limit" => o.limit = val(&mut i)?.parse().map_err(|_| "--limit không hợp lệ")?,
                "--workers" => o.workers = val(&mut i)?.parse().map_err(|_| "--workers không hợp lệ")?,
                "--stagger-ms" => o.stagger_ms = val(&mut i)?.parse().map_err(|_| "--stagger-ms không hợp lệ")?,
                "--resume" => o.resume = true,
                "--no-gift" => o.gift = false,
                "--no-sell" => o.sell = false,
                "--no-buy" => o.buy = false,
                "--no-upgrade" => o.upgrade = false,
                "--no-token" => o.token = false,
                "--no-hat" => o.hat = false,
                "--reindeer" => o.reindeer = true,
                "--lanh" => o.lanh = true,
                "--lanh-any-hour" => o.lanh_any_hour = true,
                "--checkin" => o.checkin = true,
                k @ ("--auto-hp" | "--auto-mp") => {
                    let pct = val(&mut i)?.parse::<i32>().ok().filter(|v| (1..=99).contains(v)).ok_or("--auto-hp/--auto-mp phải từ 1 đến 99")?;
                    *(if k == "--auto-hp" { &mut pct_hp } else { &mut pct_mp }) = Some(pct);
                }
                "--hp-item" => item_hp = val(&mut i)?.parse().ok().filter(|v| HP_POTIONS.contains(v)).ok_or("--hp-item phải là 15 hoặc 16")?,
                "--mp-item" => item_mp = val(&mut i)?.parse().ok().filter(|v| MP_POTIONS.contains(v)).ok_or("--mp-item phải là 20 hoặc 21")?,
                "--pot-stock" => o.pot_stock = val(&mut i)?.parse().ok().filter(|v| (10..=500).contains(v)).ok_or("--pot-stock phải từ 10 đến 500")?,
                "--legs" => o.legs = parse_legs(&val(&mut i)?).ok_or("--legs phải gồm 1to35, 35to49, 49to6x (cách nhau bằng dấu phẩy)")?,
                "--proxy" => o.use_proxy = true,
                "--proxy-file" => proxy_file = Some(PathBuf::from(val(&mut i)?)),
                "--no-proxy-local" => o.proxy_use_local = false,
                "--watchdog-secs" => o.watchdog_secs = val(&mut i)?.parse().map_err(|_| "--watchdog-secs không hợp lệ")?,
                "--host" => o.web_host = val(&mut i)?,
                "--port" => o.web_port = val(&mut i)?.parse().map_err(|_| "--port không hợp lệ")?,
                "--no-mob-tpl" => o.request_mob_tpl = false,
                "--echo" => o.echo = true,
                "--trace" => o.trace = true,
                "--no-reroute" => o.no_reroute = true,
                "--no-ts" => o.no_ts = true,
                "--kill-after" => {
                    let v = val(&mut i)?;
                    let (u, s) = v.rsplit_once(':').ok_or("--kill-after cần dạng user:giây")?;
                    o.kill_after = Some((u.to_string(), s.parse().map_err(|_| "--kill-after không hợp lệ")?));
                }
                "--stop-after" => {
                    o.stop_after = match val(&mut i)?.as_str() {
                        "roster" => StopAfter::Roster,
                        "game" => StopAfter::Game,
                        v => return Err(format!("--stop-after không hợp lệ: {}", v)),
                    }
                }
                "-h" | "--help" => return Err(String::new()),
                other => return Err(format!("tùy chọn lạ: {}", other)),
            }
            i += 1;
        }
        o.auto_hp = pct_hp.map(|pct| Pump { pct, item: item_hp });
        o.auto_mp = pct_mp.map(|pct| Pump { pct, item: item_mp });
        o.root = match root {
            Some(r) => r,
            None => {
                // Works from the repo root and from any directory of rust/uplevel/.
                match [".", "..", "../..", "../../.."].iter().find(|d| Path::new(d).join("server.conf").is_file()) {
                    Some(d) => PathBuf::from(d),
                    None => return Err("không tìm thấy server.conf; dùng --root".into()),
                }
            }
        };
        o.run_dir = run_dir.unwrap_or_else(|| o.root.join("rust/uplevel/run").join(app.run));
        o.accounts_file = accounts.unwrap_or_else(|| o.root.join(app.accounts));
        o.proxy_file = proxy_file
            .or_else(|| std::env::var("PROXY_TK_FILE").ok().filter(|v| !v.trim().is_empty()).map(PathBuf::from))
            .unwrap_or_else(|| o.root.join("proxy-tk.txt"));
        Ok(o)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn accounts_csv_rules() {
        let csv = "username,password\n\n# ghi chú,abc\nu1,p1\r\n  u2 , p,2 \nbad\n,x\ny,\nUSERNAME,PASSWORD\nu3,p3\naccount,password,phai\nu4,p4,Tiêu\nu5,p,5,quat\nu6,p6,2\nu7,p7,";
        let (a, bad) = parse_accounts(csv);
        let got: Vec<(&str, &str)> = a.iter().map(|x| (x.username.as_str(), x.password.as_str())).collect();
        // The password keeps everything after the first comma.
        assert_eq!(got, vec![("u1", "p1"), ("u2", "p,2"), ("u3", "p3"), ("u4", "p4"), ("u5", "p,5"), ("u6", "p6,2"), ("u7", "p7")]);
        // The class column: names only, a bare number stays part of the password.
        assert_eq!(a.iter().map(|x| x.phai).collect::<Vec<_>>(), vec![None, None, None, Some(2), Some(6), None, None]);
        assert_eq!(bad, 3);
        assert_eq!(format!("{:?}", a[0]), "Account(u1)");
    }

    #[test]
    fn delete_ids_dedup_and_errors() {
        assert_eq!(parse_delete_ids("761;736; 403 ;761;\n40;").unwrap(), vec![761, 736, 403, 40]);
        assert!(parse_delete_ids("1;x;2").is_err());
        assert!(parse_delete_ids("").unwrap().is_empty());
    }

    #[test]
    fn maps6x_table() {
        let d = default_maps6x();
        assert_eq!(d.len(), (MAP6X_LAST - MAP6X_FIRST + 1) as usize);
        let at = |lv: i32| d[(lv - MAP6X_FIRST) as usize].map;
        assert_eq!([49, 50, 51, 53, 57, 58, 61, 62, 70].map(at), [68, 68, 41, 42, 62, 44, 44, 24, 24]);
        assert_eq!(parse_ground(" 68 : 48, 49 "), Some(Ground { map: 68, mobs: vec![48, 49] }));
        assert_eq!(parse_ground("24"), Some(Ground { map: 24, mobs: vec![] }));
        assert_eq!((parse_ground(""), parse_ground("x"), parse_ground("68:a"), parse_ground("300")), (None, None, None, None));
        assert_eq!(ground_key(&d[0]), "68:48,49");
        assert_eq!(parse_ground(&ground_key(&d[0])).as_ref(), Some(&d[0]));
    }

    #[test]
    fn server_conf_first_active_line() {
        let c = "# c\nNSO_SERVER=1.2.3.4:14444\n#NSO_SERVER=h:1\nNSO_SERVER=other:2\n";
        assert_eq!(parse_server_conf(c).unwrap(), "1.2.3.4:14444");
        assert!(parse_server_conf("#NSO_SERVER=h:1\n").is_none());
        let (h, p, a) = resolve("127.0.0.1:14444").unwrap();
        assert_eq!((h.as_str(), p, a.port()), ("127.0.0.1", 14444, 14444));
    }

    #[test]
    fn options() {
        static APP: App = App { bin: "t", title: "T", accounts: "a.csv", web_port: 1, run: "r", page: "" };
        let p = |v: &[&str]| Opts::parse(&APP, &v.iter().map(|s| s.to_string()).collect::<Vec<_>>());
        let o = p(&["--root", "/x", "--only", "a,b", "--no-sell", "--phai", "5", "--kill-after", "u:30"]).unwrap();
        assert_eq!(o.only, vec!["a", "b"]);
        assert!(!o.sell && o.buy && o.gift && o.upgrade);
        assert_eq!((o.phai, phai_name(o.phai)), (5, "Đao"));
        assert_eq!(o.kill_after, Some(("u".to_string(), 30)));
        assert_eq!(o.run_dir, PathBuf::from("/x/rust/uplevel/run/r"));
        assert_eq!(o.accounts_file, PathBuf::from("/x/a.csv"));
        assert_eq!(p(&["--root", "/x", "--phai", "Phi Tiêu"]).unwrap().phai, 2);
        assert_eq!(p(&["--root", "/x", "--legs", "35to49, 1to35"]).unwrap().legs, LEG_1TO35 | LEG_35TO49);
        assert_eq!((parse_legs(""), parse_legs("1to35,x"), legs_key(7)), (None, None, "1to35,35to49,49to6x".to_string()));
        let o = p(&["--root", "/x", "--auto-hp", "60", "--hp-item", "16", "--reindeer", "--no-hat"]).unwrap();
        assert_eq!((o.auto_hp, o.auto_mp), (Some(Pump { pct: 60, item: 16 }), None));
        assert!(o.reindeer && !o.hat && !o.checkin);
        let u = |item, lv| Pump { pct: 1, item }.usable(lv);
        assert_eq!((u(16, 29), u(16, 49), u(16, 50), u(21, 49), u(20, 60)), (None, Some(15), Some(16), Some(20), Some(20)));
        assert!(p(&["--hp-item", "20"]).is_err() && p(&["--auto-mp", "0"]).is_err());
        assert!(p(&["--bogus"]).is_err() && p(&["--phai", "7"]).is_err());
    }
}
