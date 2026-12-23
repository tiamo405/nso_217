//! The newbie gift: code "tanthu" at Okanechan, the mail it sends, what the mail contains
//! (`As20.java` 287–814), and the sale of what is of no use (`Uplevel1to35GiftSell.java`).

use core_::auto::{Client, Res};
use core_::proto::{Rd, R};
use core_::quest::school_map;
use core_::svc;
use core_::upkeep::sell_list;

/// Quest boxes that go to the chest.
const CHEST: [i32; 3] = [383, 242, 523];
/// Bags: item, and the bag size that shows it was used.
const BAGS: [(i32, usize); 2] = [(215, 36), (229, 42)];
const PETS: [i32; 2] = [829, 742];

#[derive(Default)]
pub struct Gift {
    /// Code and mail are settled (or given up).
    taken: bool,
    tries: u32,
    freed: bool,
    sold: bool,
    stored: bool,
    bags: [bool; 2],
    pet: bool,
}

/// One answer of the mail service (cmd -40).
#[derive(Debug, PartialEq)]
enum Mail {
    /// The gift's mail in the list, and whether it was claimed before.
    List { found: Option<(i32, bool)>, count: usize },
    Detail { id: i32, attachments: bool },
    Claimed { id: i32, ok: bool },
}

fn gift_title(t: &str) -> bool {
    let t = t.to_lowercase();
    ["giftcode", "gift code", "tanthu", "ma qua tang"].iter().any(|k| t.contains(k))
}

/// `As20.uplevelMailPacket`.
fn parse_mail(p: &[u8]) -> R<Option<Mail>> {
    let mut r = Rd::new(p);
    Ok(Some(match r.u8()? {
        0 => {
            let count = r.u8()? as usize;
            let (mut any, mut titled) = (None, None);
            for _ in 0..count {
                let id = r.i32()?;
                r.skip_utf()?;
                let title = r.utf()?;
                r.bool()?;
                let received = r.bool()?;
                r.skip(16)?;
                if r.bool()? {
                    any = any.or(Some((id, received)));
                    if gift_title(&title) {
                        titled = Some((id, received));
                    }
                }
            }
            Mail::List { found: titled.or(if count == 1 { any } else { None }), count }
        }
        1 => {
            let id = r.i32()?;
            r.skip_utf()?;
            r.skip_utf()?;
            r.skip_utf()?;
            r.skip(8)?;
            Mail::Detail { id, attachments: r.bool()? }
        }
        3 => Mail::Claimed { id: r.i32()?, ok: r.left() == 0 || r.bool()? },
        _ => return Ok(None),
    }))
}

impl Gift {
    /// True = it took the step.
    pub async fn run(&mut self, c: &mut Client) -> Res<bool> {
        if !c.sh.opts.gift {
            return Ok(false);
        }
        if !self.taken {
            // Xu only comes from the gift.
            if c.g.xu > 0 {
                self.taken = true;
                return Ok(true);
            }
            self.take(c).await?;
            return Ok(true);
        }
        if !self.sold {
            self.sold = true;
            if c.sh.opts.sell {
                sell_list(c, "UPLEVEL1TO35 GIFT SELL", 0).await?;
                // What the mail put in the bag may still be arriving.
                c.sleep(3000).await?;
                sell_list(c, "UPLEVEL1TO35 GIFT SELL", 0).await?;
                return Ok(true);
            }
        }
        if !self.stored {
            return self.store(c).await;
        }
        if c.g.ctask_id >= 9 {
            return self.open(c).await;
        }
        Ok(false)
    }

    fn give_up(&mut self, c: &mut Client, why: &str) {
        self.taken = true;
        lg!(c.log, "UPLEVEL GIFT bỏ qua giftcode: {}", why);
    }

    async fn mail(&mut self, c: &mut Client, action: i32, id: i32) -> Res<Option<Mail>> {
        c.g.mails.clear();
        svc::mail(&mut c.out, action, id);
        c.poll_until(12_000, |c| !c.g.mails.is_empty()).await?;
        Ok(c.g.mails.first().and_then(|p| parse_mail(p).ok().flatten()))
    }

    /// One round of: enter the code (once), read the mail, claim it.
    async fn take(&mut self, c: &mut Client) -> Res<()> {
        if !c.travel(22).await? {
            return Ok(());
        }
        self.tries += 1;
        if self.tries > 10 {
            self.give_up(c, "không có thư sau 10 lần (code đã dùng/hết hạn?)");
            return Ok(());
        }
        if self.tries == 1 {
            let box_seq = c.g.seq.text_box;
            lg!(c.log, "UPLEVEL GIFT menu npc=24 row=4 option=0");
            c.npc_menu(24, 4, 0).await?;
            if !c.poll_until(10_000, |c| c.g.seq.text_box != box_seq).await? {
                lg!(c.log, "UPLEVEL GIFT không thấy ô nhập mã; xem thư luôn");
            } else {
                let mut mark = c.g.msg_mark();
                let id = c.g.text_box as i32;
                svc::text_box_id(&mut c.out, id, "tanthu");
                lg!(c.log, "UPLEVEL GIFT code sent id={}", id);
                c.poll_until(3000, |c| c.g.msg_mark() != mark).await?;
                for m in c.g.msgs_since(&mut mark) {
                    lg!(c.log, "UPLEVEL GIFT server=[{}]", m);
                    let m = m.to_lowercase();
                    if m.contains("chỉ được sử dụng") || m.contains("chi duoc su dung") {
                        self.give_up(c, "giftcode đã dùng trước đó");
                        return Ok(());
                    }
                }
            }
        }
        let found = match self.mail(c, 0, -1).await? {
            Some(Mail::List { found: Some(f), .. }) => f,
            r => {
                lg!(c.log, "UPLEVEL GIFT mail not found {:?} lần {}", r, self.tries);
                return c.sleep(3000).await;
            }
        };
        let (id, received) = found;
        lg!(c.log, "UPLEVEL GIFT read mail={} received={}", id, received);
        let detail = self.mail(c, 1, id).await?;
        if received {
            self.taken = true;
            return Ok(());
        }
        if !matches!(detail, Some(Mail::Detail { id: i, attachments: true }) if i == id) {
            lg!(c.log, "UPLEVEL GIFT thư {} không đọc được đính kèm: {:?}", id, detail);
            return c.sleep(3000).await;
        }
        let claim = self.mail(c, 3, id).await?;
        lg!(c.log, "UPLEVEL GIFT claim mail={} -> {:?}", id, claim);
        match claim {
            Some(Mail::Claimed { ok: true, .. }) => self.taken = true,
            Some(Mail::Claimed { ok: false, .. }) => {
                // Full bag: sell the newbie trousers once.
                let slot = c.g.bag_find(198).filter(|_| !self.freed && c.sh.opts.sell);
                let Some(slot) = slot else {
                    self.give_up(c, "không nhận được thư (túi đầy?)");
                    return Ok(());
                };
                self.freed = true;
                lg!(c.log, "UPLEVEL GIFT free slot by selling item=198 slot={}", slot);
                let n = c.g.bag_item(slot).unwrap().qty;
                c.sell_slot(slot, n).await?;
            }
            _ => {}
        }
        Ok(())
    }

    /// Quest boxes 383, 242, 523 go to the chest (NPC 5).
    async fn store(&mut self, c: &mut Client) -> Res<bool> {
        let next = |c: &Client| CHEST.iter().find_map(|t| c.g.bag_find(*t));
        if next(c).is_none() {
            self.stored = true;
            return Ok(false);
        }
        if c.g.npc_nearest(5).is_none() {
            // The schools open at task 9: later, then.
            if c.g.ctask_id < 9 {
                return Ok(false);
            }
            c.travel(school_map(if c.g.class_id == 0 { c.phai() } else { c.g.class_id })).await?;
            return Ok(true);
        }
        c.npc_stand(5).await?;
        for _ in 0..3 {
            svc::menu(&mut c.out, 0, 5, 0, 0);
            if c.load_box().await? {
                break;
            }
        }
        self.stored = true;
        if c.g.boxx.is_none() {
            lg!(c.log, "UPLEVEL GIFT BOX unavailable; continue task");
            return Ok(true);
        }
        while let Some(slot) = next(c) {
            let it = c.g.bag_item(slot).unwrap();
            svc::item_bag_to_box(&mut c.out, slot as i32);
            let ok = c.poll_until(8000, |c| c.g.bag_item(slot).map(|i| i.tpl) != Some(it.tpl)).await?;
            lg!(c.log, "UPLEVEL GIFT BOX move id={} bagSlot={} {}", it.tpl, slot, if ok { "ok" } else { "timeout" });
            if !ok {
                break;
            }
        }
        Ok(true)
    }

    /// Bags 215 and 229 (bought at Goosho when missing), then the pet if there is one.
    async fn open(&mut self, c: &mut Client) -> Res<bool> {
        for (i, (item, size)) in BAGS.into_iter().enumerate() {
            if self.bags[i] {
                continue;
            }
            if c.g.bag.len() >= size {
                self.bags[i] = true;
                continue;
            }
            if c.g.bag_find(item).is_none() {
                if !c.sh.opts.buy {
                    self.bags[i] = true;
                    continue;
                }
                if !c.travel(72).await? {
                    return Ok(true);
                }
                for _ in 0..3 {
                    c.open_shop(30, 0, 14).await?;
                    let Some(idx) = c.offer(item) else { continue };
                    lg!(c.log, "UPLEVEL GIFT buy item={} shopIndex={} xu={} yên={} lượng={}", item, idx, c.g.xu, c.g.yen, c.g.luong);
                    svc::buy_item(&mut c.out, 14, idx, 1);
                    if c.wait_bag(item, 8000).await?.is_some() {
                        break;
                    }
                }
            }
            self.bags[i] = true;
            match c.g.bag_find(item) {
                Some(slot) => {
                    let ok = c.use_slot(slot, 10_000).await?;
                    lg!(c.log, "UPLEVEL GIFT use item={} {} ô túi={}", item, if ok { "xong" } else { "timeout, bỏ qua" }, c.g.bag.len());
                }
                None => lg!(c.log, "UPLEVEL GIFT skip item={} (không mua được)", item),
            }
            return Ok(true);
        }
        if !self.pet {
            self.pet = true;
            if let Some(slot) = PETS.iter().find_map(|p| c.g.bag_find(*p)).filter(|_| c.g.body_find(742).is_none()) {
                let ok = c.use_slot(slot, 10_000).await?;
                lg!(c.log, "UPLEVEL GIFT use pet {}", if ok { "xong" } else { "timeout, bỏ qua" });
                return Ok(true);
            }
        }
        Ok(false)
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use core_::proto::Out;

    /// Body of a frame built with `f` (cmd and length stripped by the codec in real life).
    fn body(f: impl FnOnce(&mut Out)) -> Vec<u8> {
        let mut o = Out::default();
        o.begin(-40);
        f(&mut o);
        o.end();
        o.b[3..].to_vec()
    }

    fn entry(o: &mut Out, id: i32, title: &str, received: bool, attachments: bool) {
        o.int(id).utf("Hệ thống").utf(title).bool(false).bool(received);
        o.int(0).int(0).int(0).int(0).bool(attachments);
    }

    #[test]
    fn mails() {
        let p = body(|o| {
            o.byte(0).byte(3);
            entry(o, 5, "Chào mừng", false, true);
            entry(o, 7, "Giftcode TANTHU", false, true);
            entry(o, 8, "giftcode", false, false);
        });
        assert_eq!(parse_mail(&p).ok().unwrap(), Some(Mail::List { found: Some((7, false)), count: 3 }));
        // A single mail with attachments is taken whatever its title.
        let p = body(|o| {
            o.byte(0).byte(1);
            entry(o, 5, "Chào mừng", true, true);
        });
        assert_eq!(parse_mail(&p).ok().unwrap(), Some(Mail::List { found: Some((5, true)), count: 1 }));
        let p = body(|o| {
            o.byte(3).int(7);
        });
        assert_eq!(parse_mail(&p).ok().unwrap(), Some(Mail::Claimed { id: 7, ok: true }));
        let p = body(|o| {
            o.byte(3).int(7).bool(false);
        });
        assert_eq!(parse_mail(&p).ok().unwrap(), Some(Mail::Claimed { id: 7, ok: false }));
    }
}
