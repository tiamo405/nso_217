//! `server.conf`, `account.csv`, `delllllllllll.txt` and command-line options.

use std::net::{SocketAddr, ToSocketAddrs};
use std::path::{Path, PathBuf};

#[derive(Clone)]
pub struct Account {
    pub username: String,
    pub password: String,
}

// Never print passwords, not even through `{:?}`.
impl std::fmt::Debug for Account {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        write!(f, "Account({})", self.username)
    }
}

/// `AccountAutoManager.loadAccounts/addAccount`: `username,password` per line; blank
/// lines, `#` comments, the header row and malformed rows are skipped.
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
        let p = line[comma + 1..].trim();
        if u.eq_ignore_ascii_case("username") && p.eq_ignore_ascii_case("password") {
            continue;
        }
        if !u.is_empty() && !p.is_empty() {
            out.push(Account { username: u.to_string(), password: p.to_string() });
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

#[derive(Clone, Debug, PartialEq, Eq)]
pub enum StopAfter {
    Never,
    Roster,
    Game,
    Probe,
    Prepare,
    /// Run the check-in / gift code steps, then stop (no tasks).
    Extras,
    /// Stop once this many tasks were granted by the server in this run.
    Tasks(u32),
}

#[derive(Clone, Debug)]
pub struct Opts {
    pub root: PathBuf,
    pub run_dir: PathBuf,
    pub accounts_file: PathBuf,
    pub only: Vec<String>,
    pub limit: usize,
    pub stagger_ms: u64,
    pub max_concurrent: usize,
    /// Delete bag/box items listed in `delllllllllll.txt` (irreversible).
    pub delete_items: bool,
    /// Buy the Noel hat when missing (irreversible).
    pub buy_hat: bool,
    /// Mua Tuần lộc (1000 lượng) ở Goosho -> Cửa hàng khi chưa có; mặc định tắt.
    pub buy_reindeer: bool,
    /// Before the daily tasks: claim today's "Điểm Danh" reward (not in Java, see `extras.rs`).
    pub checkin: bool,
    /// Before the daily tasks: enter this gift code once per account at Okanechan and
    /// take the gift mail into the bag (empty = off; not in Java, see `extras.rs`).
    pub gift_code: String,
    pub stop_after: StopAfter,
    pub request_mob_tpl: bool,
    pub echo: bool,
    pub trace: bool,
    /// Test hook: close the socket of this account after N seconds in game.
    pub kill_after: Option<(String, u64)>,
    /// Diagnostic: stop right when the server reports "not enough MP".
    pub stop_on_nomp: bool,
    /// Keep retrying a waypoint the server refuses, as the Java client does.
    pub no_reroute: bool,
    /// Walk to the school instead of dying on purpose to reach the save point.
    pub no_ts_school: bool,
    /// `Char.isAMP`/`aMpValue` and `Char.isAHP`/`aHpValue`: use a potion below N percent.
    /// Off by default, like the Java worker's settings.
    pub auto_mp: Option<i32>,
    pub auto_hp: Option<i32>,
    /// Do not ask the server for the character's info panel (the Java bot never does).
    pub no_view_info: bool,
    /// Skip accounts that already have their `worker.done` marker.
    pub resume: bool,
    /// Send workers through the SOCKS5 proxies of `proxy_file` (see `proxy.rs`).
    pub use_proxy: bool,
    pub proxy_file: PathBuf,
    /// With proxies, also give the machine's own network a share of the workers.
    pub proxy_use_local: bool,
    /// Log an account in again when it shows no progress for this long (0 = never).
    pub watchdog_secs: u64,
    /// `nso-nvhn web`: serve the dashboard instead of running once.
    pub web: bool,
    pub web_host: String,
    pub web_port: u16,
}

pub const USAGE: &str = "\
nso-nvhn [tùy chọn]          chạy một lượt rồi thoát
nso-nvhn web [tùy chọn]      mở web điều khiển (mặc định http://127.0.0.1:8090)
  --root DIR            gốc repo (mặc định: thư mục chứa server.conf)
  --accounts FILE       mặc định <root>/account.csv
  --only u1,u2          chỉ chạy các username này
  --limit N             chỉ chạy N account đầu
  --stagger-ms MS       giãn cách đăng nhập giữa các account (mặc định 3000)
  --workers N           số luồng (worker): account.csv được chia đều thành N khối liên tiếp như
                        build-workers.sh, mỗi luồng chạy lần lượt các account của nó (0 = mỗi account một luồng)
  --max-concurrent N    tên cũ của --workers
  --resume              bỏ qua account đã có marker worker.done
  --no-view-info        không gửi viewInfo để đọc số NV mỗi ngày và điểm hoạt động (bot Java không gửi gói này)
  --proxy               dùng proxy SOCKS5 trong proxy-tk.txt, chia đều luồng cho các proxy + mạng máy
  --proxy-file FILE     mặc định $PROXY_TK_FILE hoặc <root>/proxy-tk.txt (mỗi dòng host:port:user:password)
  --no-proxy-local      không chia luồng nào cho mạng máy (giống NSO_PROXY_USE_LOCAL=0)
  --watchdog-secs N     đăng nhập lại account không có tiến triển sau N giây (mặc định 600, 0 = tắt)
  --host H, --port P    (web) địa chỉ nghe, mặc định 127.0.0.1:8090
  --no-delete           không xóa đồ theo delllllllllll.txt
  --no-hat              không mua Mũ Noel
  --reindeer            mua Tuần lộc (id 742, 1000 lượng, hạn 1 tháng) ở Goosho khi chưa có
  --checkin             trước khi làm NV: nhận quà Điểm Danh hằng ngày (mỗi nhân vật, mỗi ngày 1 lần)
  --gift-code CODE      trước khi làm NV: nhập mã quà tặng ở Okanechan (1 lần mỗi tài khoản, nhân vật
                        level cao nhất) rồi lấy quà trong thư về hành trang; hành trang đầy thì chỉ cảnh báo
  --stop-after X        roster | game | probe | prepare | extras | tasks:N
  --no-mob-tpl          không gửi requestModTemplate như client Java
  --no-reroute          cổng bị server từ chối thì cứ thử lại mãi như client Java (mặc định: tìm đường khác)
  --no-ts-school        không tự sát về điểm lưu (mặc định: tự sát khi về trường hoặc khi không tìm được đường)
  --auto-mp N           dùng bình MP khi MP < N% (cài đặt Dùng MP khi còn dưới của Java; mặc định tắt như worker Java)
  --auto-hp N           dùng bình HP khi HP < N% (mặc định tắt như worker Java)
  --echo                in log mọi account ra stdout
  --trace               ghi cmd gửi/nhận vào log (không ghi payload đăng nhập)
  --kill-after U:SEC    (test) đóng socket của account U sau SEC giây trong game
  --run-dir DIR         mặc định <root>/rust/nvhn/run
";

/// A gift code as typed on the web or the command line: trimmed, one word, short.
pub fn clean_gift_code(v: &str) -> Result<String, String> {
    let v = v.trim();
    if v.chars().count() > 40 || v.chars().any(|c| c.is_whitespace() || c.is_control()) {
        return Err("Mã quà tặng không được có khoảng trắng và tối đa 40 ký tự".into());
    }
    Ok(v.to_string())
}

impl Opts {
    pub fn parse(args: &[String]) -> Result<Opts, String> {
        let mut root: Option<PathBuf> = None;
        let mut o = Opts {
            root: PathBuf::new(),
            run_dir: PathBuf::new(),
            accounts_file: PathBuf::new(),
            only: Vec::new(),
            limit: 0,
            stagger_ms: 3000,
            max_concurrent: 0,
            delete_items: true,
            buy_hat: true,
            buy_reindeer: false,
            checkin: false,
            gift_code: String::new(),
            stop_after: StopAfter::Never,
            request_mob_tpl: true,
            echo: false,
            trace: false,
            kill_after: None,
            stop_on_nomp: false,
            no_reroute: false,
            no_ts_school: false,
            auto_mp: None,
            auto_hp: None,
            no_view_info: false,
            resume: false,
            use_proxy: false,
            proxy_file: PathBuf::new(),
            proxy_use_local: !matches!(
                std::env::var("NSO_PROXY_USE_LOCAL").unwrap_or_default().trim().to_lowercase().as_str(),
                "0" | "false" | "no"
            ),
            watchdog_secs: 600,
            web: false,
            web_host: "127.0.0.1".to_string(),
            web_port: 8090,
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
                "--root" => root = Some(PathBuf::from(val(&mut i)?)),
                "--run-dir" => run_dir = Some(PathBuf::from(val(&mut i)?)),
                "--accounts" => accounts = Some(PathBuf::from(val(&mut i)?)),
                "--only" => o.only = val(&mut i)?.split(',').map(|s| s.trim().to_string()).filter(|s| !s.is_empty()).collect(),
                "--limit" => o.limit = val(&mut i)?.parse().map_err(|_| "--limit không hợp lệ")?,
                "--stagger-ms" => o.stagger_ms = val(&mut i)?.parse().map_err(|_| "--stagger-ms không hợp lệ")?,
                "web" if i == 0 => o.web = true,
                "--no-view-info" => o.no_view_info = true,
                "--resume" => o.resume = true,
                "--proxy" => o.use_proxy = true,
                "--proxy-file" => proxy_file = Some(PathBuf::from(val(&mut i)?)),
                "--no-proxy-local" => o.proxy_use_local = false,
                "--watchdog-secs" => o.watchdog_secs = val(&mut i)?.parse().map_err(|_| "--watchdog-secs không hợp lệ")?,
                "--host" => o.web_host = val(&mut i)?,
                "--port" => o.web_port = val(&mut i)?.parse().map_err(|_| "--port không hợp lệ")?,
                "--workers" => o.max_concurrent = val(&mut i)?.parse().map_err(|_| "--workers không hợp lệ")?,
                "--max-concurrent" => o.max_concurrent = val(&mut i)?.parse().map_err(|_| "--max-concurrent không hợp lệ")?,
                "--no-delete" => o.delete_items = false,
                "--no-hat" => o.buy_hat = false,
                "--reindeer" => o.buy_reindeer = true,
                "--checkin" => o.checkin = true,
                "--gift-code" => o.gift_code = clean_gift_code(&val(&mut i)?)?,
                "--no-mob-tpl" => o.request_mob_tpl = false,
                "--echo" => o.echo = true,
                "--stop-on-nomp" => o.stop_on_nomp = true,
                "--no-reroute" => o.no_reroute = true,
                "--no-ts-school" => o.no_ts_school = true,
                "--auto-mp" => o.auto_mp = Some(val(&mut i)?.parse().map_err(|_| "--auto-mp không hợp lệ")?),
                "--auto-hp" => o.auto_hp = Some(val(&mut i)?.parse().map_err(|_| "--auto-hp không hợp lệ")?),
                "--trace" => o.trace = true,
                "--kill-after" => {
                    let v = val(&mut i)?;
                    let (u, s) = v.rsplit_once(':').ok_or("--kill-after cần dạng user:giây")?;
                    o.kill_after = Some((u.to_string(), s.parse().map_err(|_| "--kill-after không hợp lệ")?));
                }
                "--stop-after" => {
                    let v = val(&mut i)?;
                    o.stop_after = match v.as_str() {
                        "roster" => StopAfter::Roster,
                        "game" => StopAfter::Game,
                        "probe" => StopAfter::Probe,
                        "prepare" => StopAfter::Prepare,
                        "extras" => StopAfter::Extras,
                        s if s.starts_with("tasks:") => {
                            StopAfter::Tasks(s[6..].parse().map_err(|_| "--stop-after tasks:N không hợp lệ")?)
                        }
                        _ => return Err(format!("--stop-after không hợp lệ: {}", v)),
                    };
                }
                "-h" | "--help" => return Err(String::new()),
                other => return Err(format!("tùy chọn lạ: {}", other)),
            }
            i += 1;
        }
        o.root = match root {
            Some(r) => r,
            None => {
                // Works from the repo root, from rust/ and from rust/nvhn/.
                match [".", "..", "../..", "../../.."].iter().find(|d| Path::new(d).join("server.conf").is_file()) {
                    Some(d) => PathBuf::from(d),
                    None => return Err("không tìm thấy server.conf; dùng --root".into()),
                }
            }
        };
        o.run_dir = run_dir.unwrap_or_else(|| o.root.join("rust").join("nvhn").join("run"));
        o.accounts_file = accounts.unwrap_or_else(|| o.root.join("account.csv"));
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
        let csv = "username,password\n\n# ghi chú,abc\nu1,p1\r\n  u2 , p,2 \nbad\n,x\ny,\nUSERNAME,PASSWORD\nu3,p3";
        let (a, bad) = parse_accounts(csv);
        let got: Vec<(&str, &str)> = a.iter().map(|x| (x.username.as_str(), x.password.as_str())).collect();
        // The password keeps everything after the first comma.
        assert_eq!(got, vec![("u1", "p1"), ("u2", "p,2"), ("u3", "p3")]);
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
    fn server_conf_first_active_line() {
        let c = "# c\nNSO_SERVER=1.2.3.4:14444\n#NSO_SERVER=h:1\nNSO_SERVER=other:2\n";
        assert_eq!(parse_server_conf(c).unwrap(), "1.2.3.4:14444");
        assert!(parse_server_conf("#NSO_SERVER=h:1\n").is_none());
        let (h, p, a) = resolve("127.0.0.1:14444").unwrap();
        assert_eq!((h.as_str(), p, a.port()), ("127.0.0.1", 14444, 14444));
    }

    #[test]
    fn options() {
        let a: Vec<String> = ["--root", "/x", "--only", "a,b", "--no-delete", "--stop-after", "tasks:2", "--kill-after", "u:30"]
            .iter()
            .map(|s| s.to_string())
            .collect();
        let o = Opts::parse(&a).unwrap();
        assert_eq!(o.only, vec!["a", "b"]);
        assert!(!o.delete_items && o.buy_hat && !o.buy_reindeer);
        assert_eq!(o.stop_after, StopAfter::Tasks(2));
        assert_eq!(o.kill_after, Some(("u".to_string(), 30)));
        assert_eq!(o.run_dir, PathBuf::from("/x/rust/nvhn/run"));
        assert!(Opts::parse(&["--bogus".to_string()]).is_err());
    }
}
