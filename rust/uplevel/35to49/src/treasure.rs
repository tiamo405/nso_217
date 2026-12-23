//! Task 24, "Truy tìm bảo vật": Matsurugi hands out one of three maps; use it at the place it
//! names (`TaskMatsurugiTreasure35.java`). The server may want it used several times.

use core_::auto::{Client, Res, Stop};
use core_::svc;

/// Map item → map, x, y. 234 was seen live, the other two come from a reference table.
const SPOTS: [(i32, i32, i32, i32); 3] = [(233, 52, 1767, 432), (234, 66, 899, 360), (235, 34, 253, 288)];
const MATSURUGI: (i32, i32) = (48, 23);
const MAX_USES: u32 = 4;

#[derive(Default)]
pub struct Treasure {
    box_checked: bool,
    asks: (u32, u64),
    probed: bool,
    uses: u32,
    used_at: u64,
    /// Mobs and quest drops may appear where the map was used: until when to deal with them.
    fight_until: u64,
    /// The server's own words about the place, kept over logins; `on_hint` = now going there.
    hint: Option<(i32, i32)>,
    on_hint: bool,
    relogins: u32,
}

/// First two numbers ≥ 10 of what the server said: x, y.
fn parse_hint(text: &str) -> Option<(i32, i32)> {
    let mut n = text.split(|c: char| !c.is_ascii_digit()).filter_map(|s| s.parse::<i32>().ok()).filter(|n| *n >= 10);
    Some((n.next()?, n.next()?))
}

impl Treasure {
    /// A new login: try again from the table's place.
    pub fn restart(&mut self) {
        *self = Treasure { hint: self.hint, relogins: self.relogins, probed: self.probed, ..Default::default() };
    }

    pub async fn find(&mut self, c: &mut Client) -> Res<()> {
        let Some(slot) = c.g.bag_where(|i, _, _| SPOTS.iter().any(|s| s.0 == i.tpl as i32)) else {
            return self.get_map(c).await;
        };
        let item = c.g.bag_item(slot).unwrap().tpl as i32;
        let (_, map, mut x, mut y) = *SPOTS.iter().find(|s| s.0 == item).unwrap();
        if c.now() < self.fight_until && c.g.map_id == map {
            let loot = c.ground(|_, _, typ| (23..=25).contains(&typ));
            if let Some(l) = loot.filter(|l| (l.x_end - c.g.x).abs() + (l.y_end - c.g.y).abs() <= 400) {
                return c.pick_quest_item(l).await;
            }
            let near = |m: &core_::game::Mob| m.hp > 0 && m.status > 1 && (m.x as i32 - c.g.x).abs() + (m.y as i32 - c.g.y).abs() <= 300;
            if c.g.mobs.iter().any(near) {
                return c.pick_and_fight(-1, -1, core_::quest::GRIND).await;
            }
        }
        if !self.probed {
            // Used anywhere else, the map tells where to go: a check on the table.
            self.probed = true;
            lg!(c.log, "UPLEVEL49 M35B DÒ dùng Địa đồ id={} tại map {} ({},{})", item, c.g.map_id, c.g.x, c.g.y);
            let said = self.use_map(c, slot, 5000).await?;
            self.hint = said.iter().find_map(|s| parse_hint(s));
            lg!(c.log, "UPLEVEL49 M35B HINT Địa đồ id={}: {:?} -> {:?} (bảng: map {} {},{})", item, said, self.hint, map, x, y);
            return Ok(());
        }
        if self.uses >= MAX_USES {
            let other = self.hint.filter(|h| !self.on_hint && ((h.0 - x).abs() > 24 || (h.1 - y).abs() > 24));
            if other.is_none() {
                self.relogins += 1;
                return Err(Stop::Disc(format!(
                    "nhiệm vụ 24: dùng Địa đồ {} {} lần tại map {} ({},{}) chưa ra, đăng nhập lại thử tiếp (lần {})",
                    item, self.uses, map, x, y, self.relogins
                )));
            }
            (self.on_hint, self.uses) = (true, 0);
        }
        if let Some(h) = self.hint.filter(|_| self.on_hint) {
            (x, y) = h;
        }
        if !c.travel(map).await? {
            return Ok(());
        }
        if !c.near(x, y, 16) {
            c.move_to(x, y).await?;
            return Ok(());
        }
        if c.now() - self.used_at < 10_000 {
            return Ok(());
        }
        self.uses += 1;
        self.used_at = c.now();
        lg!(c.log, "UPLEVEL49 M35B DÙNG Địa đồ id={} lần {}/{} tại map {} ({},{})", item, self.uses, MAX_USES, map, c.g.x, c.g.y);
        let said = self.use_map(c, slot, 8000).await?;
        lg!(c.log, "UPLEVEL49 M35B KẾT QUẢ lần {}: bước={:?} lời server={:?}", self.uses, c.g.main.as_ref().map(|m| m.index), said);
        self.fight_until = c.now() + 90_000;
        Ok(())
    }

    /// Use it and wait for the step to move on; what the server said meanwhile.
    async fn use_map(&mut self, c: &mut Client, slot: usize, ms: u64) -> Res<Vec<String>> {
        let mut mark = c.g.msg_mark();
        svc::use_item(&mut c.out, slot as i32);
        c.poll_until(ms, |c| c.g.main.as_ref().map(|m| m.index) != Some(1)).await?;
        Ok(c.g.msgs_since(&mut mark))
    }

    /// No map in the bag: the chest, then Matsurugi, three times at most.
    async fn get_map(&mut self, c: &mut Client) -> Res<()> {
        if !self.box_checked {
            self.box_checked = true;
            for s in SPOTS {
                if c.take_from_box(s.0).await?.is_some() {
                    break;
                }
            }
            return Ok(());
        }
        if c.now() - self.asks.1 < 8000 {
            return Ok(());
        }
        if self.asks.0 >= 3 {
            return Err(c.give_up("nhiệm vụ 24: túi và rương không có Địa đồ (233/234/235), Matsurugi không đưa lại"));
        }
        if c.travel(MATSURUGI.0).await? && c.npc_stand(MATSURUGI.1).await? {
            self.asks = (self.asks.0 + 1, c.now());
            lg!(c.log, "UPLEVEL49 M35B xin Địa đồ Matsurugi lần {}", self.asks.0);
            c.ask_task(MATSURUGI.1, 0).await?;
        }
        Ok(())
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn hints() {
        assert_eq!(parse_hint("Hãy đến Rừng Kappa tọa độ 1767, 432"), Some((1767, 432)));
        assert_eq!(parse_hint("Khu 2, X: 899 Y: 360"), Some((899, 360)), "small numbers are no coordinates");
        assert_eq!(parse_hint("Không thể dùng ở đây"), None);
    }
}
