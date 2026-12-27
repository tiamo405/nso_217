//! "Kill X on map Y, pick up Z": progress is the server's, so a new login goes on where it was.
//! `Uplevel49Farm.java`, `Uplevel49ZoneHop.java`, `Uplevel49Kit.Picker`.

use std::collections::HashMap;

use core_::auto::{Client, Res};
use core_::game::{ItemMap, MainTask};
use core_::svc;

/// `Code.fieldAM`: drops nearer than this are already picked up by `Client::pick_items`.
const NEAR: i32 = 150;

/// Walks to drops the ordinary pick-up leaves behind (too far, or given up on too early).
#[derive(Default)]
pub struct Picker {
    /// Drop ids only mean something inside one zone.
    zone: (i32, i32),
    /// Walks and requests per drop; `None` = given up.
    tries: HashMap<i16, Option<(u32, u32)>>,
    /// Last request: when, for which drop, newest server message then.
    asked: (u64, i16, u32),
}

impl Picker {
    fn at(&mut self, c: &Client) {
        let zone = (c.g.map_id, c.g.zone_id);
        if self.zone != zone {
            *self = Picker { zone, ..Default::default() };
        }
    }

    fn open(&self, i: &ItemMap) -> bool {
        self.tries.get(&i.id) != Some(&None)
    }

    /// Something in `ids` lies here that was not given up.
    pub fn has(&mut self, c: &Client, ids: &[i32]) -> bool {
        self.at(c);
        c.g.items.iter().any(|i| ids.contains(&(i.tpl as i32)) && self.open(i))
    }

    fn give_up(&mut self, c: &mut Client, tag: &str, i: &ItemMap, why: &str) {
        self.tries.insert(i.id, None);
        lg!(c.log, "UPLEVEL49 {} PICK bỏ {} id={} @{},{}: {}", tag, c.g.d().item_name(i.tpl).to_string(), i.tpl, i.x_end, i.y_end, why);
    }

    /// One step towards the nearest drop `want` accepts. `native`: the template `pick_items` is
    /// after, touched here only when that one misses it. True = busy with a drop.
    pub async fn tick(&mut self, c: &mut Client, tag: &str, want: impl Fn(&Client, i32) -> bool, within: i32, native: Option<i32>) -> Res<bool> {
        self.at(c);
        let far = |i: &ItemMap| (i.x_end - c.g.x).abs() + (i.y_end - c.g.y).abs();
        let native_takes = |i: &ItemMap| native == Some(i.tpl as i32) && !i.ak && core_::game::dist(c.g.x, c.g.y, i.x_end, i.y_end) < NEAR;
        let next = c.g.items.iter().filter(|i| far(i) <= within && self.open(i) && !native_takes(i) && want(c, i.tpl as i32)).min_by_key(|i| far(i)).copied();
        let Some(i) = next else { return Ok(false) };
        let (walks, sent) = self.tries.get(&i.id).copied().flatten().unwrap_or_default();
        if !c.near(i.x_end, i.y_end, 24) {
            if walks >= 12 {
                self.give_up(c, tag, &i, "đi 12 lần không tới");
                return Ok(false);
            }
            self.tries.insert(i.id, Some((walks + 1, sent)));
            c.move_to(i.x_end, i.y_end).await?;
            return Ok(true);
        }
        if c.now() - self.asked.0 < 1500 {
            return Ok(true);
        }
        let mut mark = self.asked.2;
        let refused = self.asked.1 == i.id && c.g.msgs_since(&mut mark).iter().any(|m| m.contains("của người khác"));
        if refused || sent >= 6 {
            self.give_up(c, tag, &i, if refused { "vật phẩm của người khác" } else { "xin nhặt 6 lần vẫn còn trên đất" });
            return Ok(false);
        }
        self.tries.insert(i.id, Some((walks, sent + 1)));
        self.asked = (c.now(), i.id, c.g.msg_mark());
        let name = c.g.d().item_name(i.tpl).to_string();
        lg!(c.log, "UPLEVEL49 {} PICK nhặt {} id={} itemMapID={} @{},{} lần={}", tag, name, i.tpl, i.id, i.x_end, i.y_end, sent + 1);
        svc::pick_item(&mut c.out, i.id as i32);
        Ok(true)
    }
}

/// When to leave a zone: no progress, too many people, or the task asks.
pub struct Hop {
    pub stall: u64,
    pub cooldown: u64,
    pub per_hour: u32,
    progress: (i32, u64),
    /// Zone, since when, crowded since when (0 = it is not).
    zone: ((i32, i32), u64),
    crowded: u64,
    asked: Option<(i32, String)>,
    /// What we came for lies here: neither a crowd nor an earlier request sends us away.
    keep: bool,
    last: u64,
    hour: (u64, u32),
}

impl Default for Hop {
    fn default() -> Self {
        Hop {
            stall: 180_000,
            cooldown: 90_000,
            per_hour: 12,
            progress: (-1, 0),
            zone: ((-1, -1), 0),
            crowded: 0,
            asked: None,
            keep: false,
            last: 0,
            hour: (0, 0),
        }
    }
}

const CROWD: usize = 6;

impl Hop {
    pub fn request(&mut self, c: &Client, why: String) {
        self.asked.get_or_insert((c.g.zone_id, why));
    }

    pub fn keep(&mut self, here: bool) {
        self.keep = here;
        if here {
            self.asked = None;
        }
    }

    fn reason(&mut self, c: &Client, count: i32) -> Option<String> {
        let now = c.now();
        if count != self.progress.0 {
            self.progress = (count, now);
        }
        let zone = (c.g.map_id, c.g.zone_id);
        if self.zone.0 != zone {
            self.zone = (zone, now);
            self.crowded = 0;
        }
        // Asked for in a zone we are no longer in.
        self.asked.take_if(|a| a.0 != zone.1);
        if let Some(a) = &self.asked {
            return Some(a.1.clone());
        }
        let people = c.g.chars.len();
        if people < CROWD {
            self.crowded = 0;
        } else if self.crowded == 0 {
            self.crowded = now;
        } else {
            // Crowded already when we came in: go at once. People passing by: wait a minute.
            let wait = if self.crowded - self.zone.1 < 20_000 { 3000 } else { 60_000 };
            if !self.keep && now - self.crowded > wait {
                return Some(format!("khu đông {} người", people));
            }
        }
        (now - self.progress.1 > self.stall).then(|| format!("tiến độ {} đứng yên {}s", count, (now - self.progress.1) / 1000))
    }

    /// Not on the hunting ground: standing still there starts counting when we are back.
    pub fn away(&mut self, c: &Client) {
        self.progress.1 = c.now();
    }

    /// True = this step went into changing zone.
    pub async fn tick(&mut self, c: &mut Client, tag: &str, count: i32) -> Res<bool> {
        let Some(why) = self.reason(c, count) else { return Ok(false) };
        let now = c.now();
        if now - self.last < self.cooldown {
            return Ok(false);
        }
        if now - self.hour.0 > 3_600_000 {
            self.hour = (now, 0);
        }
        if self.hour.1 >= self.per_hour || c.g.npc_nearest(13).is_none() {
            if c.every("hop-stay", 300_000) {
                lg!(c.log, "UPLEVEL49 {} ở lại khu {} (đã đổi {} lần trong giờ): {}", tag, c.g.zone_id, self.hour.1, why);
            }
            self.asked = None;
            self.progress.1 = now;
            return Ok(false);
        }
        self.hour.1 += 1;
        let from = c.g.zone_id;
        lg!(c.log, "UPLEVEL49 {} đổi khu từ {}: {}", tag, from, why);
        let end = now + 30_000;
        while c.g.zone_id == from && c.g.hp > 0 && c.now() < end {
            // The quietest zone, looked for from this one on.
            c.change_zone(from).await?;
            c.sleep(100).await?;
        }
        if c.g.zone_id == from {
            lg!(c.log, "UPLEVEL49 {} đổi khu không được, ở lại khu {}", tag, from);
        } else {
            lg!(c.log, "UPLEVEL49 {} ĐỔI KHU {} -> {} (tiến độ={})", tag, from, c.g.zone_id, count);
        }
        self.last = c.now();
        self.progress.1 = self.last;
        self.crowded = 0;
        self.asked = None;
        Ok(true)
    }
}

#[derive(Default)]
pub struct Farm {
    pub hop: Hop,
    pub picker: Picker,
    step: i32,
    count: i32,
}

impl Farm {
    /// `mob` -1 = any. `items[0]` is left to the ordinary pick-up while it can reach it.
    #[allow(clippy::too_many_arguments)]
    pub async fn tick(&mut self, c: &mut Client, tag: &str, m: &MainTask, map: i32, mob: i32, items: &[i32], what: &str) -> Res<()> {
        if self.step != m.index {
            self.step = m.index;
            self.count = m.count;
            self.hop.progress = (m.count, c.now());
            lg!(c.log, "UPLEVEL49 {} BƯỚC {}: {} map={} mob={} tiến độ={}/{}", tag, m.index, what, map, mob, m.count, m.max());
        }
        let first = items.first().copied();
        if c.g.map_id != map {
            self.hop.away(c);
            return c.grind(map, mob, first.unwrap_or(-1)).await;
        }
        if m.count != self.count {
            self.count = m.count;
            if c.every("farm-count", 15_000) {
                lg!(c.log, "UPLEVEL49 {} tiến độ {}/{} (khu {})", tag, m.count, m.max(), c.g.zone_id);
            }
        }
        if !items.is_empty() && c.g.free_slots() <= 0 && !items.iter().any(|i| c.g.bag_find(*i).is_some()) && c.every("farm-full", 60_000) {
            lg!(c.log, "UPLEVEL49 {} CẢNH BÁO hành trang đầy, không nhặt được {:?} (không tự vứt đồ)", tag, items);
        }
        if self.hop.tick(c, tag, m.count).await? {
            return Ok(());
        }
        let within = if self.hop.keep { i32::MAX } else { 600 };
        if !items.is_empty() && self.picker.tick(c, tag, |_, id| items.contains(&id), within, first).await? {
            return Ok(());
        }
        c.grind(map, mob, first.unwrap_or(-1)).await
    }
}
