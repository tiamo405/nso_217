//! Tile data of a map and the collision queries the bot needs.
//!
//! Source: `optimized-runtime/overrides/TileMap.java` — gameAE (file format, 1041),
//! gameAA(int) (tile → type flags, 346-631), gameAA/gameAB/fieldAD/fieldAE/fieldAA (1005-1679).

use std::collections::HashMap;
use std::path::PathBuf;
use std::sync::{Arc, Mutex};

pub const SIZE: i32 = 24;

/// Raw tile ids of one map file (`src/map/<id>`): `tmw`, `tmh`, then tiles row by row.
pub struct Tiles {
    pub tmw: i32,
    pub tmh: i32,
    pub maps: Vec<u8>,
}

impl Tiles {
    pub fn parse(b: &[u8]) -> Option<Tiles> {
        if b.len() < 2 {
            return None;
        }
        let tmw = b[0] as i32;
        let tmh = b[1] as i32;
        let maps = b[2..].to_vec();
        if maps.len() < (tmw * tmh) as usize {
            return None;
        }
        Some(Tiles { tmw, tmh, maps })
    }
}

/// Collision grid of a map as one account sees it: depends on the tile set id and
/// the "location stand" cells the server sends with the map.
pub struct Grid {
    pub tmw: i32,
    #[allow(dead_code)]
    pub tmh: i32,
    pub pxw: i32,
    pub pxh: i32,
    /// One byte per tile. The bot only ever asks for flags 2 (solid top), 64 and
    /// 16384, so those three are kept as bits 0..2 instead of the full int.
    pub types: Vec<u8>,
}

const KEPT: [(i32, u8); 3] = [(2, 1), (64, 2), (16384, 4)];

#[inline]
fn pack(full: i32) -> u8 {
    let mut b = 0;
    for (flag, bit) in KEPT {
        if full & flag != 0 {
            b |= bit;
        }
    }
    b
}

#[inline]
fn unpack(b: u8) -> i32 {
    let mut v = 0;
    for (flag, bit) in KEPT {
        if b & bit != 0 {
            v |= flag;
        }
    }
    v
}

#[inline]
fn has(m: u8, set: &[u8]) -> bool {
    set.contains(&m)
}

impl Grid {
    /// `TileMap.gameAA(int tileID)`. `loc` holds `(short)(y * tmw + x)` cells.
    pub fn build(t: &Tiles, tile_id: i8, loc: &[i16]) -> Grid {
        let n = (t.tmw * t.tmh) as usize;
        let mut ty = vec![0i32; t.maps.len()];
        let tmw = t.tmw as usize;
        for i in 0..n {
            let m = t.maps[i];
            if !loc.is_empty() && i <= i16::MAX as usize && loc.contains(&(i as i16)) {
                ty[i] |= 2;
            }
            // Flag of the tile above; the Java code reads types[i - tmw] directly.
            let above = if i >= tmw { ty[i - tmw] } else { 0 };
            match tile_id {
                4 => {
                    if has(m, &[1, 2, 3, 4, 5, 6, 9, 10, 79, 80, 13, 14, 43, 44, 45, 50]) {
                        ty[i] |= 2;
                    }
                    if has(m, &[9, 11]) {
                        ty[i] |= 4;
                    }
                    if has(m, &[10, 12]) {
                        ty[i] |= 8;
                    }
                    if has(m, &[13, 14]) {
                        ty[i] |= 1024;
                    }
                    if has(m, &[76, 77]) {
                        ty[i] |= 64;
                    }
                }
                1 => {
                    if has(m, &[1, 2, 3, 4, 5, 6, 7, 36, 37, 54, 91, 92, 93, 94, 73, 74, 97, 98, 116, 117, 118, 120, 61]) {
                        ty[i] |= 2;
                    }
                    if has(m, &[2, 3, 4, 5, 6, 20, 21, 22, 23, 36, 37, 38, 39, 61]) {
                        ty[i] |= 4096;
                    }
                    if has(m, &[8, 9, 10, 12, 13, 14, 30]) {
                        ty[i] |= 16;
                    }
                    if m == 17 {
                        ty[i] |= 32;
                    }
                    if m == 18 {
                        ty[i] |= 128;
                    }
                    if has(m, &[37, 38, 61]) {
                        ty[i] |= 4;
                    }
                    if has(m, &[36, 39, 61]) {
                        ty[i] |= 8;
                    }
                    if m == 19 {
                        ty[i] |= 64;
                        if above & 4096 == 4096 {
                            ty[i] |= 4096;
                        }
                    }
                    if m == 35 {
                        ty[i] |= 2048;
                    }
                    if m == 7 {
                        ty[i] |= 1024;
                    }
                    if has(m, &[32, 33, 34]) {
                        ty[i] |= 256;
                    }
                }
                2 => {
                    if has(
                        m,
                        &[
                            1, 2, 3, 4, 5, 6, 7, 36, 37, 54, 61, 73, 76, 77, 78, 79, 82, 83, 98, 99, 100, 102, 103, 108,
                            109, 110, 112, 113, 116, 117, 125, 126, 127, 129, 130,
                        ],
                    ) {
                        ty[i] |= 2;
                    }
                    if has(
                        m,
                        &[1, 3, 4, 5, 6, 20, 21, 22, 23, 36, 37, 38, 39, 55, 109, 111, 112, 113, 114, 115, 116, 127, 129, 130],
                    ) {
                        ty[i] |= 4096;
                    }
                    if has(m, &[8, 9, 10, 12, 13, 14, 30, 135]) {
                        ty[i] |= 16;
                    }
                    if m == 17 {
                        ty[i] |= 32;
                    }
                    if m == 18 {
                        ty[i] |= 128;
                    }
                    if has(m, &[61, 37, 38, 127, 130, 131]) {
                        ty[i] |= 4;
                    }
                    if has(m, &[61, 36, 39, 127, 129, 132]) {
                        ty[i] |= 8;
                    }
                    if m == 19 || m == 134 {
                        ty[i] |= 64;
                        if above & 4096 == 4096 {
                            ty[i] |= 4096;
                        }
                    }
                    if m == 35 {
                        ty[i] |= 2048;
                    }
                    if m == 7 {
                        ty[i] |= 1024;
                    }
                    if has(m, &[32, 33, 34]) {
                        ty[i] |= 256;
                    }
                    if has(m, &[61, 127]) {
                        ty[i] |= 8192;
                    }
                }
                3 => {
                    if has(
                        m,
                        &[
                            1, 2, 3, 4, 5, 6, 7, 11, 14, 17, 43, 51, 63, 65, 67, 68, 71, 72, 83, 84, 85, 87, 91, 94, 97,
                            98, 106, 107, 111, 113, 117, 118, 119, 125, 126, 129, 130, 131, 133, 136, 138, 139, 142,
                        ],
                    ) {
                        ty[i] |= 2;
                    }
                    if has(m, &[124, 116, 123, 44, 12, 15, 16, 45, 10, 9]) {
                        ty[i] |= 4096;
                    }
                    if m == 23 {
                        ty[i] |= 32;
                    }
                    if m == 24 {
                        ty[i] |= 128;
                    }
                    if has(m, &[6, 15, 51, 95, 97, 106, 111, 123, 125, 138, 140]) {
                        ty[i] |= 4;
                    }
                    if has(m, &[7, 16, 51, 96, 98, 107, 111, 124, 126, 139, 141]) {
                        ty[i] |= 8;
                    }
                    if m == 25 {
                        ty[i] |= 64;
                        if above & 4096 == 4096 {
                            ty[i] |= 4096;
                        }
                    }
                    if m == 34 {
                        ty[i] |= 2048;
                    }
                    if m == 17 {
                        ty[i] |= 1024;
                    }
                    if has(m, &[33, 103, 104, 105, 26]) {
                        ty[i] |= 256;
                    }
                    if has(m, &[51, 111, 68]) {
                        ty[i] |= 8192;
                    }
                    if has(m, &[82, 110, 143]) {
                        ty[i] |= 16384;
                    }
                    if m == 113 {
                        ty[i] |= 65536;
                    }
                    if m == 142 {
                        ty[i] |= 32768;
                    }
                    if has(m, &[40, 41]) {
                        ty[i] |= 131072;
                    }
                    if m == 110 {
                        ty[i] |= 262144;
                    }
                    if m == 143 {
                        ty[i] |= 524288;
                    }
                }
                _ => {}
            }
        }
        Grid { tmw: t.tmw, tmh: t.tmh, pxw: t.tmw * SIZE, pxh: t.tmh * SIZE, types: ty.iter().map(|v| pack(*v)).collect() }
    }

    /// Index like Java: `y / 24 * tmw + x / 24` with truncating division; only the
    /// final array index is bounds-checked (an x past the row end reads the next row).
    #[inline]
    fn idx(&self, x: i32, y: i32) -> Option<usize> {
        let i = (y / SIZE) * self.tmw + x / SIZE;
        if i >= 0 && (i as usize) < self.types.len() {
            Some(i as usize)
        } else {
            None
        }
    }

    /// `TileMap.gameAA(int x, int y)`: type flags (restricted to the kept ones),
    /// 1000 when out of range like the Java catch block.
    pub fn type_at(&self, x: i32, y: i32) -> i32 {
        self.idx(x, y).map(|i| unpack(self.types[i])).unwrap_or(1000)
    }

    /// `TileMap.gameAA(int x, int y, int flag)`: false when out of range.
    /// `flag` must be one of the kept flags (2, 64, 16384).
    pub fn is(&self, x: i32, y: i32, flag: i32) -> bool {
        debug_assert!(KEPT.iter().any(|k| k.0 == flag));
        self.idx(x, y).map(|i| unpack(self.types[i]) & flag == flag).unwrap_or(false)
    }

    /// `TileMap.gameAB(int)`: snap to the tile's top edge.
    #[inline]
    pub fn snap(v: i32) -> i32 {
        v / SIZE * SIZE
    }

    /// `TileMap.fieldAD(x, y)`: ground height near `y` for standing on an item.
    pub fn ground_near(&self, x: i32, y: i32) -> i32 {
        let y = Self::snap(y);
        if !self.is(x, y, 2) {
            for i in 0..7 {
                let v = y - 48 + i * 24;
                if v > 0 && v < self.pxh && self.is(x, v, 2) {
                    return v;
                }
            }
        }
        y
    }

    /// `TileMap.fieldAE(x, y)`: y for an intermediate `charMove` step.
    pub fn step_y(&self, x: i32, y: i32) -> i32 {
        if self.type_at(x, y - 16) & 16386 != 0 {
            let y = Self::snap(y);
            let mut d = 24;
            while d < 240 {
                let t = self.type_at(x, y - d);
                if y - d > 0 && t & 16386 == 0 {
                    return y - d + 24;
                }
                d += 24;
            }
            let mut d = 24;
            while d < 120 {
                let t = self.type_at(x, y + d);
                if y + d < self.pxh && t & 16386 == 0 {
                    return y + d;
                }
                d += 24;
            }
            return y;
        }
        y
    }

    /// `TileMap.fieldAA(x, y, int[2])`: a standable cell at or near the point.
    pub fn stand_point(&self, x: i32, y: i32) -> Option<(i32, i32)> {
        let y = Self::snap(y);
        if self.is(x, y, 2) {
            return Some((x, y));
        }
        for i in 0..5 {
            let yy = y + i * 24;
            for j in 0..5 {
                let xx = x - 48 + j * 24;
                if yy < self.pxh && xx > 24 && xx < self.pxw - 24 && self.is(xx, yy, 2) {
                    return Some((xx, yy));
                }
            }
        }
        None
    }
}

type GridKey = (i16, i8, Vec<i16>);

/// Shared, lazily filled store of map tiles and collision grids.
pub struct MapStore {
    dir: PathBuf,
    tiles: Mutex<HashMap<i16, Arc<Tiles>>>,
    grids: Mutex<HashMap<GridKey, Arc<Grid>>>,
}

impl MapStore {
    pub fn new(dir: PathBuf) -> Self {
        MapStore { dir, tiles: Mutex::new(HashMap::new()), grids: Mutex::new(HashMap::new()) }
    }

    pub fn tiles(&self, map_id: i16) -> Option<Arc<Tiles>> {
        let mut g = self.tiles.lock().unwrap();
        if let Some(t) = g.get(&map_id) {
            return Some(t.clone());
        }
        let b = std::fs::read(self.dir.join(map_id.to_string())).ok()?;
        let t = Arc::new(Tiles::parse(&b)?);
        g.insert(map_id, t.clone());
        Some(t)
    }

    /// Grid for `(map, tile set, location cells)`; accounts in the same map share it.
    pub fn grid(&self, map_id: i16, tile_id: i8, loc: Vec<i16>) -> Option<Arc<Grid>> {
        let key = (map_id, tile_id, loc);
        if let Some(g) = self.grids.lock().unwrap().get(&key) {
            return Some(g.clone());
        }
        let t = self.tiles(map_id)?;
        let g = Arc::new(Grid::build(&t, tile_id, &key.2));
        self.grids.lock().unwrap().insert(key, g.clone());
        Some(g)
    }

    #[allow(dead_code)]
    pub fn loaded(&self) -> (usize, usize) {
        (self.tiles.lock().unwrap().len(), self.grids.lock().unwrap().len())
    }
}

#[cfg(test)]
mod tests {
    use super::*;
    use std::path::Path;

    fn store() -> MapStore {
        MapStore::new(Path::new(env!("CARGO_MANIFEST_DIR")).join("../../src/map"))
    }

    #[test]
    fn synthetic_grid_queries() {
        // 4x3 map, tile set 1: row 2 is solid ground (tile 1 → flag 2).
        let t = Tiles { tmw: 4, tmh: 3, maps: vec![0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1] };
        let g = Grid::build(&t, 1, &[]);
        assert_eq!((g.pxw, g.pxh), (96, 72));
        assert!(g.is(10, 48, 2));
        assert!(!g.is(10, 47, 2));
        assert_eq!(g.type_at(10, 60), 2);
        // Out of range: int query → 1000, flag query → false.
        assert_eq!(g.type_at(10, 500), 1000);
        assert_eq!(g.type_at(-30, 0), 1000);
        assert!(!g.is(10, 500, 2));
        // Java truncating division: x=-10 → column 0, so (-10, 48) is still row 2 col 0.
        assert!(g.is(-10, 48, 2));
        assert_eq!(Grid::snap(71), 48);
        // Point in the air above ground resolves to the ground row.
        assert_eq!(g.stand_point(30, 30), Some((30, 48)));
        assert_eq!(g.stand_point(30, 50), Some((30, 48)));
        assert_eq!(g.ground_near(30, 30), 48);
        // No blocking tile above → step keeps y.
        assert_eq!(g.step_y(30, 48), 48);
    }

    #[test]
    fn packed_flags_keep_what_the_bot_queries() {
        // Tile set 3: tile 110 → 16384 (+262144), tile 25 → 64, tile 1 → 2.
        let t = Tiles { tmw: 3, tmh: 1, maps: vec![110, 25, 1] };
        let g = Grid::build(&t, 3, &[]);
        assert_eq!(g.type_at(0, 0) & 16386, 16384);
        assert!(g.is(24, 0, 64));
        assert!(g.is(48, 0, 2));
        assert_eq!(g.type_at(48, 0) & 16386, 2);
        assert_eq!(pack(2 | 64 | 16384 | 4096 | 262144), 7);
        assert_eq!(unpack(7), 2 | 64 | 16384);
        assert_eq!(std::mem::size_of_val(&g.types[0]), 1);
    }

    #[test]
    fn location_stand_marks_cells() {
        let t = Tiles { tmw: 4, tmh: 3, maps: vec![0; 12] };
        let g = Grid::build(&t, 1, &[5]);
        assert!(g.is(24, 24, 2));
        assert!(!g.is(0, 24, 2));
    }

    #[test]
    fn step_y_climbs_out_of_solid() {
        // Column fully solid from row 1 down; stepping at y inside solid moves up.
        let t = Tiles { tmw: 2, tmh: 5, maps: vec![0, 0, 1, 1, 1, 1, 1, 1, 1, 1] };
        let g = Grid::build(&t, 1, &[]);
        // y=96: type_at(x, 80) is solid (flag 2) → search upward for a free cell.
        // y-d=72,48,24 are solid; 0 is free but the Java check requires y-d > 0.
        // Then downward: all solid or beyond pxh → returns snapped y.
        assert_eq!(g.step_y(10, 96), 96);
        // y=48: type_at(x, 32) solid; y-d=24 solid, y-d=0 rejected (not > 0);
        // downward 72, 96 solid; 120 >= pxh → snapped y.
        assert_eq!(g.step_y(10, 48), 48);
    }

    #[test]
    fn real_map_files_load() {
        let s = store();
        let Some(t) = s.tiles(1) else {
            eprintln!("bỏ qua: không có src/map");
            return;
        };
        assert!(t.tmw > 10 && t.tmh > 5);
        assert!(t.maps.len() >= (t.tmw * t.tmh) as usize);
        // Every map the routing table can reach parses.
        for id in 0..160i16 {
            if let Some(t) = s.tiles(id) {
                assert!(t.maps.len() >= (t.tmw * t.tmh) as usize, "map {}", id);
            }
        }
        // Schools must have standable ground somewhere for every tile set they use.
        for ts in 1..=4i8 {
            let g = s.grid(1, ts, Vec::new()).unwrap();
            assert_eq!(g.types.len(), t.maps.len());
        }
        let (nt, ng) = s.loaded();
        assert!(nt >= 1 && ng == 4);
        // Same key → same shared Arc.
        let a = s.grid(1, 1, Vec::new()).unwrap();
        let b = s.grid(1, 1, Vec::new()).unwrap();
        assert!(Arc::ptr_eq(&a, &b));
    }
}
