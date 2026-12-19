//! End-to-end test against the scripted local server (`fake.rs`): login, data
//! sync, preparation, a fought daily task with the out-of-MP death, pickups,
//! turn-in, second task, daily limit, cave, character rotation, marker file.
//! These are the paths that take hours to reach on the real server.

use std::path::Path;
use std::sync::Arc;
use std::time::Duration;
use tokio::net::TcpListener;

use crate::auto::{Client, Shared};
use crate::config::{Account, Opts};
use crate::data::{self, GameData};
use crate::fake::{self, Fake, Rec};
use crate::net::Endpoint;
use crate::{flow, logx, tilemap};

fn has(rec: &[Rec], login: usize, cmd: i8, payload: &[u8]) -> bool {
    rec.iter().any(|r| r.login == login && r.cmd == cmd && r.payload == payload)
}

#[test]
fn full_rotation_against_scripted_server() {
    let root = Path::new(env!("CARGO_MANIFEST_DIR")).join("../..");
    let Some(blobs) = fake::load_blobs(&root) else {
        eprintln!("bỏ qua: chưa có dữ liệu game (chạy một lần với server thật hoặc cần cache RMS của Java)");
        return;
    };
    let d = Arc::new(GameData::parse(&blobs).expect("fixtures"));
    let maps = Arc::new(tilemap::MapStore::new(root.join("src").join("map")));
    let fk = Arc::new(Fake { blobs: Arc::new(blobs), d, maps: maps.clone() });
    let run_dir = std::env::temp_dir().join(format!("nso-e2e-{}", std::process::id()));
    let _ = std::fs::remove_dir_all(&run_dir);

    let rt = tokio::runtime::Builder::new_current_thread().enable_io().enable_time().build().unwrap();
    let local = tokio::task::LocalSet::new();
    let (rec, done) = local.block_on(&rt, async {
        let listener = TcpListener::bind("127.0.0.1:0").await.unwrap();
        let addr = listener.local_addr().unwrap();
        let server = tokio::task::spawn_local(fake::serve(fk, listener, 3));
        // The scripted server has no Goosho: no Lãnh dược trip, whatever the time of day.
        let args: Vec<String> = ["--root", root.to_str().unwrap(), "--run-dir", run_dir.to_str().unwrap(), "--lanh", "off"]
            .iter()
            .map(|s| s.to_string())
            .collect();
        let opts = Opts::parse(&args).unwrap();
        let shared = Arc::new(Shared {
            ep: Endpoint { addr, host: "127.0.0.1".into(), port: addr.port(), proxy: None },
            server_label: "test".into(),
            maps,
            data: data::DataSlot { cur: tokio::sync::Mutex::new(None), cache: data::BlobCache::new(&run_dir.join("cache")) },
            del_ids: Ok(vec![761]),
            opts,
        });
        let acct = Account { username: "tester".into(), password: "secret-pass".into() };
        let log = logx::Logger::open(&run_dir.join("tester"), None);
        let c = Client::new(shared, acct, log);
        let done = tokio::time::timeout(Duration::from_secs(240), flow::run_account(c, 0, 1)).await.expect("timeout");
        (server.await.unwrap(), done)
    });
    let log = std::fs::read_to_string(run_dir.join("tester/stdout.log")).unwrap();
    assert!(done, "account phải hoàn tất\n{}", log);

    let expect = [
        "AUTO NVHN: đăng nhập tài khoản tester (1/1)",
        "GET UPDATE_DATA",
        "GET UPDATE_ITEM",
        "AUTO ROSTER: chars=aa:45:Ninja kiếm|bb:20:Ninja kiếm|cc:45:Ninja kiếm",
        "AUTO NVHN: chọn nhân vật aa",
        "RUST INFO: nhân vật aa điểm hoạt động=10 NV mỗi ngày còn=1/20 tà thú còn=2 hang còn=1",
        "AUTO NVHN: chuẩn bị nhân vật aa",
        "AUTO NVHN SKILL: dùng skill bảng index=4 (thứ 5) Chiêu X Zangeki skillId=5",
        "AUTO NVHN FOOD: bật tự dùng + tự mua lại thức ăn level=40",
        "AUTO NVHN BAG CLEAN: hoàn tất, đã xóa=0 ôTrống=29/30",
        "AUTO NVHN BOX CLEAN: server không trả kho",
        "AUTO NVHN FOOD: đã sử dụng thức ăn level=40 bagIndex=3",
        "AUTO NVHN NOEL: Mũ noel đang được sử dụng id=351 bodyIndex=11, không mua",
        "AUTO NVHN: đã tới trường, đang lưu tọa độ tại Kamakura",
        "AUTO NVHN: lưu tọa độ xong, bắt đầu nhiệm vụ hàng ngày",
        // The counter starts from the server's own figure, not from 0 as in Java.
        "RUST NVHN: nhiệm vụ đang làm là lần thứ 19/20 trong ngày (server báo còn 1 lượt)",
        "AUTO NVHN STATUS: username=tester nv=aa level=45 map=1(Trường Hirosaki) state=đang tới map nhiệm vụ nvhn=19/20 progress=0/4",
        "AUTO NVHN: đã đủ mục tiêu 4/4, về trường map 1 để trả nhiệm vụ",
        "AUTO NVHN NPC25: [Con hãy hoàn thành nhiệm vụ rồi quay lại đây.]",
        "AUTO NVHN NPC25: [Nhiệm vụ lần trước ta giao, con vẫn chưa hoàn thành.]",
        "AUTO NVHN: server đã cấp nhiệm vụ mới, bộ đếm=20/20",
        "RUST INFO: nhân vật aa điểm hoạt động=12 NV mỗi ngày còn=0/20 tà thú còn=2 hang còn=1",
        // (the second "đã đủ mục tiêu" line is rate-limited to one per 30 s, as in Java)
        "AUTO NVHN NPC25: [Con hãy hoàn thành nhiệm vụ rồi quay lại đây.]",
        "AUTO NVHN NPC25: [Hôm nay con đã làm hết nhiệm vụ ta giao. Hãy quay lại vào ngày hôm sau.]",
        "AUTO NVHN LAT HINH: tạm tắt lật thẻ, đi hang luôn",
        "AUTO NVHN: nhân vật đã hết nhiệm vụ, bắt đầu vào hang trước khi đổi nhân vật.",
        "AUTO NVHN HANG: chuẩn bị vào hang qua Kanata, charLv=45 caveLevel=45 targetMap=94",
        "AUTO NVHN HANG SERVER DYNAMIC MENU[1]: Hang động sau trường",
        "AUTO NVHN HANG PACKET: mở menu hang npcId=0 menuIndex=1 subMenuIndex=0",
        "AUTO NVHN HANG PACKET: chọn Cấp 45 npcId=0 menuIndex=1 subMenuIndex=0",
        "AUTO NVHN HANG: đã vào hang map=94(Hang Meiro), thoát nhân vật",
        "AUTO NVHN: đã xử lý hang động, chuyển nhân vật",
        "khớp dữ liệu dùng chung, không tải lại",
        "AUTO NVHN: chọn nhân vật bb",
        "AUTO NVHN: nhân vật bb level=20 < 30, bỏ qua",
        "khớp dữ liệu dùng chung, không tải lại",
        "AUTO NVHN: chọn nhân vật cc",
        "AUTO NVHN: chuẩn bị nhân vật cc",
        "AUTO NVHN HANG: hôm nay đã hết lượt vào hang, chuyển nhân vật: Số lần vào trong hang hôm nay của con đã hết.",
        "AUTO NVHN: đã xử lý hết toàn bộ tài khoản và nhân vật, dừng worker.",
        "AUTO NVHN: đã tạo marker hoàn tất",
    ];
    let mut at = 0;
    for e in expect {
        match log[at..].find(e) {
            Some(i) => at += i + e.len(),
            None => panic!("thiếu dòng log (hoặc sai thứ tự): {}\n--- log ---\n{}", e, log),
        }
    }
    assert!(!log.contains("secret-pass"), "mật khẩu không được xuất hiện trong log");
    assert_eq!(std::fs::read_to_string(run_dir.join("tester/worker.done")).unwrap(), "completed\n");
    for k in ["data", "map", "skill", "item"] {
        let found = std::fs::read_dir(run_dir.join("cache")).unwrap().flatten().any(|e| e.file_name().to_string_lossy().starts_with(k));
        assert!(found, "cache {}", k);
    }

    // First login: packet order as the Java client sends it.
    let key = |r: &Rec| -> (i8, i8) { (r.cmd, if matches!(r.cmd, -28 | -29 | -30) { r.payload[0] as i8 } else { 0 }) };
    let s0: Vec<(i8, i8)> = rec.iter().filter(|r| r.login == 0).map(key).collect();
    assert_eq!(
        &s0[..18],
        &[
            (-27, 0),
            (-29, -125),
            (-29, -127),
            (-28, -122),
            (-28, -121),
            (-28, -120),
            (-28, -119),
            (-28, -101),
            (-28, -126),
            (-30, -65),
            (-30, -65),
            (-30, -65),
            (-30, -65),
            (-30, -65),
            (-30, -65),
            (1, 0),  // first position report, like Char.update()
            (93, 0), // viewInfo of the own character: the one packet the Java bot does not send
            (41, 0), // selectSkill of the chosen combat skill
        ]
    );
    // viewInfo(name, 0): UTF name, then a zero byte (`Service.java:1403-1409`).
    assert!(has(&rec, 0, 93, &[0, 2, b'a', b'a', 0]));
    // setClientType is byte-identical to the Java capture.
    let hex: String = rec[1].payload.iter().map(|b| format!("{:02x}", b)).collect();
    assert_eq!(hex, "83010101000000f000000140000000114e534f556c7472614f7074696d697a656400000000000000000000000130");
    // Save-coordinates sequence at Kamakura: openMenu(5), openMenu(5), menu(0,5,1,0).
    let l0: Vec<&Rec> = rec.iter().filter(|r| r.login == 0).collect();
    let pos = l0.iter().position(|r| r.cmd == 29 && r.payload == [0, 5, 1, 0]).expect("lưu tọa độ");
    assert_eq!((l0[pos - 1].cmd, &l0[pos - 1].payload[..]), (40, &[0u8, 5][..]));
    assert_eq!((l0[pos - 2].cmd, &l0[pos - 2].payload[..]), (40, &[0u8, 5][..]));
    // NPC 25: menu 1 (fieldGH) with Đi làm NV (3), Hoàn thành (2), Nhận (0).
    for action in [3u8, 2, 0] {
        assert!(has(&rec, 0, 29, &[0, 25, 1, action]), "NPC25 action {}", action);
    }
    // Combat: selectSkill(5) immediately before each mob-only attack (cmd 60).
    let atk: Vec<usize> = l0.iter().enumerate().filter(|(_, r)| r.cmd == 60).map(|(i, _)| i).collect();
    assert!(atk.len() >= 6, "số đòn đánh {}", atk.len());
    for i in &atk {
        assert_eq!((l0[i - 1].cmd, &l0[i - 1].payload[..]), (41, &[0u8, 5][..]));
        assert!(!l0[*i].payload.is_empty() && l0[*i].payload.len() <= 3);
    }
    // "TS khi hết MP": openUIZone, then returnTownFromDead after the death.
    let z = l0.iter().position(|r| r.cmd == 36).expect("openUIZone");
    assert!(l0[z..].iter().any(|r| r.cmd == -9), "returnTownFromDead");
    // Drops were asked for and the mob template was requested once.
    assert!(l0.iter().any(|r| r.cmd == -14));
    assert_eq!(l0.iter().filter(|r| r.cmd == -28 && r.payload == [(-108i8) as u8, 0, 41]).count(), 1);
    // Nothing irreversible in this scenario: no sale (14) and no purchase (13).
    assert!(!rec.iter().any(|r| r.cmd == 14 || r.cmd == 13));
    // Later logins go straight from login to clientOk.
    let s2: Vec<(i8, i8)> = rec.iter().filter(|r| r.login == 2).map(key).collect();
    assert_eq!(&s2[..4], &[(-27, 0), (-29, -125), (-29, -127), (-28, -101)]);
    // The saved state: both playable characters reached the day's limit, the low
    // one was skipped, and nothing but names and numbers is kept.
    let state = std::fs::read_to_string(run_dir.join("tester/nvhn-state.tsv")).unwrap();
    let chars = crate::hub::decode_chars(&state);
    let today = crate::hub::game_day();
    let got: Vec<(&str, i32, bool, i32, bool, i64)> = chars.iter().map(|c| (c.name.as_str(), c.level, c.done, c.count, c.exact, c.day)).collect();
    assert_eq!(got, vec![("aa", 45, true, 20, true, today), ("bb", 20, false, 0, true, today), ("cc", 45, true, 20, true, today)], "{}", state);
    // The server's own figures: activity points, daily tasks left, cave entries left.
    let info: Vec<(i32, i32, i32)> = chars.iter().map(|c| (c.activity, c.daily_left, c.cave_left)).collect();
    assert_eq!(info, vec![(14, 0, 1), (10, 20, 1), (10, 0, 0)], "{}", state);
    assert!(chars[1].note.contains("level 20 < 30"), "{}", state);
    assert!(!state.contains("secret-pass"));
    let _ = std::fs::remove_dir_all(&run_dir);
}

/// Workers ("luồng"): three accounts on two workers, each worker playing its block
/// of account.csv in order, then a resume that finds nothing left to do.
#[test]
fn workers_play_their_accounts_in_turn() {
    use crate::hub::Phase;
    use crate::runner;
    let root = Path::new(env!("CARGO_MANIFEST_DIR")).join("../..");
    let Some(blobs) = fake::load_blobs(&root) else {
        eprintln!("bỏ qua: chưa có dữ liệu game (chạy một lần với server thật hoặc cần cache RMS của Java)");
        return;
    };
    let d = Arc::new(GameData::parse(&blobs).expect("fixtures"));
    let maps = Arc::new(tilemap::MapStore::new(root.join("src").join("map")));
    let fk = Arc::new(Fake { blobs: Arc::new(blobs), d, maps });
    let run_dir = std::env::temp_dir().join(format!("nso-e2e-lanes-{}", std::process::id()));
    let _ = std::fs::remove_dir_all(&run_dir);
    std::fs::create_dir_all(&run_dir).unwrap();
    let csv = run_dir.join("acc.csv");
    std::fs::write(&csv, "username,password\nw1,secret-pass\nw2,secret-pass\nw3,secret-pass\nw1,dup\n").unwrap();

    let rt = tokio::runtime::Builder::new_current_thread().enable_io().enable_time().build().unwrap();
    let local = tokio::task::LocalSet::new();
    local.block_on(&rt, async {
        let listener = TcpListener::bind("127.0.0.1:0").await.unwrap();
        let addr = listener.local_addr().unwrap();
        tokio::task::spawn_local(fake::serve_concurrent(fk, listener, false));
        let args: Vec<String> = [
            "--root",
            root.to_str().unwrap(),
            "--run-dir",
            run_dir.to_str().unwrap(),
            "--accounts",
            csv.to_str().unwrap(),
            "--workers",
            "2",
            "--stagger-ms",
            "0",
            "--no-delete",
            "--no-hat",
            "--lanh",
            "off",
        ]
        .iter()
        .map(|s| s.to_string())
        .collect();
        let h = runner::Ctl::new(Opts::parse(&args).unwrap(), "127.0.0.1".into(), addr.port(), addr);
        let done = tokio::time::timeout(Duration::from_secs(400), runner::run_cli(h.clone())).await.expect("timeout");
        assert!(done, "mọi account phải hoàn tất");
        {
            let c = h.borrow();
            // The repeated username is dropped: never two sessions on one account.
            assert_eq!(c.accounts.len(), 3);
            let place: Vec<(usize, usize, usize)> = c.stats.iter().map(|s| { let s = s.lock().unwrap(); (s.lane, s.lane_pos, s.lane_len) }).collect();
            assert_eq!(place, vec![(1, 1, 2), (1, 2, 2), (2, 1, 1)]);
            assert!(c.stats.iter().all(|s| s.lock().unwrap().phase == Phase::Done));
            assert!(!c.run_active && !c.any_alive());
        }
        // A plain start skips what is finished.
        let msg = runner::start(&h, false, None, "Chạy tiếp").await.unwrap();
        assert!(msg.starts_with("Không có tài khoản nào cần chạy"), "{}", msg);
        // Starting one finished account by name runs it again, on its own worker.
        let msg = runner::start(&h, false, Some(vec![2]), "Chạy tài khoản đã chọn").await.unwrap();
        assert!(msg.contains("1 tài khoản vào hàng chờ"), "{}", msg);
        assert_eq!(h.borrow().stats[2].lock().unwrap().phase, Phase::Queued);
        tokio::task::yield_now().await;
        // …and stopping it leaves it stopped, with nothing else running.
        assert!(h.borrow_mut().stop_account(2));
        tokio::time::sleep(Duration::from_millis(200)).await;
        let c = h.borrow();
        assert_eq!(c.stats[2].lock().unwrap().phase, Phase::Stopped);
        assert!(!c.any_alive());
    });
    for (u, pos) in [("w1", "(1/2)"), ("w2", "(2/2)"), ("w3", "(1/1)")] {
        let log = std::fs::read_to_string(run_dir.join(u).join("stdout.log")).unwrap();
        assert!(log.contains(&format!("AUTO NVHN: đăng nhập tài khoản {} {}", u, pos)), "{}", u);
        assert!(!log.contains("secret-pass"));
    }
    assert_eq!(std::fs::read_to_string(run_dir.join("w1/worker.done")).unwrap(), "completed\n");
    assert!(run_dir.join("controller.log").is_file());
    let _ = std::fs::remove_dir_all(&run_dir);
}
