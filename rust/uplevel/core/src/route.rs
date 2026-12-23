//! Map adjacency table and the route search of `TileMap.fieldAK`
//! (`optimized-runtime/overrides/TileMap.java:62-234` and `1288-1409`).

/// `TileMap.fieldBZ`: neighbours of each map. The position of a neighbour is the
/// waypoint index used to walk there (for edges that are not NPC teleports).
pub static BZ: [&[i16]; 160] = [
    &[27],
    &[2, 3, 27, 72, 91, 94, 105, 114, 125, 157, 139, 113, 80],
    &[6, 1],
    &[1, 4],
    &[3, 5],
    &[7, 4],
    &[7, 2, 20, 21],
    &[6, 5, 8],
    &[7, 9],
    &[8, 10],
    &[9, 11, 17, 22, 32, 38, 43, 48, 139],
    &[12, 10],
    &[11, 57],
    &[57, 14],
    &[13, 15],
    &[14, 16],
    &[15, 17],
    &[16, 18, 10, 22, 32, 38, 43, 48, 139],
    &[17, 19],
    &[18, 58],
    &[6],
    &[22, 6],
    &[23, 21, 10, 17, 32, 38, 43, 48, 139],
    &[22, 69, 25],
    &[59, 36],
    &[23, 26],
    &[27, 25],
    &[26, 28, 1, 72, 91, 94, 105, 114, 125, 157, 139, 113, 80],
    &[27, 60],
    &[60, 30],
    &[29, 31],
    &[32, 30],
    &[31, 61, 10, 17, 22, 38, 43, 48, 139],
    &[61, 34],
    &[35, 33],
    &[34, 66],
    &[37, 24],
    &[36],
    &[67, 68, 10, 17, 22, 32, 43, 48, 139],
    &[72, 46, 40],
    &[39, 65, 41],
    &[42, 40, 43],
    &[62, 41],
    &[41, 44, 10, 17, 22, 32, 38, 48, 139],
    &[43, 45],
    &[44, 53],
    &[63, 39, 47],
    &[46, 48],
    &[47, 50, 10, 17, 22, 32, 38, 43, 139],
    &[50, 51],
    &[48, 49],
    &[52, 49],
    &[51, 64],
    &[54, 45],
    &[55, 53],
    &[54],
    &[72],
    &[12, 13],
    &[19],
    &[68, 24],
    &[28, 29],
    &[33, 32],
    &[42],
    &[46],
    &[52],
    &[40],
    &[67, 35],
    &[66, 38],
    &[59, 38],
    &[70, 23],
    &[69, 71],
    &[72, 70],
    &[71, 39, 1, 27, 91, 94, 105, 114, 125, 157, 139, 113, 80],
    &[1],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[81, 82, 83],
    &[80, 84],
    &[80, 85],
    &[80, 86],
    &[81, 87],
    &[82, 88],
    &[83, 89],
    &[84, 90],
    &[85, 90],
    &[86, 90],
    &[],
    &[92],
    &[91, 93],
    &[92],
    &[95],
    &[94, 96],
    &[95, 97],
    &[96],
    &[99],
    &[98, 101, 100, 102],
    &[99, 103],
    &[99, 103],
    &[99, 103],
    &[101, 102, 104, 100],
    &[103],
    &[107, 106, 108],
    &[105, 109],
    &[105, 109],
    &[105, 109],
    &[106, 107, 108],
    &[],
    &[],
    &[113],
    &[112],
    &[115],
    &[114, 116],
    &[115],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[126],
    &[125, 127],
    &[126, 128],
    &[127],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[138],
    &[138],
    &[138],
    &[138],
    &[134, 135, 136, 137],
    &[140],
    &[139, 141],
    &[140, 142],
    &[141, 143],
    &[142, 144],
    &[143, 145],
    &[144, 146],
    &[145, 147],
    &[146, 148],
    &[147],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[],
    &[158, 159],
    &[157, 159],
    &[158, 157],
];

pub fn is_lang(m: i32) -> bool {
    matches!(m, 10 | 17 | 22 | 32 | 38 | 43 | 48 | 138)
}
pub fn is_lang_co(m: i32) -> bool {
    (134..=138).contains(&m)
}
pub fn is_truong(m: i32) -> bool {
    matches!(m, 1 | 27 | 72)
}
pub fn is_hang(m: i32) -> bool {
    matches!(m, 91..=97 | 105..=109 | 114..=116 | 125..=128 | 157..=159)
}

/// School of a class: `classId <= 2` → 1, `<= 4` → 27, otherwise 72.
pub fn school_of(class_id: i32) -> i32 {
    if class_id <= 2 {
        1
    } else if class_id <= 4 {
        27
    } else {
        72
    }
}

/// Inputs of the search that live in per-character state.
#[derive(Clone, Copy, Debug)]
pub struct RouteCtx {
    pub is_human: bool,
    /// Main-story progress (`Char.ctaskId`).
    pub ctask_id: i32,
    /// Map of the daily task (`TaskOrder` id 0), if any.
    pub task_map: Option<i32>,
    /// `GameScr.fieldGH`: number of server menu entries before NPC 25's static menu.
    pub gh: i32,
    /// `GameScr.fieldGI`.
    pub gi: bool,
}

/// One hop of a route.
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub enum Hop {
    /// Walk into waypoint `idx` of map `from`.
    Walk { from: i32, idx: usize },
    /// Teleport through an NPC menu (`GameScr.fieldAB(npc, menu, action)`).
    Npc { npc: i32, menu: i32, action: i32 },
    /// Maps 0/56/73: talk to the first NPC of the map.
    FirstNpc,
    /// Needs a "cổ lệnh" item (map 138): not supported by the NVHN flow.
    Token,
    /// Target is not adjacent in the table (`Không thể chuyển map!`).
    Broken,
}

const MIN: i32 = i32::MIN;

/// Dijkstra with unit weights exactly as the Java loop does it (lowest index wins
/// ties, first relaxation wins). Returns the raw encoded list, start first: every
/// element but the last is `from | flags`, the last is the target id.
#[cfg(test)]
pub fn find_raw(cur: i32, target: i32, c: &RouteCtx) -> Option<Vec<i32>> {
    find_raw_avoiding(cur, target, c, &[])
}

/// `find_raw` minus the walking edges `(from, to)` in `blocked`. Not in the Java
/// client: its gate table is hard-coded, and a server whose main-story gates differ
/// refuses a waypoint the table allows (seen live: 66 → 67 at ctaskId 29). The caller
/// records such an edge when the server says so, and the search goes around it.
pub fn find_raw_avoiding(cur: i32, target: i32, c: &RouteCtx, blocked: &[(i32, i32)]) -> Option<Vec<i32>> {
    let n = BZ.len() as i32;
    if !(cur >= 0 && cur < n && target >= 0 && target < n && !BZ[cur as usize].is_empty()) {
        return None;
    }
    let mut open = [true; 160];
    let mut dist = [-1i32; 160];
    let mut prev = [-1i16; 160];
    dist[cur as usize] = 0;
    let task = c.task_map.filter(|m| *m >= 0 && *m < n);

    while open[target as usize] {
        let mut best = -1i32;
        let mut node = -1i32;
        for i in 0..160usize {
            if open[i] && dist[i] != -1 && (dist[i] < best || best == -1) {
                best = dist[i];
                node = i as i32;
            }
        }
        if node == -1 {
            return None;
        }
        let u = node as usize;
        open[u] = false;
        let school = is_truong(node);
        for &v in BZ[u] {
            let vi = v as usize;
            if !open[vi] {
                continue;
            }
            let v = v as i32;
            let mut ok = !blocked.contains(&(node, v));
            if ok && c.is_human {
                let t = c.ctask_id;
                if (is_truong(v) && t < 6)
                    || (matches!(v, 10 | 32 | 48) && t < 17)
                    || (v == 48 && t < 18)
                    || (v == 38 && t < 28)
                    || (v == 43 && t < 33)
                    || (v == 17 && t < 38)
                    || (v == 7 && t < 15)
                {
                    ok = false;
                }
            }
            if ok && (!school || !is_truong(v) || c.ctask_id >= 9) && (dist[vi] == -1 || dist[vi] > dist[u] + 1) {
                dist[vi] = dist[u] + 1;
                prev[vi] = node as i16;
            }
        }
        if school {
            if let Some(tm) = task {
                let ti = tm as usize;
                if open[ti] && (dist[ti] == -1 || dist[ti] > dist[u] + 1) {
                    dist[ti] = dist[u] + 1;
                    prev[ti] = node as i16;
                }
            }
            let v = if c.gi { 98usize } else { 104usize };
            if dist[v] == -1 || dist[v] > dist[u] + 1 {
                dist[v] = dist[u] + 1;
                prev[v] = node as i16;
            }
        }
    }

    let mut rev = vec![target];
    let mut m = target;
    while m != cur {
        let p = prev[m as usize] as i32;
        let mut e = p;
        if is_lang(p) {
            if is_lang(m) && m != 138 && m != 162 {
                let k = match m {
                    17 => 2,
                    22 => 3,
                    32 => 4,
                    38 => 5,
                    43 => 6,
                    48 => 7,
                    _ => 1,
                };
                e = p | MIN | 0x0700_0000 | ((k << 20) & 0x00F0_0000);
            } else if m == 139 {
                e = p | MIN | 0x0500_0000 | 0x0020_0000;
            }
        } else if is_truong(p) {
            if is_truong(m) {
                let k = match m {
                    27 => 1,
                    72 => 2,
                    _ => 0,
                };
                e = p | MIN | 0x0800_0000 | ((k << 20) & 0x00F0_0000);
            } else if task == Some(m) {
                e = p | MIN | 0x1900_0000 | ((c.gh << 20) & 0x00F0_0000) | 0x0003_0000;
            } else {
                e = match m {
                    80 => p | MIN | 0x0010_0000 | 0x0001_0000,
                    91 => p | MIN | 0x0020_0000 | 0x0001_0000,
                    94 => p | MIN | 0x0020_0000 | 0x0002_0000,
                    98 => p | MIN | 0x1900_0000 | (((c.gh + 2) << 20) & 0x00F0_0000),
                    104 => p | MIN | 0x1900_0000 | (((c.gh + 2) << 20) & 0x00F0_0000) | 0x0001_0000,
                    105 => p | MIN | 0x0020_0000 | 0x0003_0000,
                    113 => p | MIN | 0x1900_0000 | (((c.gh + 3) << 20) & 0x00F0_0000),
                    114 => p | MIN | 0x0020_0000 | 0x0004_0000,
                    125 => p | MIN | 0x0020_0000 | 0x0005_0000,
                    139 => p | MIN | 0x0500_0000 | 0x0020_0000,
                    157 => p | MIN | 0x0020_0000 | 0x0006_0000,
                    _ => p,
                };
            }
        }
        rev.push(e);
        m = p;
    }
    rev.reverse();
    Some(rev)
}

/// Decode hop `i` (1-based like the Java loop: from `raw[i-1]` to `raw[i]`).
pub fn hop(raw: &[i32], i: usize) -> (Hop, i32) {
    let from = raw[i - 1];
    let to = raw[i] & 0xFFFF;
    let h = if from < 0 {
        Hop::Npc { npc: (from >> 24) & 127, menu: (from >> 20) & 15, action: (from >> 16) & 15 }
    } else if !(134..=138).contains(&from) && to == 138 {
        Hop::Token
    } else if from != 0 && from != 56 && from != 73 {
        match BZ[from as usize].iter().position(|&m| m as i32 == to) {
            Some(idx) => Hop::Walk { from, idx },
            None => Hop::Broken,
        }
    } else {
        Hop::FirstNpc
    };
    (h, to)
}

#[cfg(test)]
mod tests {
    use super::*;

    fn ctx(ctask: i32, task_map: Option<i32>) -> RouteCtx {
        RouteCtx { is_human: true, ctask_id: ctask, task_map, gh: 1, gi: true }
    }

    fn maps(raw: &[i32]) -> Vec<i32> {
        raw.iter().map(|v| v & 0xFFFF).collect()
    }

    #[test]
    fn table_is_symmetric_enough_and_in_range() {
        for (i, row) in BZ.iter().enumerate() {
            for &m in row.iter() {
                assert!((m as usize) < BZ.len(), "map {} → {}", i, m);
            }
        }
        assert_eq!(BZ[1], &[2, 3, 27, 72, 91, 94, 105, 114, 125, 157, 139, 113, 80]);
        assert_eq!(BZ[159], &[158, 157]);
    }

    #[test]
    fn walk_route_hand_computed() {
        // 15 → 14 → 13: walking edges only.
        let c = ctx(40, None);
        let r = find_raw(15, 13, &c).unwrap();
        assert_eq!(maps(&r), vec![15, 14, 13]);
        assert_eq!(hop(&r, 1), (Hop::Walk { from: 15, idx: 0 }, 14));
        assert_eq!(hop(&r, 2), (Hop::Walk { from: 14, idx: 0 }, 13));
        // 11 → 10 is the second waypoint of map 11.
        let r = find_raw(12, 10, &c).unwrap();
        assert_eq!(maps(&r), vec![12, 11, 10]);
        assert_eq!(hop(&r, 2), (Hop::Walk { from: 11, idx: 1 }, 10));
    }

    #[test]
    fn village_teleport_and_school_teleport() {
        let c = ctx(40, None);
        // 15 → 10: walk to village 17, then the village NPC (7), menu 1 = map 10.
        let r = find_raw(15, 10, &c).unwrap();
        assert_eq!(maps(&r), vec![15, 16, 17, 10]);
        assert_eq!(hop(&r, 3), (Hop::Npc { npc: 7, menu: 1, action: 0 }, 10));

        // 15 → Okaza (72), the trip in the Java sample log. Two 7-hop candidates
        // exist (…17→43→41→40→39→72 and …17→48→47→46→39→72); the Java loop
        // settles map 40 before 46 (lowest index first), so 39 is reached from 40.
        let r = find_raw(15, 72, &c).unwrap();
        assert_eq!(maps(&r), vec![15, 16, 17, 43, 41, 40, 39, 72]);
        assert_eq!(hop(&r, 3), (Hop::Npc { npc: 7, menu: 6, action: 0 }, 43));
        assert_eq!(hop(&r, 4), (Hop::Walk { from: 43, idx: 0 }, 41));
        assert_eq!(hop(&r, 7), (Hop::Walk { from: 39, idx: 0 }, 72));

        // School to school needs ctaskId >= 9 and uses NPC 8 with menu 0/1/2.
        let r = find_raw(72, 1, &c).unwrap();
        assert_eq!(maps(&r), vec![72, 1]);
        assert_eq!(hop(&r, 1), (Hop::Npc { npc: 8, menu: 0, action: 0 }, 1));
        let r = find_raw(1, 27, &c).unwrap();
        assert_eq!(hop(&r, 1), (Hop::Npc { npc: 8, menu: 1, action: 0 }, 27));
        let r = find_raw(27, 72, &c).unwrap();
        assert_eq!(hop(&r, 1), (Hop::Npc { npc: 8, menu: 2, action: 0 }, 72));
    }

    #[test]
    fn school_to_task_map_is_npc25_di_lam_nv() {
        // Daily task on map 14: from school 1 the edge is NPC 25, menu fieldGH, action 3.
        let c = ctx(40, Some(14));
        let r = find_raw(1, 14, &c).unwrap();
        assert_eq!(maps(&r), vec![1, 14]);
        assert_eq!(hop(&r, 1), (Hop::Npc { npc: 25, menu: 1, action: 3 }, 14));
        // fieldGH is not hardcoded: a different offset moves the menu index.
        let c2 = RouteCtx { gh: 2, ..c };
        let r = find_raw(1, 14, &c2).unwrap();
        assert_eq!(hop(&r, 1), (Hop::Npc { npc: 25, menu: 2, action: 3 }, 14));
        // And back: walking only (the task edge is one-way).
        let r = find_raw(14, 1, &c).unwrap();
        assert_eq!(*maps(&r).last().unwrap(), 1);
        assert!(matches!(hop(&r, 1).0, Hop::Walk { .. }));
    }

    #[test]
    fn story_progress_blocks_edges() {
        // ctaskId < 9: no school-to-school teleport, must walk 72 → … → 1? 72's walking
        // neighbours are 71 and 39; reaching 1 on foot goes through 2 or 3.
        let c = ctx(8, None);
        let r = find_raw(72, 1, &c).unwrap();
        assert!(r.len() > 2);
        assert!(matches!(hop(&r, 1).0, Hop::Walk { .. }));
        // ctaskId < 6: schools are not enterable at all.
        let c = ctx(5, None);
        assert!(find_raw(2, 1, &c).is_none());
    }

    #[test]
    fn cave_edges_from_school() {
        let c = ctx(40, None);
        let r = find_raw(1, 91, &c).unwrap();
        assert_eq!(hop(&r, 1), (Hop::Npc { npc: 0, menu: 2, action: 1 }, 91));
        let r = find_raw(27, 157, &c).unwrap();
        assert_eq!(hop(&r, 1), (Hop::Npc { npc: 0, menu: 2, action: 6 }, 157));
    }

    #[test]
    fn unreachable_and_degenerate() {
        let c = ctx(40, None);
        assert!(find_raw(74, 1, &c).is_none()); // no neighbours
        assert!(find_raw(1, 200, &c).is_none()); // outside the table
        assert_eq!(find_raw(1, 1, &c).unwrap(), vec![1]);
    }

    #[test]
    fn helpers() {
        assert_eq!(school_of(1), 1);
        assert_eq!(school_of(3), 27);
        assert_eq!(school_of(5), 72);
        assert!(is_hang(93) && !is_hang(98));
        assert!(is_truong(72) && !is_truong(73));
    }

    #[test]
    fn refused_waypoint_is_routed_around() {
        // Live case: ctaskId 29 on map 66. The Java table sends it through 67 to village 38.
        let c = ctx(29, None);
        let r = find_raw(66, 1, &c).unwrap();
        assert_eq!(r[1] & 0xFFFF, 67);
        // With that waypoint refused the search leaves through 35 instead, to village 32.
        let r = find_raw_avoiding(66, 1, &c, &[(66, 67)]).unwrap();
        let maps: Vec<i32> = r.iter().map(|m| m & 0xFFFF).collect();
        assert_eq!(&maps[..6], &[66, 35, 34, 33, 61, 32]);
        assert_eq!(*maps.last().unwrap(), 1);
        // Only that direction of that edge is avoided.
        assert_eq!(find_raw_avoiding(67, 66, &c, &[(66, 67)]).unwrap(), vec![67, 66]);
        // Both exits refused: no route.
        assert!(find_raw_avoiding(66, 1, &c, &[(66, 67), (66, 35)]).is_none());
    }
}
