//! Outgoing packets. One function per `Service.java` method (line in comments);
//! nothing here is invented: payloads follow the Java write order exactly.

use crate::game::Persist;
use crate::proto::Out;

/// First frame after connecting, sent before the key exists (`Session_ME.java:399`).
pub fn handshake(o: &mut Out) {
    o.begin(-27).end();
}

/// `setClientType()` (55). Values captured from the running Java client.
pub fn set_client_type(o: &mut Out) {
    o.sub(-29, -125)
        .byte(1) // GameMidlet.CLIENT_TYPE
        .byte(1) // mGraphics.zoomLevel
        .bool(true) // GameCanvas.isGPRS
        .int(240) // GameCanvas.w
        .int(320) // GameCanvas.h
        .bool(false) // TField.isQwerty
        .bool(false) // GameCanvas.isTouch
        .utf("NSOUltraOptimized") // microedition.platform
        .byte(0)
        .int(0)
        .byte(0) // mResources.languageID
        .int(0) // GameMidlet.userProvider
        .utf("0") // GameMidlet.clientAgent
        .end();
}

/// `login(user, pass, version)` (78); calls `setClientType()` first.
pub fn login(o: &mut Out, user: &str, pass: &str, random: &str) {
    set_client_type(o);
    o.sub(-29, -127)
        .utf(user)
        .utf(pass)
        .utf("2.1.7")
        .utf("")
        .utf("")
        .utf(random) // RMS "random"
        .byte(0) // GameMidlet.serverLogin
        .utf("VALID_CLIENT_KEY")
        .end();
}

/// `updateData/Map/Skill/Item()` (1004-1046): kind 0..3 → sub -122..-119.
pub fn update_blob(o: &mut Out, kind: usize) {
    o.sub(-28, -122 + kind as i8).end();
}

/// `clientOk()` (1060).
pub fn client_ok(o: &mut Out) {
    o.sub(-28, -101).end();
}

/// `selectCharToPlay(name)` (159).
pub fn select_char(o: &mut Out, name: &str) {
    o.sub(-28, -126).utf(name).end();
}

/// `viewInfo(name, 0)` (1403): what the client sends when the player opens the
/// "Thông tin" tab of the character panel.
pub fn view_info(o: &mut Out, name: &str) {
    o.begin(93).utf(name).byte(0).end();
}

/// `requestModTemplate(id)` (187).
pub fn request_mod_template(o: &mut Out, id: i32) {
    o.sub(-28, -108).short(id).end();
}

/// `loadRMS(key)` (1507).
pub fn load_rms(o: &mut Out, key: &str) {
    o.sub(-30, -65).utf(key).end();
}

/// `charMove(x, y)` (141): suppressed when equal to the last position sent.
pub fn char_move(o: &mut Out, ps: &mut Persist, x: i32, y: i32) {
    if x - ps.sent_x != 0 || y - ps.sent_y != 0 {
        o.begin(1).short(x).short(y).end();
        ps.sent_x = x;
        ps.sent_y = y;
    }
}

/// `requestChangeMap()` (123).
pub fn request_change_map(o: &mut Out) {
    o.begin(-17).end();
}

/// `requestChangeZone(zone, itemIndex)` (129).
pub fn request_change_zone(o: &mut Out, zone: i32, idx: i32) {
    o.begin(28).byte(zone).byte(idx).end();
}

/// `openUIZone()` (440).
pub fn open_ui_zone(o: &mut Out) {
    o.begin(36).end();
}

/// `openMenu(npcTemplateId)` (469).
pub fn open_menu(o: &mut Out, npc: i32) {
    o.begin(40).short(npc).end();
}

/// `menu(type, npcId, menuIndex, actionIndex)` (483).
pub fn menu(o: &mut Out, typ: i32, npc: i32, menu: i32, action: i32) {
    o.begin(29).byte(typ).byte(npc).byte(menu).byte(action).end();
}

/// `requestItem(typeUI)` (530).
pub fn request_item(o: &mut Out, typ: i32) {
    o.sub(-30, -103).byte(typ).end();
}

/// `getTask(npcId, menuId, _)` (958).
pub fn get_task(o: &mut Out, npc: i32, menu: i32) {
    o.begin(47).byte(npc).byte(menu).end();
}

/// `selectSkill(templateId)` (412).
pub fn select_skill(o: &mut Out, tpl_id: i32) {
    o.begin(41).short(tpl_id).end();
}

/// `sendUseSkillMyBuff()` (1243).
pub fn use_skill_my_buff(o: &mut Out, cdir: i8) {
    o.begin(74).i8(cdir).end();
}

/// `sendPlayerAttack(mobs, chars, 1)` (847) with no characters: cmd 60, mob ids only.
pub fn attack_mobs(o: &mut Out, mob_ids: &[i16]) {
    if mob_ids.is_empty() {
        return;
    }
    o.begin(60);
    for id in mob_ids {
        o.byte(*id as i32);
    }
    o.end();
}

/// `useItem(bagIndex)` (317).
pub fn use_item(o: &mut Out, idx: i32) {
    o.begin(11).byte(idx).end();
}

/// `buyItem/buyItem1(typeUI, indexUI, quantity)` (373/393).
pub fn buy_item(o: &mut Out, typ: i32, idx: i32, qty: i32) {
    o.begin(13).byte(typ).byte(idx);
    if qty > 1 {
        o.short(qty);
    }
    o.end();
}

/// `saleItem1(bagIndex, quantity)` (355).
pub fn sale_item(o: &mut Out, idx: i32, qty: i32) {
    o.begin(14).byte(idx);
    if qty > 1 {
        o.int(qty);
    }
    o.end();
}

/// `itemBoxToBag(boxIndex)` (289).
pub fn item_box_to_bag(o: &mut Out, idx: i32) {
    o.begin(16).byte(idx).end();
}

/// `pickItem(itemMapId)` (898).
pub fn pick_item(o: &mut Out, id: i32) {
    o.begin(-14).short(id).end();
}

/// `returnTownFromDead()` (930).
pub fn return_town_from_dead(o: &mut Out) {
    o.begin(-9).end();
}

/// `upPotential(index, points)` (231).
pub fn up_potential(o: &mut Out, idx: i32, n: i32) {
    o.sub(-30, -109).byte(idx).short(n).end();
}

/// `upSkill(templateId, points)` (246).
pub fn up_skill(o: &mut Out, tpl_id: i32, n: i32) {
    o.sub(-30, -108).short(tpl_id).byte(n).end();
}

/// `textBoxId(id, text)` (514): the answer to a server text box (cmd 92), e.g.
/// Okanechan's "Mã quà tặng" input.
pub fn text_box_id(o: &mut Out, id: i32, text: &str) {
    o.begin(92).short(id).utf(text).end();
}

/// `uplevelMailAction(action, mailId)` (added to `Service.java` by the uplevel runtime,
/// cmd -40): 0 list (no id), 1 read, 3 claim attachments.
pub fn mail(o: &mut Out, action: i32, mail_id: i32) {
    o.begin(-40).byte(action);
    if action != 0 {
        o.int(mail_id);
    }
    o.end();
}

/// Activity panel (cmd -46), not in this Java client: `hoatdong.py`, as `rust/nvhn` sends it.
/// 0 = tabs, 1 = one tab, 3 = claim (activity, day).
pub fn activity(o: &mut Out, action: i32, args: &[i32]) {
    o.begin(-46).byte(action);
    for a in args {
        o.int(*a);
    }
    o.end();
}

/// `requestItemInfo(typeUI, indexUI)` (201).
pub fn request_item_info(o: &mut Out, typ: i32, idx: i32) {
    o.begin(42).byte(typ).byte(idx).end();
}

/// `itemBodyToBag(bodySlot)` (261).
pub fn item_body_to_bag(o: &mut Out, slot: i32) {
    o.begin(15).byte(slot).end();
}

/// `itemBagToBox(bagIndex)` (303).
pub fn item_bag_to_box(o: &mut Out, idx: i32) {
    o.begin(17).byte(idx).end();
}

/// `bagSort()` (540).
pub fn bag_sort(o: &mut Out) {
    o.sub(-30, -107).end();
}

/// `upgradeItem(item, stones, careful)` (618): bag indexes of the item and of each stone.
pub fn upgrade_item(o: &mut Out, item: i32, stones: &[i32], careful: bool) {
    o.begin(21).bool(careful).byte(item);
    for s in stones {
        o.byte(*s);
    }
    o.end();
}

/// `inputNumSplit(bagIndex, quantity)` (1861).
pub fn input_num_split(o: &mut Out, idx: i32, qty: i32) {
    o.sub(-28, -85).byte(idx).int(qty).end();
}

/// `addFriend(name)` (1089).
pub fn add_friend(o: &mut Out, name: &str) {
    o.begin(59).utf(name).end();
}

/// `changePk(type)` (1201).
pub fn change_pk(o: &mut Out, typ: i32) {
    o.sub(-30, -93).byte(typ).end();
}

/// `sendPlayerAttack([], chars, 1)` (847) with no mobs: cmd 61, character ids only.
pub fn attack_chars(o: &mut Out, ids: &[i32]) {
    if ids.is_empty() {
        return;
    }
    o.begin(61);
    for id in ids {
        o.int(*id);
    }
    o.end();
}

/// `sendAttackMobFast(short)` (2223): what task 9 sends before taking a class.
pub fn attack_mob_fast(o: &mut Out, v: i32) {
    o.begin(119).byte(v).end();
}

#[cfg(test)]
mod tests {
    use super::*;

    fn frames(o: &Out) -> Vec<(i8, Vec<u8>)> {
        let mut v = Vec::new();
        let mut i = 0;
        while i < o.b.len() {
            let n = u16::from_be_bytes([o.b[i + 1], o.b[i + 2]]) as usize;
            v.push((o.b[i] as i8, o.b[i + 3..i + 3 + n].to_vec()));
            i += 3 + n;
        }
        v
    }

    #[test]
    fn menu_and_npc_packets() {
        let mut o = Out::default();
        menu(&mut o, 0, 25, 1, 3);
        open_menu(&mut o, 5);
        request_item(&mut o, 4);
        get_task(&mut o, 0, 0);
        assert_eq!(
            frames(&o),
            vec![(29, vec![0, 25, 1, 3]), (40, vec![0, 5]), (-30, vec![(-103i8) as u8, 4]), (47, vec![0, 0])]
        );
    }

    #[test]
    fn quantity_fields_are_conditional() {
        let mut o = Out::default();
        buy_item(&mut o, 9, 4, 1);
        buy_item(&mut o, 9, 4, 2);
        sale_item(&mut o, 7, 1);
        sale_item(&mut o, 7, 300);
        assert_eq!(
            frames(&o),
            vec![(13, vec![9, 4]), (13, vec![9, 4, 0, 2]), (14, vec![7]), (14, vec![7, 0, 0, 1, 44])]
        );
    }

    #[test]
    fn uplevel_packets() {
        let mut o = Out::default();
        upgrade_item(&mut o, 3, &[7, 8], true);
        input_num_split(&mut o, 9, 1);
        attack_chars(&mut o, &[258]);
        mail(&mut o, 0, -1);
        mail(&mut o, 3, 5);
        change_pk(&mut o, 3);
        bag_sort(&mut o);
        assert_eq!(
            frames(&o),
            vec![
                (21, vec![1, 3, 7, 8]),
                (-28, vec![(-85i8) as u8, 9, 0, 0, 0, 1]),
                (61, vec![0, 0, 1, 2]),
                (-40, vec![0]),
                (-40, vec![3, 0, 0, 0, 5]),
                (-30, vec![(-93i8) as u8, 3]),
                (-30, vec![(-107i8) as u8]),
            ]
        );
    }

    #[test]
    fn char_move_dedups_like_service() {
        let mut o = Out::default();
        let mut ps = Persist::default();
        char_move(&mut o, &mut ps, 100, 200);
        char_move(&mut o, &mut ps, 100, 200);
        char_move(&mut o, &mut ps, 150, 200);
        assert_eq!(frames(&o), vec![(1, vec![0, 100, 0, 200]), (1, vec![0, 150, 0, 200])]);
    }

    #[test]
    fn attack_and_misc() {
        let mut o = Out::default();
        attack_mobs(&mut o, &[3, 7, 200]);
        attack_mobs(&mut o, &[]);
        select_skill(&mut o, 5);
        up_potential(&mut o, 2, 300);
        up_skill(&mut o, 5, 2);
        update_blob(&mut o, 3);
        client_ok(&mut o);
        load_rms(&mut o, "KSkill");
        request_mod_template(&mut o, 300);
        assert_eq!(
            frames(&o),
            vec![
                (60, vec![3, 7, 200]),
                (41, vec![0, 5]),
                (-30, vec![(-109i8) as u8, 2, 1, 44]),
                (-30, vec![(-108i8) as u8, 0, 5, 2]),
                (-28, vec![(-119i8) as u8]),
                (-28, vec![(-101i8) as u8]),
                (-30, vec![(-65i8) as u8, 0, 6, b'K', b'S', b'k', b'i', b'l', b'l']),
                (-28, vec![(-108i8) as u8, 1, 44]),
            ]
        );
    }
}
