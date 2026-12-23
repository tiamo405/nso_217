//! Task 30, "Tuần hoàn": ten daily tasks and one Tà Thú, both from Rikudou (NPC 25) of the school
//! (`TaskSoba45.java`, `Uplevel49Session.java`, `AutoNvhn.java`, `TaThu.java`). The Java client
//! lends the wheel to those two autos; here each is a branch of the step. Both have a daily limit:
//! the character is then left for tomorrow, the server keeps the progress.

use core_::auto::{Client, Res};
use core_::game::{MainTask, TaskOrder, SIG_TASK};
use core_::quest::school_map;
use core_::route::is_truong;
use core_::svc;
use core_::text::{fold, has};

const RIKUDOU: i32 = 25;

#[derive(Default)]
pub struct Daily {
    /// Step last announced in the log.
    said: i32,
    /// Daily task in hand; still readable by its uid once the server dropped it.
    order: Option<TaskOrder>,
    started: bool,
    /// The server asked us to take the task again; once is an accident.
    retaken: bool,
    /// Tà Thú: asked for, handed in, not before; the order being hunted; failed tries for a zone.
    receives: u32,
    returns: u32,
    next: u64,
    hunting: u32,
    zone_fails: u32,
    checked: u64,
}

#[derive(PartialEq, Debug)]
enum Kind {
    Daily,
    Boss,
}

/// The step's own name says which it is; else the order they were asked in.
fn kind(m: &MainTask) -> Kind {
    let name = fold(m.subs.get(m.index.max(0) as usize).map(|s| s.as_str()).unwrap_or(""));
    if name.contains("ta thu") {
        Kind::Boss
    } else if ["moi ngay", "hang ngay", "nvhn"].iter().any(|k| name.contains(k)) || m.index == 1 {
        Kind::Daily
    } else {
        Kind::Boss
    }
}

/// `isNoRunsMessage`
fn no_runs(s: &str) -> bool {
    has(s, "tà thú") && ["hết", "ngày hôm sau", "không thể", "tối đa"].iter().any(|k| has(s, k))
}

impl Daily {
    pub async fn step(&mut self, c: &mut Client, m: &MainTask) -> Res<()> {
        let k = kind(m);
        if self.said != m.index {
            self.said = m.index;
            lg!(c.log, "UPLEVEL49 S45 BƯỚC {} -> {:?} tiến độ {}/{}", m.index, k, m.count, m.max());
        }
        match k {
            Kind::Daily => self.daily(c, m).await,
            Kind::Boss => self.boss(c).await,
        }
    }

    fn tomorrow(&self, c: &mut Client, what: &str) -> core_::auto::Stop {
        c.later = true;
        c.give_up(&format!("nhiệm vụ 30: hết lượt {} hôm nay (server giữ tiến độ, chạy lại ngày mai)", what))
    }

    async fn daily(&mut self, c: &mut Client, m: &MainTask) -> Res<()> {
        if !self.started {
            self.started = true;
            self.order = c.g.task(0);
        }
        if let Some((RIKUDOU, said)) = c.g.npc_said.take() {
            if said.contains("Hôm nay con đã làm hết nhiệm vụ ta giao") {
                return Err(self.tomorrow(c, "NVHN"));
            }
            if said.contains("Hãy nhận nhiệm vụ mỗi ngày từ ta") {
                if self.retaken {
                    return Err(c.give_up("nhiệm vụ 30: NPC 25 vẫn yêu cầu nhận NVHN sau khi đã nhận lại"));
                }
                self.retaken = true;
                c.g.tasks.retain(|t| t.task_id != 0 || t.count >= t.max);
                self.order = None;
            }
            if said.contains("không có nhiệm vụ phù hợp với cấp độ") {
                return Err(c.give_up("nhiệm vụ 30: NPC 25 không có NVHN phù hợp"));
            }
        }
        if let Some(t) = self.order.and_then(|t| c.g.task_by_uid(t.uid)) {
            self.order = Some(t);
        }
        if c.every("s45-nvhn", 60_000) {
            let o = self.order.map(|o| format!("{}/{} map={} mob={}", o.count, o.max, o.map_id, o.kill_id)).unwrap_or("-".into());
            lg!(c.log, "UPLEVEL49 SESSION NVHN chính tuyến {}/{} daily={} map={}", m.count, m.max(), o, c.g.map_id);
        }
        let gh = c.g.gh;
        let school = school_map(c.g.class_id);
        if is_truong(c.g.map_id) {
            let Some(t) = self.order else {
                c.npc_menu(RIKUDOU, gh, 0).await?;
                c.wait_sig(SIG_TASK, 2000).await?;
                self.order = c.g.task(0);
                return Ok(());
            };
            if t.count >= t.max {
                if c.g.free_slots() <= 0 {
                    if c.every("s45-full", 60_000) {
                        lg!(c.log, "UPLEVEL49 S45 hành trang đầy, không trả được NVHN");
                    }
                    return Ok(());
                }
                c.npc_menu(RIKUDOU, gh, 2).await?;
                self.order = None;
                return Ok(());
            }
            // "Đi làm NV": Rikudou takes us there.
            c.npc_menu(RIKUDOU, gh, 3).await?;
            c.wait_map().await?;
            let z = c.zone_target;
            return c.change_zone(z).await;
        }
        let goal = match self.order {
            Some(t) if t.count < t.max => t.map_id,
            _ => school,
        };
        if c.travel(goal).await? && !is_truong(goal) {
            let kill = self.order.map(|t| t.kill_id).unwrap_or(-1);
            c.attack(kill, 1).await?;
            c.pick_id = -1;
            c.pick_items().await?;
        }
        Ok(())
    }

    async fn boss(&mut self, c: &mut Client) -> Res<()> {
        let Some(o) = c.g.task(1) else { return self.receive(c).await };
        self.receives = 0;
        if o.count >= o.max {
            return self.hand_in(c, o).await;
        }
        if self.hunting != o.uid {
            self.hunting = o.uid;
            c.zone_target = if c.g.map_id == o.map_id && c.g.zone_id % 5 == 0 { c.g.zone_id } else { 5 };
            let name = c.g.d().mob_name(o.kill_id).to_string();
            lg!(c.log, "UPLEVEL49 SESSION TATHU bắt đầu map={} killId={} {} count={}/{}", o.map_id, o.kill_id, name, o.count, o.max);
        }
        let zone = c.zone_target;
        if !c.travel(o.map_id).await? {
            return Ok(());
        }
        c.boss_zones = true;
        if c.every("s45-boss", 30_000) {
            let f = c.g.mob_focus.and_then(|i| c.g.mob_idx(i as i32)).map(|i| c.g.mobs[i]);
            let f = f.map(|m| format!("#{} boss={} hp={}/{}", m.tpl, m.level_boss, m.hp, m.max_hp)).unwrap_or("-".into());
            lg!(c.log, "UPLEVEL49 SESSION TATHU map={} zone={} -> {} order={}/{} focus={} hp={}/{}", c.g.map_id, c.g.zone_id, zone, o.count, o.max, f, c.g.hp, c.g.max_hp);
        }
        if !c.enter_zone(zone).await? {
            self.zone_fails += 1;
            c.zone_target = zone;
            // Full or closed: the Java client asks for it for ever.
            if self.zone_fails >= 5 {
                self.zone_fails = 0;
                c.zone_target = (zone / 5 + 1) * 5 % (c.g.zones.len() as i32).max(30);
                lg!(c.log, "UPLEVEL49 S45 TÀ THÚ không vào được khu {}, thử khu {}", zone, c.zone_target);
            }
            return Ok(());
        }
        self.zone_fails = 0;
        c.attack(o.kill_id, 8).await
    }

    async fn receive(&mut self, c: &mut Client) -> Res<()> {
        if self.checked == 0 || c.now() - self.checked > 120_000 {
            self.checked = c.now();
            c.g.info = None;
            let name = c.g.name.clone();
            svc::view_info(&mut c.out, &name);
            c.poll_until(4000, |c| c.g.info.is_some()).await?;
            let left = c.g.info.map(|i| i.boss_left).unwrap_or(-1);
            lg!(c.log, "UPLEVEL49 S45 TÀ THÚ server còn lượt={}", left);
            if left == 0 {
                return Err(self.tomorrow(c, "Tà Thú"));
            }
        }
        if !c.travel(school_map(c.g.class_id)).await? || c.now() < self.next {
            return Ok(());
        }
        if self.receives >= 5 {
            return Err(c.give_up("nhiệm vụ 30: nhận Tà Thú 5 lần chưa được"));
        }
        self.receives += 1;
        self.next = c.now() + 3000;
        lg!(c.log, "UPLEVEL49 S45 TÀ THÚ nhận nhiệm vụ npc=25 menu={},0 lần {}", c.g.gh + 1, self.receives);
        let mut mark = c.g.msg_mark();
        c.g.npc_said = None;
        c.npc_menu(RIKUDOU, c.g.gh + 1, 0).await?;
        c.poll_until(2000, |c| c.g.task(1).is_some()).await?;
        let mut said = c.g.msgs_since(&mut mark);
        said.extend(c.g.npc_said.take().map(|s| s.1));
        if c.g.task(1).is_none() && said.iter().any(|s| no_runs(s)) {
            return Err(self.tomorrow(c, "Tà Thú"));
        }
        Ok(())
    }

    async fn hand_in(&mut self, c: &mut Client, o: TaskOrder) -> Res<()> {
        if !c.travel(school_map(c.g.class_id)).await? || c.now() < self.next {
            return Ok(());
        }
        if self.returns >= 6 {
            return Err(c.give_up("nhiệm vụ 30: trả Tà Thú 6 lần chưa được"));
        }
        self.returns += 1;
        self.next = c.now() + 3000;
        lg!(c.log, "UPLEVEL49 S45 TÀ THÚ trả nhiệm vụ {}/{} npc=25 menu={},2 lần {}", o.count, o.max, c.g.gh + 1, self.returns);
        c.npc_menu(RIKUDOU, c.g.gh + 1, 2).await?;
        c.poll_until(2000, |c| c.g.task(1).is_none()).await?;
        Ok(())
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn steps_by_name() {
        let m = |i: i32, name: &str| {
            let mut t = MainTask { index: i, subs: vec![String::new(); 4], ..Default::default() };
            t.subs[i as usize] = name.into();
            t
        };
        // Names seen on the real server.
        assert_eq!(kind(&m(1, "Hoàn thành NV mỗi ngày")), Kind::Daily);
        assert_eq!(kind(&m(2, "Hoàn thành NV bắt tà thú")), Kind::Boss);
        assert_eq!((kind(&m(1, "?")), kind(&m(2, "?"))), (Kind::Daily, Kind::Boss));
        assert!(no_runs("Hôm nay con đã hết lượt truy bắt Tà Thú") && !no_runs("Con hãy sớm bắt Tà Thú"));
    }
}
