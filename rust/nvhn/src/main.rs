//! NVHN runner: one process, one async task per account, shared immutable data.

mod auto;
mod config;
mod data;
#[cfg(test)]
mod e2e;
mod extras;
mod fake;
mod flow;
mod game;
mod hub;
mod logx;
mod net;
mod proto;
mod proxy;
mod route;
mod runner;
mod svc;
mod tilemap;
mod web;

use config::Opts;

/// Another instance of this program using the same run directory.
fn rust_instance_running(run_dir: &std::path::Path) -> Option<String> {
    let pid = std::fs::read_to_string(run_dir.join("nso-nvhn.pid")).ok()?;
    let pid = pid.trim();
    if pid.is_empty() || pid == std::process::id().to_string() {
        return None;
    }
    let cmd = std::fs::read(format!("/proc/{}/cmdline", pid)).ok()?;
    let cmd = String::from_utf8_lossy(&cmd).replace('\0', " ");
    if cmd.contains("nso-nvhn") {
        Some(format!("pid {}", pid))
    } else {
        None
    }
}

fn main() {
    let args: Vec<String> = std::env::args().skip(1).collect();
    if args.iter().any(|a| a == "--fake-server") {
        // Test tool: scripted local server (see fake.rs). Never touches the real server.
        if let Err(e) = fake::run_cli(&args) {
            eprintln!("lỗi: {}", e);
            std::process::exit(2);
        }
        return;
    }
    let opts = match Opts::parse(&args) {
        Ok(o) => o,
        Err(e) => {
            if !e.is_empty() {
                eprintln!("lỗi: {}", e);
            }
            eprint!("{}", config::USAGE);
            std::process::exit(if e.is_empty() { 0 } else { 2 });
        }
    };
    if let Some(w) = runner::java_worker_running() {
        eprintln!("Đang có worker Java/native chạy ({}). Không chạy song song trên cùng account; dừng.", w);
        std::process::exit(3);
    }
    if let Some(w) = rust_instance_running(&opts.run_dir) {
        eprintln!("Đang có một nso-nvhn khác dùng {} ({}). Dừng.", opts.run_dir.display(), w);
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
    let _ = std::fs::write(opts.run_dir.join("nso-nvhn.pid"), format!("{}\n", std::process::id()));
    let web = opts.web;
    if !web {
        if let Err(e) = std::fs::metadata(&opts.accounts_file) {
            eprintln!("không đọc được {}: {}", opts.accounts_file.display(), e);
            std::process::exit(2);
        }
        println!(
            "{} NSO NVHN (Rust): server {}:{}, luồng {}, giãn {} ms, xóa đồ={}, mua mũ={}, proxy={}",
            logx::date_time(),
            host,
            port,
            if opts.max_concurrent == 0 { "mỗi account một luồng".to_string() } else { opts.max_concurrent.to_string() },
            opts.stagger_ms,
            opts.delete_items,
            opts.buy_hat,
            opts.use_proxy
        );
    }

    // One OS thread drives every account, the workers and the dashboard: tasks are
    // spawned on a LocalSet, so the thread count never grows with the accounts.
    let rt = tokio::runtime::Builder::new_current_thread().enable_io().enable_time().build().expect("runtime");
    let local = tokio::task::LocalSet::new();
    let ctl = runner::Ctl::new(opts, host, port, addr);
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
