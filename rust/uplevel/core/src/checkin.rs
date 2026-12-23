//! Daily check-in ("Điểm danh", `--checkin`): not in the Java bot. Same steps as `rust/nvhn`
//! (`extras.rs`), whose packets come from `hoatdong.py`: open the activity panel (cmd -46), find the
//! attendance calendar under "Hàng ngày", claim every day the server allows, read it again.

use crate::auto::{Client, Res};
use crate::hub;
use crate::proto::Rd;
use crate::svc;
use crate::text::{fold, has};

const ATTENDANCE: i32 = 4;
/// Between two looks: a run past midnight, or after a failure.
const AGAIN: u64 = 30 * 60_000;

#[derive(Debug, PartialEq)]
struct Tab {
    group: String,
    id: i32,
    name: String,
    content: i32,
}

/// Action 0: the panel's tabs.
fn parse_tabs(p: &[u8]) -> Option<Vec<Tab>> {
    let mut r = Rd::new(p);
    if r.u8().ok()? != 0 {
        return None;
    }
    let mut v = Vec::new();
    for _ in 0..r.u8().ok()? {
        r.i32().ok()?;
        let group = r.utf().ok()?;
        for _ in 0..r.u8().ok()? {
            let (id, name, content) = (r.i32().ok()?, r.utf().ok()?, r.i32().ok()?);
            r.bool().ok()?;
            v.push(Tab { group: group.clone(), id, name, content });
        }
    }
    Some(v)
}

/// Action 1 with a calendar: activity id, then day and state (1 = can be claimed, 2 = claimed).
fn parse_days(p: &[u8]) -> Option<(i32, Vec<(i8, u8)>)> {
    let mut r = Rd::new(p);
    if r.u8().ok()? != 1 {
        return None;
    }
    let activity = r.i32().ok()?;
    r.utf().ok()?;
    if r.i32().ok()? != ATTENDANCE {
        return None;
    }
    let mut days = Vec::new();
    for _ in 0..r.i8().ok()?.max(0) {
        let day = r.i8().ok()?;
        r.skip(1 + 4 + 4).ok()?; // reward type, value, item
        days.push((day, r.u8().ok()?));
    }
    Some((activity, days))
}

fn bag_full(text: &str) -> bool {
    ["hành trang không đủ chỗ", "hành trang đầy", "không đủ chỗ trong hành trang"].iter().any(|k| has(text, k))
}

impl Client {
    /// Send an activity request; its answer, or what the server said instead.
    async fn activity(&mut self, action: i32, args: &[i32], ms: u64) -> Res<Result<Vec<u8>, String>> {
        self.g.acts.clear();
        let mut mark = self.g.msg_mark();
        let from = mark;
        svc::activity(&mut self.out, action, args);
        let mine = move |p: &Vec<u8>| p.first() == Some(&(action as u8));
        self.poll_until(ms, |c| c.g.acts.iter().any(mine) || c.g.msg_mark() != from).await?;
        Ok(match self.g.acts.iter().position(mine) {
            Some(i) => Ok(self.g.acts.remove(i)),
            None => Err(self.g.msgs_since(&mut mark).pop().unwrap_or("không trả lời".into())),
        })
    }

    /// Once per character and game day; cheap to call at every step.
    pub async fn checkin(&mut self) -> Res<()> {
        if !self.sh.opts.checkin || self.g.hp <= 0 || self.now() < self.checkin_at {
            return Ok(());
        }
        self.checkin_at = self.now() + AGAIN;
        let (today, name) = (hub::game_day(), self.g.name.clone());
        if self.stat.lock().unwrap().chars.iter().any(|c| c.name == name && c.checkin_day == today) {
            return Ok(());
        }
        if self.claim_days().await? {
            let dir = self.log.dir.clone();
            self.stat_edit(|st| {
                if let Some(c) = st.chars.iter_mut().find(|c| c.name == name) {
                    c.checkin_day = today;
                    hub::save_chars(&dir, &st.chars);
                }
            });
        }
        self.g.acts.clear();
        Ok(())
    }

    /// True = nothing more to do today.
    async fn claim_days(&mut self) -> Res<bool> {
        let tabs = match self.activity(0, &[], 12_000).await? {
            Ok(p) => parse_tabs(&p).unwrap_or_default(),
            Err(e) => {
                lg!(self.log, "RUST ĐIỂM DANH: không mở được Hoạt Động, server: [{}]", e);
                return Ok(false);
            }
        };
        let Some(tab) = tabs.iter().find(|t| t.content == ATTENDANCE && fold(&t.group) == "hang ngay") else {
            lg!(self.log, "RUST ĐIỂM DANH: không thấy mục Điểm Danh, server trả: {:?}", tabs);
            return Ok(false);
        };
        let read = |r: Result<Vec<u8>, String>| r.ok().and_then(|p| parse_days(&p));
        let Some((activity, days)) = read(self.activity(1, &[tab.id], 12_000).await?) else {
            lg!(self.log, "RUST ĐIỂM DANH: không đọc được lịch {}", tab.name);
            return Ok(false);
        };
        let open: Vec<i8> = days.iter().filter(|d| d.1 == 1).map(|d| d.0).collect();
        lg!(self.log, "RUST ĐIỂM DANH: {} nhận được={:?}", self.g.name, open);
        if open.is_empty() {
            return Ok(true);
        }
        for day in &open {
            if let Err(e) = self.activity(3, &[activity, *day as i32], 5000).await? {
                lg!(self.log, "RUST ĐIỂM DANH: ngày {}: server: [{}]", day, e);
                if bag_full(&e) {
                    break;
                }
            }
            self.sleep(300).await?;
        }
        // Only the calendar read again says whether it worked.
        let after = read(self.activity(1, &[tab.id], 12_000).await?).map(|a| a.1).unwrap_or_default();
        let left: Vec<i8> = open.into_iter().filter(|t| !after.contains(&(*t, 2))).collect();
        if left.is_empty() {
            lg!(self.log, "RUST ĐIỂM DANH: {} đã nhận xong", self.g.name);
        } else {
            lg!(self.log, "RUST ĐIỂM DANH: {} chưa nhận được ngày {:?}, 30 phút sau thử lại", self.g.name, left);
        }
        Ok(left.is_empty())
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::proto::Out;

    #[test]
    fn panel_and_calendar() {
        let mut o = Out::default();
        o.begin(-46).byte(0).byte(1).int(1).utf("Hàng ngày").byte(1);
        o.int(11).utf("Điểm danh").int(4).bool(true).end();
        let t = parse_tabs(&o.b[3..]).unwrap();
        assert_eq!(t, vec![Tab { group: "Hàng ngày".into(), id: 11, name: "Điểm danh".into(), content: 4 }]);
        let mut o = Out::default();
        o.begin(-46).byte(1).int(11).utf("Điểm danh").int(4).byte(2);
        o.byte(1).byte(0).int(100).int(0).byte(2);
        o.byte(2).byte(1).int(0).int(12).byte(1).end();
        assert_eq!(parse_days(&o.b[3..]), Some((11, vec![(1, 2), (2, 1)])));
        // Cut short: no answer rather than half a one.
        assert_eq!(parse_days(&o.b[3..o.b.len() - 1]), None);
        assert!(bag_full("Hành trang không đủ chỗ trống"));
    }
}
