//! Scripted local game server. It speaks just enough of the protocol to drive a
//! client through the whole daily-mission flow deterministically, and records
//! every frame the client sends.
//!
//! Used by the end-to-end test and by `nso-nvhn --fake-server PORT --dump FILE`,
//! which lets the Java client and this client be run against the *same* script so
//! their outgoing packets can be diffed.
//!
//! Script: three characters. "aa" (level 45) has a daily task on map 2, fights,
//! runs out of MP once (the client's deliberate death + return to town), picks up
//! drops, turns the task in, gets a second one, then hits the daily limit and
//! enters the cave. "bb" is level 20. "cc" is told the limit at once and has no
//! cave turns left.

use std::io::Write;
use std::sync::Arc;
use std::time::Instant;
use tokio::io::{AsyncReadExt, AsyncWriteExt};
use tokio::net::{TcpListener, TcpStream};

use crate::data::GameData;
use crate::net::{derive_key, Codec};
use crate::proto::{decode_mutf8, Out};
use crate::route::BZ;
use crate::tilemap::MapStore;

pub struct Fake {
    pub blobs: Arc<[Vec<u8>; 4]>,
    pub d: Arc<GameData>,
    pub maps: Arc<MapStore>,
}

/// One recorded client frame.
#[derive(Clone, Debug, PartialEq, Eq)]
pub struct Rec {
    pub ms: u64,
    pub login: usize,
    pub cmd: i8,
    pub payload: Vec<u8>,
}

impl Rec {
    pub fn line(&self) -> String {
        let hex: String = self.payload.iter().map(|b| format!("{:02x}", b)).collect();
        format!("{:>7} L{} {:>4} {}", self.ms, self.login, self.cmd, hex)
    }
}

const TILE: i8 = 1;
const ROSTER: [(&str, i32); 3] = [("aa", 45), ("bb", 20), ("cc", 45)];
const KILL_TPL: i32 = 41;
const TASK_MAP: i32 = 2;
const HITS_TO_KILL: i32 = 3;

struct Layout {
    pxw: i32,
    y: i32,
    xs: Vec<i32>,
}

struct FMob {
    hits: i32,
    x: i32,
    alive: bool,
}

struct Conn<'a> {
    f: &'a Fake,
    s: TcpStream,
    c: Codec,
    login: usize,
    t0: Instant,
    rec: &'a mut Vec<Rec>,
    name: String,
    map: i32,
    mobs: Vec<FMob>,
    task: Option<(i32, i32)>,
    tasks_done: i32,
    attacks: i32,
    nomp_sent: bool,
    nomp_pending: bool,
    last_x: i32,
    cave_stage: i32,
    next_item: i32,
    /// Keep every client frame (the packet-diff use); off for the load mode.
    record: bool,
    /// Load mode: "aa" is handed a new 30-kill task forever, so sessions never end.
    endless: bool,
}

impl Fake {
    /// Standable cells of the widest ground row of a map (for the fixed tile set).
    fn layout(&self, map: i32) -> Layout {
        let Some(g) = self.maps.grid(map as i16, TILE, Vec::new()) else {
            return Layout { pxw: 2400, y: 384, xs: (0..40).map(|i| 300 + i * 24).collect() };
        };
        let mut best: (usize, i32, Vec<i32>) = (0, 384, Vec::new());
        for r in 3..g.tmh - 1 {
            let y = r * 24;
            let xs: Vec<i32> = (2..g.tmw - 2)
                .map(|c| c * 24 + 12)
                .filter(|x| g.is(*x, y, 2) && !g.is(*x, y - 24, 2))
                .collect();
            // Longest run of adjacent standable cells.
            let (mut run, mut cur) = (Vec::new(), Vec::new());
            for x in xs {
                if cur.last().map(|l| x - l == 24).unwrap_or(true) {
                    cur.push(x);
                } else {
                    cur = vec![x];
                }
                if cur.len() > run.len() {
                    run = cur.clone();
                }
            }
            if run.len() > best.0 {
                best = (run.len(), y, run);
            }
        }
        if best.2.len() < 12 {
            return Layout { pxw: g.pxw, y: 384, xs: (0..40).map(|i| 300 + i * 24).collect() };
        }
        Layout { pxw: g.pxw, y: best.1, xs: best.2 }
    }

    fn me_load(&self, name: &str, level: i32) -> Out {
        let mut o = Out::default();
        o.sub(-30, -127).int(777).utf("").byte(40).byte(1).short(1).byte(4).utf(name).byte(0).byte(0);
        o.int(1000).int(1000).int(500).int(500);
        o.b.extend_from_slice(&self.d.exp_sum(level - 1).to_be_bytes());
        o.b.extend_from_slice(&0i64.to_be_bytes());
        o.short(0).short(0).byte(1).short(0).short(1).short(1).int(1).int(1).short(0);
        o.byte(2).short(13).short(51); // "Ninja kiếm": skill templates 1 and 5
        o.int(5).int(100000).int(50);
        o.byte(30);
        for i in 0..30 {
            if i == 3 {
                o.short(27).bool(true).bool(false).short(2); // two level-40 foods
            } else {
                o.short(-1);
            }
        }
        for i in 0..16 {
            if i == 0 {
                o.short(351).byte(0).byte(0); // Noel hat already worn
            } else {
                o.short(-1);
            }
        }
        o.bool(true).bool(false);
        for _ in 0..(4 + 10 + 16 + 1) {
            o.short(-1);
        }
        o.end();
        o
    }
}

impl<'a> Conn<'a> {
    async fn recv(&mut self) -> Option<(i8, Vec<u8>)> {
        loop {
            if let Some(cmd) = self.c.parse(&|_, _| true) {
                let p = self.c.payload.clone();
                if self.record {
                    self.rec.push(Rec { ms: self.t0.elapsed().as_millis() as u64, login: self.login, cmd, payload: p.clone() });
                }
                return Some((cmd, p));
            }
            let n = self.s.read(self.c.space()).await.ok()?;
            if n == 0 {
                return None;
            }
            self.c.filled(n);
        }
    }

    async fn send(&mut self, o: &mut Out) {
        self.c.seal(&mut o.b);
        let _ = self.s.write_all(&o.b).await;
        o.b.clear();
    }

    async fn send_big(&mut self, cmd: i8, payload: &[u8]) {
        let mut raw = vec![(-32i8) as u8, cmd as u8];
        raw.extend_from_slice(&(payload.len() as u32).to_be_bytes());
        raw.extend_from_slice(payload);
        self.c.seal(&mut raw);
        let _ = self.s.write_all(&raw).await;
    }

    /// Enter `map`: -16 then -18 with NPCs, waypoints and (on the task map) mobs.
    async fn enter(&mut self, map: i32, name: &str) {
        self.map = map;
        let l = self.f.layout(map);
        let mid = l.xs.len() / 2;
        let at = |k: usize| l.xs[k.min(l.xs.len() - 1)];
        let npcs: Vec<(i32, i32)> = match map {
            1 => vec![(25, at(mid + 2)), (0, at(mid - 2)), (5, at(mid + 4)), (8, at(mid - 4)), (4, at(mid + 1)), (13, at(1))],
            72 => vec![(4, at(mid + 2)), (30, at(mid + 4)), (8, at(mid - 2)), (13, at(1))],
            TASK_MAP => vec![(13, at(1)), (13, at(l.xs.len() - 2))],
            _ => vec![],
        };
        self.mobs.clear();
        if map == TASK_MAP {
            for k in 0..6 {
                self.mobs.push(FMob { hits: 0, x: at(mid + 2 + k), alive: true });
            }
        }
        let hp = self.f.d.mobs.get(KILL_TPL as usize).map(|m| m.hp).unwrap_or(10000);
        let mut o = Out::default();
        o.begin(-16).end();
        o.begin(-18).byte(map).byte(TILE as i32).byte(0).byte(0).utf(name).byte(0);
        o.short(at(mid)).short(l.y);
        // Waypoint i leads to BZ[map][i]: index 0 on the left edge, 1 on the right.
        let nwp = BZ.get(map as usize).map(|n| n.len().min(2)).unwrap_or(0);
        o.byte(nwp as i32);
        for i in 0..nwp {
            if i == 0 {
                o.short(0).short(l.y - 48).short(24).short(l.y);
            } else {
                o.short(l.pxw - 24).short(l.y - 48).short(l.pxw).short(l.y);
            }
        }
        o.byte(self.mobs.len() as i32);
        for m in &self.mobs {
            o.bool(false).bool(false).bool(false).bool(false).bool(false);
            o.short(KILL_TPL).byte(0).int(hp).byte(40).int(hp).short(m.x).short(l.y).byte(5).byte(0).bool(false);
        }
        o.byte(0);
        o.byte(npcs.len() as i32);
        for (tpl, x) in &npcs {
            o.byte(1).short(*x).short(l.y).byte(*tpl);
        }
        o.byte(0).utf(name).byte(0);
        o.end();
        self.last_x = at(mid);
        self.send(&mut o).await;
    }

    async fn chat(&mut self, npc: i32, text: &str) {
        let mut o = Out::default();
        o.begin(38).short(npc).utf(text).end();
        self.send(&mut o).await;
    }

    async fn dyn_menu(&mut self, items: &[&str]) {
        let mut o = Out::default();
        o.begin(63);
        for i in items {
            o.utf(i);
        }
        o.end();
        self.send(&mut o).await;
    }

    async fn task_order(&mut self, count: i32, max: i32) {
        self.task = Some((count, max));
        let mut o = Out::default();
        o.begin(96).byte(0).int(count).int(max).utf("NV mỗi ngày").utf("Tiêu diệt quái").byte(KILL_TPL).byte(TASK_MAP).end();
        self.send(&mut o).await;
    }

    /// Client attacked these mobs (cmd 60).
    async fn attacked(&mut self, ids: &[u8]) {
        let l = self.f.layout(self.map);
        let hp = self.f.d.mobs.get(KILL_TPL as usize).map(|m| m.hp).unwrap_or(10000);
        let yen_tpl = self.f.d.items.iter().position(|i| i.typ == 19).unwrap_or(12) as i32;
        let mut completed_now = false;
        for &id in ids {
            let Some(m) = self.mobs.get_mut(id as usize) else { continue };
            if !m.alive {
                continue;
            }
            m.hits += 1;
            let dmg = hp / HITS_TO_KILL + 1;
            let mut o = Out::default();
            if m.hits >= HITS_TO_KILL {
                m.alive = false;
                let x = m.x;
                let item = self.next_item;
                self.next_item += 1;
                o.begin(-4).byte(id as i32).int(dmg).bool(false).short(item).short(yen_tpl).short(x).short(l.y).end();
                if self.endless {
                    // Load mode: the mob comes straight back, as on a busy real map.
                    m.alive = true;
                    m.hits = 0;
                    o.begin(-5).byte(id as i32).byte(0).byte(0).int(hp).end();
                }
                if let (Some((count, max)), false) = (self.task, completed_now) {
                    let count = count + 1;
                    o.begin(97).byte(0).int(count).end();
                    if count >= max {
                        // What the real server does: remove the finished task and,
                        // if the day allows, hand out the next one right away.
                        o.begin(98).byte(0).end();
                        self.send(&mut o).await;
                        self.tasks_done += 1;
                        self.task = None;
                        completed_now = true;
                        if self.endless {
                            self.task_order(0, 30).await;
                        } else if self.tasks_done == 1 {
                            self.task_order(0, 2).await;
                        }
                        continue;
                    }
                    self.task = Some((count, max));
                }
            } else {
                o.begin(-1).byte(id as i32).int(hp - dmg * m.hits).int(dmg).bool(false).end();
            }
            self.send(&mut o).await;
        }
        self.attacks += 1;
        if self.attacks == 4 && !self.nomp_sent {
            self.nomp_sent = true;
            self.nomp_pending = true;
            let mut o = Out::default();
            o.begin(-24).utf("Không đủ MP để sử dụng").end();
            self.send(&mut o).await;
        }
    }

    async fn run(mut self) {
        // Handshake: plain -27 both ways, then the XOR key applies.
        let Some((cmd, _)) = self.recv().await else { return };
        if cmd != -27 {
            return;
        }
        let hs = [5u8, 11, 22, 33, 44, 55];
        let mut o = Out::default();
        o.begin(-27);
        o.b.extend_from_slice(&hs);
        o.end();
        let _ = self.s.write_all(&o.b).await;
        self.c.install_key(derive_key(&hs).unwrap());

        while let Some((cmd, p)) = self.recv().await {
            let sub = p.first().map(|b| *b as i8);
            match (cmd, sub) {
                (-29, Some(-127)) => {
                    let mut o = Out::default();
                    let v = |k: usize| self.f.blobs[k][0] as i32;
                    o.sub(-28, -123).byte(v(0)).byte(v(1)).byte(v(2)).byte(v(3)).end();
                    self.send(&mut o).await;
                }
                (-28, Some(k @ (-122 | -121 | -120 | -119))) => {
                    let mut payload = vec![k as u8];
                    payload.extend_from_slice(&self.f.blobs[(k + 122) as usize]);
                    self.send_big(-28, &payload).await;
                }
                (-28, Some(-101)) => {
                    let mut o = Out::default();
                    o.sub(-28, -126).byte(ROSTER.len() as i32);
                    for (n, lv) in ROSTER {
                        o.byte(1).utf(n).utf("Ninja kiếm").byte(lv).short(1).short(1).short(1).short(1);
                    }
                    o.end();
                    self.send(&mut o).await;
                }
                (-28, Some(-126)) => {
                    self.name = decode_mutf8(&p[3..]);
                    let lv = ROSTER.iter().find(|r| r.0 == self.name).map(|r| r.1).unwrap_or(45);
                    let mut o = self.f.me_load(&self.name, lv);
                    self.send(&mut o).await;
                    // A running food effect keeps the periodic auto-eat quiet.
                    if let Some(i) = self.f.d.effs.iter().position(|e| e.typ == 0) {
                        let mut o = Out::default();
                        o.sub(-30, -101).byte(i as i32).int(0).int(1_800_000).short(0).end();
                        self.send(&mut o).await;
                    }
                    self.enter(1, "Trường Hirosaki").await;
                    if self.name == "aa" {
                        self.task_order(0, if self.endless { 30 } else { 4 }).await;
                    }
                }
                (1, _) if p.len() >= 4 => self.last_x = i16::from_be_bytes([p[0], p[1]]) as i32,
                (-17, _) => {
                    // Walked into a waypoint: which one is decided by where the client stands.
                    let l = self.f.layout(self.map);
                    let idx = if self.last_x > l.pxw / 2 { 1 } else { 0 };
                    let next = BZ.get(self.map as usize).and_then(|n| n.get(idx)).map(|m| *m as i32).unwrap_or(1);
                    let name = if next == 1 { "Trường Hirosaki" } else { "Bản đồ" };
                    self.enter(next, name).await;
                }
                (29, _) if p.len() >= 4 => {
                    let (npc, menu, action) = (p[1] as i32, p[2] as i32, p[3] as i32);
                    match (npc, menu, action) {
                        (8, 2, _) => self.enter(72, "Trường Ookaza").await,
                        (8, _, _) => self.enter(1, "Trường Hirosaki").await,
                        (25, 1, 3) => {
                            if self.task.is_some() {
                                self.enter(TASK_MAP, "Ngôi làng").await;
                            } else {
                                self.chat(25, "Hãy nhận nhiệm vụ mỗi ngày từ ta rồi mới sử dụng tính năng này.").await;
                            }
                        }
                        (25, 1, 2) => self.chat(25, "Con hãy hoàn thành nhiệm vụ rồi quay lại đây.").await,
                        (25, 1, 0) => {
                            if self.task.is_some() {
                                self.chat(25, "Nhiệm vụ lần trước ta giao, con vẫn chưa hoàn thành.").await;
                            } else {
                                self.chat(25, "Hôm nay con đã làm hết nhiệm vụ ta giao. Hãy quay lại vào ngày hôm sau.").await;
                            }
                        }
                        (0, _, _) => {
                            self.cave_stage += 1;
                            if self.name == "cc" {
                                self.chat(0, "Số lần vào trong hang hôm nay của con đã hết.").await;
                            } else if self.cave_stage == 1 {
                                self.dyn_menu(&["Nhận thưởng sớm", "Cấp 45"]).await;
                            } else {
                                self.enter(94, "Hang Meiro").await;
                            }
                        }
                        _ => {}
                    }
                }
                (93, _) => {
                    // Character info panel (`Controller.java:2426-2487`), for the
                    // character itself. "aa" is on its 19th accept of the day, its
                    // second task is the 20th; "cc" has none left; "bb" is untouched.
                    let left = match self.name.as_str() {
                        "aa" => (1 - self.tasks_done).max(0),
                        "cc" => 0,
                        _ => 20,
                    };
                    let level = if self.name == "bb" { 20 } else { 45 };
                    let name = self.name.clone();
                    let mut o = Out::default();
                    o.begin(93).int(777).utf(&name).short(0).byte(0).byte(1).byte(0);
                    o.int(1000).int(1000).int(500).int(500);
                    o.byte(4).short(0).short(0).short(0).int(10).int(0);
                    for _ in 0..6 {
                        o.short(0);
                    }
                    o.byte(level).short(0);
                    // "cc" is in a clan, to cover that branch of the packet.
                    if name == "cc" {
                        o.utf("Bang thử").byte(0);
                    } else {
                        o.utf("");
                    }
                    o.short(10 + 2 * self.tasks_done);
                    for _ in 0..10 {
                        o.short(0);
                    }
                    o.byte(left).byte(2).byte(if name == "cc" { 0 } else { 1 }).byte(0).byte(0);
                    for _ in 0..32 {
                        o.short(-1);
                    }
                    o.end();
                    self.send(&mut o).await;
                }
                (40, _) if p == [0, 0] => self.dyn_menu(&["Binh khí", "Hang động sau trường"]).await,
                (60, _) => self.attacked(&p).await,
                (-14, _) if p.len() >= 2 => {
                    let mut o = Out::default();
                    o.begin(-14).short(i16::from_be_bytes([p[0], p[1]]) as i32).short(100).end();
                    self.send(&mut o).await;
                }
                (36, _) => {
                    let l = self.f.layout(self.map);
                    let mut o = Out::default();
                    if self.nomp_pending {
                        // Out of bounds on purpose: the server puts the character back and kills it.
                        self.nomp_pending = false;
                        o.begin(52).short(120).short(l.y).end();
                        o.begin(-11).byte(0).short(120).short(l.y);
                        o.b.extend_from_slice(&self.f.d.exp_sum(44).to_be_bytes());
                        o.end();
                    } else {
                        o.begin(36).byte(3).byte(5).byte(0).byte(2).byte(0).byte(9).byte(0).end();
                    }
                    self.send(&mut o).await;
                }
                (-9, _) => {
                    let mut o = Out::default();
                    o.begin(-10).end();
                    self.send(&mut o).await;
                    self.enter(1, "Trường Hirosaki").await;
                }
                (28, _) => {
                    let (m, n) = (self.map, if self.map == TASK_MAP { "Ngôi làng" } else { "Trường Hirosaki" });
                    self.enter(m, n).await;
                }
                _ => {}
            }
        }
    }
}

/// Serve `logins` connections one after another and return everything received.
pub async fn serve(f: Arc<Fake>, listener: TcpListener, logins: usize) -> Vec<Rec> {
    let mut rec = Vec::new();
    let t0 = Instant::now();
    for login in 0..logins {
        let Ok((s, _)) = listener.accept().await else { break };
        let _ = s.set_nodelay(true);
        let conn = Conn {
            f: &f,
            s,
            c: Codec::new(),
            login,
            t0,
            rec: &mut rec,
            name: String::new(),
            map: 1,
            mobs: Vec::new(),
            task: None,
            tasks_done: 0,
            attacks: 0,
            nomp_sent: false,
            nomp_pending: false,
            last_x: 0,
            cave_stage: 0,
            next_item: 1,
            record: true,
            endless: false,
        };
        conn.run().await;
    }
    rec
}

/// Load mode: every connection is served at once, nothing is recorded, and the
/// server runs until it is killed. With `endless` the first character never runs
/// out of tasks, which holds as many sessions open as the client is allowed.
pub async fn serve_concurrent(f: Arc<Fake>, listener: TcpListener, endless: bool) {
    let t0 = Instant::now();
    let mut login = 0usize;
    loop {
        let Ok((s, _)) = listener.accept().await else { break };
        let _ = s.set_nodelay(true);
        let f = f.clone();
        login += 1;
        tokio::task::spawn_local(async move {
            let mut rec = Vec::new();
            let conn = Conn {
                f: &f,
                s,
                c: Codec::new(),
                login,
                t0,
                rec: &mut rec,
                name: String::new(),
                map: 1,
                mobs: Vec::new(),
                task: None,
                tasks_done: 0,
                attacks: 0,
                nomp_sent: false,
                nomp_pending: false,
                last_x: 0,
                cave_stage: 0,
                next_item: 1,
                record: false,
                endless,
            };
            conn.run().await;
        });
    }
}

pub fn write_dump(path: &std::path::Path, rec: &[Rec]) -> std::io::Result<()> {
    let mut f = std::fs::File::create(path)?;
    for r in rec {
        writeln!(f, "{}", r.line())?;
    }
    Ok(())
}

/// Raw blobs for the fake server: this program's cache, else the Java RMS cache.
pub fn load_blobs(root: &std::path::Path) -> Option<[Vec<u8>; 4]> {
    let cache = root.join("rust/nvhn/run/cache");
    let find = |kind: &str| -> Option<Vec<u8>> {
        let rd = std::fs::read_dir(&cache).ok()?;
        for e in rd.flatten() {
            let n = e.file_name().to_string_lossy().to_string();
            if n.starts_with(&format!("{}-v", kind)) && n.ends_with(".bin") {
                return std::fs::read(e.path()).ok();
            }
        }
        None
    };
    if let (Some(a), Some(b), Some(c), Some(d)) = (find("data"), find("map"), find("skill"), find("item")) {
        return Some([a, b, c, d]);
    }
    let j = root.join("optimized-runtime/workers/worker-01/home/.nso-headless-rms");
    let rd = |n: &str| std::fs::read(j.join(n)).ok();
    Some([rd("vjdata.rs")?, rd("vjmap.rs")?, rd("vjskillnhanban.rs")?, rd("vjitem.rs")?])
}

/// `nso-nvhn --fake-server PORT [--dump FILE] [--logins N] [--root DIR]`, or with
/// `--concurrent [--endless]` the load mode (see `serve_concurrent`).
pub fn run_cli(args: &[String]) -> Result<(), String> {
    let get = |k: &str| args.iter().position(|a| a == k).and_then(|i| args.get(i + 1)).cloned();
    let port: u16 = get("--fake-server").and_then(|v| v.parse().ok()).ok_or("--fake-server cần PORT")?;
    let logins: usize = get("--logins").and_then(|v| v.parse().ok()).unwrap_or(3);
    let root = std::path::PathBuf::from(get("--root").unwrap_or_else(|| {
        if std::path::Path::new("server.conf").is_file() { ".".into() } else { "..".into() }
    }));
    let dump = std::path::PathBuf::from(get("--dump").unwrap_or_else(|| "fake-dump.txt".into()));
    let blobs = load_blobs(&root).ok_or("không có dữ liệu game (rust/nvhn/run/cache hoặc cache RMS của Java)")?;
    let d = GameData::parse(&blobs).map_err(|_| "dữ liệu game hỏng")?;
    let f = Arc::new(Fake { blobs: Arc::new(blobs), d: Arc::new(d), maps: Arc::new(MapStore::new(root.join("src").join("map"))) });
    let rt = tokio::runtime::Builder::new_current_thread().enable_io().enable_time().build().map_err(|e| e.to_string())?;
    if args.iter().any(|a| a == "--concurrent") {
        let endless = args.iter().any(|a| a == "--endless");
        let local = tokio::task::LocalSet::new();
        return local.block_on(&rt, async move {
            let l = TcpListener::bind(("127.0.0.1", port)).await.map_err(|e| e.to_string())?;
            println!("fake server: 127.0.0.1:{} phục vụ đồng thời, endless={}", port, endless);
            serve_concurrent(f, l, endless).await;
            Ok(())
        });
    }
    let rec = rt.block_on(async move {
        let l = TcpListener::bind(("127.0.0.1", port)).await.map_err(|e| e.to_string())?;
        println!("fake server: 127.0.0.1:{} chờ {} lần đăng nhập", port, logins);
        Ok::<_, String>(serve(f, l, logins).await)
    })?;
    write_dump(&dump, &rec).map_err(|e| e.to_string())?;
    println!("fake server: ghi {} gói vào {}", rec.len(), dump.display());
    Ok(())
}
