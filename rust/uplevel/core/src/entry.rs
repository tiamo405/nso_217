//! Program entry shared by the uplevel executables.

use crate::config::{self, App, Opts};
use crate::flow::{self, Feature};
use crate::{logx, runner, web};

/// Another instance of this program using the same run directory.
fn rust_instance_running(bin: &str, run_dir: &std::path::Path) -> Option<String> {
    let pid = std::fs::read_to_string(run_dir.join(format!("{}.pid", bin))).ok()?;
    let pid = pid.trim();
    if pid.is_empty() || pid == std::process::id().to_string() {
        return None;
    }
    let cmd = std::fs::read(format!("/proc/{}/cmdline", pid)).ok()?;
    let exe = cmd.split(|b| *b == 0).next().unwrap_or_default();
    // The exact name: the Java native workers are called nso-uplevel49to6x and the like.
    if std::path::Path::new(&*String::from_utf8_lossy(exe)).file_name().is_some_and(|n| n == bin) {
        Some(format!("pid {}", pid))
    } else {
        None
    }
}

/// The whole program: options, one instance per run directory, then a single run or the web.
pub fn main<F: Feature>(app: &'static App) {
    let args: Vec<String> = std::env::args().skip(1).collect();
    let opts = match Opts::parse(app, &args) {
        Ok(o) => o,
        Err(e) => {
            if !e.is_empty() {
                eprintln!("lỗi: {}", e);
            }
            eprint!("{}", config::usage(app));
            std::process::exit(if e.is_empty() { 0 } else { 2 });
        }
    };
    if let Some(w) = rust_instance_running(app.bin, &opts.run_dir) {
        eprintln!("Đang có một {} khác dùng {} ({}). Dừng.", app.bin, opts.run_dir.display(), w);
        std::process::exit(3);
    }
    let Some(spec) = config::server_spec(&opts.root) else {
        eprintln!("không đọc được NSO_SERVER từ môi trường hoặc server.conf");
        std::process::exit(2);
    };
    let Some((host, port, addr)) = config::resolve(&spec) else {
        eprintln!("không phân giải được server {}", spec);
        std::process::exit(2);
    };
    let _ = std::fs::create_dir_all(&opts.run_dir);
    let _ = std::fs::write(opts.run_dir.join(format!("{}.pid", app.bin)), format!("{}\n", std::process::id()));
    let web = opts.web;
    if !web {
        if let Err(e) = std::fs::metadata(&opts.accounts_file) {
            eprintln!("không đọc được {}: {}", opts.accounts_file.display(), e);
            std::process::exit(2);
        }
        println!(
            "{} {} (Rust): server {}:{}, luồng {}, giãn {} ms, chặng={}, phái chung={}, giftcode={}, bán={}, mua={}, nâng cấp={}, proxy={}",
            logx::date_time(),
            app.title,
            host,
            port,
            if opts.workers == 0 { "mỗi account một luồng".to_string() } else { opts.workers.to_string() },
            opts.stagger_ms,
            config::legs_name(opts.legs),
            config::phai_name(opts.phai),
            opts.gift,
            opts.sell,
            opts.buy,
            opts.upgrade,
            opts.use_proxy
        );
    }

    // One OS thread drives every account, the workers and the dashboard: tasks are
    // spawned on a LocalSet, so the thread count never grows with the accounts.
    let rt = tokio::runtime::Builder::new_current_thread().enable_io().enable_time().build().expect("runtime");
    let local = tokio::task::LocalSet::new();
    let ctl = runner::Ctl::new(opts, |c, pos, len| tokio::task::spawn_local(flow::run_account::<F>(c, pos, len)), host, port, addr);
    if web {
        if let Err(e) = local.block_on(&rt, web::serve(ctl)) {
            eprintln!("lỗi web: {}", e);
            std::process::exit(2);
        }
        return;
    }
    let all_done = local.block_on(&rt, runner::run_cli(ctl));
    println!("{} kết thúc: {}", logx::date_time(), if all_done { "tất cả account đã xong" } else { "chưa xong hết" });
    if !all_done {
        std::process::exit(1);
    }
}
