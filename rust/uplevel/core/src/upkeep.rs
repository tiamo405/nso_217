//! What keeps a character going between quest steps: experience mushroom, Noel hat, food,
//! potions, skill books, gear found on the way, and the bag clean-up.
//! Sources: `Uplevel35Support.java`, `Uplevel6xGear.java`, `UplevelBagSell.java`,
//! `Uplevel1to35GiftSell.java`, `M35HpPotions.java`.
//!
//! Every `async fn .. -> Res<bool>` answers "did this take the step?": true = start over.

use std::collections::{HashMap, HashSet};

use crate::auto::{Client, Res};
use crate::config::Pump;
use crate::data::{GameData, ItemT};
use crate::game::{Game, Item};
use crate::hub;
use crate::quest::school_map;
use crate::svc;

const MP_POTION: i32 = 20;
const MIN10: u64 = 600_000;
/// Goosho: mushroom (shop 14) and hats (shop 32).
const GOOSHO: i32 = 30;
const GOOSHO_MAP: i32 = 72;
/// Never sold by the clean-up: bags, pet, quest items of the gift box.
const KEEP: [i32; 7] = [215, 229, 829, 742, 383, 242, 523];
/// Yên left alone when buying potions, unless `Client::reserve_yen` says otherwise.
pub const RESERVE_YEN: i32 = 5000;

const WEAPON: [i32; 7] = [-1, 98, 118, 103, 113, 108, 123];
#[rustfmt::skip]
const ARMOR: [i32; 84] = [
    195, 196, 205, 197, 198, 206, 199, 200, 207, 201, 202, 208, 203, 204,
    124, 125, 174, 134, 135, 179, 144, 145, 184, 154, 155, 189, 164, 165,
    126, 127, 175, 136, 137, 180, 146, 147, 185, 156, 157, 190, 166, 167,
    128, 129, 176, 138, 139, 181, 148, 149, 186, 158, 159, 191, 168, 169,
    130, 131, 177, 140, 141, 182, 150, 151, 187, 160, 161, 192, 170, 171,
    132, 133, 178, 142, 143, 183, 152, 153, 188, 162, 163, 193, 172, 173];

/// Food and potion tier for a level: 1, 10, 20 … 50.
pub fn food_level(level: i32) -> i32 {
    (level / 10 * 10).clamp(1, 50)
}

/// Measured shop prices in yên of an HP/MP potion, by its level.
pub fn potion_price(level: i32) -> i32 {
    match level {
        50.. => 1000,
        30.. => 500,
        _ => 100,
    }
}

/// How many potions to buy: `want`, 50 a time at most, the reserve untouched.
pub fn affordable(yen: i32, reserve: i32, price: i32, want: i32) -> i32 {
    want.min(50).min((yen - reserve).max(0) / price.max(1)).max(0)
}

/// Class a weapon of the gear table belongs to (five tiers each), or 0.
fn weapon_class(id: i32) -> i32 {
    (1..7).find(|c| (0..=4).contains(&(WEAPON[*c as usize] - id))).unwrap_or(0)
}

fn in_table(id: i32) -> bool {
    ARMOR.contains(&id) || weapon_class(id) > 0
}

/// In the gear table and wearable now, by level, gender and class.
fn wearable(g: &Game, id: i16) -> bool {
    let d = g.d();
    let Some(t) = d.item(id) else { return false };
    let id = id as i32;
    if !in_table(id) || !(0..=9).contains(&t.typ) || t.level as i32 > g.level || (t.gender != 2 && t.gender != g.gender) {
        return false;
    }
    // Tasks 12 and 13 upgrade and check the weapon, the 124/125 and the 174 being worn.
    if g.ctask_id <= 13 && matches!(t.typ, 1 | 8 | 9) {
        return false;
    }
    t.typ != 1 || weapon_class(id) == g.class_id
}

/// `Uplevel6xGear.wantGear`: wearable now, and better than what is worn.
pub fn want_gear(g: &Game, id: i16) -> bool {
    let d = g.d();
    let Some(t) = d.item(id).filter(|_| wearable(g, id)) else { return false };
    let worn = g.body[t.typ as usize].and_then(|i| d.item(i.tpl)).map(|t| t.level).unwrap_or(-1);
    worn < t.level
}

/// Worth taking from the ground: not when the bag already holds one (`gear` deals with that first).
pub fn pick_gear(g: &Game, id: i16) -> bool {
    want_gear(g, id) && !g.bag.iter().flatten().any(|i| i.tpl == id && !i.lock)
}

/// Skill name as it appears inside a book's name.
fn core_name(s: &str) -> String {
    s.to_lowercase().replace("chiêu ", "").replace("nhẫn thuật ", "").trim().to_string()
}

fn learned(g: &Game, tpl: u16) -> bool {
    g.skill_of_tpl(tpl).and_then(|id| g.d().skill(id)).is_some_and(|s| s.point > 0)
}

/// `UplevelBagSell.keepBook`: a skill book that may still be of use.
fn keep_book(g: &Game, t: &ItemT, name: &str) -> bool {
    if t.typ != 27 {
        return false;
    }
    if t.level as i32 > g.level || g.class_id == 0 {
        return true;
    }
    let d: &GameData = g.d();
    let Some(cls) = d.classes.get(g.class_id as usize) else { return true };
    let name = name.to_lowercase();
    cls.tpls.iter().any(|s| {
        let core = core_name(&d.skill_tpls[*s as usize].name);
        !core.is_empty() && name.contains(&core) && !learned(g, *s)
    })
}

/// Skill of the class a book teaches: the longest name found in the book's.
fn skill_for_book(g: &Game, name: &str) -> Option<u16> {
    let d = g.d();
    let name = name.to_lowercase();
    d.classes
        .get(g.class_id as usize)?
        .tpls
        .iter()
        .map(|s| (core_name(&d.skill_tpls[*s as usize].name), *s))
        .filter(|(n, _)| n.chars().count() > 2 && name.contains(n.as_str()))
        .max_by_key(|(n, _)| n.len())
        .map(|(_, s)| s)
}

#[derive(Default)]
pub struct Upkeep {
    mushroom_fails: u32,
    mushroom_retry: u64,
    /// Noel hat, reindeer: when to look again, uses so far.
    wear_at: [u64; 2],
    wear_tries: [u32; 2],
    pump_at: u64,
    /// Lãnh dược: when to try again, uses in a row that showed no effect.
    lanh_at: u64,
    lanh_tries: u32,
    food_level: i32,
    food_box: bool,
    food_bought: u64,
    books: HashMap<i16, u32>,
    gear_tries: HashMap<(usize, i16), u32>,
    /// Food level the bag was last cleaned at.
    cleaned: i32,
    skill_at: (i32, u64),
    potion_fails: u32,
    potion_retry: u64,
    potion_cap: i32,
}

impl Client {
    /// Ask for the contents of the chest and wait for them (`refreshBox`).
    pub async fn load_box(&mut self) -> Res<bool> {
        self.g.boxx = None;
        svc::request_item(&mut self.out, 4);
        self.poll_until(5000, |c| c.g.boxx.is_some()).await
    }

    pub async fn wait_bag(&mut self, tpl: i32, ms: u64) -> Res<Option<usize>> {
        self.poll_until(ms, |c| c.g.bag_find(tpl).is_some()).await?;
        Ok(self.g.bag_find(tpl))
    }

    /// `takeFromBox`: move an item from the chest to the bag unless it is there already.
    pub async fn take_from_box(&mut self, tpl: i32) -> Res<Option<usize>> {
        if let Some(i) = self.g.bag_find(tpl) {
            return Ok(Some(i));
        }
        if !self.load_box().await? {
            lg!(self.log, "BOX không tải được rương khi tìm item id={}", tpl);
            return Ok(None);
        }
        let Some(b) = self.g.box_find(tpl) else { return Ok(None) };
        lg!(self.log, "BOX -> bag id={} boxIndex={}", tpl, b);
        svc::item_box_to_bag(&mut self.out, b as i32);
        self.wait_bag(tpl, 5000).await
    }

    /// Open a shop at an NPC of this map; its list ends up in `g.shop`.
    pub async fn open_shop(&mut self, npc: i32, option: i32, typ: i32) -> Res<bool> {
        self.g.shop = None;
        if !self.npc_menu(npc, 0, option).await? {
            return Ok(false);
        }
        svc::request_item(&mut self.out, typ);
        self.poll_until(5000, |c| c.g.shop.as_ref().is_some_and(|s| s.0 as i32 == typ)).await
    }

    /// Place of an item in the open shop.
    pub fn offer(&self, tpl: i32) -> Option<i32> {
        self.g.shop.as_ref()?.1.iter().find(|o| o.1 as i32 == tpl).map(|o| o.0 as i32)
    }

    /// Use the item in a bag slot; true when the slot changed (used up, one less, or swapped).
    pub async fn use_slot(&mut self, slot: usize, ms: u64) -> Res<bool> {
        let Some(before) = self.g.bag_item(slot) else { return Ok(false) };
        svc::use_item(&mut self.out, slot as i32);
        self.poll_until(ms, |c| c.g.bag_item(slot).map(|i| (i.tpl, i.qty)) != Some((before.tpl, before.qty))).await
    }

    /// Sell from a slot; true when the shop took it (`SELL_TIMEOUT_MS`).
    pub async fn sell_slot(&mut self, slot: usize, qty: i32) -> Res<bool> {
        let Some(before) = self.g.bag_item(slot) else { return Ok(false) };
        svc::sale_item(&mut self.out, slot as i32, qty);
        self.poll_until(1500, |c| c.g.bag_item(slot).map(|i| (i.tpl, i.qty)) != Some((before.tpl, before.qty))).await
    }

    /// Drink the best potion of a type the level allows (16 HP, 17 MP).
    pub fn drink(&mut self, typ: i8) -> bool {
        let best = (0..self.g.bag.len())
            .filter_map(|i| Some((i, self.g.bag_tpl(i)?.1)))
            .filter(|(_, t)| t.typ == typ && t.level as i32 <= self.g.level)
            .max_by_key(|(_, t)| t.level);
        if let Some((slot, _)) = best {
            svc::use_item(&mut self.out, slot as i32);
        }
        best.is_some()
    }

    /// Automatic potions and food for the level (`ensureFood`, thresholds).
    pub fn auto_use(&mut self) {
        let lv = food_level(self.g.level);
        let high = self.g.level >= 30;
        self.food_level = lv;
        let own = |p: Option<Pump>| p.filter(|_| high).map(|p| p.pct);
        self.hp_pct = own(self.sh.opts.auto_hp).or(Some(if high { 50 } else { lv }));
        self.mp_pct = own(self.sh.opts.auto_mp).or(Some(if high { 20 } else { lv }));
    }

    /// Buy potions at NPC 3 (shop 7) of this map: the offer with the highest `rank`, up to
    /// `want` of them. `None` = nothing came, the reason is in the log.
    pub async fn buy_potions(&mut self, want: i32, rank: impl Fn(i16, &ItemT) -> Option<i32>) -> Res<Option<i32>> {
        if !self.sh.opts.buy {
            return Ok(None);
        }
        if !self.open_shop(3, 0, 7).await? {
            lg!(self.log, "HPPOT shop 7 không phản hồi (map {})", self.g.map_id);
            return Ok(None);
        }
        let d = self.g.data.clone().unwrap();
        let list = self.g.shop.clone().map(|s| s.1).unwrap_or_default();
        let best = list.iter().filter_map(|o| Some((rank(o.1, d.item(o.1)?)?, o))).max_by_key(|o| o.0);
        let Some((_, &(idx, tpl))) = best else {
            lg!(self.log, "HPPOT shop không có loại bình cần mua: {:?}", list);
            return Ok(None);
        };
        let price = potion_price(d.item(tpl).unwrap().level as i32);
        let n = affordable(self.g.yen, self.reserve_yen, price, want);
        if n < 1 {
            lg!(self.log, "HPPOT không đủ yên (yên={} dự trữ={} giá={})", self.g.yen, self.reserve_yen, price);
            return Ok(None);
        }
        let before = self.g.bag_qty(tpl as i32);
        lg!(self.log, "HPPOT mua {} id={} sl={} yên={} shopIndex={}", d.item_name(tpl), tpl, n, self.g.yen, idx);
        svc::buy_item(&mut self.out, 7, idx as i32, n);
        self.poll_until(8000, |c| c.g.bag_qty(tpl as i32) > before).await?;
        let got = self.g.bag_qty(tpl as i32) - before;
        lg!(self.log, "HPPOT kho {} -> {} yên={}", before, before + got, self.g.yen);
        Ok(Some(got).filter(|n| *n > 0))
    }
}

impl Upkeep {
    /// What `As35` looks after before every step of a quest, from task 18 on.
    pub async fn round(&mut self, c: &mut Client) -> Res<bool> {
        Ok(self.mushroom(c, 0).await?
            || self.hat(c).await?
            || self.reindeer(c).await?
            || self.lanh(c).await?
            || self.pump(c).await?
            || self.food(c).await?
            || self.books(c).await?
            || self.clean_bag(c).await?
            || self.gear(c).await?)
    }

    /// 100 HP and 50 MP potions of level 30 from NPC 3 of `shop_map`.
    /// True = go on: stocked, or not worth trying again now.
    pub async fn stock(&mut self, c: &mut Client, shop_map: i32) -> Res<bool> {
        let count = |c: &Client, typ: i8| -> i32 {
            let lv30 = |i: usize| c.g.bag_tpl(i).filter(|(_, t)| t.typ == typ && t.level == 30).map(|(i, _)| i.qty.max(1));
            (0..c.g.bag.len()).filter_map(lv30).sum()
        };
        let (mut hp, mut mp) = (count(c, 16), count(c, 17));
        // Past task 23 the operator's own settings replace this stock (`pump`).
        if c.g.ctask_id > 23 {
            hp = if c.sh.opts.auto_hp.is_some() { 50 } else { hp };
            mp = if c.sh.opts.auto_mp.is_some() { 25 } else { mp };
        }
        if (hp >= 50 && mp >= 25) || !c.sh.opts.buy {
            return Ok(true);
        }
        if c.now() < self.potion_retry {
            return Ok(self.potion_fails >= 3);
        }
        if self.potion_fails >= 3 {
            self.potion_fails = 0;
        }
        if affordable(c.g.yen, c.reserve_yen, 500, 10) < 10 {
            lg!(c.log, "HPPOT không đủ yên mua bình lv30 (yên={}), kho HP={} MP={} -> đánh luôn, 600s sau xem lại", c.g.yen, hp, mp);
            self.potion_fails = 3;
            self.potion_retry = c.now() + 600_000;
            return Ok(true);
        }
        if !c.travel(shop_map).await? {
            return Ok(false);
        }
        if self.potion_cap == 0 {
            self.potion_cap = 50;
        }
        let lv = c.g.level;
        let mut ok = true;
        if hp < 50 {
            let rank = |_: i16, t: &ItemT| {
                (t.typ == 16 && t.level as i32 <= lv).then_some(if t.level == 30 { 1000 } else { t.level as i32 })
            };
            ok &= c.buy_potions((100 - hp).min(self.potion_cap), rank).await?.is_some();
        }
        if mp < 25 {
            let rank = |id: i16, t: &ItemT| {
                (id as i32 == MP_POTION || (t.typ == 17 && t.level == 30)).then_some((id as i32 == MP_POTION) as i32)
            };
            ok &= c.buy_potions((50 - mp).min(self.potion_cap), rank).await?.is_some();
        }
        if ok {
            self.potion_fails = 0;
        } else {
            self.potion_fails += 1;
            self.potion_cap = (self.potion_cap / 2).max(10);
            let wait = if self.potion_fails >= 3 { 600_000 } else { 30_000 };
            self.potion_retry = c.now() + wait;
            lg!(c.log, "HPPOT mua lỗi lần {}/3 -> thử lại sau {}s", self.potion_fails, wait / 1000);
        }
        Ok(false)
    }

    /// Experience ×2: use a mushroom, bought for 10 lượng when there is none. `reserve` lượng
    /// are kept for task 12.
    pub async fn mushroom(&mut self, c: &mut Client, reserve: i32) -> Res<bool> {
        const ITEM: i32 = 248;
        const PRICE: i32 = 10;
        if c.g.has_eff(22) || c.now() < self.mushroom_retry {
            return Ok(false);
        }
        if c.g.bag_find(ITEM).is_none() {
            if !c.sh.opts.buy || c.g.luong < PRICE + reserve {
                self.mushroom_retry = c.now() + MIN10;
                if c.sh.opts.buy {
                    lg!(c.log, "MUSHROOM không đủ lượng={} (giữ {} cho nhiệm vụ 12), thử lại sau 10 phút", c.g.luong, reserve);
                }
                return Ok(false);
            }
            if c.g.npc_nearest(GOOSHO).is_none() && c.g.map_id != GOOSHO_MAP {
                if c.hold_map {
                    return Ok(false);
                }
                c.travel(GOOSHO_MAP).await?;
                return Ok(true);
            }
            c.open_shop(GOOSHO, 0, 14).await?;
            let Some(idx) = c.offer(ITEM) else {
                lg!(c.log, "MUSHROOM không thấy trong shop 14, thử lại sau 10 phút");
                self.mushroom_retry = c.now() + MIN10;
                return Ok(false);
            };
            lg!(c.log, "MUSHROOM mua shopIndex={} lượng={}", idx, c.g.luong);
            svc::buy_item(&mut c.out, 14, idx, 1);
            if c.wait_bag(ITEM, 5000).await?.is_none() {
                lg!(c.log, "MUSHROOM mua xong nhưng chưa thấy trong hành trang, thử lại sau 1 phút");
                self.mushroom_retry = c.now() + 60_000;
                return Ok(false);
            }
        }
        let Some(slot) = c.g.bag_find(ITEM) else { return Ok(false) };
        let before = c.g.bag_qty(ITEM);
        svc::use_item(&mut c.out, slot as i32);
        let ok = c.poll_until(8000, |c| c.g.has_eff(22) || c.g.bag_qty(ITEM) < before).await?;
        lg!(c.log, "MUSHROOM dùng {} lượng={}", if ok { "xong" } else { "bị timeout" }, c.g.luong);
        self.mushroom_fails = if ok { 0 } else { self.mushroom_fails + 1 };
        // One dose lasts five hours: the pause only covers an effect the server did not report.
        if ok || self.mushroom_fails >= 3 {
            self.mushroom_fails = 0;
            self.mushroom_retry = c.now() + MIN10;
        }
        Ok(true)
    }

    /// Noel hat (item 351/352 by gender) from Goosho's fashion shop.
    pub async fn hat(&mut self, c: &mut Client) -> Res<bool> {
        let male = c.g.d().item(351).map(|t| t.gender) == Some(c.g.gender);
        let buy = c.sh.opts.hat;
        self.wear(c, 0, "NOEL", if male { 351 } else { 352 }, 32, 0, buy).await
    }

    /// Tuần lộc (742, one month) from Goosho's shop 14.
    pub async fn reindeer(&mut self, c: &mut Client) -> Res<bool> {
        let buy = c.sh.opts.reindeer;
        self.wear(c, 1, "TUAN LOC", 742, 14, 1000, buy).await
    }

    /// Worn, else from the bag or the chest, else bought when `buy` and `luong` allow. Only above
    /// level 20: these must not eat what a beginner has.
    #[allow(clippy::too_many_arguments)]
    async fn wear(&mut self, c: &mut Client, k: usize, tag: &str, id: i32, shop: i32, luong: i32, buy: bool) -> Res<bool> {
        if c.g.level <= 20 || c.now() < self.wear_at[k] {
            return Ok(false);
        }
        if c.g.body_find(id).is_some() {
            if self.wear_at[k] == 0 {
                lg!(c.log, "{} đang đeo id={}", tag, id);
            }
            // It may run out while we play.
            self.wear_at[k] = c.now() + 3_600_000;
            return Ok(false);
        }
        // Whatever goes wrong below: not again in this run.
        let give_up = u64::MAX;
        if self.wear_tries[k] >= 3 {
            lg!(c.log, "{} dùng không được, bỏ qua id={}", tag, id);
            self.wear_at[k] = give_up;
            return Ok(false);
        }
        let mut slot = c.take_from_box(id).await?;
        if slot.is_none() {
            if !buy || !c.sh.opts.buy || c.g.luong < luong {
                if buy && c.sh.opts.buy {
                    lg!(c.log, "{} thiếu lượng mua id={} luong={} cần={}", tag, id, c.g.luong, luong);
                }
                self.wear_at[k] = give_up;
                return Ok(false);
            }
            if c.g.map_id != GOOSHO_MAP {
                if !c.hold_map {
                    c.travel(GOOSHO_MAP).await?;
                }
                return Ok(!c.hold_map);
            }
            c.open_shop(GOOSHO, 0, shop).await?;
            if let Some(idx) = c.offer(id) {
                lg!(c.log, "{} mua id={} shopIndex={} luong={}", tag, id, idx, c.g.luong);
                svc::buy_item(&mut c.out, shop, idx, 1);
                slot = c.wait_bag(id, 5000).await?;
                if slot.is_none() {
                    slot = c.take_from_box(id).await?;
                }
            }
        }
        let Some(slot) = slot else {
            lg!(c.log, "{} không có / không mua được id={}, bỏ qua", tag, id);
            self.wear_at[k] = give_up;
            return Ok(false);
        };
        self.wear_tries[k] += 1;
        let ok = c.use_slot(slot, 8000).await?;
        lg!(c.log, "{} dùng id={} {}", tag, id, if ok { "xong" } else { "chưa thấy phản hồi" });
        if ok {
            self.wear_at[k] = c.now() + 3_600_000;
        }
        Ok(true)
    }

    /// Lãnh dược (item 1080, effect 45 for 6 hours): not in Java, as `rust/nvhn` (`lanh.rs`). At night
    /// the server puts effect 44 on everyone: half the damage and healing. Same shop as Tuần lộc.
    pub async fn lanh(&mut self, c: &mut Client) -> Res<bool> {
        const ITEM: i32 = 1080;
        // Measured on nsm1.
        const PRICE: i32 = 50;
        let o = c.sh.clone();
        let night = o.opts.lanh_any_hour || hub::cold_night(hub::epoch());
        if !o.opts.lanh || !night || c.g.level <= 20 || c.hold_map || c.now() < self.lanh_at || c.g.has_eff(45) {
            return Ok(false);
        }
        self.lanh_at = c.now() + MIN10;
        // Never pay on and on for something that does not show.
        if self.lanh_tries >= 3 {
            return Ok(false);
        }
        let luong = c.g.luong;
        let mut slot = c.take_from_box(ITEM).await?;
        if slot.is_none() {
            if !o.opts.buy || luong < PRICE {
                lg!(c.log, "RUST LANH DUOC: không mua (lượng={}, cần {}), 10 phút sau xem lại", luong, PRICE);
                return Ok(false);
            }
            if c.g.map_id != GOOSHO_MAP {
                self.lanh_at = 0;
                c.travel(GOOSHO_MAP).await?;
                return Ok(true);
            }
            c.open_shop(GOOSHO, 0, 14).await?;
            if let Some(idx) = c.offer(ITEM) {
                lg!(c.log, "RUST LANH DUOC: mua id={} shopIndex={} lượng={}", ITEM, idx, luong);
                svc::buy_item(&mut c.out, 14, idx, 1);
                slot = c.wait_bag(ITEM, 5000).await?;
            }
        }
        let Some(slot) = slot else {
            lg!(c.log, "RUST LANH DUOC: không mua được, 10 phút sau thử lại");
            self.lanh_tries += 1;
            return Ok(true);
        };
        svc::use_item(&mut c.out, slot as i32);
        let ok = c.poll_until(5000, |c| c.g.has_eff(45)).await?;
        self.lanh_tries = if ok { 0 } else { self.lanh_tries + 1 };
        lg!(c.log, "RUST LANH DUOC: {} lượng {} -> {}", if ok { "đã có hiệu ứng," } else { "dùng xong chưa thấy hiệu ứng," }, luong, c.g.luong);
        Ok(true)
    }

    /// The operator's own potions: when fewer than 10 are left and Kiriko stands on this map (a
    /// school or a village), buy up to `pot_stock`. Never travels for them.
    async fn pump(&mut self, c: &mut Client) -> Res<bool> {
        let o = c.sh.clone();
        let want = [o.opts.auto_hp, o.opts.auto_mp].into_iter().flatten().filter_map(|p| p.usable(c.g.level)).find(|id| c.g.bag_qty(*id) < 10);
        let Some(id) = want else { return Ok(false) };
        if !o.opts.buy || c.now() < self.pump_at || c.g.npc_nearest(3).is_none() {
            return Ok(false);
        }
        let n = o.opts.pot_stock - c.g.bag_qty(id);
        if c.buy_potions(n, |i, _| (i as i32 == id).then_some(0)).await?.is_none() {
            self.pump_at = c.now() + 120_000;
        }
        Ok(true)
    }

    /// Two portions of the level's food, from the chest or the school's shop. Eating is
    /// automatic (`Client::food_level`).
    pub async fn food(&mut self, c: &mut Client) -> Res<bool> {
        let lv = food_level(c.g.level);
        if self.food_level != lv {
            self.food_level = lv;
            self.food_box = false;
        }
        if c.g.food_slot(lv).is_some() {
            return Ok(false);
        }
        if !self.food_box {
            self.food_box = true;
            c.load_box().await?;
            let d = c.g.data.clone().unwrap();
            let is = |t: i16| d.item(t).is_some_and(|t| t.typ == 18 && t.level as i32 == lv);
            let at = c.g.boxx.as_ref().and_then(|b| b.iter().position(|s| s.is_some_and(|i| is(i.tpl))));
            if let Some(b) = at {
                lg!(c.log, "FOOD rương -> túi level={} boxIndex={}", lv, b);
                svc::item_box_to_bag(&mut c.out, b as i32);
                c.sleep(1500).await?;
                return Ok(true);
            }
        }
        if !c.sh.opts.buy || c.now() - self.food_bought < 30_000 {
            return Ok(false);
        }
        if c.hold_map {
            if c.every("food-hold", 60_000) {
                lg!(c.log, "FOOD hết thức ăn level={} nhưng đang ở map ẩn {}, mua sau khi ra", lv, c.g.map_id);
            }
            return Ok(false);
        }
        if !c.travel(school_map(c.g.class_id)).await? {
            return Ok(true);
        }
        self.food_bought = c.now();
        self.buy_food(c, lv, 2 - c.g.food_count(lv).1).await?;
        Ok(true)
    }

    async fn buy_food(&mut self, c: &mut Client, lv: i32, n: i32) -> Res<()> {
        let idx = if lv == 50 { 7 } else { lv / 10 };
        if !c.npc_menu(4, 0, 0).await? {
            return Ok(());
        }
        svc::buy_item(&mut c.out, 9, idx, n);
        lg!(c.log, "FOOD mua level={} sl={} shopIndex={}", lv, n, idx);
        if !c.poll_until(10_000, |c| c.g.food_slot(lv).is_some()).await? {
            lg!(c.log, "FOOD mua timeout level={} yên={}, tiếp tục nhiệm vụ", lv, c.g.yen);
        }
        Ok(())
    }

    /// `Code.run` 665-690: before task 9 food is only bought in passing, where NPC 4 stands.
    pub async fn food_in_passing(&mut self, c: &mut Client) -> Res<bool> {
        let g = &c.g;
        if g.ctask_id <= 3
            || !c.sh.opts.buy
            || g.food_slot(1).is_some()
            || g.free_slots() <= 1
            || g.npc_nearest(4).is_none()
            || c.now() - self.food_bought < 30_000
        {
            return Ok(false);
        }
        let n = if g.has_eff_type(0) { 1 } else { 2 };
        self.food_bought = c.now();
        self.buy_food(c, 1, n).await?;
        Ok(true)
    }

    /// Learn the class's skill books lying in the bag.
    pub async fn books(&mut self, c: &mut Client) -> Res<bool> {
        let d = c.g.data.clone().unwrap();
        for slot in 0..c.g.bag.len() {
            let Some((it, t)) = c.g.bag_tpl(slot) else { continue };
            if t.level as i32 > c.g.level || self.books.get(&it.tpl).is_some_and(|n| *n >= 3) {
                continue;
            }
            let name = d.item_name(it.tpl);
            let Some(sk) = skill_for_book(&c.g, name) else { continue };
            if learned(&c.g, sk) {
                continue;
            }
            *self.books.entry(it.tpl).or_default() += 1;
            lg!(c.log, "BOOK học {} id={} -> skill {}", name, it.tpl, d.skill_tpls[sk as usize].name);
            let ok = c.use_slot(slot, 5000).await?;
            lg!(c.log, "BOOK {} slot={}", if ok { "đã học" } else { "dùng không phản hồi" }, slot);
            c.choose_skill();
            return Ok(true);
        }
        Ok(false)
    }

    /// Pick the fighting skill again after a level-up, a new skill, or every 5 s.
    pub fn skills(&mut self, c: &mut Client) {
        if c.g.level != self.skill_at.0 || c.now() - self.skill_at.1 > 5000 {
            self.skill_at = (c.g.level, c.now());
            c.choose_skill();
        }
    }

    /// Wear the better gear found on the way and sell what it replaces. Gear no better than what
    /// is worn is looked at too: junk (level 30 and up, 5 yên) left in the bag is sold.
    pub async fn gear(&mut self, c: &mut Client) -> Res<bool> {
        let d = c.g.data.clone().unwrap();
        // Tries belong to the item in the slot: the next one to land there starts afresh.
        self.gear_tries.retain(|(i, tpl), _| c.g.bag_item(*i).is_some_and(|it| it.tpl == *tpl));
        let sell = c.sh.opts.sell;
        let left = |it: &Item| sell && it.upgrade == 0 && wearable(&c.g, it.tpl) && d.item(it.tpl).is_some_and(|t| t.level >= 30);
        let found = (0..c.g.bag.len()).find(|i| {
            c.g.bag_item(*i).is_some_and(|it| {
                !it.lock && (want_gear(&c.g, it.tpl) || left(&it)) && self.gear_tries.get(&(*i, it.tpl)).is_none_or(|n| *n < 3)
            })
        });
        let Some(slot) = found else { return Ok(false) };
        let it = c.g.bag_item(slot).unwrap();
        let t = d.item(it.tpl).copied().unwrap();
        let name = d.item_name(it.tpl);
        let same = |c: &Client| c.g.bag_item(slot).map(|i| i.tpl) == Some(it.tpl);
        // Its price tells junk (5 yên) from gear.
        c.g.bag[slot].as_mut().unwrap().sale = -1;
        for _ in 0..4 {
            svc::request_item_info(&mut c.out, 3, slot as i32);
            if c.poll_until(3000, |c| !same(c) || c.g.bag_item(slot).unwrap().sale >= 0).await? {
                break;
            }
        }
        if !same(c) {
            return Ok(true);
        }
        let price = c.g.bag_item(slot).unwrap().sale;
        let tries = self.gear_tries.entry((slot, it.tpl)).or_default();
        if price < 0 {
            lg!(c.log, "UPLEVEL GEAR LOOT id={} ô={}: server không trả giá, bỏ qua", it.tpl, slot);
            *tries = 3;
            return Ok(true);
        }
        if t.level >= 30 && price == 5 {
            *tries = 3;
            if c.sh.opts.sell {
                lg!(c.log, "UPLEVEL GEAR LOOT id={} {} giá={} -> bán (ô {}, yên={})", it.tpl, name, price, slot, c.g.yen);
                c.sell_slot(slot, 1).await?;
            }
            return Ok(true);
        }
        if !want_gear(&c.g, it.tpl) {
            // Good, but no better than what is worn: kept.
            *tries = 3;
            return Ok(true);
        }
        *tries += 1;
        let old = c.g.body[t.typ as usize];
        lg!(
            c.log,
            "UPLEVEL GEAR EQUIP slot={} id={} {} lv{} +{} (cũ: {})",
            t.typ,
            it.tpl,
            name,
            t.level,
            it.upgrade,
            old.map(|o| format!("{} {} +{}", o.tpl, d.item_name(o.tpl), o.upgrade)).unwrap_or("trống".into())
        );
        svc::use_item(&mut c.out, slot as i32);
        let worn = c.poll_until(1500, |c| c.g.body[t.typ as usize].map(|i| i.tpl) == Some(it.tpl)).await?;
        if !worn {
            lg!(c.log, "UPLEVEL GEAR EQUIP CHƯA thấy trên người id={}", it.tpl);
            return Ok(true);
        }
        let Some(old) = old.filter(|o| (94..=208).contains(&o.tpl) && c.sh.opts.sell) else { return Ok(true) };
        let Some(i) = c.g.bag_find(old.tpl as i32) else { return Ok(true) };
        if c.g.bag_item(i).unwrap().upgrade > 0 {
            lg!(c.log, "UPLEVEL GEAR SELL bỏ qua đồ cũ id={} (đã nâng cấp, server không mua)", old.tpl);
        } else {
            let ok = c.sell_slot(i, 1).await?;
            lg!(c.log, "UPLEVEL GEAR SELL đồ cũ id={} ô={} {} yên={}", old.tpl, i, if ok { "xong" } else { "server KHÔNG mua" }, c.g.yen);
        }
        Ok(true)
    }

    /// On entering the game and at every new food level: sell the ids of `delllllllllll.txt`
    /// and the food below the level.
    pub async fn clean_bag(&mut self, c: &mut Client) -> Res<bool> {
        let lv = food_level(c.g.level);
        if self.cleaned == lv || !c.sh.opts.sell {
            return Ok(false);
        }
        if sell_list(c, "UPLEVEL SELL", lv).await? {
            self.cleaned = lv;
        }
        Ok(true)
    }
}

/// Sell every listed item, last slot first; food below `food` too. False = died meanwhile.
pub async fn sell_list(c: &mut Client, tag: &str, food: i32) -> Res<bool> {
    let d = c.g.data.clone().unwrap();
    let sh = c.sh.clone();
    let mut skip: HashSet<usize> = HashSet::new();
    let mut sold = 0;
    loop {
        if c.g.hp <= 0 {
            return Ok(false);
        }
        let next = (0..c.g.bag.len()).rev().filter(|i| !skip.contains(i)).find(|i| {
            c.g.bag_tpl(*i).is_some_and(|(it, t)| {
                let id = it.tpl as i32;
                (t.typ == 18 && (t.level as i32) < food)
                    || (sh.del_ids.contains(&id) && !KEEP.contains(&id) && !keep_book(&c.g, &t, d.item_name(it.tpl)))
            })
        });
        let Some(slot) = next else { break };
        let it = c.g.bag_item(slot).unwrap();
        lg!(c.log, "{} bán id={} {} ô {} sl={} locked={}", tag, it.tpl, d.item_name(it.tpl), slot, it.qty, it.lock);
        if c.sell_slot(slot, it.qty).await? {
            sold += 1;
        } else {
            lg!(c.log, "{} server không bán id={} ô {}; bỏ qua", tag, it.tpl, slot);
            skip.insert(slot);
        }
    }
    lg!(c.log, "{} xong level={} đã bán={} bỏ qua={}", tag, c.g.level, sold, skip.len());
    Ok(true)
}

#[cfg(test)]
mod tests {
    use super::*;
    use crate::game::tests::game_with_data;

    #[test]
    fn numbers() {
        assert_eq!([1, 9, 10, 29, 34, 77].map(food_level), [1, 1, 10, 20, 30, 50]);
        assert_eq!(affordable(5000, RESERVE_YEN, 100, 20), 0);
        assert_eq!(affordable(5950, RESERVE_YEN, 100, 20), 9);
        assert_eq!(affordable(1_000_000, RESERVE_YEN, 500, 200), 50);
        assert_eq!([94, 98, 99, 119, 123, 124].map(weapon_class), [1, 1, 3, 6, 6, 0]);
    }

    #[test]
    fn cold_medicine_ids() {
        let Some(g) = game_with_data() else { return };
        let d = g.d();
        assert_eq!(d.item_name(1080).to_lowercase(), "lãnh dược");
        let i = d.effs.iter().position(|e| e.id == 45).unwrap();
        assert!(d.eff_names[i].to_lowercase().contains("lãnh dược"), "{}", d.eff_names[i]);
    }

    #[test]
    fn gear_wanted() {
        let Some(mut g) = game_with_data() else { return };
        let item = |tpl| Some(Item { tpl, lock: true, upgrade: 0, expires: false, qty: 1, sale: -1 });
        g.class_id = 1;
        g.level = 20;
        g.ctask_id = 15;
        // Kiếm weapons: tiers 94 (lv10), 95 (lv20), 96 (lv30).
        g.body[1] = item(94);
        assert!(want_gear(&g, 95) && !want_gear(&g, 94) && !want_gear(&g, 96));
        assert!(!want_gear(&g, 115), "another class's weapon");
        assert!(pick_gear(&g, 95));
        g.bag = vec![item(95).map(|i| Item { lock: false, ..i })];
        assert!(!pick_gear(&g, 95), "one is in the bag already");
        g.ctask_id = 13;
        assert!(!want_gear(&g, 95), "task 12/13 weapon stays");
        // Clothes of the other gender.
        g.ctask_id = 15;
        g.level = 25;
        let (a, b) = (g.d().item(126).unwrap().gender, g.d().item(127).unwrap().gender);
        assert_ne!(a, b);
        g.gender = a;
        assert!(want_gear(&g, 126) && !want_gear(&g, 127));
    }

    #[test]
    fn books_kept_and_learned() {
        let Some(mut g) = game_with_data() else { return };
        g.class_id = 1;
        g.level = 10;
        let d = g.data.clone().unwrap();
        // Book 40 teaches the first Kiếm skill, book 49 the first Phi tiêu one.
        let (own, other) = (d.item(40).unwrap(), d.item(49).unwrap());
        let s = skill_for_book(&g, d.item_name(40)).expect("skill of book 40");
        assert_eq!(s, d.classes[1].tpls[0]);
        assert!(keep_book(&g, own, d.item_name(40)));
        assert!(!keep_book(&g, other, d.item_name(49)));
        g.skills.push(d.skill_tpls[s as usize].skills[1]);
        assert!(!keep_book(&g, own, d.item_name(40)), "already learned");
        g.level = 5;
        assert!(keep_book(&g, other, d.item_name(49)), "book above the level");
    }
}
