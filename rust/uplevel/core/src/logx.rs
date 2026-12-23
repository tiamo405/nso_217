//! Per-account log file with the Java worker's line format (`HH:mm:ss text`),
//! so `web_control`, `status_workers_json.py` and `supervise-workers.sh` can read it.

use std::fs::{File, OpenOptions};
use std::io::Write;
use std::path::{Path, PathBuf};

pub fn local_hms() -> (i32, i32, i32, i32, i32, i32) {
    unsafe {
        let t = libc::time(std::ptr::null_mut());
        let mut tm: libc::tm = std::mem::zeroed();
        #[cfg(unix)]
        libc::localtime_r(&t, &mut tm);
        #[cfg(windows)]
        libc::localtime_s(&mut tm, &t);
        (tm.tm_year + 1900, tm.tm_mon + 1, tm.tm_mday, tm.tm_hour, tm.tm_min, tm.tm_sec)
    }
}

pub fn now_secs() -> i32 {
    unsafe { libc::time(std::ptr::null_mut()) as i32 }
}

pub fn date_time() -> String {
    let (y, mo, d, h, mi, s) = local_hms();
    format!("{:04}-{:02}-{:02} {:02}:{:02}:{:02}", y, mo, d, h, mi, s)
}

pub struct Logger {
    file: Option<File>,
    pub dir: PathBuf,
    /// Mirror lines to the process stdout with this prefix.
    echo: Option<String>,
    /// Where the dashboard's "last event" comes from.
    pub stat: Option<crate::hub::Stat>,
}

/// Lines that say nothing about what the character is doing.
fn is_noise(text: &str) -> bool {
    ["UPLEVEL STATE", "UPLEVEL STATUS", "TRACE ", "RUST STATS", "AUTO LOGIN TRACE", "GET ", "AUTO NVHN: server="].iter().any(|p| text.starts_with(p))
}

impl Logger {
    pub fn open(dir: &Path, echo: Option<String>) -> Logger {
        let _ = std::fs::create_dir_all(dir);
        let file = OpenOptions::new().create(true).append(true).open(dir.join("stdout.log")).ok();
        let mut l = Logger { file, dir: dir.to_path_buf(), echo, stat: None };
        l.raw(&format!("\n===== START RUST {} =====", date_time()));
        l
    }

    fn raw(&mut self, line: &str) {
        if let Some(f) = self.file.as_mut() {
            let _ = f.write_all(line.as_bytes());
            let _ = f.write_all(b"\n");
        }
    }

    pub fn line(&mut self, text: &str) {
        let (_, _, _, h, m, s) = local_hms();
        let l = format!("{:02}:{:02}:{:02} {}", h, m, s, text);
        self.raw(&l);
        if let Some(st) = &self.stat {
            if !is_noise(text) {
                let mut st = st.lock().unwrap();
                st.last_event = text.chars().take(240).collect();
                st.last_event_at = crate::hub::epoch();
                st.rev = crate::hub::next_rev();
            }
        }
        if let Some(p) = &self.echo {
            println!("[{}] {}", p, l);
        }
    }
}

#[macro_export]
macro_rules! lg {
    ($log:expr, $($arg:tt)*) => {
        $log.line(&format!($($arg)*))
    };
}
