//! Immutable game data sent by the server at login (item / skill / map / data
//! blobs), parsed once per process and shared by every account through `Arc`.
//!
//! Source: `Controller.java` gameAA/gameAB/gameAC/gameAD(DataInputStream), lines 2924-3159.
//! Only fields the bot logic reads are kept; descriptions and art are dropped.

use crate::proto::{Eof, Rd, R};
use std::path::{Path, PathBuf};
use std::sync::Arc;

pub const K_DATA: usize = 0;
pub const K_MAP: usize = 1;
pub const K_SKILL: usize = 2;
pub const K_ITEM: usize = 3;
const NAMES: [&str; 4] = ["data", "map", "skill", "item"];

#[derive(Clone, Copy, Default)]
pub struct ItemT {
    pub typ: i8,
    pub gender: i8,
    pub level: i8,
    pub part: i16,
    pub up_to_up: bool,
    /// Description starts with "Vật phẩm sự kiện" (pickup filter, `Code.java:1255`).
    pub event: bool,
}

impl ItemT {
    pub fn is_body(&self) -> bool {
        (0..=15).contains(&self.typ)
    }
    pub fn is_mount(&self) -> bool {
        (29..=33).contains(&self.typ)
    }
    pub fn is_ngoc_kham(&self) -> bool {
        self.typ == 34
    }
}

pub struct SkillT {
    pub id: i8,
    pub name: String,
    pub max_point: i8,
    pub typ: i8,
    pub icon: i16,
    /// Skill ids by index (`SkillTemplate.skills[]`).
    pub skills: Vec<i16>,
}

#[allow(dead_code)]
#[derive(Clone, Copy)]
pub struct Skill {
    pub id: i16,
    /// Index into `GameData::skill_tpls` (template identity).
    pub tpl: u16,
    pub point: i8,
    pub level: i8,
    pub mana: i16,
    pub cool: i32,
    pub dx: i16,
    pub dy: i16,
    pub max_fight: i8,
}

pub struct Class {
    #[allow(dead_code)]
    pub name: String,
    pub tpls: Vec<u16>,
}

pub struct MobT {
    pub typ: i8,
    pub name: String,
    pub hp: i32,
}

#[derive(Clone, Copy)]
pub struct EffT {
    pub id: i8,
    pub typ: i8,
    pub icon: i16,
}

pub struct GameData {
    /// data, map, skill, item versions.
    pub ver: [i8; 4],
    pub items: Vec<ItemT>,
    pub classes: Vec<Class>,
    pub skill_tpls: Vec<SkillT>,
    skills: Vec<Option<Skill>>,
    pub mobs: Vec<MobT>,
    pub npc_tpl_count: usize,
    /// Static menus of every NPC template (`NpcTemplate.menu`): `[npc][row]` = caption, then the
    /// captions of its options. `Service.menu(0, npc, row, option)` picks from this list.
    pub npc_menus: Vec<Vec<Vec<String>>>,
    /// NPC template names (`NpcTemplate.name`), by template id.
    pub npc_names: Vec<String>,
    /// Item names, by template id (pickup lists on the web).
    pub item_names: Vec<String>,
    pub effs: Vec<EffT>,
    /// Effect template names, same order as `effs`.
    pub eff_names: Vec<String>,
    pub exps: Vec<i64>,
    /// `GameScr.tasks` / `mapTasks`: NPC and map of each main task, `[task][step + 1]`.
    pub tasks: Vec<Vec<i8>>,
    pub map_tasks: Vec<Vec<i8>>,
    /// Upgrade tables, in blob order: crystals, upClothe, upAdorn, upWeapon, coinUpCrystals,
    /// coinUpClothes, coinUpAdorns, coinUpWeapons, goldUps, maxPercents.
    pub up: [Vec<i32>; 10],
}

pub const UP_CLOTHE: usize = 1;
pub const UP_ADORN: usize = 2;
pub const UP_WEAPON: usize = 3;
pub const COIN_CLOTHE: usize = 5;
pub const COIN_ADORN: usize = 6;
pub const COIN_WEAPON: usize = 7;
pub const GOLD_UPS: usize = 8;

impl GameData {
    pub fn item(&self, id: i16) -> Option<&ItemT> {
        if id < 0 {
            return None;
        }
        self.items.get(id as usize)
    }
    /// `Skills.gameAA(short)`.
    pub fn skill(&self, id: i16) -> Option<&Skill> {
        if id < 0 {
            return None;
        }
        self.skills.get(id as usize).and_then(|s| s.as_ref())
    }
    /// `GameScr.gameAA(long, boolean)`: level from total exp.
    pub fn level_of(&self, mut exp: i64) -> i32 {
        let mut lv = 0;
        while lv < self.exps.len() && exp >= self.exps[lv] {
            exp -= self.exps[lv];
            lv += 1;
        }
        lv as i32
    }
    /// `GameScr.gameAB(int)`: total exp at the end of `level`.
    pub fn exp_sum(&self, level: i32) -> i64 {
        let mut s = 0i64;
        for i in 0..=level.max(-1) {
            if let Some(e) = self.exps.get(i as usize) {
                s += e;
            }
        }
        s
    }
    pub fn item_name(&self, id: i16) -> &str {
        self.item_names.get(id as usize).map(|s| s.as_str()).unwrap_or("?")
    }
    pub fn mob_name(&self, id: i32) -> &str {
        self.mobs.get(id as usize).map(|m| m.name.as_str()).unwrap_or("?")
    }

    fn empty() -> GameData {
        GameData {
            ver: [0; 4],
            items: Vec::new(),
            classes: Vec::new(),
            skill_tpls: Vec::new(),
            skills: Vec::new(),
            mobs: Vec::new(),
            npc_tpl_count: 0,
            npc_menus: Vec::new(),
            npc_names: Vec::new(),
            item_names: Vec::new(),
            effs: Vec::new(),
            eff_names: Vec::new(),
            exps: Vec::new(),
            tasks: Vec::new(),
            map_tasks: Vec::new(),
            up: Default::default(),
        }
    }

    pub fn parse(blobs: &[Vec<u8>; 4]) -> R<GameData> {
        let mut g = GameData::empty();
        g.parse_data(&blobs[K_DATA])?;
        g.parse_map(&blobs[K_MAP])?;
        g.parse_skill(&blobs[K_SKILL])?;
        g.parse_item(&blobs[K_ITEM])?;
        Ok(g)
    }

    /// `gameAA(DataInputStream)` 2924-2945.
    fn parse_item(&mut self, b: &[u8]) -> R<()> {
        let mut r = Rd::new(b);
        self.ver[K_ITEM] = r.i8()?;
        let nopt = r.u8()?;
        for _ in 0..nopt {
            r.skip_utf()?;
            r.i8()?;
        }
        let n = r.i16()?;
        self.items.reserve_exact(n.max(0) as usize);
        for _ in 0..n {
            let typ = r.i8()?;
            let gender = r.i8()?;
            let name = r.utf()?;
            let desc = r.utf_raw()?;
            let level = r.i8()?;
            r.i16()?; // iconID
            let part = r.i16()?;
            let up_to_up = r.bool()?;
            let event = desc.starts_with("Vật phẩm sự kiện".as_bytes())
                || desc.starts_with("Vật phẩm Sự kiện".as_bytes());
            self.items.push(ItemT { typ, gender, level, part, up_to_up, event });
            self.item_names.push(name);
        }
        Ok(())
    }

    /// `gameAB(DataInputStream)` 2947-3009.
    fn parse_skill(&mut self, b: &[u8]) -> R<()> {
        let mut r = Rd::new(b);
        self.ver[K_SKILL] = r.i8()?;
        let nopt = r.i8()?;
        for _ in 0..nopt {
            r.skip_utf()?;
        }
        let ncls = r.u8()?;
        for _ in 0..ncls {
            let name = r.utf()?;
            let nt = r.i8()?;
            let mut tpls = Vec::with_capacity(nt.max(0) as usize);
            for _ in 0..nt {
                let id = r.i8()?;
                let tname = r.utf()?;
                let max_point = r.i8()?;
                let typ = r.i8()?;
                let icon = r.i16()?;
                r.skip_utf()?; // description
                let ns = r.i8()?;
                let tidx = self.skill_tpls.len() as u16;
                let mut ids = Vec::with_capacity(ns.max(0) as usize);
                for _ in 0..ns {
                    let sid = r.i16()?;
                    let point = r.i8()?;
                    let level = r.i8()?;
                    let mana = r.i16()?;
                    let cool = r.i32()?;
                    let dx = r.i16()?;
                    let dy = r.i16()?;
                    let max_fight = r.i8()?;
                    let no = r.i8()?;
                    for _ in 0..no {
                        r.i16()?;
                        r.i8()?;
                    }
                    ids.push(sid);
                    if sid >= 0 {
                        let i = sid as usize;
                        if self.skills.len() <= i {
                            self.skills.resize(i + 1, None);
                        }
                        self.skills[i] = Some(Skill { id: sid, tpl: tidx, point, level, mana, cool, dx, dy, max_fight });
                    }
                }
                self.skill_tpls.push(SkillT { id, name: tname, max_point, typ, icon, skills: ids });
                tpls.push(tidx);
            }
            self.classes.push(Class { name, tpls });
        }
        Ok(())
    }

    /// `gameAC(DataInputStream)` 3011-3057.
    fn parse_map(&mut self, b: &[u8]) -> R<()> {
        let mut r = Rd::new(b);
        self.ver[K_MAP] = r.i8()?;
        let nmap = r.u8()?;
        for _ in 0..nmap {
            r.skip_utf()?;
        }
        let nnpc = r.i8()?;
        self.npc_tpl_count = nnpc.max(0) as usize;
        for _ in 0..nnpc {
            self.npc_names.push(r.utf()?);
            r.skip(6)?;
            let nm = r.i8()?;
            let mut menus = Vec::with_capacity(nm.max(0) as usize);
            for _ in 0..nm {
                let k = r.i8()?;
                let mut row = Vec::with_capacity(k.max(0) as usize);
                for _ in 0..k {
                    row.push(r.utf()?);
                }
                menus.push(row);
            }
            self.npc_menus.push(menus);
        }
        let nmob = r.i16()?;
        self.mobs.reserve_exact(nmob.max(0) as usize);
        for _ in 0..nmob {
            let typ = r.i8()?;
            let name = r.utf()?;
            let hp = r.i32()?;
            r.i8()?; // rangeMove
            r.i8()?; // speed
            self.mobs.push(MobT { typ, name, hp });
        }
        Ok(())
    }

    /// `gameAD(DataInputStream)` 3059-3159.
    fn parse_data(&mut self, b: &[u8]) -> R<()> {
        let mut r = Rd::new(b);
        self.ver[K_DATA] = r.i8()?;
        for _ in 0..5 {
            r.skip_blob()?; // nj_arrow, nj_effect, nj_image, nj_part, nj_skill
        }
        let nt = r.i8()?;
        for _ in 0..nt {
            let k = r.i8()?;
            let (mut a, mut b) = (Vec::new(), Vec::new());
            for _ in 0..k {
                a.push(r.i8()?);
                b.push(r.i8()?);
            }
            self.tasks.push(a);
            self.map_tasks.push(b);
        }
        let ne = r.u8()?;
        self.exps.reserve_exact(ne as usize);
        for _ in 0..ne {
            self.exps.push(r.i64()?);
        }
        for table in self.up.iter_mut() {
            let k = r.i8()?;
            for _ in 0..k {
                table.push(r.i32()?);
            }
        }
        let nf = r.i8()?;
        self.effs.reserve_exact(nf.max(0) as usize);
        for _ in 0..nf {
            let id = r.i8()?;
            let typ = r.i8()?;
            let name = r.utf()?;
            let icon = r.i16()?;
            self.effs.push(EffT { id, typ, icon });
            self.eff_names.push(name);
        }
        Ok(())
    }
}

/// Names straight from the newest cached blobs, for the web (no login needed):
/// item names by id and map names by id. Empty when nothing is cached yet.
pub fn cached_names(dir: &Path) -> (Vec<String>, Vec<String>) {
    let newest = |kind: usize| -> Option<Vec<u8>> {
        let mut best: Option<(std::time::SystemTime, PathBuf)> = None;
        for e in std::fs::read_dir(dir).ok()?.flatten() {
            let n = e.file_name().to_string_lossy().into_owned();
            if n.starts_with(&format!("{}-v", NAMES[kind])) && n.ends_with(".bin") {
                let t = e.metadata().and_then(|m| m.modified()).unwrap_or(std::time::UNIX_EPOCH);
                if best.as_ref().map(|b| t > b.0).unwrap_or(true) {
                    best = Some((t, e.path()));
                }
            }
        }
        std::fs::read(best?.1).ok()
    };
    let items = newest(K_ITEM)
        .and_then(|b| {
            let mut g = GameData::empty();
            g.parse_item(&b).ok()?;
            Some(g.item_names)
        })
        .unwrap_or_default();
    let maps = newest(K_MAP)
        .and_then(|b| {
            let mut r = Rd::new(&b);
            r.i8().ok()?;
            let n = r.u8().ok()?;
            let mut v = Vec::with_capacity(n as usize);
            for _ in 0..n {
                v.push(r.utf().ok()?);
            }
            Some(v)
        })
        .unwrap_or_default();
    (items, maps)
}

/// On-disk cache of the raw blobs, keyed by version: `<dir>/<kind>-v<ver>.bin`.
pub struct BlobCache {
    dir: PathBuf,
}

impl BlobCache {
    pub fn new(dir: &Path) -> Self {
        BlobCache { dir: dir.to_path_buf() }
    }
    fn path(&self, kind: usize, ver: i8) -> PathBuf {
        self.dir.join(format!("{}-v{}.bin", NAMES[kind], ver))
    }
    pub fn load(&self, kind: usize, ver: i8) -> Option<Vec<u8>> {
        let b = std::fs::read(self.path(kind, ver)).ok()?;
        // The first payload byte is the version the blob itself declares.
        if b.first().map(|v| *v as i8) == Some(ver) {
            Some(b)
        } else {
            None
        }
    }
    pub fn store(&self, kind: usize, ver: i8, blob: &[u8]) {
        let _ = std::fs::create_dir_all(&self.dir);
        let tmp = self.dir.join(format!("{}-v{}.tmp{}", NAMES[kind], ver, std::process::id()));
        if std::fs::write(&tmp, blob).is_ok() {
            let _ = std::fs::rename(&tmp, self.path(kind, ver));
        }
    }
}

/// Process-wide slot for the parsed data. The async mutex makes later accounts
/// wait for the first one to finish downloading instead of downloading again.
pub struct DataSlot {
    pub cur: tokio::sync::Mutex<Option<Arc<GameData>>>,
    pub cache: BlobCache,
}

pub fn kind_name(kind: usize) -> &'static str {
    NAMES[kind]
}

impl From<Eof> for std::io::Error {
    fn from(_: Eof) -> Self {
        std::io::Error::new(std::io::ErrorKind::InvalidData, "payload ngắn hơn dự kiến")
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    /// The server's own blobs cached by an earlier login of either Rust bot, else of the
    /// Java client: real payloads, used as fixtures when present.
    fn java_blobs() -> Option<[Vec<u8>; 4]> {
        crate::fake::load_blobs(&Path::new(env!("CARGO_MANIFEST_DIR")).join("../../.."))
    }

    #[test]
    fn parses_java_cached_blobs() {
        let Some(b) = java_blobs() else {
            eprintln!("bỏ qua: chưa có dữ liệu game");
            return;
        };
        let g = GameData::parse(&b).expect("parse");
        assert_eq!(g.ver, [b[0][0] as i8, b[1][0] as i8, b[2][0] as i8, b[3][0] as i8]);
        assert!(g.items.len() > 500, "items {}", g.items.len());
        assert!(g.mobs.len() > 100);
        assert!(g.exps.len() > 100);
        assert!(g.effs.len() > 10);
        // Main tasks 0..23 and the tables the task-12 upgrades need.
        assert!(g.tasks.len() > 23 && g.map_tasks.len() == g.tasks.len());
        for k in [UP_CLOTHE, UP_ADORN, UP_WEAPON, COIN_CLOTHE, COIN_ADORN, COIN_WEAPON, GOLD_UPS] {
            assert!(!g.up[k].is_empty(), "bảng nâng cấp {}", k);
        }
        // From the Java sample log: character level 45 used "Chiêu X Zangeki" skillId=5.
        let kiem = g.classes.iter().find(|c| c.name == "Ninja kiếm").expect("class");
        let t = &g.skill_tpls[kiem.tpls[4] as usize];
        assert_eq!(t.id, 5);
        assert_eq!(t.name, "Chiêu X Zangeki");
        // Noel hats 351/352 are type 11 masks with opposite genders.
        let (m, f) = (g.item(351).unwrap(), g.item(352).unwrap());
        assert_eq!(m.typ, 11);
        assert_ne!(m.gender, f.gender);
        // Level-40 food exists.
        assert!(g.items.iter().any(|i| i.typ == 18 && i.level == 40));
        // Mob from the sample status line.
        assert!(g.mobs.iter().any(|m| m.name == "Dơi lửa"));
        // Level computation is consistent with the cumulative table.
        // exps[0] is 0 in the server table, so zero exp is already level 1 (as in Java).
        assert_eq!(g.level_of(0), if g.exps[0] == 0 { 1 } else { 0 });
        assert_eq!(g.level_of(g.exp_sum(9)), 10);
        assert_eq!(g.level_of(g.exp_sum(9) - 1), 9);
    }

    #[test]
    fn truncated_blob_is_an_error_not_a_panic() {
        let Some(mut b) = java_blobs() else { return };
        let n = b[3].len();
        b[3].truncate(n / 2);
        assert!(GameData::parse(&b).is_err());
    }
}
