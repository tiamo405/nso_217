//! The whole road against the scripted server (`fake.rs`), in virtual time: every step of main
//! tasks 0–32, with deaths, a dropped line, the gift, the shops and both ways of task 12.

use std::collections::HashMap;
use std::path::{Path, PathBuf};
use std::rc::Rc;
use std::time::Duration;
use tokio::net::TcpListener;

use core_::config::Opts;
use core_::flow::run_account;
use core_::runner;

use crate::fake::{self, Fake};

/// Lines that must appear in this order.
fn in_order(log: &str, lines: &[&str]) {
    let mut at = 0;
    for l in lines {
        match log[at..].find(l) {
            Some(i) => at += i + l.len(),
            None => panic!("thiếu dòng log (hoặc sai thứ tự): {}\n--- log ---\n{}", l, log),
        }
    }
}

/// Play the accounts of `csv` to the end; their logs, and whether every one of them finished.
fn play(fk: &Rc<Fake>, name: &str, csv: &str, flags: &[&str]) -> (HashMap<String, String>, bool) {
    play_for(fk, name, csv, flags, &[], None)
}

/// `web`: settings only the web has. `cut`: stop after so many game hours; the run must still be going then.
fn play_for(fk: &Rc<Fake>, name: &str, csv: &str, flags: &[&str], web: &[(&str, &str)], cut: Option<u64>) -> (HashMap<String, String>, bool) {
    let root = root();
    let dir = std::env::temp_dir().join(format!("nso-uplevel-{}-{}", name, std::process::id()));
    let _ = std::fs::remove_dir_all(&dir);
    std::fs::create_dir_all(&dir).unwrap();
    let file = dir.join("acc.csv");
    std::fs::write(&file, csv).unwrap();
    let rt = tokio::runtime::Builder::new_current_thread().enable_io().enable_time().start_paused(true).build().unwrap();
    let done = tokio::task::LocalSet::new().block_on(&rt, async {
        let l = TcpListener::bind("127.0.0.1:0").await.unwrap();
        let addr = l.local_addr().unwrap();
        tokio::task::spawn_local(fake::serve(fk.clone(), l));
        let args: Vec<String> = ["--root", root.to_str().unwrap(), "--run-dir", dir.to_str().unwrap()]
            .into_iter()
            .chain(["--accounts", file.to_str().unwrap(), "--stagger-ms", "0"])
            .chain(flags.iter().copied())
            .map(|s| s.to_string())
            .collect();
        let run: runner::Run = |c, pos, len| tokio::task::spawn_local(run_account::<crate::bot::Bot>(c, pos, len));
        let h = runner::Ctl::new(Opts::parse(&crate::APP, &args).unwrap(), run, "127.0.0.1".into(), addr.port(), addr);
        h.borrow_mut().cfg.apply(web.iter().copied()).unwrap();
        // Six hours of game time at most.
        tokio::time::timeout(Duration::from_secs(cut.unwrap_or(6) * 3600), runner::run_cli(h)).await
    });
    let logs: HashMap<String, String> = csv
        .lines()
        .skip(1)
        .map(|l| l.split(',').next().unwrap().to_string())
        .map(|u| (u.clone(), std::fs::read_to_string(dir.join(u).join("stdout.log")).unwrap_or_default()))
        .collect();
    assert!(cut.is_none() || done.is_err(), "đã dừng sớm");
    if done.is_err() && cut.is_none() {
        for (u, h) in fk.heroes.borrow().iter() {
            eprintln!("{} NV{} bước {:?} lv{}", u, h.task, h.step, h.level);
        }
        for (u, l) in &logs {
            let tail: Vec<&str> = l.lines().rev().take(40).collect();
            eprintln!("== {}\n{}", u, tail.into_iter().rev().collect::<Vec<_>>().join("\n"));
        }
        panic!("chưa xong sau 6 giờ trong game (log ở {})", dir.display());
    }
    for (u, l) in &logs {
        assert!(!l.is_empty() && !l.contains("secret-pass"), "{}: mật khẩu không được xuất hiện trong log", u);
    }
    let _ = std::fs::remove_dir_all(&dir);
    (logs, done.unwrap_or(false))
}

fn root() -> PathBuf {
    Path::new(env!("CARGO_MANIFEST_DIR")).join("../../..")
}

fn world() -> Option<Rc<Fake>> {
    let f = Fake::new(&root());
    if f.is_none() {
        eprintln!("bỏ qua: chưa có dữ liệu game (cache của bot Rust hoặc RMS của Java)");
    }
    f
}

#[test]
fn the_whole_road() {
    let Some(fk) = world() else { return };
    let csv = "username,password,phai\nfull,secret-pass,quat\nt12f,secret-pass\nt00x04,secret-pass\n";
    let (logs, done) = play(&fk, "road", csv, &["--workers", "2"]);
    assert!(done);
    in_order(
        &logs["full"],
        &[
            "UPLEVEL1TO35 GAME READY nvfull level=1 ctaskId=0 phase=as20",
            "UPLEVEL GIFT code sent id=77",
            "UPLEVEL GIFT claim mail=9 -> Some(Claimed { id: 9, ok: true })",
            "UPLEVEL GIFT BOX move id=383",
            "xong nhiệm vụ, ctaskId=3",
            "UPLEVEL TASK3 use slot=",
            "xong nhiệm vụ, ctaskId=6",
            "AUTO LOGIN SOCKET CLOSED",
            "UPLEVEL TASK 6:1",
            "xong nhiệm vụ, ctaskId=9",
            "UPLEVEL AS20 unequip-before-class item=194",
            // The third column of the file, not the common choice.
            "UPLEVEL CLASS xong class=6 vũ khí 119",
            "BOOK đã học",
            "UPLEVEL CLASS bán đồ cũ id=194",
            "UPLEVEL GIFT buy item=229",
            "MUSHROOM dùng xong",
            "FOOD mua level=10 sl=2",
            "UPLEVEL TASK12 mode=shop",
            "UPLEVEL TASK12 buy id=174 shop=19",
            "UPLEVEL TASK12 buy id=124 shop=28",
            "upgrade rejected (đá ma)",
            "upgrade fail id=119 +0 -> +0",
            "upgrade ok id=119 +0 -> +1",
            "upgrade ok id=174 +0 -> +1",
            "upgrade ok id=124 +0 -> +1",
            "HPPOT kho 0 -> 50",
            "UPLEVEL TASK14 zone switch 0 -> 1 entered",
            "UPLEVEL GEAR EQUIP",
            "UPLEVEL TASK17 escort start",
            "UPLEVEL1TO35 PHASE as20 -> as35",
            "WATER xong bìnhCòn=4",
            "PICK nhặt Rìu Bạc id=221",
            "ROUTE kẹt 74 -> 32, đăng nhập lại (lần 1/3)",
            "xong nhiệm vụ, ctaskId=23",
            "HPPOT mua Bình MP vừa id=20 sl=50",
            "M35 KEY dùng chìa khóa",
            "PICK nhặt Địa đồ id=232",
            "UPLEVEL DONE name=nvfull level=34 task=24",
        ],
    );
    in_order(
        &logs["t12f"],
        &[
            "UPLEVEL GIFT bỏ qua giftcode: giftcode đã dùng trước đó",
            "UPLEVEL TASK12 mode=farm",
            "UPLEVEL EXPLOCK done name=nvt12f level=16 state=bật",
            "UPLEVEL TASK12 FARM pick id=174",
            "UPLEVEL TASK12 OKANE reward ok stone2 0 -> 10",
            "upgrade careful id=94 +0 stones=4",
            "upgrade ok id=94 +0 -> +1",
            "upgrade ok id=124 +0 -> +1",
            "UPLEVEL EXPLOCK done name=nvt12f level=16 state=tắt",
            "UPLEVEL DONE name=nvt12f",
        ],
    );
    let heroes = fk.heroes.borrow();
    for (u, h) in heroes.iter() {
        assert!(h.xu >= 0 && h.yen >= 0 && h.luong >= 0, "{}: tiêu quá số tiền có", u);
        assert!(!h.locked, "{}: còn khoá exp", u);
        // Okanechan's first entry takes 500 lượng.
        assert!(!h.sent.iter().any(|(_, cmd, p)| *cmd == 29 && p[1] == 24 && p[2] == 0), "{}", u);
    }
    // The upgrade itself never goes through the smith's menu: a blind click once cost 500 lượng.
    assert!(!heroes["t12f"].sent.iter().any(|(_, cmd, p)| *cmd == 29 && p[1] == 6));
    // The line dropped once, and the two private maps are left through a new login.
    assert!(heroes["full"].logins >= 4 && heroes["full"].deaths > 0);
}

/// Both parts ticked: straight on from task 23 to 32, without a new login in between.
#[test]
fn both_parts_in_one_go() {
    let Some(fk) = world() else { return };
    let csv = "username,password\nt23,secret-pass\nt29k,secret-pass\nt30d,secret-pass\nt26r,secret-pass\n";
    let (logs, done) = play(&fk, "both", csv, &["--legs", "1to35,35to49"]);
    in_order(
        &logs["t23"],
        &[
            "PHASE 1 → 35 xong, sang chặng 35 → 49",
            "UPLEVEL49 STEP 24:-1 -> 24:0", "+1 234:Địa đồ",
            "M35B HINT Địa đồ id=234",
            "Some((899, 360))",
            "M35B DÙNG Địa đồ id=234 lần 2/4 tại map 66 (899,360)",
            "UPLEVEL49 K37 BƯỚC 1",
            "UPLEVEL49 K37 BƯỚC 2",
            "K38 THẤY Tinh thể băng",
            "K38 đổi khu từ",
            "K38 ĐỔI KHU",
            "K39 BƯỚC 1",
            "STEP 27:1 -> 27:2",
            "UPLEVEL49 S41 BƯỚC 2",
            "S43 đổi khu từ",
            "không thấy Dù ma tinh anh",
            "S45 BƯỚC 1 -> Daily",
            "S45 BƯỚC 2 -> Boss",
            "TÀ THÚ server còn lượt=2",
            "SESSION TATHU bắt đầu map=15 killId=43",
            "S45 TÀ THÚ trả nhiệm vụ 1/1",
            "S47 BƯỚC 1",
            "S47 BƯỚC 2",
            "S49 CÂU lần 1",
            "S49 xin Cần câu Soba lần 1",
            "S49 CÂU lần 3",
            "+1 267:Guốc gỗ",
            "UPLEVEL DONE name=nvt23 level=49 task=33",
        ],
    );
    // The crystal came back in time: the zone is not left.
    in_order(&logs["t26r"], &["K38 THẤY Tinh thể băng", "STEP 26:1 -> 26:2"]);
    assert!(!logs["t26r"].contains("K38 đổi khu"), "{}", logs["t26r"]);
    assert!(logs["t29k"].contains("LỆNH BÀI server đã đổi bước") && !logs["t29k"].contains("S43 BƯỚC"), "{}", logs["t29k"]);
    assert_eq!(logs["t29k"].matches("LỆNH BÀI dùng").count(), 1);
    // Out of daily tasks: left for tomorrow, so the account is not finished.
    assert!(!done && logs["t30d"].contains("hết lượt NVHN hôm nay") && !logs["t30d"].contains("đã tạo marker"), "{}", logs["t30d"]);
    assert!(logs["t23"].contains("đã tạo marker"));
    assert!(fk.heroes.borrow()["t23"].logins <= 3, "one more login than the way out of the hidden map needs");
}

/// Hat, reindeer, check-in, own potions; and none of the bought ones below level 21.
#[test]
fn extras_from_the_settings() {
    let Some(fk) = world() else { return };
    let csv = "username,password\nt14r,secret-pass\nt33r,secret-pass\nt33,secret-pass\n";
    let flags = ["--legs", "1to35,35to49,49to6x", "--reindeer", "--lanh", "--lanh-any-hour", "--checkin", "--auto-hp", "90", "--hp-item", "16", "--auto-mp", "50", "--mp-item", "21"];
    let (logs, _) = play_for(&fk, "extras", csv, &flags, &[], Some(1));
    for u in ["t14r", "t33r"] {
        in_order(&logs[u], &["ĐIỂM DANH: ", "đã nhận xong"]);
        assert_eq!(logs[u].matches("ĐIỂM DANH: nv").count(), 2, "{}: once a day", u);
        assert_eq!(logs[u].matches("TUAN LOC mua id=742").count(), 1, "{}", u);
        in_order(&logs[u], &["NOEL dùng id=351 xong"]);
        in_order(&logs[u], &["TUAN LOC dùng id=742 xong"]);
        assert_eq!(logs[u].matches("LANH DUOC: mua").count(), 1, "{}: once in six hours", u);
        in_order(&logs[u], &["LANH DUOC: đã có hiệu ứng, lượng"]);
    }
    assert!(logs["t33"].contains("TUAN LOC thiếu lượng") && !logs["t33"].contains("TUAN LOC mua"));
    // Level 14 at the start: nothing bought until past 20.
    let young = logs["t14r"].split("level=21 ").next().unwrap();
    assert!(young.len() < logs["t14r"].len() && !young.contains("NOEL mua") && !young.contains("TUAN LOC") && !young.contains("LANH DUOC"));
    // Below level 50 the level-30 potion, then the chosen one.
    in_order(&logs["t33r"], &["mua Bình HP vừa id=15", "mua Bình HP lớn id=16"]);
    assert!(logs["t33r"].contains("mua Bình MP lớn id=21"));
}

/// All three parts: past the last quest it hunts on, map by map, and never calls itself finished.
#[test]
fn hunting_after_the_last_quest() {
    let Some(fk) = world() else { return };
    let csv = "username,password\nt32,secret-pass\nt33,secret-pass\n";
    let (logs, _) = play_for(&fk, "farm", csv, &["--legs", "1to35,35to49,49to6x", "--workers", "2"], &[], Some(1));
    in_order(&logs["t32"], &["+1 267:Guốc gỗ", "PHASE 35 → 49 xong, sang chặng 49 → 6x", "FARM6X level=49 ctaskId=33 map farm=68"]);
    in_order(
        &logs["t33"],
        &[
            // Phi tiêu: skill 14 (level 30) until 54, then 18.
            "skillId=14",
            "FARM6X level=49 ctaskId=33 map farm=68",
            "map farm=41",
            "map farm=42",
            "skillId=18",
            "FARM6X level=54",
            "map farm=62",
            "map farm=44",
            "map farm=24",
        ],
    );
    let log = &logs["t33"];
    assert!(log.contains("FARM6X PICK nhặt Đá cấp 6 id=5"), "{}", log);
    let last = log.lines().rfind(|l| l.contains("FARM6X DIAG")).unwrap();
    assert!(last.contains("{18: "), "{}", last);
    assert!(!log.contains("UPLEVEL DONE") && !log.contains("đã tạo marker"));
    // Junk is sold every time, whatever slot it lands in, and so is what was left in the bag.
    assert!(log.contains("LOOT id=192 Dây Chuyền Lục Bảo giá=5 -> bán"), "{}", log);
    let (picked, sold) = (log.matches("PICK nhặt Triệt Tà Tiêu id=117").count(), log.matches("LOOT id=117").count());
    assert!(sold > 3 && picked - sold <= 1, "picked {} sold {}", picked, sold);
}

/// Levels unticked on the web: only yên is taken there, and picking starts again right after.
#[test]
fn picking_up_by_level() {
    let Some(fk) = world() else { return };
    let off: Vec<(String, &str)> = (49..=55).map(|lv| (format!("p{}", lv), "0")).collect();
    let off: Vec<(&str, &str)> = off.iter().map(|(k, v)| (k.as_str(), *v)).collect();
    let (logs, _) = play_for(&fk, "pick", "username,password\nt33,secret-pass\n", &["--legs", "49to6x"], &off, Some(1));
    let (before, after) = logs["t33"].split_once("FARM6X level=56 ").expect("level 56");
    assert!(before.contains("nhặt đồ=false") && before.contains("FARM6X level=55 "), "{}", before);
    // Every weapon 117 picked up, near or far, is sold and logged.
    assert!(!before.contains("PICK nhặt") && !before.contains("LOOT id=117"), "{}", before);
    assert!(after.contains("nhặt đồ=true") && after.contains("PICK nhặt Đá cấp 6") && after.contains("LOOT id=117"), "{}", after);
}

/// 35 → 49 alone leaves a character that is not there yet, and says what is missing.
#[test]
fn second_part_alone() {
    let Some(fk) = world() else { return };
    let (logs, _) = play(&fk, "second", "username,password\nt05,secret-pass\nt31,secret-pass\n", &["--legs", "35to49", "--no-token"]);
    assert!(logs["t05"].contains("cần tích thêm chặng 1 → 35"), "{}", logs["t05"]);
    assert!(logs["t31"].contains("UPLEVEL DONE name=nvt31 level=49 task=33"), "{}", logs["t31"]);
    // Phi tiêu: the fire ring (13) is cast between attacks, the stealth (15) never.
    let heroes = fk.heroes.borrow();
    let cast = |id: u8| heroes["t31"].sent.iter().any(|(_, cmd, p)| *cmd == 41 && p[1] == id);
    assert!(cast(13) && !cast(15));
}

/// Without level-6 stones: xu buys the pieces, Okanechan gives the stones, map 39 only fills in.
#[test]
fn task12_buys_the_pieces_it_can_pay() {
    let Some(fk) = world() else { return };
    let csv = "username,password\nt12b,secret-pass\nt12p,secret-pass\n";
    let (logs, done) = play(&fk, "t12", csv, &[]);
    assert!(done);
    let buy = ["TASK12 mode=farm", "TASK12 buy id=174 shop=19"];
    let rest = ["OKANE reward ok", "upgrade ok id=174 +0 -> +1", "upgrade ok id=124 +0 -> +1", "UPLEVEL DONE"];
    in_order(&logs["t12b"], &[&buy[..], &["TASK12 buy id=124 shop=28"], &rest].concat());
    assert!(!logs["t12b"].split("OKANE reward ok").next().unwrap().contains("TASK12 FARM"), "nothing to farm before the reward");
    in_order(&logs["t12p"], &[&buy[..], &["RUST TASK12 không mua được id=124", "TASK12 FARM pick id=124"], &rest].concat());
    assert!(fk.heroes.borrow().values().all(|h| h.xu >= 0));
}

/// Every irreversible action has its switch, and off means not one such packet.
#[test]
fn switches_turn_irreversible_actions_off() {
    let Some(fk) = world() else { return };
    let csv = "username,password\nt00,secret-pass\nt12,secret-pass\n";
    let (logs, _) = play(&fk, "off", csv, &["--no-gift", "--no-sell", "--no-buy", "--no-upgrade"]);
    assert!(logs["t00"].contains("nhiệm vụ 3 phải mua thức ăn"), "{}", logs["t00"]);
    assert!(logs["t12"].contains("nhiệm vụ 12 phải nâng cấp đồ"), "{}", logs["t12"]);
    for (u, h) in fk.heroes.borrow().iter() {
        // Buy, sell, upgrade, gift code, mail.
        let bad: Vec<_> = h.sent.iter().filter(|(_, cmd, _)| matches!(cmd, 13 | 14 | 21 | 92 | -40)).collect();
        assert!(bad.is_empty(), "{}: {:?}", u, bad);
    }
}
