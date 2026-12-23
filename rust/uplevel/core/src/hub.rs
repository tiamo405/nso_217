//! What each account is doing right now, for the dashboard (`UplevelStatus.java`), and the
//! characters of each account with their level, saved between runs.

use std::path::Path;
use std::sync::{Arc, Mutex};

pub type Stat = Arc<Mutex<AcctStat>>;

#[derive(Clone, Copy, PartialEq, Eq, Debug)]
pub enum Phase {
    /// Not part of the current run.
    Idle,
    /// Waiting for its worker ("luồng") to reach it.
    Queued,
    Connecting,
    Running,
    /// Lost the connection, logging in again.
    Reconnecting,
    Done,
    /// Gave up (login failed three times, `--stop-after`, task crashed).
    Failed,
    /// Stopped by the operator.
    Stopped,
}

impl Phase {
    pub fn key(self) -> &'static str {
        match self {
            Phase::Idle => "idle",
            Phase::Queued => "queued",
            Phase::Connecting => "connecting",
            Phase::Running => "running",
            Phase::Reconnecting => "reconnecting",
            Phase::Done => "done",
            Phase::Failed => "failed",
            Phase::Stopped => "stopped",
        }
    }
    pub fn active(self) -> bool {
        matches!(self, Phase::Connecting | Phase::Running | Phase::Reconnecting)
    }
}

/// Saved per character in `<run-dir>/<username>/uplevel-state.tsv`.
#[derive(Clone, Debug, Default, PartialEq, Eq)]
pub struct CharStat {
    pub name: String,
    pub level: i32,
    pub phai: String,
    /// Main task (`ctaskId`), -1 = never seen in game.
    pub task: i32,
    /// This program has nothing left to do for the character.
    pub done: bool,
    /// Why the character was left.
    pub note: String,
    pub updated: i64,
    /// Game day the check-in was last found done; 0 = never.
    pub checkin_day: i64,
}

pub struct AcctStat {
    pub username: String,
    pub phase: Phase,
    /// Worker ("luồng") number, from 1; position inside it, from 1; its size.
    pub lane: usize,
    pub lane_pos: usize,
    pub lane_len: usize,
    /// `host:port:user:***`, or empty for the machine's own network.
    pub proxy: String,
    /// Class this account takes at task 9 (1..=6).
    pub phai: i32,
    /// Parts of the road this account plays (`config::LEGS` bits), and whether they are its own
    /// choice. Read by the bot at every step, so a tick on the dashboard counts at once.
    pub legs: u8,
    pub own_legs: bool,
    pub chars: Vec<CharStat>,
    /// Character being played, as an index into `chars`.
    pub cur: Option<usize>,
    pub level: i32,
    pub exp: i64,
    pub exp_need: i64,
    pub map_id: i32,
    pub map_name: String,
    pub zone: i32,
    /// Main task: id, step, name of the step, progress.
    pub task: i32,
    pub step: i32,
    pub objective: String,
    pub progress: Option<(i32, i32)>,
    /// Part of the program at work (`as20`, `as35`).
    pub stage: String,
    pub hp: i32,
    pub max_hp: i32,
    pub bag_free: i32,
    pub bag_total: i32,
    pub yen: i32,
    pub xu: i32,
    pub luong: i32,
    pub last_event: String,
    pub last_event_at: i64,
    /// Last time anything was heard from this account's session.
    pub seen_at: i64,
    pub started_at: i64,
    pub ended_at: i64,
    pub disconnects: u32,
    /// Failed logins in a row, and what the server said.
    pub login_fails: u32,
    pub login_error: String,
    /// Last change of character, level, task, map or exp.
    pub progress_at: i64,
    /// Bumped on every change, so the dashboard only fetches what moved.
    pub rev: u64,
}

static REV: std::sync::atomic::AtomicU64 = std::sync::atomic::AtomicU64::new(1);
pub fn next_rev() -> u64 {
    REV.fetch_add(1, std::sync::atomic::Ordering::Relaxed) + 1
}
pub fn cur_rev() -> u64 {
    REV.load(std::sync::atomic::Ordering::Relaxed)
}

pub fn new_stat(username: &str) -> Stat {
    Arc::new(Mutex::new(AcctStat {
        username: username.to_string(),
        phase: Phase::Idle,
        lane: 0,
        lane_pos: 0,
        lane_len: 0,
        proxy: String::new(),
        phai: 0,
        legs: 0,
        own_legs: false,
        chars: Vec::new(),
        cur: None,
        level: 0,
        exp: 0,
        exp_need: 0,
        map_id: -1,
        map_name: String::new(),
        zone: 0,
        task: -1,
        step: 0,
        objective: String::new(),
        progress: None,
        stage: String::new(),
        hp: 0,
        max_hp: 0,
        bag_free: 0,
        bag_total: 0,
        yen: 0,
        xu: 0,
        luong: 0,
        last_event: String::new(),
        last_event_at: 0,
        seen_at: 0,
        started_at: 0,
        ended_at: 0,
        disconnects: 0,
        login_fails: 0,
        login_error: String::new(),
        progress_at: 0,
        rev: next_rev(),
    }))
}

pub fn epoch() -> i64 {
    std::time::SystemTime::now().duration_since(std::time::UNIX_EPOCH).map(|d| d.as_secs() as i64).unwrap_or(0)
}

/// Day number in GMT+7, the dashboard's schedule clock.
pub fn game_day_of(epoch_secs: i64) -> i64 {
    (epoch_secs + 7 * 3600).div_euclid(86_400)
}

/// 18:00 to 06:00 GMT+7, when the server halves what characters without Lãnh dược do.
pub fn cold_night(epoch_secs: i64) -> bool {
    let h = (epoch_secs + 7 * 3600).rem_euclid(86_400) / 3600;
    !(6..18).contains(&h)
}

pub fn game_day() -> i64 {
    game_day_of(epoch())
}

fn clean(s: &str) -> String {
    s.replace(['\t', '\r', '\n'], " ")
}

pub fn encode_chars(chars: &[CharStat]) -> String {
    let mut out = String::from("# name\tlevel\tphai\ttask\tdone\tupdated\tnote\tcheckin_day\n");
    for c in chars {
        out.push_str(&format!(
            "{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\n",
            clean(&c.name),
            c.level,
            clean(&c.phai),
            c.task,
            u8::from(c.done),
            c.updated,
            clean(&c.note),
            c.checkin_day
        ));
    }
    out
}

pub fn decode_chars(content: &str) -> Vec<CharStat> {
    let mut out = Vec::new();
    for line in content.lines() {
        let f: Vec<&str> = line.split('\t').collect();
        if line.starts_with('#') || f.len() < 7 || f[0].is_empty() {
            continue;
        }
        out.push(CharStat {
            name: f[0].to_string(),
            level: f[1].parse().unwrap_or(0),
            phai: f[2].to_string(),
            task: f[3].parse().unwrap_or(-1),
            done: f[4] == "1",
            updated: f[5].parse().unwrap_or(0),
            note: f[6].to_string(),
            checkin_day: f.get(7).and_then(|v| v.parse().ok()).unwrap_or(0),
        });
    }
    out
}

pub fn load_chars(dir: &Path) -> Vec<CharStat> {
    std::fs::read_to_string(dir.join("uplevel-state.tsv")).map(|c| decode_chars(&c)).unwrap_or_default()
}

pub fn save_chars(dir: &Path, chars: &[CharStat]) {
    // Write-then-rename, so a kill in the middle never leaves half a file.
    let tmp = dir.join("uplevel-state.tsv.tmp");
    if std::fs::write(&tmp, encode_chars(chars)).is_ok() {
        let _ = std::fs::rename(&tmp, dir.join("uplevel-state.tsv"));
    }
}

/// `worker.done`: the account is finished for these parts of the road.
pub fn mark_done(dir: &Path, legs: u8) -> std::io::Result<()> {
    std::fs::write(dir.join("worker.done"), format!("completed legs={}\n", legs))
}

/// The marker covers every part in `legs`.
pub fn is_done(dir: &Path, legs: u8) -> bool {
    let text = std::fs::read_to_string(dir.join("worker.done")).unwrap_or_default();
    let done: u8 = text.trim().strip_prefix("completed legs=").and_then(|v| v.parse().ok()).unwrap_or(0);
    legs != 0 && done & legs == legs
}

/// Parts of the road ticked per account, `<run-dir>/legs.txt`: `username<TAB>1to35,35to49`.
pub fn load_legs(run_dir: &Path) -> std::collections::HashMap<String, u8> {
    let text = std::fs::read_to_string(run_dir.join("legs.txt")).unwrap_or_default();
    text.lines().filter_map(|l| l.split_once('\t')).filter_map(|(u, v)| Some((u.to_string(), crate::config::parse_legs(v)?))).collect()
}

pub fn save_legs(run_dir: &Path, legs: &std::collections::HashMap<String, u8>) -> std::io::Result<()> {
    let mut lines: Vec<String> = legs.iter().map(|(u, v)| format!("{}\t{}\n", clean(u), crate::config::legs_key(*v))).collect();
    lines.sort();
    std::fs::create_dir_all(run_dir)?;
    let tmp = run_dir.join("legs.txt.tmp");
    std::fs::write(&tmp, lines.concat())?;
    std::fs::rename(&tmp, run_dir.join("legs.txt"))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn game_day_is_gmt7() {
        // 2026-12-12 16:59:59 UTC = 23:59:59 GMT+7; one second later is the next day.
        let t = 1_797_094_799;
        assert_eq!(game_day_of(t) + 1, game_day_of(t + 1));
        assert_eq!(game_day_of(t - 86_399), game_day_of(t));
        let h = |h: i64| cold_night(t + 1 + h * 3600);
        assert!(h(0) && h(5) && cold_night(t + 6 * 3600) && !h(6) && !h(17) && h(18) && h(23));
    }

    #[test]
    fn done_marker_and_legs_file() {
        let d = std::env::temp_dir().join(format!("nso-upl-legs-{}", std::process::id()));
        std::fs::create_dir_all(&d).unwrap();
        assert!(!is_done(&d, 1));
        mark_done(&d, 1).unwrap();
        // Ticking the next part makes the account unfinished again; unticking the first does not.
        assert!(is_done(&d, 1) && !is_done(&d, 3) && !is_done(&d, 2));
        mark_done(&d, 3).unwrap();
        assert!(is_done(&d, 1) && is_done(&d, 2) && is_done(&d, 3));
        let m = std::collections::HashMap::from([("a b".to_string(), 3u8), ("c".to_string(), 2)]);
        save_legs(&d, &m).unwrap();
        assert_eq!(load_legs(&d), m);
        let _ = std::fs::remove_dir_all(&d);
    }

    #[test]
    fn state_file_round_trip() {
        let mut chars = vec![
            CharStat { name: "aa".into(), level: 26, phai: "Ninja kiếm".into(), task: 18, updated: 5, ..Default::default() },
            CharStat { name: "bb".into(), task: -1, done: true, note: "x\ty".into(), ..Default::default() },
        ];
        let back = decode_chars(&encode_chars(&chars));
        chars[1].note = "x y".into();
        assert_eq!(back, chars);
        assert!(decode_chars("rác\n\n# x\n").is_empty());
    }
}
