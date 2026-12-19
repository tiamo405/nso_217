//! Per-account game state and the incoming packet handlers.
//!
//! Everything the Java client keeps in statics for "the" character lives here,
//! one instance per login. Source of every handler: `src/Controller.java`
//! (line numbers in comments).

use std::sync::Arc;

use crate::data::{GameData, K_DATA};
use crate::logx::now_secs;
use crate::proto::{Out, Rd, R};
use crate::svc;
use crate::tilemap::{Grid, MapStore};

// Wake-up signals: each bit stands for one `LockGame`/`TileMap` notify.
pub const SIG_TASK: u32 = 1; // LockGame.fieldAL
pub const SIG_PICK: u32 = 1 << 1; // LockGame.fieldAD
pub const SIG_ZONES: u32 = 1 << 2; // LockGame.fieldAF
pub const SIG_MONEY: u32 = 1 << 3; // LockGame.fieldAH
pub const SIG_CAPTCHA: u32 = 1 << 4; // LockGame.fieldAJ
pub const SIG_SKILL: u32 = 1 << 5; // LockGame.fieldAV
pub const SIG_POT: u32 = 1 << 6; // LockGame.fieldAX
pub const SIG_MAP: u32 = 1 << 7; // TileMap.fieldAG
pub const SIG_ANY: u32 = 1 << 31; // state the flow layer polls for changed

#[allow(dead_code)]
#[derive(Clone, Copy, Debug)]
pub struct Item {
    pub tpl: i16,
    pub lock: bool,
    pub upgrade: i8,
    pub expires: bool,
    pub qty: i32,
}

#[derive(Clone, Copy, Debug)]
pub struct Mob {
    pub id: i16,
    pub tpl: i16,
    pub hp: i32,
    pub max_hp: i32,
    pub x: i16,
    pub y: i16,
    pub xf: i16,
    pub yf: i16,
    pub status: i8,
    pub level_boss: i8,
    pub is_boss: bool,
    /// `Mob.level` (filtered on by the farm, `farm.rs`).
    pub level: u8,
    pub fire: bool,
    pub ice: bool,
    pub wind: bool,
}

#[derive(Clone, Copy, Debug)]
pub struct Npc {
    pub status: i8,
    pub x: i16,
    pub y: i16,
    pub tpl: i8,
}

#[derive(Clone, Copy, Debug)]
pub struct ItemMap {
    pub id: i16,
    pub tpl: i16,
    pub x_end: i32,
    pub y_end: i32,
    pub status: u8,
    /// `ItemMap.fieldAK`: already tried / not ours.
    pub ak: bool,
}

#[allow(dead_code)]
#[derive(Clone, Copy, Debug)]
pub struct Eff {
    /// Index into `GameData::effs`.
    pub tpl: u8,
    pub start: i32,
    pub len: i32,
    pub param: i16,
}

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub struct TaskOrder {
    pub task_id: i8,
    pub count: i32,
    pub max: i32,
    pub kill_id: i32,
    pub map_id: i32,
    /// Identity of this task instance. The Java auto keeps a *reference* to the
    /// `TaskOrder` object and still sees its last counter after the server removed
    /// it from the list; holders here look the instance up by `uid`.
    pub uid: u32,
}

/// The server's own figures for a character, from the "Thông tin" panel (cmd 93,
/// `Controller.java:2426-2487`; labels in `mResources.gameMS`).
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub struct CharInfo {
    /// "Điểm hoạt động" (`pointUydanh`).
    pub activity: i32,
    /// "Hoàn thành NV mỗi ngày: N/20" (`countFinishDay`): daily tasks still available today.
    pub daily_left: i32,
    /// "Truy bắt Tà Thú còn" (`countLoopBoos`).
    pub boss_left: i32,
    /// "Vào hang động còn" (`countPB`).
    pub cave_left: i32,
}

#[derive(Clone, Debug)]
pub struct RosterChar {
    pub name: String,
    pub level: i32,
    pub phai: String,
}

/// Things the flow layer reacts to (the Java handlers call into
/// `AccountAutoManager`/`AutoNvhn`/`AutoEnterCave` at these points).
#[derive(Debug)]
pub enum Ev {
    Alert(String),
    NpcChat { tpl: i16, text: String },
    NpcMenu { items: Vec<String> },
    DynMenu(Vec<String>),
    MapLoaded,
    TaskReceived { id: i8, name: String, desc: String },
}

/// State that the Java process keeps across logins of one worker.
#[derive(Default)]
pub struct Persist {
    /// Mob templates already requested (`MobTemplate.imgs != null`).
    pub mob_tpl_req: Vec<u64>,
    /// `Service.xx/yy`: last position sent by `charMove`.
    pub sent_x: i32,
    pub sent_y: i32,
}

pub struct Game {
    pub data: Option<Arc<GameData>>,
    pub maps: Arc<MapStore>,
    pub request_mob_tpl: bool,
    pub trace_errors: u32,

    // --- login ---
    pub key: Option<Vec<u8>>,
    pub srv_ver: Option<[i8; 4]>,
    pub blobs: [Option<Vec<u8>>; 4],
    pub roster: Option<Vec<RosterChar>>,

    // --- character (Char.myChar) ---
    pub in_game: bool,
    pub char_id: i32,
    pub name: String,
    pub ctask_id: i32,
    pub gender: i8,
    pub class_id: i32,
    pub pk: i8,
    pub type_pk: i8,
    pub hp: i32,
    pub max_hp: i32,
    pub mp: i32,
    pub max_mp: i32,
    pub exp: i64,
    pub level: i32,
    pub ppoint: i32,
    pub spoint: i32,
    pub xu: i32,
    pub yen: i32,
    pub luong: i32,
    pub x: i32,
    pub y: i32,
    pub cdir: i8,
    /// `Char.statusMe` (14/5 = dead).
    pub status_me: i8,
    pub is_human: bool,
    pub is_nhanban: bool,
    pub captcha: bool,
    pub skills: Vec<i16>,
    pub skill_fight: Vec<i16>,
    pub myskill: Option<i16>,
    /// `Skill.lastTimeUseThisSkill` per skill id (ms on the client clock).
    pub skill_used: Vec<(i16, u64)>,
    pub bag: Vec<Option<Item>>,
    pub body: [Option<Item>; 32],
    pub boxx: Option<Vec<Option<Item>>>,
    /// Last shop list received: (shop type, [(shopIndex, item id)]).
    pub shop: Option<(i8, Vec<(u8, i16)>)>,
    pub effs: Vec<Eff>,
    /// Last answer to `svc::view_info` for this character, and how many came.
    pub info: Option<CharInfo>,
    pub info_seq: u32,
    pub tasks: Vec<TaskOrder>,
    /// Recently removed task instances (see `TaskOrder::uid`).
    pub task_grave: Vec<TaskOrder>,
    task_uid: u32,

    // --- focus ---
    pub mob_focus: Option<i16>,
    pub npc_focus: Option<usize>,
    pub item_focus: Option<i16>,

    // --- map (TileMap + GameScr vectors) ---
    pub map_id: i32,
    pub tile_id: i8,
    pub zone_id: i32,
    pub map_name: String,
    pub grid: Option<Arc<Grid>>,
    pub waypoints: Vec<[i16; 4]>,
    pub mobs: Vec<Mob>,
    pub npcs: Vec<Npc>,
    pub items: Vec<ItemMap>,
    pub zones: Vec<i8>,
    /// `Auto.fieldAN`: elite/boss mobs to keep away from (mob ids).
    pub special: Vec<i16>,

    // --- bot hooks ---
    /// `GameScr.fieldGH`.
    pub gh: i32,
    /// `GameScr.fieldGI`.
    pub gi: bool,
    /// `Code.fieldAB != null`.
    pub auto_active: bool,
    /// `Auto.fieldAL`.
    pub auto_skill: Option<i16>,
    /// `Auto.fieldAM`: server said "Không đủ MP để sử dụng".
    pub no_mp: bool,
    /// `LockGame.fieldAB`.
    pub lock_pick: bool,
    /// `TileMap.fieldBF`: someone waits for a map change.
    pub wait_map: bool,
    /// Keep menu captions (cave flow / probe) instead of only counting them.
    pub want_menu_text: bool,
    /// `AutoNvhn.fieldAV`: daily task progress changed.
    pub task_progress: bool,
    /// Dynamic entries seen in the last NPC-25 menu (diagnostic only).
    pub npc25_dyn: Option<usize>,
    pub sig: u32,
    pub events: Vec<Ev>,
    pub map_loads: u32,
    /// The server just placed the character (map load, position reset).
    pub pos_set: bool,
    /// Not in Java (see `extras.rs`): while set, keep the raw frames of the
    /// activity (-46), mail (-40) and text-box (92) commands, and the text of
    /// every -24/-26 message, for the daily check-in / gift code steps.
    pub capture: bool,
    pub raw: Vec<(i8, Vec<u8>)>,
    pub infos: Vec<String>,
}

/// Which frames are parsed at all. Everything else is skipped by the codec.
pub fn wanted(cmd: i8, sub: Option<i8>) -> bool {
    match cmd {
        -28 => matches!(sub, Some(-126 | -123 | -122 | -121 | -120 | -119)),
        -30 => matches!(
            sub,
            Some(
                -127 | 115 | -126 | -125 | -124 | -123 | -122 | -121 | -109 | -102 | -101 | -100 | -99 | -94 | -92
                    | -91 | -90 | -80 | -75 | -72 | -71 | -59
            )
        ),
        -29 => false,
        -46 | -40 => true,
        -27 | -26 | -24 | -18 | -16 | -15 | -14 | -13 | -12 | -11 | -10 | -8 | -7 | -5 | -4 | -3 | -1 => true,
        5..=11 | 13..=18 | 31 | 33 | 36 | 38 | 40 | 49 | 51 | 52 | 62 | 63 | 72 | 78 | 88..=91 | 93 | 95..=98
        | 102 | 109 | 122 => true,
        92 => true,
        _ => false,
    }
}

impl Game {
    pub fn new(maps: Arc<MapStore>, request_mob_tpl: bool) -> Game {
        Game {
            data: None,
            maps,
            request_mob_tpl,
            trace_errors: 0,
            key: None,
            srv_ver: None,
            blobs: [None, None, None, None],
            roster: None,
            in_game: false,
            char_id: 0,
            name: String::new(),
            ctask_id: 0,
            gender: 0,
            class_id: 0,
            pk: 0,
            type_pk: 0,
            hp: 0,
            max_hp: 0,
            mp: 0,
            max_mp: 0,
            exp: 0,
            level: 0,
            ppoint: 0,
            spoint: 0,
            xu: 0,
            yen: 0,
            luong: 0,
            x: 24,
            y: 24,
            cdir: 1,
            status_me: 5,
            is_human: false,
            is_nhanban: false,
            captcha: false,
            skills: Vec::new(),
            skill_fight: Vec::new(),
            myskill: None,
            skill_used: Vec::new(),
            bag: Vec::new(),
            body: [None; 32],
            boxx: None,
            shop: None,
            effs: Vec::new(),
            info: None,
            info_seq: 0,
            tasks: Vec::new(),
            task_grave: Vec::new(),
            task_uid: 0,
            mob_focus: None,
            npc_focus: None,
            item_focus: None,
            map_id: -1,
            tile_id: 0,
            zone_id: 0,
            map_name: String::new(),
            grid: None,
            waypoints: Vec::new(),
            mobs: Vec::new(),
            npcs: Vec::new(),
            items: Vec::new(),
            zones: Vec::new(),
            special: Vec::new(),
            gh: 1,
            gi: true,
            auto_active: false,
            auto_skill: None,
            no_mp: false,
            lock_pick: false,
            wait_map: false,
            want_menu_text: false,
            task_progress: false,
            npc25_dyn: None,
            sig: 0,
            events: Vec::new(),
            map_loads: 0,
            pos_set: false,
            capture: false,
            raw: Vec::new(),
            infos: Vec::new(),
        }
    }

    // ---------- small queries used by the bot logic ----------

    pub fn d(&self) -> &GameData {
        self.data.as_ref().expect("game data")
    }

    /// `Char.fieldBF()`: empty bag slots.
    pub fn free_slots(&self) -> i32 {
        self.bag.iter().filter(|s| s.is_none()).count() as i32
    }

    pub fn bag_find(&self, tpl: i32) -> Option<usize> {
        self.bag.iter().position(|s| matches!(s, Some(i) if i.tpl as i32 == tpl))
    }

    pub fn body_find(&self, tpl: i32) -> Option<usize> {
        self.body.iter().position(|s| matches!(s, Some(i) if i.tpl as i32 == tpl))
    }

    pub fn box_find(&self, tpl: i32) -> Option<usize> {
        self.boxx.as_ref()?.iter().position(|s| matches!(s, Some(i) if i.tpl as i32 == tpl))
    }

    /// First bag slot holding food (type 18) of `level`.
    pub fn food_slot(&self, level: i32) -> Option<usize> {
        let d = self.data.as_ref()?;
        self.bag.iter().position(|s| match s {
            Some(i) => d.item(i.tpl).map(|t| t.typ == 18 && t.level as i32 == level).unwrap_or(false),
            None => false,
        })
    }

    /// (stacks, total quantity) of food of `level` in the bag.
    pub fn food_count(&self, level: i32) -> (i32, i32) {
        let Some(d) = self.data.as_ref() else { return (0, 0) };
        let (mut st, mut q) = (0, 0);
        for i in self.bag.iter().flatten() {
            if d.item(i.tpl).map(|t| t.typ == 18 && t.level as i32 == level).unwrap_or(false) {
                st += 1;
                q += i.qty;
            }
        }
        (st, q)
    }

    pub fn eff_type(&self, e: &Eff) -> i8 {
        self.data.as_ref().and_then(|d| d.effs.get(e.tpl as usize)).map(|t| t.typ).unwrap_or(-1)
    }

    pub fn has_eff_type(&self, typ: i8) -> bool {
        self.effs.iter().any(|e| self.eff_type(e) == typ)
    }

    /// `Char.fieldAM(taskId)`.
    pub fn task(&self, id: i8) -> Option<TaskOrder> {
        self.tasks.iter().find(|t| t.task_id == id).copied()
    }

    /// Current state of a task instance, whether it is still listed or was removed.
    pub fn task_by_uid(&self, uid: u32) -> Option<TaskOrder> {
        self.tasks.iter().chain(self.task_grave.iter()).find(|t| t.uid == uid).copied()
    }

    fn bury_task(&mut self, t: TaskOrder) {
        if self.task_grave.len() >= 4 {
            self.task_grave.remove(0);
        }
        self.task_grave.push(t);
    }

    /// `Mob.gameAA(int)`: last mob with that id.
    pub fn mob_idx(&self, id: i32) -> Option<usize> {
        self.mobs.iter().rposition(|m| m.id as i32 == id)
    }

    /// `GameScr.fieldAI(tpl)`: nearest NPC with that template.
    pub fn npc_nearest(&self, tpl: i32) -> Option<usize> {
        let mut best: Option<(usize, i32)> = None;
        for (i, n) in self.npcs.iter().enumerate() {
            if n.tpl as i32 == tpl {
                let d = dist(self.x, self.y, n.x as i32, n.y as i32);
                if best.map(|b| d < b.1).unwrap_or(true) {
                    best = Some((i, d));
                }
            }
        }
        best.map(|b| b.0)
    }

    pub fn skill_last(&self, id: i16) -> u64 {
        self.skill_used.iter().find(|s| s.0 == id).map(|s| s.1).unwrap_or(0)
    }

    pub fn set_skill_last(&mut self, id: i16, t: u64) {
        match self.skill_used.iter_mut().find(|s| s.0 == id) {
            Some(s) => s.1 = t,
            None => self.skill_used.push((id, t)),
        }
    }

    /// `Char.gameAA(SkillTemplate)`: my skill of that template.
    pub fn skill_of_tpl(&self, tpl: u16) -> Option<i16> {
        let d = self.data.as_ref()?;
        self.skills.iter().copied().find(|id| d.skill(*id).map(|s| s.tpl == tpl).unwrap_or(false))
    }

    fn set_exp(&mut self, exp: i64) {
        self.exp = exp;
        if let Some(d) = self.data.as_ref() {
            self.level = d.level_of(exp);
        }
    }

    /// `Auto.fieldAA(Mob)`: track elites/bosses, classifying by max HP when the
    /// server did not flag them.
    fn track_special(&mut self, idx: usize) {
        let Some(d) = self.data.clone() else { return };
        let m = &mut self.mobs[idx];
        let thp = d.mobs.get(m.tpl as usize).map(|t| t.hp).unwrap_or(0);
        if m.is_boss || (m.status != 0 && m.level_boss != 3 && m.max_hp != thp) {
            if !m.is_boss && m.level_boss == 0 {
                if m.max_hp == thp.wrapping_mul(10) {
                    m.level_boss = 1;
                } else {
                    if m.max_hp != thp.wrapping_mul(100) && m.tpl != 89 {
                        return;
                    }
                    m.level_boss = 2;
                }
            }
            let id = m.id;
            if !self.special.contains(&id) {
                self.special.push(id);
            }
        }
    }

    /// `Char.gameAA(int dmg, int dmgMp, ...)` for my character.
    fn take_damage(&mut self, dmg: i32, dmg_mp: i32) {
        self.hp = self.hp.wrapping_sub(dmg).max(0);
        self.mp = self.mp.wrapping_sub(dmg_mp).max(0);
        if self.hp < 1 && self.status_me != 14 && self.status_me != 5 {
            self.hp = 1;
        }
    }

    fn read_item(r: &mut Rd, d: &GameData, tpl: i16, with_mount: bool, qty_unsigned: bool) -> R<Item> {
        let lock = r.bool()?;
        let t = d.item(tpl).copied().unwrap_or_default();
        let mut upgrade = 0;
        if t.is_body() || (with_mount && t.is_mount()) || t.is_ngoc_kham() {
            upgrade = r.i8()?;
        }
        let expires = r.bool()?;
        let qty = if qty_unsigned { r.u16()? as i32 } else { r.i16()? as i32 };
        Ok(Item { tpl, lock, upgrade, expires, qty })
    }

    fn add_skill(&mut self, id: i16, out: &mut Out, d: &GameData) {
        let Some(s) = d.skill(id) else { return };
        let t = &d.skill_tpls[s.tpl as usize];
        if self.auto_active {
            if let Some(a) = self.auto_skill.and_then(|a| d.skill(a)) {
                if d.skill_tpls[a.tpl as usize].id == t.id {
                    self.auto_skill = Some(id);
                }
            }
        }
        self.skills.push(id);
        if matches!(t.typ, 1 | 2 | 3 | 4) && (t.max_point == 0 || (t.max_point > 0 && s.point > 0)) {
            if t.id == 0 {
                svc::select_skill(out, 0);
            }
            self.skill_fight.push(id);
        }
    }

    /// Dispatch one decrypted frame. Parse errors mirror the Java `catch`: the
    /// handler stops where it failed and the client carries on.
    pub fn handle(&mut self, cmd: i8, p: &[u8], out: &mut Out, ps: &mut Persist) {
        if self.capture {
            match cmd {
                -46 | -40 | 92 if self.raw.len() < 64 => {
                    self.raw.push((cmd, p.to_vec()));
                    self.sig |= SIG_ANY;
                }
                -24 | -26 if self.infos.len() < 64 => {
                    if let Ok(t) = Rd::new(p).utf() {
                        self.infos.push(t);
                        self.sig |= SIG_ANY;
                    }
                }
                _ => {}
            }
        }
        let mut r = Rd::new(p);
        let res = match cmd {
            -27 => {
                self.key = crate::net::derive_key(p);
                self.sig |= SIG_ANY;
                Ok(())
            }
            -28 => self.h_not_map(&mut r),
            -30 => self.h_sub(&mut r, out),
            _ => self.h_main(cmd, &mut r, out, ps),
        };
        if res.is_err() {
            self.trace_errors += 1;
        }
    }

    // ---------- cmd -28 (Controller.gameAE, 3294) ----------
    fn h_not_map(&mut self, r: &mut Rd) -> R<()> {
        match r.i8()? {
            -126 => {
                // Character list (3343-3410).
                let n = r.i8()?;
                let mut v = Vec::with_capacity(n.max(0) as usize);
                for _ in 0..n {
                    r.i8()?; // gender
                    let name = r.utf()?;
                    let phai = r.utf()?;
                    let level = r.u8()? as i32;
                    r.skip(8)?; // head, weapon, body, leg
                    v.push(RosterChar { name, level, phai });
                }
                self.roster = Some(v);
                self.sig |= SIG_ANY;
            }
            -123 => {
                // Server versions: data, map, skill, item (3413-3416). The rest is CharPartInfo.
                self.srv_ver = Some([r.i8()?, r.i8()?, r.i8()?, r.i8()?]);
                self.sig |= SIG_ANY;
            }
            s @ (-122 | -121 | -120 | -119) => {
                // Raw blob; its first byte is the version (3514-3606).
                let kind = (s + 122) as usize + K_DATA;
                self.blobs[kind] = Some(r.b[r.p..].to_vec());
                self.sig |= SIG_ANY;
            }
            _ => {}
        }
        Ok(())
    }

    // ---------- cmd -30 (Controller.gameAG, 4001) ----------
    fn h_sub(&mut self, r: &mut Rd, out: &mut Out) -> R<()> {
        let sub = r.i8()?;
        let Some(d) = self.data.clone() else { return Ok(()) };
        match sub {
            -127 | 115 => {
                // ME LOAD ALL (4039-4251) / UPDATE INFO ME (5059-5265): same layout.
                if sub == -127 {
                    self.items.clear();
                }
                self.char_id = r.i32()?;
                if !r.utf_raw()?.is_empty() {
                    r.i8()?; // ctypeClan
                }
                self.ctask_id = r.i8()? as i32;
                self.gender = r.i8()?;
                r.i16()?; // head
                r.i8()?; // cspeed
                self.name = r.utf()?;
                self.pk = r.i8()?;
                self.type_pk = r.i8()?;
                self.max_hp = r.i32()?;
                self.hp = r.i32()?;
                self.max_mp = r.i32()?;
                self.mp = r.i32()?;
                let exp = r.i64()?;
                r.i64()?; // cExpDown
                self.set_exp(exp);
                r.skip(4)?; // eff5BuffHp, eff5BuffMp
                self.class_id = r.i8()? as i32;
                self.ppoint = r.i16()? as i32;
                r.skip(12)?; // potential[0..4]
                self.spoint = r.i16()? as i32;
                self.skills.clear();
                self.skill_fight.clear();
                let n = r.i8()?;
                for _ in 0..n {
                    let id = r.i16()?;
                    if self.myskill.is_none() {
                        self.myskill = Some(id);
                    }
                    self.add_skill(id, out, &d);
                }
                self.xu = r.i32()?;
                self.yen = r.i32()?;
                self.luong = r.i32()?;
                let n = r.u8()? as usize;
                self.bag = vec![None; n];
                for i in 0..n {
                    let tpl = r.i16()?;
                    if tpl != -1 {
                        self.bag[i] = Some(Self::read_item(r, &d, tpl, true, true)?);
                    }
                }
                self.body = [None; 32];
                self.in_game = true;
                self.status_me = 4;
                // From here on the Java code reads inside try blocks: a short
                // payload keeps what was parsed so far.
                let _ = self.read_body_tail(r, &d, 0);
                if r.left() >= 2 {
                    self.is_human = r.bool()?;
                    self.is_nhanban = r.bool()?;
                }
                // GameScr.gameAG/gameAH send three loadRMS requests and the handler
                // sends three more at its end (4248-4250 / 5229-5231). On the very first
                // character of a brand-new Java worker home the second triple is lost
                // to an exception (RMS "skill" missing, 4243), but the next login
                // re-downloads the skill data and from then on all six go out. That
                // steady state is what we reproduce.
                let triples = 1 + (self.is_human || self.is_nhanban) as i32;
                for _ in 0..triples {
                    for k in ["KSkill", "OSkill", "CSkill"] {
                        svc::load_rms(out, k);
                    }
                }
                let _ = (|| -> R<()> {
                    r.skip(8)?; // head/wp/body/leg overrides
                    r.skip(20)?; // 10 shorts
                    self.read_body_tail(r, &d, 16)
                })();
                self.sig |= SIG_ANY;
            }
            -126 => {
                self.read_param(r)?;
                r.skip(12)?;
                self.class_id = r.i8()? as i32;
                self.spoint = r.i16()? as i32;
                self.ppoint = r.i16()? as i32;
                self.skills.clear();
                self.skill_fight.clear();
                self.myskill = None;
            }
            -125 => {
                // Skills reloaded (4266-4316).
                self.read_param(r)?;
                if self.status_me != 14 && self.status_me != 5 {
                    self.hp = self.max_hp;
                    self.mp = self.max_mp;
                }
                let res = (|| -> R<()> {
                    self.spoint = r.i16()? as i32;
                    self.skills.clear();
                    self.skill_fight.clear();
                    let n = r.i8()?;
                    for _ in 0..n {
                        let id = r.i16()?;
                        match (self.myskill.and_then(|m| d.skill(m)), d.skill(id)) {
                            (None, _) => self.myskill = Some(id),
                            (Some(m), Some(s)) if m.tpl == s.tpl => self.myskill = Some(id),
                            _ => {}
                        }
                        self.add_skill(id, out, &d);
                    }
                    Ok(())
                })();
                self.sig |= SIG_SKILL;
                res?;
            }
            -124 => {
                self.read_param(r)?;
                let exp = r.i64()?;
                self.set_exp(exp);
                self.spoint = r.i16()? as i32;
                self.ppoint = r.i16()? as i32;
            }
            -123 => {
                self.xu = r.i32()?;
                self.yen = r.i32()?;
                self.luong = r.i32()?;
                self.hp = r.i32()?;
                self.mp = r.i32()?;
                self.captcha = r.i8()? == 1;
                self.sig |= SIG_CAPTCHA;
            }
            -122 => self.hp = r.i32()?,
            -121 => self.mp = r.i32()?,
            -109 => {
                self.read_param(r)?;
                if self.status_me != 14 && self.status_me != 5 {
                    self.hp = self.max_hp;
                    self.mp = self.max_mp;
                }
                let res = r.i16().map(|v| self.ppoint = v as i32);
                self.sig |= SIG_POT;
                res?;
            }
            -102 => {
                let i = r.i8()?;
                if let Some(s) = self.bag.get_mut(i as usize) {
                    *s = None;
                }
                let id = r.i16()?;
                self.add_skill(id, out, &d);
            }
            -101 => {
                // My effect added (4492-4530).
                let tpl = r.i8()? as u8;
                let start = now_secs().wrapping_sub(r.i32()?);
                let len = r.i32()? / 1000;
                let param = r.i16()?;
                let e = Eff { tpl, start, len, param };
                self.effs.push(e);
                if matches!(self.eff_type(&e), 14 | 2 | 3) {
                    self.x = r.i16()? as i32;
                    self.y = r.i16()? as i32;
                    self.status_me = 1;
                }
            }
            -100 => {
                let tpl = r.i8()? as u8;
                let typ = d.effs.get(tpl as usize).map(|t| t.typ).unwrap_or(-1);
                if let Some(i) = self.effs.iter().position(|e| self.eff_type(e) == typ) {
                    let start = now_secs().wrapping_sub(r.i32()?);
                    let len = r.i32()? / 1000;
                    let param = r.i16()?;
                    self.effs[i] = Eff { tpl, start, len, param };
                }
            }
            -99 => {
                // My effect removed (4557-4603).
                let id = r.i8()?;
                let pos = self.effs.iter().position(|e| d.effs.get(e.tpl as usize).map(|t| t.id) == Some(id));
                if let Some(i) = pos {
                    let typ = self.eff_type(&self.effs[i]);
                    self.effs.remove(i);
                    match typ {
                        0 | 12 => {
                            self.hp = r.i32()?;
                            self.mp = r.i32()?;
                        }
                        4 | 13 | 17 => self.hp = r.i32()?,
                        23 => {
                            self.hp = r.i32()?;
                            self.max_hp = r.i32()?;
                        }
                        _ => {}
                    }
                }
            }
            -94 => {
                let i = r.i8()?;
                let st = r.i8()?;
                if let Some(n) = self.npcs.get_mut(i as usize) {
                    n.status = st;
                }
            }
            -92 => {
                let id = r.i32()?;
                if id == self.char_id {
                    self.type_pk = r.i8()?;
                    if self.type_pk == 4 {
                        self.gi = true;
                    } else if self.type_pk == 5 {
                        self.gi = false;
                    }
                }
            }
            -91 => {
                let n = r.u8()? as usize;
                if n > self.bag.len() {
                    self.bag.resize(n, None);
                }
                let i = r.u8()? as usize;
                if let Some(s) = self.bag.get_mut(i) {
                    *s = None;
                }
            }
            -90 => {
                if let Some(n) = self.npcs.iter_mut().find(|n| n.status == 15) {
                    n.status = 1;
                }
            }
            -80 => {
                let i = r.i8()?;
                if let Some(s) = self.body.get_mut(i as usize) {
                    *s = None;
                }
            }
            -75 => {
                let i = r.i8()?;
                if let Some(s) = self.boxx.as_mut().and_then(|b| b.get_mut(i as usize)) {
                    *s = None;
                }
            }
            -72 => self.luong = r.i32()?,
            -71 => self.luong = self.luong.wrapping_add(r.i32()?),
            -59 => {
                if r.i32()? == self.char_id {
                    self.hp = r.i32()?;
                    self.max_hp = r.i32()?;
                }
            }
            _ => {}
        }
        Ok(())
    }

    /// 16 body slots: `short tpl; if != -1: byte upgrade, byte sys`; slot = type + base.
    fn read_body_tail(&mut self, r: &mut Rd, d: &GameData, base: usize) -> R<()> {
        for _ in 0..16 {
            let tpl = r.i16()?;
            if tpl != -1 {
                let upgrade = r.i8()?;
                r.i8()?; // sys
                if let Some(t) = d.item(tpl) {
                    let slot = t.typ as usize + base;
                    if slot < 32 {
                        self.body[slot] = Some(Item { tpl, lock: true, upgrade, expires: false, qty: 1 });
                    }
                }
            }
        }
        Ok(())
    }

    /// `Char.gameAA(Message)`: speed, max HP, max MP.
    fn read_param(&mut self, r: &mut Rd) -> R<()> {
        r.i8()?;
        self.max_hp = r.i32()?;
        self.max_mp = r.i32()?;
        Ok(())
    }

    fn read_mob(&mut self, r: &mut Rd, id: i16, tpl_unsigned: bool) -> R<Mob> {
        r.skip(2)?; // isDisable, isDontMove
        let fire = r.bool()?;
        let ice = r.bool()?;
        let wind = r.bool()?;
        let tpl = if tpl_unsigned { r.u8()? as i16 } else { r.i16()? };
        r.i8()?; // sys
        let hp = r.i32()?;
        let level = r.u8()?;
        let max_hp = r.i32()?;
        let x = r.i16()?;
        let y = r.i16()?;
        let mut status = r.i8()?;
        let level_boss = r.i8()?;
        let is_boss = r.bool()?;
        if matches!(tpl, 168 | 179 | 175 | 177 | 202) {
            status = 8;
        }
        Ok(Mob { id, tpl, hp, max_hp, x, y, xf: x, yf: y, status, level_boss, is_boss, level, fire, ice, wind })
    }

    /// `GameScr.fieldAA(Mob, index)` plus the template request of the `Mob` constructor.
    fn add_mob(&mut self, mut m: Mob, index: i32, out: &mut Out, ps: &mut Persist) {
        if self.request_mob_tpl && m.tpl >= 0 {
            let (w, b) = ((m.tpl as usize) / 64, (m.tpl as usize) % 64);
            if ps.mob_tpl_req.len() <= w {
                ps.mob_tpl_req.resize(w + 1, 0);
            }
            if ps.mob_tpl_req[w] & (1 << b) == 0 {
                ps.mob_tpl_req[w] |= 1 << b;
                svc::request_mod_template(out, m.tpl as i32);
            }
        }
        let typ = self.data.as_ref().and_then(|d| d.mobs.get(m.tpl as usize)).map(|t| t.typ).unwrap_or(0);
        if typ != 0 {
            m.x += (10 - index % 20) as i16;
        }
        self.mobs.push(m);
        self.track_special(self.mobs.len() - 1);
    }

    fn drop_item(&mut self, r: &mut Rd) -> R<()> {
        let id = r.i16()?;
        let tpl = r.i16()?;
        let x_end = r.i16()? as i32;
        let y_end = r.i16()? as i32;
        self.items.push(ItemMap { id, tpl, x_end, y_end, status: 0, ak: false });
        Ok(())
    }

    // ---------- main switch (Controller.gameAA, 184) ----------
    fn h_main(&mut self, cmd: i8, r: &mut Rd, out: &mut Out, ps: &mut Persist) -> R<()> {
        let Some(d) = self.data.clone() else {
            if cmd == -26 {
                self.events.push(Ev::Alert(r.utf()?));
                self.sig |= SIG_ANY;
            }
            return Ok(());
        };
        match cmd {
            -26 => {
                self.events.push(Ev::Alert(r.utf()?));
                self.sig |= SIG_ANY;
            }
            -24 => {
                // 277-300: only two texts matter to the bot.
                let t = r.utf_raw()?;
                if t == "Không đủ MP để sử dụng".as_bytes() {
                    if self.auto_active {
                        self.no_mp = true;
                    }
                } else if self.lock_pick && t == "Vật phẩm của người khác".as_bytes() {
                    self.lock_pick = false;
                    self.sig |= SIG_PICK;
                    if let Some(i) = self.item_focus.and_then(|id| self.items.iter_mut().find(|i| i.id == id)) {
                        i.ak = true;
                    }
                }
            }
            -18 => self.h_map(r, out, ps)?,
            -16 => {
                self.mob_focus = None;
                self.npc_focus = None;
                self.item_focus = None;
            }
            -15 => {
                let id = r.i16()?;
                if let Some(i) = self.items.iter().position(|i| i.id == id) {
                    self.items.remove(i);
                }
            }
            -14 => {
                // I picked an item (414-440).
                self.item_focus = None;
                let id = r.i16()?;
                match self.items.iter().position(|i| i.id == id) {
                    Some(i) => {
                        let tpl = self.items[i].tpl;
                        self.items.remove(i);
                        if d.item(tpl).map(|t| t.typ) == Some(19) {
                            self.yen = self.yen.wrapping_add(r.u16()? as i32);
                        }
                    }
                    None => {
                        if self.lock_pick {
                            self.lock_pick = false;
                            self.sig |= SIG_PICK;
                        }
                    }
                }
            }
            -13 => {
                // Someone else picked it (441-465).
                let id = r.i16()?;
                if let Some(i) = self.items.iter().position(|i| i.id == id) {
                    self.items.remove(i);
                    if self.item_focus == Some(id) && self.lock_pick {
                        self.lock_pick = false;
                        self.sig |= SIG_PICK;
                    }
                }
            }
            -12 => {
                let i = r.i8()?;
                let id = r.i16()?;
                let x_end = r.i16()? as i32;
                let y_end = r.i16()? as i32;
                if let Some(slot) = self.bag.get_mut(i as usize) {
                    if let Some(it) = slot.take() {
                        self.items.push(ItemMap { id, tpl: it.tpl, x_end, y_end, status: 0, ak: false });
                    }
                }
            }
            -11 | 72 => {
                // My character died (471-482, 2235-2241). `Char.update` then applies it.
                self.pk = r.i8()?;
                self.x = r.i16()? as i32;
                self.y = r.i16()? as i32;
                self.hp = 0;
                self.status_me = 14;
                if cmd == -11 {
                    if let Ok(e) = r.i64() {
                        self.set_exp(e);
                    }
                } else {
                    let e = d.exp_sum(self.level - 1);
                    self.set_exp(e);
                }
            }
            -10 => {
                self.hp = self.max_hp;
                self.mp = self.max_mp;
                self.status_me = 1;
            }
            -8 => self.yen = self.yen.wrapping_add(r.i32()?),
            -7 => {
                let v = r.i32()?;
                self.xu = self.xu.wrapping_add(v);
                self.yen = self.yen.wrapping_sub(v);
            }
            -5 => {
                // Mob respawn (515-535).
                if let Some(i) = self.mob_idx(r.u8()? as i32) {
                    r.i8()?; // sys
                    let lb = r.i8()?;
                    let hp = r.i32()?;
                    let m = &mut self.mobs[i];
                    m.level_boss = lb;
                    m.x = m.xf;
                    m.y = m.yf;
                    m.status = 5;
                    m.hp = hp;
                    m.max_hp = hp;
                    self.track_special(i);
                }
            }
            -4 => {
                // Mob died by my hand, maybe with a drop (536-566).
                if let Some(i) = self.mob_idx(r.u8()? as i32) {
                    if self.mobs[i].status != 0 {
                        self.mobs[i].hp = 0;
                        self.mobs[i].status = 1;
                        if r.skip(5).is_ok() {
                            let _ = self.drop_item(r);
                        }
                    }
                }
            }
            78 => {
                if let Some(i) = self.mob_idx(r.u8()? as i32) {
                    if self.mobs[i].status != 0 {
                        self.mobs[i].status = 0;
                        self.drop_item(r)?;
                    }
                }
            }
            -3 => {
                // Mob attacks me (567-614): with mob animation off the damage applies at once.
                if self.mob_idx(r.u8()? as i32).is_some() {
                    let dmg = r.i32()?;
                    let dmg_mp = r.i32().unwrap_or(0);
                    self.take_damage(dmg, dmg_mp);
                }
            }
            -1 => {
                if let Some(i) = self.mob_idx(r.u8()? as i32) {
                    self.mobs[i].hp = r.i32()?;
                    r.skip(5)?;
                    if let (Ok(lb), Ok(mh)) = (r.i8(), r.i32()) {
                        self.mobs[i].level_boss = lb;
                        self.mobs[i].max_hp = mh;
                    }
                }
            }
            51 => {
                if let Some(i) = self.mob_idx(r.u8()? as i32) {
                    self.mobs[i].hp = r.i32()?;
                }
            }
            89 | 90 | 91 => {
                if let Some(i) = self.mob_idx(r.u8()? as i32) {
                    let v = r.bool()?;
                    match cmd {
                        89 => self.mobs[i].fire = v,
                        90 => self.mobs[i].ice = v,
                        _ => self.mobs[i].wind = v,
                    }
                }
            }
            122 => {
                // Sub 0: extra mobs (Controller.gameAI, 5632).
                if r.i8()? == 0 {
                    let n = r.i8()?;
                    for b in 0..n {
                        let id = r.u8()? as i16;
                        let m = self.read_mob(r, id, true)?;
                        self.add_mob(m, b as i32, out, ps);
                    }
                }
            }
            5 => {
                let v = r.i64()?;
                self.set_exp(self.exp.wrapping_add(v));
            }
            6 => {
                let id = r.i16()?;
                let tpl = r.i16()?;
                let x = r.i16()? as i32;
                let y = r.i16()? as i32;
                self.items.push(ItemMap { id, tpl, x_end: x, y_end: y, status: 1, ak: false });
            }
            7 => {
                let i = r.i8()?;
                let q = r.i16()? as i32;
                if let Some(Some(it)) = self.bag.get_mut(i as usize) {
                    it.qty = q;
                }
            }
            8 => {
                // Bag add (861-905).
                let i = r.i8()?;
                let tpl = r.i16()?;
                let lock = r.bool()?;
                let t = d.item(tpl).copied().unwrap_or_default();
                let upgrade = if t.is_body() || t.is_ngoc_kham() { r.i8()? } else { 0 };
                let expires = r.bool()?;
                let qty = r.u16().map(|v| v as i32).unwrap_or(1);
                if let Some(s) = self.bag.get_mut(i as usize) {
                    *s = Some(Item { tpl, lock, upgrade, expires, qty });
                }
                self.sig |= SIG_ANY;
            }
            9 => {
                let i = r.u8()?;
                let q = r.i16().map(|v| v as i32).unwrap_or(1);
                if let Some(Some(it)) = self.bag.get_mut(i as usize) {
                    it.qty += q;
                }
            }
            10 => {
                let i = r.i8()?;
                if let Some(s) = self.bag.get_mut(i as usize) {
                    *s = None;
                }
                self.sig |= SIG_ANY;
            }
            11 => {
                // Item used from the bag (960-973, Char.gameAA(int) 802).
                let i = r.i8()? as usize;
                if let Some(Some(it)) = self.bag.get(i).copied() {
                    let t = d.item(it.tpl).copied().unwrap_or_default();
                    if t.is_body() {
                        let slot = t.typ as usize;
                        let old = self.body[slot].take();
                        self.bag[i] = old;
                        self.body[slot] = Some(Item { lock: true, ..it });
                    } else if t.is_mount() {
                        self.bag[i] = None;
                    }
                }
                self.read_param(r)?;
                self.sig |= SIG_ANY;
            }
            13 => {
                self.xu = r.i32()?;
                self.yen = r.i32()?;
                self.luong = r.i32()?;
                self.sig |= SIG_MONEY;
            }
            14 => {
                // Sale result (981-1006).
                let i = r.i8()? as usize;
                self.yen = r.i32()?;
                let n = r.i16().map(|v| v as i32).unwrap_or(1);
                if let Some(slot) = self.bag.get_mut(i) {
                    if let Some(it) = slot.as_mut() {
                        it.qty -= n;
                        if it.qty <= 0 {
                            *slot = None;
                        }
                    }
                }
                self.sig |= SIG_ANY;
            }
            15 => {
                // Body → bag (Char.gameAC, 9305).
                self.read_param(r)?;
                r.skip(4)?;
                let b = r.u8()? as usize;
                let i = r.u8()? as usize;
                if b < 32 {
                    if let Some(it) = self.body[b].take() {
                        if let Some(s) = self.bag.get_mut(i) {
                            *s = Some(it);
                        }
                    }
                }
            }
            16 => {
                // Box → bag (Char.gameAE, 9365).
                let b = r.u8()? as usize;
                let i = r.u8()? as usize;
                let it = self.boxx.as_mut().and_then(|bx| bx.get_mut(b)).and_then(|s| s.take());
                if let (Some(it), Some(slot)) = (it, self.bag.get_mut(i)) {
                    match slot {
                        Some(cur) => cur.qty += it.qty,
                        None => *slot = Some(it),
                    }
                }
                self.sig |= SIG_ANY;
            }
            17 => {
                // Bag → box (Char.gameAD, 9332).
                let i = r.u8()? as usize;
                let b = r.u8()? as usize;
                let it = self.bag.get_mut(i).and_then(|s| s.take());
                if let (Some(it), Some(slot)) = (it, self.boxx.as_mut().and_then(|bx| bx.get_mut(b))) {
                    match slot {
                        Some(cur) => cur.qty += it.qty,
                        None => *slot = Some(it),
                    }
                }
            }
            18 => {
                let i = r.i8()? as usize;
                let n = r.i16().map(|v| v as i32).unwrap_or(1);
                if let Some(slot) = self.bag.get_mut(i) {
                    match slot {
                        Some(it) if it.qty > n => it.qty -= n,
                        _ => *slot = None,
                    }
                }
                self.sig |= SIG_ANY;
            }
            31 => {
                // Box contents (1197-1223).
                r.i32()?; // xuInBox
                let n = r.u8()? as usize;
                let mut bx = vec![None; n];
                let mut res = Ok(());
                for slot in bx.iter_mut() {
                    let tpl = match r.i16() {
                        Ok(v) => v,
                        Err(e) => {
                            res = Err(e);
                            break;
                        }
                    };
                    if tpl != -1 {
                        match Self::read_item(r, &d, tpl, false, false) {
                            Ok(it) => *slot = Some(it),
                            Err(e) => {
                                res = Err(e);
                                break;
                            }
                        }
                    }
                }
                self.boxx = Some(bx);
                self.sig |= SIG_ANY;
                res?;
            }
            33 => {
                // Shop list (1224-1498); used for Goosho shops 14 (Cửa hàng) and 32 (Thời trang),
                // and Kiriko's shop 7 (Dược phẩm (Yên), 1461-1468: same layout).
                let typ = r.i8()?;
                if typ == 14 || typ == 32 || typ == 7 {
                    let n = r.i8()?;
                    let mut v = Vec::with_capacity(n.max(0) as usize);
                    for _ in 0..n {
                        v.push((r.u8()?, r.i16()?));
                    }
                    self.shop = Some((typ, v));
                    self.sig |= SIG_ANY;
                }
            }
            36 => {
                // Zone list (GameScr.gameAA(Message), 1624).
                let n = r.i8()?;
                if n > 0 {
                    let mut z = Vec::with_capacity(n as usize);
                    let mut res = Ok(());
                    for _ in 0..n {
                        match (r.i8(), r.i8()) {
                            (Ok(a), Ok(_)) => z.push(a),
                            _ => {
                                res = Err(crate::proto::Eof);
                                break;
                            }
                        }
                    }
                    z.resize(n as usize, 0);
                    self.zones = z;
                    self.sig |= SIG_ZONES;
                    res?;
                } else {
                    self.sig |= SIG_ZONES;
                }
            }
            38 => {
                // NPC talk, only from the focused NPC (1526-1586).
                let tpl = r.i16()?;
                if let Some(n) = self.npc_focus.and_then(|i| self.npcs.get(i)) {
                    if n.tpl as i16 == tpl && matches!(tpl, 0 | 5 | 25) {
                        self.events.push(Ev::NpcChat { tpl, text: r.utf()? });
                        self.sig |= SIG_ANY;
                    }
                }
            }
            40 => {
                // NPC menu: server entries until EOF (1606-1639).
                let mut items = Vec::new();
                let mut count = 0usize;
                loop {
                    if self.want_menu_text {
                        match r.utf() {
                            Ok(s) => items.push(s),
                            Err(_) => break,
                        }
                    } else if r.skip_utf().is_err() {
                        break;
                    }
                    count += 1;
                }
                if let Some(n) = self.npc_focus.and_then(|i| self.npcs.get(i)).copied() {
                    // Java: `if (npcFocus.charID == 25) fieldGH = count`. `Npc` never
                    // assigns charID (it stays 0), so this never fires; kept as is.
                    let npc_char_id = 0;
                    if npc_char_id == 25 {
                        self.gh = count as i32;
                    }
                    if n.tpl == 25 {
                        self.npc25_dyn = Some(count);
                    }
                    self.events.push(Ev::NpcMenu { items });
                    self.sig |= SIG_ANY;
                }
            }
            63 => {
                if self.want_menu_text {
                    let mut items = Vec::new();
                    while let Ok(s) = r.utf() {
                        items.push(s);
                    }
                    self.events.push(Ev::DynMenu(items));
                    self.sig |= SIG_ANY;
                }
            }
            109 => {
                if self.want_menu_text {
                    let mut items = Vec::new();
                    let n = r.i8()?;
                    for _ in 0..n {
                        let k = r.i8()?;
                        let mut row = Vec::new();
                        for _ in 0..k {
                            row.push(r.utf()?);
                        }
                        items.push(row.join(" | "));
                    }
                    self.events.push(Ev::NpcMenu { items });
                }
            }
            49 => self.ctask_id += 1,
            52 => {
                self.x = r.i16()? as i32;
                self.y = r.i16()? as i32;
                self.pos_set = true;
            }
            62 => {
                if r.i32()? == self.char_id {
                    self.hp = r.i32()?;
                    r.i32()?;
                    if let Ok(mp) = r.i32() {
                        self.mp = mp;
                    }
                }
            }
            88 => {
                if r.i32()? == self.char_id {
                    self.hp = self.max_hp;
                    self.mp = self.max_mp;
                    self.x = r.i16()? as i32;
                    self.y = r.i16()? as i32;
                    self.status_me = 1;
                }
            }
            93 => {
                // Character info panel. Only our own character matters here.
                let id = r.i32()?;
                r.skip_utf()?; // cName
                r.skip(2 + 1 + 1 + 1)?; // head, gender, class, pk
                r.skip(4 * 4)?; // hp, max hp, mp, max mp
                r.skip(1 + 2 * 3)?; // speed, three resistances
                r.skip(4 * 2)?; // damage, damage reduction
                r.skip(2 * 6)?; // exactly, miss, fatal, react, sysUp, sysDown
                r.skip(1)?; // level
                r.skip(2)?; // pointUydanh, sent a second time below
                if !r.utf()?.is_empty() {
                    r.skip(1)?; // clan role
                }
                let activity = r.i16()? as i32;
                r.skip(2 * 10)?; // fame of the ten equipment kinds
                let info = CharInfo { activity, daily_left: r.i8()? as i32, boss_left: r.i8()? as i32, cave_left: r.i8()? as i32 };
                if id == self.char_id {
                    self.info = Some(info);
                    self.info_seq += 1;
                    self.sig |= SIG_ANY;
                }
            }
            95 => self.xu = self.xu.wrapping_add(r.i32()?),
            96 => {
                // TaskOrder received (2552-2569).
                let (task_id, count, max) = (r.i8()?, r.i32()?, r.i32()?);
                let (name, desc) = (r.utf()?, r.utf()?);
                let t = TaskOrder {
                    task_id,
                    count,
                    max,
                    kill_id: r.u8()? as i32,
                    map_id: r.u8()? as i32,
                    uid: {
                        self.task_uid += 1;
                        self.task_uid
                    },
                };
                while let Some(i) = self.tasks.iter().position(|o| o.task_id == t.task_id) {
                    let old = self.tasks.remove(i);
                    self.bury_task(old);
                }
                self.tasks.push(t);
                self.events.push(Ev::TaskReceived { id: t.task_id, name, desc });
                self.sig |= SIG_TASK;
            }
            97 => {
                let id = r.i8()?;
                if let Some(t) = self.tasks.iter_mut().find(|t| t.task_id == id) {
                    t.count = r.i32()?;
                    if id == 0 {
                        self.task_progress = true;
                    }
                }
            }
            98 => {
                let id = r.i8()?;
                if let Some(i) = self.tasks.iter().position(|t| t.task_id == id) {
                    let old = self.tasks.remove(i);
                    self.bury_task(old);
                }
            }
            102 => {
                let i = r.i8()?;
                self.xu = r.i32()?;
                if let Some(s) = self.bag.get_mut(i as usize) {
                    *s = None;
                }
            }
            _ => {}
        }
        Ok(())
    }

    /// cmd -18 (354-380) and `Controller.gameAD(Message)` (3169-3292).
    fn h_map(&mut self, r: &mut Rd, out: &mut Out, ps: &mut Persist) -> R<()> {
        // GameScr.setPasswordTest(): the per-map vectors are cleared first.
        self.items.clear();
        self.mobs.clear();
        self.npcs.clear();
        self.waypoints.clear();
        self.special.clear();
        self.no_mp = false;
        self.npc_focus = None;
        self.mob_focus = None;
        self.item_focus = None;

        self.map_id = r.u8()? as i32;
        self.tile_id = r.i8()?;
        r.i8()?; // bgID
        r.i8()?; // typeMap
        self.map_name = r.utf()?;
        self.zone_id = r.i8()? as i32;

        // From here on the Java handler swallows exceptions and still notifies.
        let res = (|| -> R<()> {
            self.x = r.i16()? as i32;
            self.y = r.i16()? as i32;
            let n = r.i8()?;
            for _ in 0..n {
                self.waypoints.push([r.i16()?, r.i16()?, r.i16()?, r.i16()?]);
            }
            let n = r.i8()?;
            for i in 0..n {
                let m = self.read_mob(r, i as i16, false)?;
                self.add_mob(m, i as i32, out, ps);
            }
            let n = r.i8()?;
            for _ in 0..n {
                r.skip_utf()?;
                r.skip(4)?;
            }
            let n = r.i8()?;
            for _ in 0..n {
                self.npcs.push(Npc { status: r.i8()?, x: r.i16()?, y: r.i16()?, tpl: r.i8()? });
            }
            let n = r.i8()?;
            for _ in 0..n {
                let id = r.i16()?;
                let tpl = r.i16()?;
                let x = r.i16()? as i32;
                let y = r.i16()? as i32;
                if !self.items.iter().any(|i| i.id == id) {
                    self.items.push(ItemMap { id, tpl, x_end: x, y_end: y, status: 1, ak: false });
                }
            }
            if let Ok(name) = r.utf() {
                self.map_name = name;
            }
            let mut loc = Vec::new();
            if let Ok(n) = r.u8() {
                let tmw = self.maps.tiles(self.map_id as i16).map(|t| t.tmw).unwrap_or(0);
                for _ in 0..n {
                    let (Ok(x), Ok(y)) = (r.u8(), r.u8()) else { break };
                    loc.push((y as i32 * tmw + x as i32) as i16);
                }
            }
            self.grid = self.maps.grid(self.map_id as i16, self.tile_id, loc);
            self.status_me = 4;
            Ok(())
        })();
        if self.grid.is_none() {
            self.grid = self.maps.grid(self.map_id as i16, self.tile_id, Vec::new());
        }
        self.map_loads += 1;
        self.pos_set = true;
        self.wait_map = false;
        self.events.push(Ev::MapLoaded);
        self.sig |= SIG_MAP | SIG_ANY;
        res
    }
}

/// `Res.gameAA(x1, y1, x2, y2)`: integer distance by Newton iteration.
pub fn dist(x1: i32, y1: i32, x2: i32, y2: i32) -> i32 {
    let v = (x1 - x2).wrapping_mul(x1 - x2).wrapping_add((y1 - y2).wrapping_mul(y1 - y2));
    if v <= 0 {
        return 0;
    }
    let mut a = (v + 1) / 2;
    loop {
        let b = a;
        a = a / 2 + v / (a * 2);
        if (b - a).abs() <= 1 {
            return a;
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::path::Path;

    fn game() -> Game {
        let maps = Arc::new(MapStore::new(Path::new(env!("CARGO_MANIFEST_DIR")).join("../../src/map")));
        Game::new(maps, true)
    }

    #[test]
    fn distance_matches_java_newton() {
        assert_eq!(dist(0, 0, 0, 0), 0);
        assert_eq!(dist(0, 0, 3, 4), 5);
        assert_eq!(dist(0, 0, 100, 0), 100);
        // The Java loop stops when successive estimates differ by at most 1, so it
        // may return floor(sqrt)+1; replicate rather than "fix".
        let v = dist(0, 0, 1, 1);
        assert!(v == 1 || v == 2);
        assert_eq!(dist(10, 10, 310, 410), 500);
    }

    #[test]
    fn wanted_table() {
        assert!(wanted(-18, None));
        assert!(wanted(-28, Some(-126)));
        assert!(!wanted(-28, Some(-108))); // mob template images
        assert!(!wanted(-28, Some(-115))); // icons
        assert!(wanted(-30, Some(-127)));
        assert!(!wanted(-30, Some(-65)));
        assert!(!wanted(1, None)); // other characters moving
        assert!(!wanted(-23, None)); // chat
    }

    #[test]
    fn roster_and_versions() {
        let mut g = game();
        let mut o = Out::default();
        let mut ps = Persist::default();
        g.handle(-28, &[(-123i8) as u8, 21, 21, 21, 21, 9, 9, 9], &mut o, &mut ps);
        assert_eq!(g.srv_ver, Some([21, 21, 21, 21]));
        let mut w = Out::default();
        w.sub(-28, -126).byte(2);
        w.byte(1).utf("abc").utf("Ninja kiếm").byte(45).short(1).short(2).short(3).short(4);
        w.byte(0).utf("xyz").utf("").byte(200).short(-1).short(-1).short(-1).short(-1);
        w.end();
        g.handle(-28, &w.b[3..], &mut o, &mut ps);
        let r = g.roster.unwrap();
        assert_eq!(r.len(), 2);
        assert_eq!((r[0].name.as_str(), r[0].level, r[0].phai.as_str()), ("abc", 45, "Ninja kiếm"));
        assert_eq!(r[1].level, 200); // unsigned byte
        assert!(o.is_empty());
    }

    #[test]
    fn task_order_lifecycle() {
        let mut g = game();
        // Handlers past login need game data; build a minimal one from the Java cache if present.
        let base = Path::new(env!("CARGO_MANIFEST_DIR")).join("../../optimized-runtime/workers/worker-01/home/.nso-headless-rms");
        let rd = |n: &str| std::fs::read(base.join(n)).ok();
        let (Some(a), Some(b), Some(c), Some(e)) = (rd("vjdata.rs"), rd("vjmap.rs"), rd("vjskillnhanban.rs"), rd("vjitem.rs")) else {
            eprintln!("bỏ qua: không có cache RMS của Java");
            return;
        };
        g.data = Some(Arc::new(GameData::parse(&[a, b, c, e]).unwrap()));
        let mut o = Out::default();
        let mut ps = Persist::default();
        let mut w = Out::default();
        w.begin(96).byte(0).int(0).int(31).utf("NV").utf("mô tả").byte(200).byte(14).end();
        g.handle(96, &w.b[3..], &mut o, &mut ps);
        assert_eq!(g.task(0), Some(TaskOrder { task_id: 0, count: 0, max: 31, kill_id: 200, map_id: 14, uid: 1 }));
        assert!(g.sig & SIG_TASK != 0);
        // Progress.
        let mut w = Out::default();
        w.begin(97).byte(0).int(7).end();
        g.handle(97, &w.b[3..], &mut o, &mut ps);
        assert_eq!(g.task(0).unwrap().count, 7);
        assert!(g.task_progress);
        // Re-sent task replaces the old one instead of duplicating.
        let mut w = Out::default();
        w.begin(96).byte(0).int(9).int(31).utf("").utf("").byte(200).byte(14).end();
        g.handle(96, &w.b[3..], &mut o, &mut ps);
        assert_eq!(g.tasks.len(), 1);
        assert_eq!(g.task(0).unwrap().count, 9);
        // Removal.
        g.handle(98, &[0], &mut o, &mut ps);
        assert!(g.task(0).is_none());

        // What the server really sends when the last mob dies: progress = max, the
        // task is removed and the next one is added, all in one burst. A holder of the
        // old instance must still see max/max (it then walks back to turn it in).
        let mut w = Out::default();
        w.begin(96).byte(0).int(30).int(31).utf("").utf("").byte(41).byte(14).end();
        g.handle(96, &w.b[3..], &mut o, &mut ps);
        let held = g.task(0).unwrap();
        let mut w = Out::default();
        w.begin(97).byte(0).int(31).end();
        g.handle(97, &w.b[3..], &mut o, &mut ps);
        g.handle(98, &[0], &mut o, &mut ps);
        let mut w = Out::default();
        w.begin(96).byte(0).int(0).int(25).utf("").utf("").byte(50).byte(22).end();
        g.handle(96, &w.b[3..], &mut o, &mut ps);
        let old = g.task_by_uid(held.uid).unwrap();
        assert_eq!((old.count, old.max, old.map_id), (31, 31, 14));
        let cur = g.task(0).unwrap();
        assert_eq!((cur.count, cur.max, cur.map_id), (0, 25, 22));
        assert_ne!(cur.uid, held.uid);
        g.handle(98, &[0], &mut o, &mut ps);

        // Bag add / sale / remove.
        g.bag = vec![None; 4];
        let mut w = Out::default();
        w.begin(8).byte(2).short(351).bool(true).byte(0).bool(false).short(1).end(); // type 11 → has upgrade byte
        g.handle(8, &w.b[3..], &mut o, &mut ps);
        assert_eq!(g.bag_find(351), Some(2));
        assert_eq!(g.free_slots(), 3);
        // Using it equips to body slot 11 and frees the bag slot.
        let mut w = Out::default();
        w.begin(11).byte(2).byte(4).int(1000).int(500).short(0).short(0).end();
        g.handle(11, &w.b[3..], &mut o, &mut ps);
        assert_eq!(g.bag_find(351), None);
        assert_eq!(g.body_find(351), Some(11));
        assert_eq!((g.max_hp, g.max_mp), (1000, 500));

        // NPC menu never changes fieldGH (Npc.charID is always 0 in the Java client).
        g.npcs.push(Npc { status: 1, x: 100, y: 100, tpl: 25 });
        g.npc_focus = Some(0);
        let mut w = Out::default();
        w.begin(40).utf("Làm nhanh").utf("Khác").end();
        g.handle(40, &w.b[3..], &mut o, &mut ps);
        assert_eq!(g.gh, 1);
        assert_eq!(g.npc25_dyn, Some(2));
    }
}
