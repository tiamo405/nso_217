//! Task 12: raise the class weapon, the amulet 174 and the shoes 124/125 to +1, one per step
//! (`As20.java` 2218–3030), and the "no experience" switch it needs at Tajima.
//!
//! Two ways, chosen once: *shop* (the gift left xu and level-6 stones: buy the pieces, upgrade
//! with those stones) and *farm* (upgrade "carefully" with level-2 stones, which costs lượng).
//! On the farm way pieces and stones come from separate places. Not in Java, the user's choice:
//! with xu the pieces are bought at once. The stones are Okanechan's reward; map 39 is only for
//! what neither of them gave.

use core_::auto::{Client, Res};
use core_::data::{COIN_ADORN, COIN_CLOTHE, COIN_WEAPON, GOLD_UPS, UP_ADORN, UP_CLOTHE, UP_WEAPON};
use core_::quest::GRIND;
use core_::svc;
use core_::text;

use crate::bot::Bot;

const AMULET: i32 = 174;
/// Level-6 stone (shop way) and level-2 stone (farm way).
const STONE6: i32 = 5;
const STONE2: i32 = 1;
const FARM_MAP: i32 = 39;
const TONE: i32 = 22;
const SMITH: i32 = 6;
const TAJIMA: i32 = 12;
const OKANE: i32 = 24;
const OKANE_MAPS: [i32; 10] = [22, 10, 17, 32, 38, 43, 48, 1, 27, 72];
/// From this level on the farm switches experience off: mobs too far below drop nothing.
const LOCK_LEVEL: i32 = 16;
const WAIT: u64 = 10_000;

#[derive(Default)]
pub struct Task12 {
    /// `Some(true)` = farm.
    farm: Option<bool>,
    tries: u32,
    rewarded: bool,
    /// Farm way: failed tries at buying the pieces; 3 = get them from the mobs.
    buy_fails: u32,
    reward_tries: u32,
    okane_at: usize,
    /// What Tajima last said: experience refused or not.
    locked: Option<bool>,
    lock_seen: u32,
    lock_tries: u32,
    lock_retry: u64,
    exp: (i64, u64),
    /// Server refused the stones ("chọn đá nâng cấp").
    no_stone: bool,
    mark: u32,
}

/// The piece each step (1..=3) upgrades.
fn target(c: &Client, step: i32) -> i32 {
    match step {
        1 => [194, 94, 114, 99, 109, 105, 119][c.g.class_id.clamp(0, 6) as usize],
        2 => AMULET,
        _ if c.g.gender == 1 => 124,
        _ => 125,
    }
}

/// `As20.uplevelExpLockMessage`: Tajima's answer.
fn lock_state(msg: &str) -> Option<bool> {
    let t = text::fold(msg);
    if !t.contains("khong nhan kinh nghiem") {
        return None;
    }
    if ["bat]", "da bat", "dang bat"].iter().any(|k| t.contains(k)) || msg.to_lowercase().contains("bật") {
        Some(true)
    } else if ["tat]", "da tat", "dang tat"].iter().any(|k| t.contains(k)) || msg.to_lowercase().contains("tắt") {
        Some(false)
    } else {
        None
    }
}

/// Where Okanechan's level-10 reward sits: the row in "server rows, then template rows", and
/// the option when that row has a sub-menu.
fn reward_row(server: &[String], tpl: &[Vec<String>]) -> Option<(i32, Option<i32>)> {
    let up = |s: &String| s.to_lowercase().contains("thăng cấp");
    if let Some(i) = server.iter().position(up) {
        return Some((i as i32, None));
    }
    let i = tpl.iter().position(|r| r.first().is_some_and(up))?;
    let sub = tpl[i][1..].iter().position(|s| s.contains("10")).unwrap_or(0) as i32;
    Some(((server.len() + i) as i32, (tpl[i].len() > 1).then_some(sub)))
}

fn best_in_bag(c: &Client, tpl: i32) -> Option<usize> {
    (0..c.g.bag.len())
        .filter(|i| c.g.bag_item(*i).is_some_and(|it| it.tpl as i32 == tpl))
        .max_by_key(|i| c.g.bag_item(*i).unwrap().upgrade)
}

/// (value the stones must reach, coins) for the next level of an item.
fn cost(c: &Client, tpl: i32, upgrade: i8) -> (i32, i32) {
    let d = c.g.d();
    let (up, coin) = match d.item(tpl as i16).map(|t| t.typ) {
        Some(1) => (UP_WEAPON, COIN_WEAPON),
        Some(3 | 5 | 7 | 9) => (UP_ADORN, COIN_ADORN),
        _ => (UP_CLOTHE, COIN_CLOTHE),
    };
    let at = |i: usize| d.up[i].get(upgrade.max(0) as usize).copied().unwrap_or(i32::MAX);
    (at(up), at(coin))
}

fn hang(c: &mut Client, why: String) {
    if c.every("t12-hang", 30_000) {
        let step = c.g.main.as_ref().map(|m| m.index).unwrap_or(-1);
        lg!(c.log, "UPLEVEL TASK12 HANG name={} level={} phase={} map={}: {}", c.g.name, c.g.level, step, c.g.map_id, why);
    }
}

impl Bot {
    pub async fn task12(&mut self, c: &mut Client, step: i32) -> Res<()> {
        if step <= 0 || c.g.level < 12 {
            return c.grind(3, -1, -1).await;
        }
        if !c.sh.opts.upgrade {
            return Err(self.give_up(c, "nhiệm vụ 12 phải nâng cấp đồ nhưng đang tắt nâng cấp (--no-upgrade)"));
        }
        let g = &c.g;
        let farm = *self.t12.farm.get_or_insert_with(|| {
            let farm = g.xu == 0 || g.bag_qty(STONE6) <= 0;
            lg!(
                c.log,
                "UPLEVEL TASK12 mode={} phase={} xu={} yen={} luong={} stone2={} stone6={}",
                if farm { "farm" } else { "shop" },
                step,
                g.xu,
                g.yen,
                g.luong,
                g.bag_qty(STONE2),
                g.bag_qty(STONE6)
            );
            farm
        });
        // Pieces done in earlier steps go back on.
        for s in 1..step {
            if self.t12.wear(c, target(c, s)).await? {
                return Ok(());
            }
        }
        if farm {
            self.t12.farm_way(c, step).await?;
        } else {
            self.t12.shop_way(c, step).await?;
        }
        Ok(())
    }
}

impl Task12 {
    /// Lượng to keep for the careful upgrades still ahead.
    pub fn luong_reserve(&self, c: &Client) -> i32 {
        if c.g.ctask_id > 12 || self.farm == Some(false) || (c.g.xu != 0 && self.farm != Some(true)) {
            return 0;
        }
        let step = if c.g.ctask_id == 12 { c.g.main.as_ref().map(|m| m.index.max(1)).unwrap_or(1) } else { 1 };
        (4 - step).max(0) * c.g.d().up[GOLD_UPS].first().copied().unwrap_or(0)
    }

    pub fn read_messages(&mut self, c: &mut Client) {
        // A new login numbers its messages from the start.
        self.mark = self.mark.min(c.g.msg_mark());
        for m in c.g.msgs_since(&mut self.mark) {
            if text::fold(&m).contains("chon da nang cap") {
                self.no_stone = true;
            }
            if let Some(s) = lock_state(&m) {
                lg!(c.log, "UPLEVEL EXPLOCK server=[{}] state={}", m, s as i32);
                self.locked = Some(s);
                self.lock_seen += 1;
            }
        }
    }

    async fn wear(&mut self, c: &mut Client, tpl: i32) -> Res<bool> {
        if c.g.body_find(tpl).is_some() {
            return Ok(false);
        }
        let Some(slot) = best_in_bag(c, tpl) else { return Ok(false) };
        lg!(c.log, "UPLEVEL TASK12 equip id={} upgrade={} slot={}", tpl, c.g.bag_item(slot).unwrap().upgrade, slot);
        svc::use_item(&mut c.out, slot as i32);
        c.poll_until(1500, |c| c.g.body_find(tpl).is_some()).await?;
        Ok(true)
    }

    async fn take_off(&mut self, c: &mut Client, tpl: i32) -> Res<()> {
        let Some(b) = c.g.body_find(tpl) else { return Ok(()) };
        lg!(c.log, "UPLEVEL TASK12 unequip id={} upgrade={}", tpl, c.g.body[b].unwrap().upgrade);
        svc::item_body_to_bag(&mut c.out, b as i32);
        c.poll_until(1500, |c| c.g.body_find(tpl).is_none()).await?;
        Ok(())
    }

    async fn shop_way(&mut self, c: &mut Client, step: i32) -> Res<()> {
        let tpl = target(c, step);
        if c.g.body_find(tpl).is_some() {
            return self.take_off(c, tpl).await;
        }
        for s in step.max(2)..=3 {
            let id = target(c, s);
            if c.g.body_find(id).is_none() && c.g.bag_find(id).is_none() {
                self.buy(c, id, s).await?;
                return Ok(());
            }
        }
        let Some(slot) = best_in_bag(c, tpl) else {
            hang(c, format!("không có đồ id={} trên người/hành trang", tpl));
            return Ok(());
        };
        let up = c.g.bag_item(slot).unwrap().upgrade;
        let (need, coin) = cost(c, tpl, up);
        let have = c.g.bag_qty(STONE6);
        let each = c.g.d().up[UP_CLOTHE].get(STONE6 as usize).copied().unwrap_or(1).max(1);
        let stones = need.saturating_add(each - 1) / each;
        if have < stones {
            hang(c, format!("đá cấp 6 không đủ: có {} cần {} (id={} +{})", have, stones, tpl, up));
            return Ok(());
        }
        if c.g.yen < coin {
            hang(c, format!("không đủ yên {}/{} để nâng id={}", c.g.yen, coin, tpl));
            return Ok(());
        }
        self.upgrade(c, slot, STONE6, stones as usize, false).await
    }

    /// Buy a piece with xu: amulet at NPC 2 (shop 19), shoes at NPC 1 (28 male, 29 female).
    /// False = this try could not get it.
    async fn buy(&mut self, c: &mut Client, tpl: i32, step: i32) -> Res<bool> {
        let (npc, option, typ) = match (step, c.g.gender) {
            (2, _) => (2, 4, 19),
            (_, 1) => (1, 5, 28),
            _ => (1, 5, 29),
        };
        if !c.sh.opts.buy {
            hang(c, format!("thiếu đồ id={} nhưng đang tắt mua (--no-buy)", tpl));
            return Ok(false);
        }
        if !c.travel(27).await? {
            return Ok(true);
        }
        c.open_shop(npc, option, typ).await?;
        let Some(idx) = c.offer(tpl) else {
            hang(c, format!("shop {} không có id={}", typ, tpl));
            c.sleep(2000).await?;
            return Ok(false);
        };
        c.g.shop_price = None;
        svc::request_item_info(&mut c.out, typ, idx);
        c.poll_until(3000, |c| c.g.shop_price.is_some()).await?;
        let Some(price) = c.g.shop_price.map(|p| p.2) else {
            lg!(c.log, "RUST TASK12 shop {} không báo giá id={}; chưa mua", typ, tpl);
            return Ok(false);
        };
        if c.g.xu < price {
            hang(c, format!("không đủ xu {}/{} mua id={}", c.g.xu, price, tpl));
            c.sleep(2000).await?;
            return Ok(false);
        }
        if c.g.free_slots() <= 0 {
            // The wooden sword of task 2 makes room.
            match c.g.bag_find(194).filter(|_| c.sh.opts.sell) {
                Some(old) => {
                    lg!(c.log, "UPLEVEL TASK12 sell old weapon slot={}", old);
                    c.sell_slot(old, 1).await?;
                    return Ok(true);
                }
                None => hang(c, format!("hành trang đầy, không mua được id={}", tpl)),
            }
            return Ok(false);
        }
        lg!(c.log, "UPLEVEL TASK12 buy id={} shop={} index={} giá={} xu={}", tpl, typ, idx, price, c.g.xu);
        svc::buy_item(&mut c.out, typ, idx, 1);
        if c.wait_bag(tpl, WAIT).await?.is_none() {
            lg!(c.log, "UPLEVEL TASK12 buy timeout id={}", tpl);
            return Ok(false);
        }
        Ok(true)
    }

    async fn farm_way(&mut self, c: &mut Client, step: i32) -> Res<()> {
        let tpl = target(c, step);
        let shoes = target(c, 3);
        let has = |c: &Client, t: i32| c.g.body_find(t).is_some() || c.g.bag_find(t).is_some();
        let need_amulet = step <= 2 && !has(c, AMULET);
        let need_shoes = !has(c, shoes);
        if (need_amulet || need_shoes) && c.g.xu > 0 && c.sh.opts.buy && self.buy_fails < 3 {
            let (id, s) = if need_amulet { (AMULET, 2) } else { (shoes, 3) };
            if !self.buy(c, id, s).await? {
                self.buy_fails += 1;
                if self.buy_fails == 3 {
                    lg!(c.log, "RUST TASK12 không mua được id={} (xu={}); farm ở map {}", id, c.g.xu, FARM_MAP);
                }
            }
            return Ok(());
        }
        if need_amulet || need_shoes {
            if self.wear(c, tpl).await? {
                return Ok(());
            }
            let why = format!(
                "thiếu{}{}",
                if need_amulet { " trang sức 174" } else { "" },
                if need_shoes { format!(" giày {}", shoes) } else { String::new() }
            );
            return self.farm(c, need_amulet, need_shoes.then_some(shoes), why).await;
        }
        if !self.rewarded {
            return self.reward(c).await;
        }
        let worn = c.g.body_find(tpl).and_then(|b| c.g.body[b]);
        let Some(it) = worn.or(best_in_bag(c, tpl).and_then(|i| c.g.bag_item(i))) else {
            hang(c, format!("FARM không có đồ id={} trên người/hành trang", tpl));
            return Ok(());
        };
        let coin = cost(c, tpl, it.upgrade).1;
        let gold = c.g.d().up[GOLD_UPS].get(it.upgrade.max(0) as usize).copied().unwrap_or(0);
        let stones = if step == 1 { 4 } else { 3 };
        let have = c.g.bag_qty(STONE2);
        let money = c.g.xu.saturating_add(c.g.yen);
        if have < stones || money < coin {
            if worn.is_none() && self.wear(c, tpl).await? {
                return Ok(());
            }
            let why = format!("thiếu đá cấp 2 {}/{} hoặc yên {}/{} (id={} +{})", have, stones, money, coin, tpl, it.upgrade);
            return self.farm(c, false, None, why).await;
        }
        if c.g.luong < gold {
            hang(c, format!("không đủ lượng nâng cẩn thận {}/{} (id={} +{})", c.g.luong, gold, tpl, it.upgrade));
            return Ok(());
        }
        if !c.travel(TONE).await? {
            return Ok(());
        }
        if worn.is_some() {
            return self.take_off(c, tpl).await;
        }
        match best_in_bag(c, tpl) {
            Some(slot) => self.upgrade(c, slot, STONE2, stones as usize, true).await,
            None => Ok(()),
        }
    }

    /// Fight on map 39, going first for the pieces and stones we lack.
    async fn farm(&mut self, c: &mut Client, amulet: bool, shoes: Option<i32>, why: String) -> Res<()> {
        if (amulet || shoes.is_some()) && c.g.level >= LOCK_LEVEL && self.set_lock(c, true).await? {
            return Ok(());
        }
        if c.g.level < LOCK_LEVEL && marker(c).exists() && self.set_lock(c, false).await? {
            return Ok(());
        }
        if c.every("t12-farm", 30_000) {
            lg!(
                c.log,
                "UPLEVEL TASK12 FARM name={} level={} map={} zone={} stone2={} yen={} luong={} freeBag={}: {}",
                c.g.name,
                c.g.level,
                c.g.map_id,
                c.g.zone_id,
                c.g.bag_qty(STONE2),
                c.g.yen,
                c.g.luong,
                c.g.free_slots(),
                why
            );
        }
        if !c.travel_zone(FARM_MAP).await? {
            return Ok(());
        }
        let full = c.g.free_slots() <= 0;
        let (mx, my) = (c.g.x, c.g.y);
        let drop = c
            .g
            .items
            .iter()
            .filter(|i| !i.ak && i.status != 2)
            .filter(|i| match i.tpl as i32 {
                STONE2 => !full || c.g.bag_find(STONE2).is_some(),
                AMULET => amulet && !full,
                t => shoes == Some(t) && !full,
            })
            .min_by_key(|i| (i.x_end - mx).pow(2) + (i.y_end - my).pow(2))
            .copied();
        if let Some(it) = drop {
            if !c.near(it.x_end, it.y_end, 22) {
                c.move_to(it.x_end, it.y_end).await?;
            }
            lg!(c.log, "UPLEVEL TASK12 FARM pick id={} name={} itemMap={}", it.tpl, c.g.d().item_name(it.tpl), it.id);
            svc::pick_item(&mut c.out, it.id as i32);
            if let Some(i) = c.g.items.iter_mut().find(|i| i.id == it.id) {
                i.ak = true;
            }
            c.poll_until(3000, |c| !c.g.items.iter().any(|i| i.id == it.id)).await?;
            return Ok(());
        }
        if full {
            hang(c, "FARM hành trang đầy, không nhặt được đồ/đá".into());
        }
        c.pick_and_fight(-1, -1, GRIND).await
    }

    /// One upgrade at the smith (map 22) with `n` stones, each in a slot of its own. The menu of
    /// the NPC is never clicked: the client's captions do not match the server's (one such click
    /// cost 500 lượng), and the packet carries the "careful" flag itself.
    async fn upgrade(&mut self, c: &mut Client, slot: usize, stone: i32, n: usize, careful: bool) -> Res<()> {
        if !c.travel(TONE).await? {
            return Ok(());
        }
        let slots = |c: &Client, single: bool| -> Vec<usize> {
            (0..c.g.bag.len())
                .filter(|i| c.g.bag_item(*i).is_some_and(|s| s.tpl as i32 == stone && (s.qty <= 1) == single))
                .collect()
        };
        let mut put = slots(c, true);
        if put.len() < n {
            let Some(stack) = slots(c, false).first().copied() else {
                hang(c, format!("đá id={} không đủ: lẻ {}/{}", stone, put.len(), n));
                return Ok(());
            };
            if c.g.free_slots() <= 0 {
                hang(c, "hành trang đầy, không tách được đá".into());
                return Ok(());
            }
            lg!(c.log, "UPLEVEL TASK12 split stone id={} slot={} single={}/{}", stone, stack, put.len(), n);
            svc::input_num_split(&mut c.out, stack as i32, 1);
            let had = put.len();
            c.poll_until(8000, |c| slots(c, true).len() > had).await?;
            return Ok(());
        }
        put.truncate(n);
        if !c.npc_stand(SMITH).await? {
            hang(c, format!("không thấy NPC {} ở map {}", SMITH, c.g.map_id));
            return c.sleep(1000).await;
        }
        let it = c.g.bag_item(slot).unwrap();
        self.read_messages(c);
        self.no_stone = false;
        self.tries += 1;
        let mark = c.g.seq.upgrade;
        c.g.upgrading = Some(slot);
        let ids: Vec<i32> = put.iter().map(|i| *i as i32).collect();
        svc::upgrade_item(&mut c.out, slot as i32, &ids, careful);
        lg!(
            c.log,
            "UPLEVEL TASK12 upgrade{} id={} +{} stones={} yen={} luong={} try={}",
            if careful { " careful" } else { "" },
            it.tpl,
            it.upgrade,
            n,
            c.g.yen,
            c.g.luong,
            self.tries
        );
        let t0 = c.now();
        while c.g.seq.upgrade == mark && !self.no_stone && c.now() - t0 < WAIT {
            c.sleep(100).await?;
            self.read_messages(c);
        }
        let answered = c.g.seq.upgrade != mark;
        c.g.upgrading = None;
        if !answered && !self.no_stone {
            lg!(c.log, "UPLEVEL TASK12 upgrade no response id={}; retry", it.tpl);
            return Ok(());
        }
        // The server spends the stones either way and says nothing about it.
        for i in &put {
            if c.g.bag_item(*i).is_some_and(|s| s.tpl as i32 == stone && s.qty <= 1) {
                c.g.bag[*i] = None;
            }
        }
        if !answered {
            self.tries = self.tries.saturating_sub(1);
            lg!(c.log, "UPLEVEL TASK12 upgrade rejected (đá ma) id={}; gỡ đá, tách đá mới", it.tpl);
            return Ok(());
        }
        let now = c.g.bag_item(slot).map(|i| i.upgrade).unwrap_or(it.upgrade);
        if now > it.upgrade {
            lg!(c.log, "UPLEVEL TASK12 upgrade ok id={} +{} -> +{}; equip", it.tpl, it.upgrade, now);
            self.tries = 0;
            svc::use_item(&mut c.out, slot as i32);
            c.wait_main().await?;
        } else {
            lg!(c.log, "UPLEVEL TASK12 upgrade fail id={} +{} -> +{}; retry", it.tpl, it.upgrade, now);
        }
        c.sleep(1500).await
    }

    /// Okanechan's "Nhận thưởng thăng cấp" → "Cấp 10": ten level-2 stones, once per character.
    async fn reward(&mut self, c: &mut Client) -> Res<()> {
        if c.g.npc_nearest(OKANE).is_none() {
            // From the head of the list, wherever the pieces were bought.
            let Some(map) = OKANE_MAPS.get(self.okane_at).copied() else {
                lg!(c.log, "UPLEVEL TASK12 OKANE không tìm thấy NPC {}; bỏ qua quà", OKANE);
                self.rewarded = true;
                return Ok(());
            };
            // Her NPC may still be on its way after the map load.
            if c.travel(map).await? && !c.poll_until(2500, |c| c.g.npc_nearest(OKANE).is_some()).await? {
                lg!(c.log, "UPLEVEL TASK12 OKANE map={} không có NPC {}", map, OKANE);
                self.okane_at += 1;
            }
            return Ok(());
        }
        self.reward_tries += 1;
        if self.reward_tries > 2 {
            lg!(c.log, "UPLEVEL TASK12 OKANE reward không nhận được sau 2 lần (có thể đã nhận); bỏ qua, farm đá ở map {}", FARM_MAP);
            self.rewarded = true;
            return Ok(());
        }
        let had = c.g.bag_qty(STONE2);
        let mark = c.g.seq.menu;
        c.npc_open(OKANE).await?;
        lg!(c.log, "UPLEVEL TASK12 OKANE open npc={} stone2={} try={}", OKANE, had, self.reward_tries);
        if !c.poll_until(WAIT, |c| c.g.seq.menu != mark).await? {
            lg!(c.log, "UPLEVEL TASK12 OKANE timeout: không có menu");
            return Ok(());
        }
        let d = c.g.data.clone().unwrap();
        let server = c.g.menu.1.clone();
        let Some((row, sub)) = reward_row(&server, &d.npc_menus[OKANE as usize]) else {
            lg!(c.log, "UPLEVEL TASK12 OKANE menu không có \"thăng cấp\": {:?}", server);
            return Ok(());
        };
        let mark = c.g.seq.menu;
        svc::menu(&mut c.out, 0, OKANE, row, sub.unwrap_or(0));
        lg!(c.log, "UPLEVEL TASK12 OKANE choose row={} sub={:?}", row, sub);
        if sub.is_none() {
            // The levels come as a menu of their own.
            c.poll_until(WAIT, |c| c.g.seq.menu != mark || c.g.bag_qty(STONE2) > had).await?;
            let list = c.g.menu.1.clone();
            let at = list.iter().position(|s| s.to_lowercase().contains("cấp 10") || s.trim() == "10");
            if let Some(i) = at.filter(|_| c.g.seq.menu != mark) {
                svc::menu(&mut c.out, 0, OKANE, i as i32, 0);
                lg!(c.log, "UPLEVEL TASK12 OKANE choose idx={} [{}]", i, list[i]);
            }
        }
        if c.poll_until(WAIT, |c| c.g.bag_qty(STONE2) > had).await? {
            lg!(c.log, "UPLEVEL TASK12 OKANE reward ok stone2 {} -> {}", had, c.g.bag_qty(STONE2));
            self.rewarded = true;
        } else {
            lg!(c.log, "UPLEVEL TASK12 OKANE timeout stone2={}", had);
        }
        Ok(())
    }

    /// Bring "không nhận kinh nghiệm" to `want`. The menu entry is a toggle and only its answer
    /// tells the state, so a wrong answer is clicked again. True = it took the step.
    async fn set_lock(&mut self, c: &mut Client, want: bool) -> Res<bool> {
        let file = marker(c);
        if self.locked == Some(want) {
            if self.lock_tries > 0 {
                let s = if want { "bật (không nhận exp)" } else { "tắt (nhận exp)" };
                lg!(c.log, "UPLEVEL EXPLOCK done name={} level={} state={} tries={}", c.g.name, c.g.level, s, self.lock_tries);
                self.lock_tries = 0;
            }
            // Kept on disk: a run that starts again must know there is a lock to undo.
            if want && !file.exists() {
                let _ = std::fs::write(&file, b"locked\n");
            } else if !want {
                let _ = std::fs::remove_file(&file);
            }
            return Ok(false);
        }
        if c.now() < self.lock_retry {
            return Ok(false);
        }
        if self.lock_tries >= 6 {
            lg!(c.log, "UPLEVEL EXPLOCK không chuyển được trạng thái sau 6 lần; thử lại sau 10 phút");
            self.lock_tries = 0;
            self.lock_retry = c.now() + 600_000;
            return Ok(false);
        }
        if !c.travel(TONE).await? {
            return Ok(true);
        }
        self.lock_tries += 1;
        let seen = self.lock_seen;
        if want {
            let _ = std::fs::write(&file, b"locked\n");
        }
        lg!(c.log, "UPLEVEL EXPLOCK toggle npc={} menu=6 state={:?} want={} level={} try={}", TAJIMA, self.locked, want, c.g.level, self.lock_tries);
        if !c.npc_menu(TAJIMA, 6, 0).await? {
            lg!(c.log, "UPLEVEL EXPLOCK không thấy Tajima (NPC {}) ở map {}", TAJIMA, c.g.map_id);
        }
        let t0 = c.now();
        while self.lock_seen == seen && c.now() - t0 < WAIT {
            c.sleep(100).await?;
            self.read_messages(c);
        }
        if self.lock_seen == seen {
            lg!(c.log, "UPLEVEL EXPLOCK no response from Tajima; retry");
        } else {
            c.sleep(1500).await?;
        }
        Ok(true)
    }

    /// After task 12 experience must flow again: undo our lock, check once at task 13, and look
    /// again whenever experience stands still for five minutes.
    pub async fn unlock_exp(&mut self, c: &mut Client) -> Res<bool> {
        if c.g.ctask_id <= 12 {
            self.exp = (-1, c.now());
            return Ok(false);
        }
        if self.exp.0 != c.g.exp {
            self.exp = (c.g.exp, c.now());
        }
        let stalled = self.locked != Some(false) && c.now() - self.exp.1 >= 300_000;
        if stalled && c.every("exp-stall", 300_000) {
            lg!(c.log, "UPLEVEL EXPLOCK exp đứng yên 300s ở NV{} (exp={}); nghi đang khoá -> về Tajima tắt", c.g.ctask_id, c.g.exp);
        }
        let check = c.g.ctask_id == 13 && self.locked.is_none() && self.farm != Some(false) && c.g.xu == 0;
        if !check && !stalled && self.locked != Some(true) && !marker(c).exists() {
            return Ok(false);
        }
        self.set_lock(c, false).await
    }
}

fn marker(c: &Client) -> std::path::PathBuf {
    let name: String = c.g.name.chars().filter(|c| c.is_ascii_alphanumeric()).collect();
    c.log.dir.join(format!("explock-{}", name))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn exp_lock_answers() {
        assert_eq!(lock_state("Đã bật chức năng không nhận kinh nghiệm"), Some(true));
        assert_eq!(lock_state("Không nhận kinh nghiệm: [Đang tắt]"), Some(false));
        assert_eq!(lock_state("Da tat khong nhan kinh nghiem"), Some(false));
        assert_eq!(lock_state("Bạn nhận được 10 kinh nghiệm"), None);
    }

    #[test]
    fn okane_reward_row() {
        let v = |s: &[&str]| s.iter().map(|s| s.to_string()).collect::<Vec<_>>();
        let tpl = vec![v(&["Đổi lượng 500 lượng", "Lấy xu"]), v(&["Nhận thưởng thăng cấp", "Cấp 10", "Cấp 20"]), v(&["Nói chuyện"])];
        // Template rows follow whatever rows the server puts first.
        assert_eq!(reward_row(&[], &tpl), Some((1, Some(0))));
        assert_eq!(reward_row(&v(&["Sự kiện"]), &tpl), Some((2, Some(0))));
        assert_eq!(reward_row(&v(&["Sự kiện", "Quà thăng cấp"]), &tpl), Some((1, None)));
        assert_eq!(reward_row(&v(&["Sự kiện"]), &tpl[..1]), None, "never a row picked blindly");
    }
}
