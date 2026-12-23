//! Steps every main-quest bot is made of: travelling with a way out when stuck, talking to the
//! quest NPC, grinding a map, picking one quest item (`As35.java`, shared with `As10`/`As20`).

use crate::auto::{Client, Res, Stop};
use crate::game::{ItemMap, Other, SIG_ZONES};
use crate::svc;

/// Attack flags of `Auto.fieldAB`: normal, elite and leader mobs; `ANY` adds world bosses.
pub const GRIND: i32 = 1 | 2 | 4;
pub const ANY: i32 = 15;

/// The class's school (`As20.fieldAW`); class 0 = school 1.
pub fn school_map(class: i32) -> i32 {
    match class {
        3 | 4 => 72,
        5 | 6 => 27,
        _ => 1,
    }
}

impl Client {
    /// Leave this character where it is, with the reason in the log and on the dashboard.
    pub fn give_up(&mut self, why: &str) -> Stop {
        lg!(self.log, "RUST DỪNG nhân vật {}: {}", self.g.name, why);
        self.stat_note(why, false);
        Stop::NextChar
    }

    /// `As35.goMap`: true once on `map`. A route that keeps failing gets, in this order: a new
    /// login, a walk without village teleports, one without school teleports, a new login
    /// (three at most for the same route).
    pub async fn travel(&mut self, map: i32) -> Res<bool> {
        let from = self.g.map_id;
        if from == map {
            self.route_fails = 0;
            return Ok(true);
        }
        // The server ignores the direct way 48 → 35.
        let goal = if (from, map) == (48, 35) { 32 } else { map };
        if self.stuck.0 != (from, goal) {
            self.stuck = ((from, goal), 0);
            self.route_fails = 0;
        }
        let again = self.stuck.1 > 0;
        self.no_tp = (again && self.route_fails >= 1, again && self.route_fails >= 3);
        if self.no_tp.0 && self.every("route-walk", 10_000) {
            let more = if self.no_tp.1 { " + trường" } else { "" };
            lg!(self.log, "ROUTE thử đi bộ {} -> {} (bỏ dịch chuyển làng{})", from, goal, more);
        }
        let gates = self.blocked.len();
        let t0 = self.now();
        let r = self.go(goal).await;
        self.no_tp = (false, false);
        if r? {
            self.stuck = ((-1, -1), 0);
            lg!(self.log, "ROUTE tới map {} từ {} sau {}ms", goal, from, self.now() - t0);
            return Ok(goal == map);
        }
        // Died on the way, or learnt about a closed gate: not a stuck route.
        if self.g.hp <= 0 || self.blocked.len() > gates {
            self.route_fails = 0;
            return Ok(false);
        }
        if self.g.map_id == from && self.route_fails >= if again { 6 } else { 2 } && self.stuck.1 < 3 {
            self.stuck.1 += 1;
            let e = format!("ROUTE kẹt {} -> {}, đăng nhập lại (lần {}/3)", from, goal, self.stuck.1);
            return Err(Stop::Disc(e));
        }
        Ok(false)
    }

    /// Travel to `map` and, on arrival, take the quietest zone.
    pub async fn travel_zone(&mut self, map: i32) -> Res<bool> {
        if self.g.map_id == map {
            return Ok(true);
        }
        if self.travel(map).await? {
            self.change_zone(-1).await?;
        }
        Ok(false)
    }

    /// `As35.grind`: fight `mob` (-1 = any) on `map`, picking up the usual drops and `item`.
    pub async fn grind(&mut self, map: i32, mob: i32, item: i32) -> Res<()> {
        if self.travel_zone(map).await? {
            self.pick_and_fight(item, mob, GRIND).await?;
        }
        Ok(())
    }

    pub async fn pick_and_fight(&mut self, item: i32, mob: i32, flags: i32) -> Res<()> {
        self.pick_id = item;
        self.pick_items().await?;
        if self.g.hp > 0 {
            self.attack(mob, flags).await?;
        }
        Ok(())
    }

    /// Menu 0 of the NPC, then its quest option (`GameScr.fieldAB(npc, 0, 0)` + `getTask(npc, opt)`).
    pub async fn ask_task(&mut self, npc: i32, opt: i32) -> Res<bool> {
        self.npc_menu(npc, 0, 0).await?;
        svc::get_task(&mut self.out, npc, opt);
        // Its menu often comes only after the task itself.
        self.g.menu_npc = Some(npc);
        self.wait_main().await
    }

    /// `As35.talkToTaskNpc`: receive or hand in the main task. The same step is asked for once
    /// every 5 s at most.
    pub async fn talk_to_task_npc(&mut self, why: &str) -> Res<()> {
        let (mut map, mut npc) = self.g.task_place();
        if map < 0 || npc < 0 {
            // A step without an NPC of its own ("Trình độ đạt cấp 26"): the one who gave the task.
            let d = self.g.d();
            let first = |v: &Vec<Vec<i8>>| v.get(self.g.ctask_id as usize).and_then(|r| r.first()).map(|b| *b as i32);
            (map, npc) = (first(&d.map_tasks).unwrap_or(-3), first(&d.tasks).unwrap_or(-3));
        }
        if map < 0 || npc < 0 {
            if self.every("npc-missing", 30_000) {
                lg!(self.log, "NPC không xác định map={} npc={} ({})", map, npc, why);
            }
            return Ok(());
        }
        if !self.travel(map).await? {
            return Ok(());
        }
        if !self.npc_stand(npc).await? {
            if self.every("npc-absent", 5000) {
                lg!(self.log, "NPC {} không có trên map {}", npc, map);
            }
            return self.sleep(500).await;
        }
        let step = (self.g.ctask_id, self.g.main.as_ref().map(|m| m.index).unwrap_or(-1));
        let now = self.now();
        if self.asked.0 == step && now - self.asked.1 < 5000 {
            return Ok(());
        }
        self.asked = (step, now);
        lg!(self.log, "NPC gặp npc={} map={} ({})", npc, map, why);
        self.ask_task(npc, 0).await?;
        Ok(())
    }

    /// Walk to a drop and ask for it, once per 1.5 s, until it leaves the ground: unlike
    /// `pick_items`, from any distance and as often as it takes.
    pub async fn pick_quest_item(&mut self, it: ItemMap) -> Res<()> {
        if !self.near(it.x_end, it.y_end, 24) {
            self.move_to(it.x_end, it.y_end).await?;
            return Ok(());
        }
        if self.every("pick-quest", 1500) {
            let name = self.g.d().item_name(it.tpl).to_string();
            lg!(self.log, "PICK nhặt {} id={} itemMapID={} pos={},{}", name, it.tpl, it.id, self.g.x, self.g.y);
            svc::pick_item(&mut self.out, it.id as i32);
        }
        Ok(())
    }

    /// Hit another character (task 13's teachers): `Auto.fieldAA(Char)`.
    pub async fn attack_char(&mut self, foe: &Other) -> Res<()> {
        let d = self.g.data.clone().expect("game data");
        let Some(sk) = self.g.auto_skill.and_then(|s| d.skill(s)).copied() else { return Ok(()) };
        if (self.g.x - foe.x).abs() > sk.dx as i32 || (self.g.y - foe.y).abs() > sk.dy as i32 {
            self.move_to(foe.x, foe.y).await?;
        }
        if self.g.type_pk != 3 && self.every("pk", 1000) {
            svc::change_pk(&mut self.out, 3);
        }
        let now = self.now();
        if now - self.g.skill_last(sk.id) >= sk.cool as u64 {
            self.g.set_skill_last(sk.id, now);
            svc::select_skill(&mut self.out, d.skill_tpls[sk.tpl as usize].id as i32);
            svc::attack_chars(&mut self.out, &[foe.id]);
        }
        Ok(())
    }

    /// Ask for the zones of this map (`g.zones`: players in each) through NPC 13, else with a
    /// teleport item (37, 35). Returns the item index `request_change_zone` wants, -1 = the NPC.
    pub async fn zone_list(&mut self) -> Res<Option<i32>> {
        let item = match self.g.npc_nearest(13).filter(|i| self.g.npcs[*i].status != 15) {
            Some(_) => {
                self.npc_stand(13).await?;
                -1
            }
            None => match self.g.bag_find(37).or(self.g.bag_find(35)) {
                Some(i) => i as i32,
                None => return Ok(None),
            },
        };
        self.g.zones.clear();
        svc::open_ui_zone(&mut self.out);
        self.wait_sig(SIG_ZONES, 2000).await?;
        Ok(Some(item).filter(|_| !self.g.zones.is_empty()))
    }

    /// First drop on the ground that satisfies the test (template id, lower-case name, type).
    pub fn ground(&self, f: impl Fn(i32, &str, i8) -> bool) -> Option<ItemMap> {
        let d = self.g.d();
        self.g.items.iter().copied().find(|i| {
            f(i.tpl as i32, &d.item_name(i.tpl).to_lowercase(), d.item(i.tpl).map(|t| t.typ).unwrap_or(-1))
        })
    }
}
