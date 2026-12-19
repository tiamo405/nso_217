//! Lãnh dược (item 1080). Not in any Java bot: asked for by the operator.
//!
//! At night the server puts "Hiệu ứng lạnh giá" (effect 44) on characters: "Lạnh quá, sức
//! đánh và khả năng hồi phục của bạn bị giảm đi 50%, hãy tìm gosho để mua lãnh dược!".
//! Lãnh dược gives "Hiệu ứng lãnh dược" (effect 45) for 6 hours (like food). It is only
//! needed between 18:00 and 06:00 (GMT+7), so: in that window, without effect 45 →
//! use one from the bag, or buy one at the school's Goosho (NPC 26, menu 0 "Cửa hàng" →
//! shop 14, the same shop as Tuần lộc) and use it. Price: given as 5 lượng, but on nsm1
//! (2026-12-19) one Lãnh dược took 50 lượng (4262 → 4212, none left in the bag), so the
//! "not enough lượng" check uses 50 and the log states what was actually taken. Ids and names checked in
//! the nsm1 data (`data.rs` test `server_cache_has_tajima_menu_and_names`).
//!
//! Packets: `menu(0, 26, 0, 0)` + `requestItem(14)` (Service.java:483/530), `buyItem`
//! (Service.java:373), `useItem` (Service.java:317), as `ensure_worn` already does.

use crate::auto::{Client, Res};
use crate::config::Lanh;
use crate::hub;
use crate::lg;
use crate::route::school_of;
use crate::svc;

pub const LANH_ITEM: i32 = 1080;
const LANH_EFFECT: i8 = 45;
const COLD_EFFECT: i8 = 44;
const PRICE: i32 = 50;
const GOOSHO: i32 = 26;
const SHOP_STORE: i8 = 14;
const TONE_MAP: i32 = 22;
const RETRY_MS: u64 = 10 * 60 * 1000;
/// Give up the trip after this long (route trouble) and try again later.
const TRIP_MS: u64 = 3 * 60 * 1000;

/// 18:00 to 06:00 GMT+7 (the server's time zone, as `hub::game_day`).
pub fn night(epoch_secs: i64) -> bool {
    let h = (epoch_secs + 7 * 3600).rem_euclid(86_400) / 3600;
    !(6..18).contains(&h)
}

/// Per account; the retry belongs to the character it was set for.
#[derive(Default)]
pub struct LanhState {
    retry: Option<(String, u64)>,
    trip_from: u64,
    tone: bool,
    /// lượng before the purchase (to log what it really cost).
    paid_from: Option<i32>,
    log_at: u64,
}

impl Client {
    fn eff_on(&self, id: i8) -> bool {
        let Some(d) = self.g.data.as_ref() else { return false };
        let secs = crate::logx::now_secs();
        self.g.effs.iter().any(|e| d.effs.get(e.tpl as usize).map(|t| t.id == id).unwrap_or(false) && e.len - secs.wrapping_sub(e.start) > 0)
    }

    /// "name còn Ns" for every effect on the character (diagnostic lines).
    pub(crate) fn effects_text(&self) -> String {
        let Some(d) = self.g.data.as_ref() else { return String::new() };
        let secs = crate::logx::now_secs();
        self.g
            .effs
            .iter()
            .map(|e| {
                let id = d.effs.get(e.tpl as usize).map(|t| t.id as i32).unwrap_or(-1);
                let name = d.eff_names.get(e.tpl as usize).cloned().unwrap_or_default();
                format!("{}:{} còn {}s", id, name, e.len - secs.wrapping_sub(e.start))
            })
            .collect::<Vec<_>>()
            .join(", ")
    }

    pub(crate) fn lanh_active(&self) -> bool {
        self.eff_on(LANH_EFFECT)
    }

    /// Night, the option covers what this character is doing, and no Lãnh dược is on.
    pub(crate) fn lanh_needed(&self, farming: bool) -> bool {
        let on = match self.sh.opts.lanh {
            Lanh::Off => false,
            Lanh::Farm => farming,
            Lanh::All => true,
        };
        if !on || self.g.hp <= 0 || !night(hub::epoch()) || self.lanh_active() {
            return false;
        }
        !matches!(&self.lanh.retry, Some((n, t)) if *n == self.g.name && self.now() < *t)
    }

    fn lanh_later(&mut self, ms: u64) {
        self.lanh.retry = Some((self.g.name.clone(), self.now() + ms));
        self.lanh.trip_from = 0;
        self.lanh.tone = false;
    }

    /// One step towards a Lãnh dược. `true` = done or skipped for now (carry on),
    /// `false` = still on the way to Goosho.
    pub(crate) async fn ensure_lanh(&mut self) -> Res<bool> {
        let now = self.now();
        if self.lanh.trip_from == 0 {
            self.lanh.trip_from = now;
            lg!(
                self.log,
                "RUST LANH DUOC: 18h-6h chưa có Hiệu ứng lãnh dược{} -> dùng/mua lãnh dược (id {})",
                if self.eff_on(COLD_EFFECT) { " (đang bị Hiệu ứng lạnh giá)" } else { "" },
                LANH_ITEM
            );
        }
        if let Some(bi) = self.g.bag_find(LANH_ITEM) {
            return self.use_lanh(bi).await;
        }
        if self.g.luong < PRICE {
            lg!(self.log, "RUST LANH DUOC: thiếu lượng ({} < {}), bỏ qua, 10 phút sau xem lại", self.g.luong, PRICE);
            self.lanh_later(RETRY_MS);
            return Ok(true);
        }
        if now - self.lanh.trip_from > TRIP_MS {
            lg!(self.log, "RUST LANH DUOC: quá {} phút chưa tới được Goosho (map {}), 10 phút sau thử lại", TRIP_MS / 60_000, self.g.map_id);
            self.lanh_later(RETRY_MS);
            return Ok(true);
        }
        // The school's Goosho; Làng Tone's one when the school has none.
        let target = if self.lanh.tone { TONE_MAP } else { school_of(self.g.class_id) };
        if self.g.map_id != target {
            if now >= self.lanh.log_at {
                self.lanh.log_at = now + 10_000;
                lg!(self.log, "RUST LANH DUOC: đi map {} mua lãnh dược ở Goosho (đang ở map {})", target, self.g.map_id);
            }
            let was = self.g.auto_active;
            self.g.auto_active = true;
            self.go(target).await?;
            self.g.auto_active = was;
            return Ok(false);
        }
        if self.g.npc_nearest(GOOSHO).is_none() {
            if !self.lanh.tone {
                lg!(self.log, "RUST LANH DUOC: map {} không có Goosho, sang Làng Tone", self.g.map_id);
                self.lanh.tone = true;
                return Ok(false);
            }
            lg!(self.log, "RUST LANH DUOC: không thấy Goosho ở Làng Tone, 10 phút sau thử lại");
            self.lanh_later(RETRY_MS);
            return Ok(true);
        }
        // Goosho -> "Cửa hàng" (template menu 0) -> shop 14, like Tuần lộc.
        self.g.shop = None;
        self.npc_menu(GOOSHO, 0, 0).await?;
        svc::request_item(&mut self.out, SHOP_STORE as i32);
        self.poll_until(5000, |c| matches!(&c.g.shop, Some((t, _)) if *t == SHOP_STORE)).await?;
        let found = match &self.g.shop {
            Some((t, v)) if *t == SHOP_STORE => v.iter().find(|e| e.1 as i32 == LANH_ITEM).copied(),
            _ => None,
        };
        let Some((idx, _)) = found else {
            lg!(
                self.log,
                "RUST LANH DUOC: Cửa hàng Goosho không có id={} (đã tải={}), 10 phút sau thử lại",
                LANH_ITEM,
                self.g.shop.is_some()
            );
            self.lanh_later(RETRY_MS);
            return Ok(true);
        };
        lg!(self.log, "RUST LANH DUOC: mua id={} shop={} index={} lượng={}", LANH_ITEM, SHOP_STORE, idx, self.g.luong);
        self.lanh.paid_from = Some(self.g.luong);
        svc::buy_item(&mut self.out, SHOP_STORE as i32, idx as i32, 1);
        if !self.poll_until(5000, |c| c.g.bag_find(LANH_ITEM).is_some()).await? {
            lg!(self.log, "RUST LANH DUOC: mua xong chưa thấy trong túi (hành trang đầy?), 10 phút sau thử lại");
            self.lanh_later(RETRY_MS);
            return Ok(true);
        }
        let bi = self.g.bag_find(LANH_ITEM).unwrap();
        self.use_lanh(bi).await
    }

    async fn use_lanh(&mut self, bi: usize) -> Res<bool> {
        lg!(self.log, "RUST LANH DUOC: dùng id={} bagIndex={}", LANH_ITEM, bi);
        svc::use_item(&mut self.out, bi as i32);
        if self.poll_until(5000, |c| c.lanh_active()).await? {
            match self.lanh.paid_from.take() {
                Some(before) => lg!(self.log, "RUST LANH DUOC: đã có Hiệu ứng lãnh dược, lượng={} (mua hết {} lượng)", self.g.luong, before - self.g.luong),
                None => lg!(self.log, "RUST LANH DUOC: đã có Hiệu ứng lãnh dược (dùng lãnh dược có sẵn trong túi), lượng={}", self.g.luong),
            }
            self.lanh.retry = None;
            self.lanh.trip_from = 0;
            self.lanh.tone = false;
        } else {
            lg!(self.log, "RUST LANH DUOC: dùng xong chưa thấy Hiệu ứng lãnh dược, 10 phút sau thử lại");
            self.lanh_later(RETRY_MS);
        }
        Ok(true)
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn night_is_18_to_6_gmt7() {
        // 2026-12-19 00:00:00 GMT+7 = 2026-12-18 17:00:00 UTC.
        let midnight = 1_797_613_200;
        assert_eq!(hub::game_day_of(midnight), hub::game_day_of(midnight + 1));
        assert!(night(midnight));
        assert!(night(midnight + 5 * 3600 + 3599)); // 05:59:59
        assert!(!night(midnight + 6 * 3600)); // 06:00
        assert!(!night(midnight + 17 * 3600 + 3599)); // 17:59:59
        assert!(night(midnight + 18 * 3600)); // 18:00
        assert!(night(midnight + 23 * 3600));
    }
}
