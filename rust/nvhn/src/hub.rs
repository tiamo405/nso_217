//! What each account is doing right now (for the web dashboard) and the daily-task
//! counter of every character, saved between runs.
//!
//! Not in Java: the Java worker forgets the counter on every restart and shows 0
//! until NPC 25 says the day's 20 tasks are used up.
//!
//! The server's own number comes from the character info panel (`svc::view_info`,
//! cmd 93): "Hoàn thành NV mỗi ngày: N/20" is the number of accepts *left* today,
//! so the task in hand is number `20 - N` (checked on the real server: characters on
//! their 15th and 16th task answered 5 and 4). That is what the flow uses. The
//! rules below are the fallback for `--no-view-info` or a server that does not
//! answer: outside that panel the server only states the number when a task is
//! accepted by hand ("Đây là lần nhận nhiệm vụ thứ N…"); the task packet (cmd 96)
//! carries none, and tasks handed out after "Hoàn thành" come without that message.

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

/// Saved per character in `<run-dir>/<username>/nvhn-state.tsv`.
#[derive(Clone, Debug, Default, PartialEq, Eq)]
pub struct CharStat {
    pub name: String,
    pub level: i32,
    pub phai: String,
    /// Game day (`game_day`) the counter belongs to; 0 = nothing known.
    pub day: i64,
    /// Number of the task in hand, 1..=20; 0 = not known.
    pub count: i32,
    /// The count goes back, without a gap, to a number the server itself stated today.
    /// Otherwise it is only a lower bound.
    pub exact: bool,
    /// NPC 25 said today's tasks are used up.
    pub done: bool,
    /// `kill:map:max` of the task the count was saved for, to notice a task the
    /// server handed out while nobody was looking.
    pub sig: String,
    /// Why the character was left (skipped, cave result…).
    pub note: String,
    pub updated: i64,
    /// From the server's character info panel (`game::CharInfo`), as of `info_at`
    /// (0 = never read): "Điểm hoạt động", daily tasks / boss hunts / cave entries left.
    pub activity: i32,
    pub daily_left: i32,
    pub boss_left: i32,
    pub cave_left: i32,
    pub info_at: i64,
    /// Game day the daily check-in ("Điểm Danh") was last found done; 0 = never.
    pub checkin_day: i64,
    /// "Không nhận kinh nghiệm" as the server last reported it (`noexp.rs`): `on`, `off`,
    /// `na` (the server never answered the Tajima toggle: no such feature), `err`
    /// (could not reach Tajima / no answer this time); empty = never checked.
    pub noexp: String,
    /// When `noexp` was read (epoch seconds).
    pub noexp_at: i64,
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
    pub chars: Vec<CharStat>,
    /// Character being played, as an index into `chars`.
    pub cur: Option<usize>,
    pub level: i32,
    pub map_id: i32,
    pub map_name: String,
    pub state: String,
    pub progress: Option<(i32, i32)>,
    pub hp: i32,
    pub max_hp: i32,
    pub yen: i32,
    pub xu: i32,
    pub luong: i32,
    pub last_event: String,
    pub last_event_at: i64,
    /// Last time anything was heard from this account's session.
    pub seen_at: i64,
    pub started_at: i64,
    pub ended_at: i64,
    /// Tasks the server handed out during this run.
    pub tasks_run: u32,
    pub disconnects: u32,
    /// Last time the character visibly got anywhere (task count, kills, map, state).
    pub progress_at: i64,
    /// Gift code step: `code: trạng thái` (empty = never run), and a warning the
    /// operator must act on (full bag, failed code…).
    pub gift: String,
    pub warn: String,
    /// Farming after the daily tasks (`farm.rs`): `vdmq` / `nlsk`, empty = not farming.
    pub farm: String,
    /// Farm items in the bag: (item id, now, when the farm started).
    pub farm_items: Vec<(i32, i32, i32)>,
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
        chars: Vec::new(),
        cur: None,
        level: 0,
        map_id: -1,
        map_name: String::new(),
        state: String::new(),
        progress: None,
        hp: 0,
        max_hp: 0,
        yen: 0,
        xu: 0,
        luong: 0,
        last_event: String::new(),
        last_event_at: 0,
        seen_at: 0,
        started_at: 0,
        ended_at: 0,
        tasks_run: 0,
        disconnects: 0,
        progress_at: 0,
        gift: String::new(),
        warn: String::new(),
        farm: String::new(),
        farm_items: Vec::new(),
        rev: next_rev(),
    }))
}

pub fn epoch() -> i64 {
    std::time::SystemTime::now().duration_since(std::time::UNIX_EPOCH).map(|d| d.as_secs() as i64).unwrap_or(0)
}

/// The game's day number. The server is Vietnamese and its daily counters turned
/// over between two of our runs either side of midnight GMT+7, so the day is taken
/// in GMT+7 whatever the machine's own time zone is. (Inferred, not stated by the
/// server: a wrong boundary only costs an inexact counter, never a wrong packet.)
pub fn game_day_of(epoch_secs: i64) -> i64 {
    (epoch_secs + 7 * 3600).div_euclid(86_400)
}
pub fn game_day() -> i64 {
    game_day_of(epoch())
}

fn clean(s: &str) -> String {
    s.replace(['\t', '\r', '\n'], " ")
}

pub fn encode_chars(chars: &[CharStat]) -> String {
    let mut out = String::from("# name\tlevel\tphai\tday\tcount\texact\tdone\tsig\tupdated\tnote\tactivity\tdaily_left\tboss_left\tcave_left\tinfo_at\tcheckin_day\tnoexp\tnoexp_at\n");
    for c in chars {
        out.push_str(&format!(
            "{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\t{}\n",
            clean(&c.name),
            c.level,
            clean(&c.phai),
            c.day,
            c.count,
            u8::from(c.exact),
            u8::from(c.done),
            clean(&c.sig),
            c.updated,
            clean(&c.note),
            c.activity,
            c.daily_left,
            c.boss_left,
            c.cave_left,
            c.info_at,
            c.checkin_day,
            clean(&c.noexp),
            c.noexp_at
        ));
    }
    out
}

pub fn decode_chars(content: &str) -> Vec<CharStat> {
    let mut out = Vec::new();
    for line in content.lines() {
        if line.starts_with('#') || line.trim().is_empty() {
            continue;
        }
        let f: Vec<&str> = line.split('\t').collect();
        if f.len() < 9 || f[0].is_empty() {
            continue;
        }
        out.push(CharStat {
            name: f[0].to_string(),
            level: f[1].parse().unwrap_or(0),
            phai: f[2].to_string(),
            day: f[3].parse().unwrap_or(0),
            count: f[4].parse::<i32>().unwrap_or(0).clamp(0, 20),
            exact: f[5] == "1",
            done: f[6] == "1",
            sig: f[7].to_string(),
            updated: f[8].parse().unwrap_or(0),
            note: f.get(9).unwrap_or(&"").to_string(),
            // Files written before these columns existed simply lack them.
            activity: f.get(10).and_then(|v| v.parse().ok()).unwrap_or(0),
            daily_left: f.get(11).and_then(|v| v.parse().ok()).unwrap_or(0),
            boss_left: f.get(12).and_then(|v| v.parse().ok()).unwrap_or(0),
            cave_left: f.get(13).and_then(|v| v.parse().ok()).unwrap_or(0),
            info_at: f.get(14).and_then(|v| v.parse().ok()).unwrap_or(0),
            checkin_day: f.get(15).and_then(|v| v.parse().ok()).unwrap_or(0),
            noexp: f.get(16).unwrap_or(&"").to_string(),
            noexp_at: f.get(17).and_then(|v| v.parse().ok()).unwrap_or(0),
        });
    }
    out
}

/// Gift code progress of one account, saved in `<run-dir>/<username>/giftcode.tsv`.
#[derive(Clone, Debug, Default, PartialEq, Eq)]
pub struct GiftState {
    pub code: String,
    /// `used` (code accepted, mail not claimed yet), `done`, `bagfull`,
    /// `failed` (code refused), `retry` (not entered yet, try again next login).
    pub status: String,
    /// Game day of the last attempt.
    pub day: i64,
    pub msg: String,
}

impl GiftState {
    /// Web text: `(gift, warn)`.
    pub fn web(&self) -> (String, String) {
        if self.code.is_empty() {
            return (String::new(), String::new());
        }
        let label = match self.status.as_str() {
            "done" => "đã nhận",
            "used" => "đã nhập mã, chưa lấy thư",
            "bagfull" => "rương đầy, thư còn trong hộp thư",
            "failed" => "lỗi",
            "retry" => "chưa nhập được, sẽ thử lại",
            other => other,
        };
        let gift = format!("{}: {}", self.code, label);
        let warn = match self.status.as_str() {
            "bagfull" => format!("Giftcode {}: hành trang đầy, chưa lấy được quà trong thư. Dọn hành trang rồi chạy lại.", self.code),
            "failed" | "retry" | "used" if !self.msg.is_empty() => format!("Giftcode {}: {}", self.code, self.msg),
            _ => String::new(),
        };
        (gift, warn)
    }
}

pub fn load_gift(dir: &Path) -> GiftState {
    let Ok(c) = std::fs::read_to_string(dir.join("giftcode.tsv")) else { return GiftState::default() };
    let Some(line) = c.lines().find(|l| !l.starts_with('#') && !l.trim().is_empty()) else { return GiftState::default() };
    let f: Vec<&str> = line.split('\t').collect();
    GiftState {
        code: f.first().unwrap_or(&"").to_string(),
        status: f.get(1).unwrap_or(&"").to_string(),
        day: f.get(2).and_then(|v| v.parse().ok()).unwrap_or(0),
        msg: f.get(3).unwrap_or(&"").to_string(),
    }
}

pub fn save_gift(dir: &Path, g: &GiftState) {
    let body = format!("# code\tstatus\tday\tmsg\n{}\t{}\t{}\t{}\n", clean(&g.code), clean(&g.status), g.day, clean(&g.msg));
    let _ = std::fs::create_dir_all(dir);
    let tmp = dir.join("giftcode.tsv.tmp");
    if std::fs::write(&tmp, body).is_ok() {
        let _ = std::fs::rename(&tmp, dir.join("giftcode.tsv"));
    }
}

pub fn load_chars(dir: &Path) -> Vec<CharStat> {
    std::fs::read_to_string(dir.join("nvhn-state.tsv")).map(|c| decode_chars(&c)).unwrap_or_default()
}

pub fn save_chars(dir: &Path, chars: &[CharStat]) {
    // Write-then-rename, so a kill in the middle never leaves half a file.
    let tmp = dir.join("nvhn-state.tsv.tmp");
    if std::fs::write(&tmp, encode_chars(chars)).is_ok() {
        let _ = std::fs::rename(&tmp, dir.join("nvhn-state.tsv"));
    }
}

/// What a character's counter should start at when it is picked up again.
///
/// `saved`: the character's saved record, `today`: the game day, `task_sig`: the
/// task the server just sent for it (`None` = no task in hand).
/// Returns `(count, exact)`; `(0, false)` = start from nothing, as Java does.
pub fn restore_count(saved: &CharStat, today: i64, task_sig: Option<&str>) -> (i32, bool) {
    // No task in hand: the next accept makes the server state the number itself.
    let Some(sig) = task_sig else { return (0, false) };
    if saved.day != today || saved.done || !(1..=20).contains(&saved.count) {
        // A task carried over from an earlier day, or nothing saved: not known.
        return (0, false);
    }
    if saved.sig == sig {
        (saved.count, saved.exact)
    } else {
        // The saved task was handed in and the server gave the next one before the
        // run stopped (or someone played in between): at least one more.
        ((saved.count + 1).min(20), false)
    }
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
    }

    #[test]
    fn state_file_round_trip() {
        let chars = vec![
            CharStat {
                name: "aa".into(),
                level: 39,
                phai: "Ninja kiếm".into(),
                day: 20800,
                count: 13,
                exact: true,
                done: false,
                sig: "32:34:37".into(),
                note: String::new(),
                updated: 1_797_000_000,
                activity: 24,
                daily_left: 7,
                boss_left: 2,
                cave_left: 1,
                info_at: 1_797_000_001,
                checkin_day: 20800,
                noexp: "on".into(),
                noexp_at: 1_797_000_002,
            },
            CharStat { name: "bb".into(), level: 20, phai: "Ninja đao".into(), note: "level=20 < 30,\tbỏ qua".into(), ..Default::default() },
        ];
        let back = decode_chars(&encode_chars(&chars));
        assert_eq!(back[0], chars[0]);
        assert_eq!(back[1].note, "level=20 < 30, bỏ qua");
        assert_eq!(back.len(), 2);
        assert!(decode_chars("rác\n\n# x\n").is_empty());
        // The older ten-column file still loads.
        let old = decode_chars("aa\t39\tNinja kiếm\t20800\t13\t1\t0\t32:34:37\t1797000000\tghi chú\n");
        assert_eq!((old[0].count, old[0].note.as_str(), old[0].info_at), (13, "ghi chú", 0));
    }

    #[test]
    fn counter_restore_rules() {
        let s = CharStat { day: 100, count: 13, exact: true, sig: "32:34:37".into(), ..Default::default() };
        // Same day, same task still in hand: the saved number, still exact.
        assert_eq!(restore_count(&s, 100, Some("32:34:37")), (13, true));
        // Same day, a different task in hand: the server moved on once unseen.
        assert_eq!(restore_count(&s, 100, Some("40:35:21")), (14, false));
        // No task in hand: the server will state the number on accept.
        assert_eq!(restore_count(&s, 100, None), (0, false));
        // Saved on an earlier day: unknown.
        assert_eq!(restore_count(&s, 101, Some("32:34:37")), (0, false));
        // Marked finished yet a task is in hand: the record is stale.
        assert_eq!(restore_count(&CharStat { done: true, ..s.clone() }, 100, Some("32:34:37")), (0, false));
        assert_eq!(restore_count(&CharStat::default(), 100, Some("1:2:3")), (0, false));
        assert_eq!(restore_count(&CharStat { count: 20, ..s }, 100, Some("x")), (20, false));
    }
}
