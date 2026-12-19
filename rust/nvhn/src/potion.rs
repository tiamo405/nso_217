//! Buy HP / MP potions with yên and keep a stock (not in the NVHN Java bot).
//!
//! Drinking is `Code.java:489-512` (`Char.isAHP/aHpValue`, `isAMP/aMpValue`), already in
//! `Client::common_tick` behind `opts.auto_hp` / `opts.auto_mp`. This module only buys,
//! the way `uplevel35/src/tasks/M35HpPotions.java` + `uplevel35to49/Uplevel49Task.java`
//! do: **only while standing in a school or a village** (where the character comes back
//! after a death and between daily tasks, so no detour away from the fight), at Kiriko
//! (NPC 3, menu 0 "Dược phẩm (Yên)" → shop 7), at most 50 a purchase, keeping a yên reserve.
//!
//! Potions (checked in the nsm1 data): HP 3x = 15 "Bình HP vừa" (lv30), HP 5x = 16 "Bình
//! HP lớn" (lv50), MP 3x = 20 "Bình MP vừa" (lv30), MP 5x = 21 "Bình MP lớn" (lv50). A
//! character below the chosen potion's level buys the 3x one instead (the game refuses
//! the 5x below lv50); below lv30 it buys nothing.
//!
//! Packets: `menu(0, 3, 0, 0)` + `requestItem(7)` (Service.java:483/530) and
//! `buyItem(7, index, n)` (Service.java:373), as `M35HpPotions.ensureStock`.

use crate::auto::{Client, Res};
use crate::lg;
use crate::route::{is_lang, is_truong};
use crate::svc;

pub const HP_3X: i32 = 15;
pub const HP_5X: i32 = 16;
pub const MP_3X: i32 = 20;
pub const MP_5X: i32 = 21;
const KIRIKO: i32 = 3;
const SHOP: i8 = 7;
/// Buy again below this many.
const MIN: i32 = 10;
const MAX_BUY: i32 = 50;
const RESERVE_YEN: i32 = 5000;
const RETRY_MS: u64 = 30_000;
const GIVE_UP_MS: u64 = 10 * 60 * 1000;
const MAX_FAILS: u32 = 3;

/// M35HpPotions prices: lv30 500 yên, lv50 1000 yên.
pub fn price(id: i32) -> i32 {
    if id == HP_5X || id == MP_5X {
        1000
    } else {
        500
    }
}

/// The potion a character of `level` can drink: the chosen one, the 3x one below lv50,
/// none below lv30.
pub fn usable(chosen: i32, level: i32) -> Option<i32> {
    let (small, big) = if chosen == HP_3X || chosen == HP_5X { (HP_3X, HP_5X) } else { (MP_3X, MP_5X) };
    if chosen == big && level >= 50 {
        Some(big)
    } else if level >= 30 && (chosen == small || chosen == big) {
        Some(small)
    } else {
        None
    }
}

#[derive(Default)]
pub struct PotionState {
    fails: u32,
    retry_at: u64,
}

impl Client {
    fn bag_count(&self, id: i32) -> i32 {
        self.g.bag.iter().flatten().filter(|i| i.tpl as i32 == id).map(|i| i.qty).sum()
    }

    /// What to buy now: `(potion id, how many)` for HP and MP.
    fn potion_wants(&self) -> Vec<(i32, i32)> {
        let o = &self.sh.opts;
        let mut v = Vec::new();
        for (on, chosen) in [(o.auto_hp.is_some(), o.hp_item), (o.auto_mp.is_some(), o.mp_item)] {
            if !on || chosen <= 0 {
                continue;
            }
            if let Some(id) = usable(chosen, self.g.level) {
                let have = self.bag_count(id);
                if have < MIN {
                    v.push((id, o.pot_stock.max(MIN) - have));
                }
            }
        }
        v
    }

    /// Restock at Kiriko when standing in a school / village and short of potions.
    /// Never travels: `Ok(())` at once anywhere else.
    pub(crate) async fn restock_potions(&mut self) -> Res<()> {
        if self.g.hp <= 0 || !(is_truong(self.g.map_id) || is_lang(self.g.map_id)) || self.now() < self.potion.retry_at {
            return Ok(());
        }
        let wants = self.potion_wants();
        if wants.is_empty() {
            return Ok(());
        }
        if self.g.npc_nearest(KIRIKO).is_none() {
            return Ok(());
        }
        self.g.shop = None;
        self.npc_menu(KIRIKO, 0, 0).await?;
        svc::request_item(&mut self.out, SHOP as i32);
        self.poll_until(5000, |c| matches!(&c.g.shop, Some((t, _)) if *t == SHOP)).await?;
        let shop = match &self.g.shop {
            Some((t, v)) if *t == SHOP => v.clone(),
            _ => return self.potion_fail("Kiriko không trả danh sách shop 7"),
        };
        let d = self.g.data.clone();
        let name = |id: i32| d.as_ref().and_then(|d| d.item_names.get(id as usize).cloned()).unwrap_or_default();
        let mut err: Vec<String> = Vec::new();
        for (id, want) in wants {
            let Some((idx, _)) = shop.iter().find(|e| e.1 as i32 == id).copied() else {
                err.push(format!("shop 7 không có {} (id {})", name(id), id));
                continue;
            };
            let budget = (self.g.yen - RESERVE_YEN).max(0) / price(id);
            let n = want.min(MAX_BUY).min(budget);
            if n < 1 {
                err.push(format!("không đủ yên mua {} (yên={} giá={} dự trữ={})", name(id), self.g.yen, price(id), RESERVE_YEN));
                continue;
            }
            let before = self.bag_count(id);
            lg!(self.log, "RUST POTION: mua {} id={} sl={} ở Kiriko map {} (đang có {}, yên={})", name(id), id, n, self.g.map_id, before, self.g.yen);
            svc::buy_item(&mut self.out, SHOP as i32, idx as i32, n);
            if self.poll_until(5000, |c| c.bag_count(id) > before).await? {
                lg!(self.log, "RUST POTION: {} {} -> {} yên={}", name(id), before, self.bag_count(id), self.g.yen);
            } else {
                err.push(format!("mua {} {} bình nhưng túi chưa tăng (hành trang đầy?)", name(id), n));
            }
        }
        if err.is_empty() {
            self.potion.fails = 0;
            Ok(())
        } else {
            self.potion_fail(&err.join("; "))
        }
    }

    fn potion_fail(&mut self, why: &str) -> Res<()> {
        self.potion.fails += 1;
        let give_up = self.potion.fails >= MAX_FAILS;
        self.potion.retry_at = self.now() + if give_up { GIVE_UP_MS } else { RETRY_MS };
        lg!(
            self.log,
            "RUST POTION: lỗi lần {}/{}: {} -> {}",
            self.potion.fails,
            MAX_FAILS,
            why,
            if give_up { "10 phút sau mới thử lại" } else { "30 giây sau thử lại" }
        );
        if give_up {
            self.potion.fails = 0;
        }
        Ok(())
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn potion_by_level() {
        assert_eq!(usable(HP_5X, 69), Some(HP_5X));
        assert_eq!(usable(HP_5X, 45), Some(HP_3X));
        assert_eq!(usable(HP_3X, 69), Some(HP_3X));
        assert_eq!(usable(MP_5X, 50), Some(MP_5X));
        assert_eq!(usable(MP_3X, 29), None);
        assert_eq!(usable(0, 70), None);
        assert_eq!((price(HP_3X), price(MP_5X)), (500, 1000));
    }
}
