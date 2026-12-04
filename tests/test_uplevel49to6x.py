"""Kiểm thử tĩnh runtime uplevel49to6x (giai đoạn farm sau nhiệm vụ 32, không cần server game).

- bảng đồ 5x / đá / sách 48 / skill lv50 trong code khớp dữ liệu server cache trong RMS (vjitem.rs, vjskill.rs)
  nếu máy có home worker đã đăng nhập (bỏ qua nếu không có);
- helper chọn đồ cần nhặt / bán chạy trên bản build (bỏ qua nếu chưa build);
- transform báo lỗi khi needle sai, wrapper Windows, monitor biết runtime, chia account.
"""
import csv
import os
import re
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

from tests.test_uplevel35to49 import Reader, find_rms_home

ROOT = Path(__file__).resolve().parents[1]
RUNTIME = ROOT / "uplevel49to6x"
GEAR_SRC = RUNTIME / "src" / "Uplevel6xGear.java"

# id -> (type/ô, gender, level, tên)
GEAR = {
    98: (1, 2, 50, "Mộ Danh Kiếm"), 118: (1, 2, 50, "Nhất Dương Tiêu"), 103: (1, 2, 50, "Phượng Hoàng Dao"),
    113: (1, 2, 50, "Thiên Ý Cung"), 108: (1, 2, 50, "Thanh Long Đao"), 123: (1, 2, 50, "Phong Vũ Lôi Quạt"),
    132: (8, 1, 51, "Kim Giáp Ngoa"), 133: (8, 0, 51, "Kim Giáp Ngoa"), 178: (9, 2, 52, "Bùa Vạn Phước"),
    142: (6, 1, 53, "Kim Giáp"), 143: (6, 0, 53, "Kim Giáp"), 183: (7, 2, 54, "Thạch Anh Bội"),
    152: (4, 1, 55, "Kim Triền Thủ"), 153: (4, 0, 55, "Kim Triền Thủ"), 188: (5, 2, 56, "Nhẫn Kim cương"),
    162: (2, 1, 57, "Kim Giáp Y"), 163: (2, 0, 57, "Kim Giáp Y"), 193: (3, 2, 58, "Dây Chuyền Hồng Bảo"),
    172: (0, 1, 59, "Ngân Bội Tuyến"), 173: (0, 0, 59, "Ngân Hoa Trâm"),
}
WEAPON_BY_CLASS = [-1, 98, 118, 103, 113, 108, 123]


def load_items(home: Path) -> dict[int, tuple[int, int, int, str]]:
    """vjitem.rs như Controller: type, gender, name, description, level, iconID, part, isUpToUp."""
    r = Reader((home / "vjitem.rs").read_bytes())
    r.i8()
    for _ in range(r.u8()):
        r.utf()
        r.i8()
    items = {}
    for i in range(r.i16()):
        kind, gender = r.i8(), r.i8()
        name = r.utf()
        r.utf()
        level = r.i8()
        r.i16(); r.i16(); r.u8()
        items[i] = (kind, gender, level, name)
    return items


def load_skills(home: Path) -> dict[int, list[tuple[int, str, int, int, list[int]]]]:
    """vjskill.rs như Controller.gameAB: classId -> [(id, tên, maxPoint, type, [level từng point])]."""
    r = Reader((home / "vjskill.rs").read_bytes())
    r.i8()
    for _ in range(r.i8()):
        r.utf()
    out = {}
    for class_id in range(r.u8()):
        r.utf()
        templates = []
        for _ in range(r.i8()):
            tid, name, max_point, kind = r.i8(), r.utf(), r.i8(), r.i8()
            r.i16(); r.utf()
            levels = []
            for _ in range(r.i8()):
                r.i16(); r.i8()
                levels.append(r.i8())
                r.i16(); r.i32(); r.i16(); r.i16(); r.i8()
                for _ in range(r.i8()):
                    r.i16(); r.i8()
            templates.append((tid, name, max_point, kind, levels))
        out[class_id] = templates
    return out


def java_array(name: str) -> list[int]:
    match = re.search(rf"int\[\] {name} = \{{([^}}]*)\}};", GEAR_SRC.read_text(encoding="utf-8"))
    return [int(v) for v in match.group(1).split(",")]


class Uplevel49to6xTest(unittest.TestCase):
    def test_code_tables_match_spec(self):
        self.assertEqual(java_array("WEAPON_BY_CLASS"), WEAPON_BY_CLASS)
        self.assertEqual(sorted(java_array("ARMOR")), sorted(i for i, g in GEAR.items() if g[0] != 1))
        self.assertEqual(java_array("STONES"), [4, 5])

    def test_tables_match_server_rms(self):
        home = find_rms_home()
        if home is None or not (home / "vjskill.rs").is_file():
            self.skipTest("chưa có home worker đã tải dữ liệu game (RMS)")
        items = load_items(home)
        for item_id, (kind, gender, level, name) in GEAR.items():
            self.assertEqual(items[item_id][:3], (kind, gender, level), item_id)
            self.assertEqual(items[item_id][3].strip(), name, item_id)
        self.assertEqual(items[4][3], "Đá cấp 5")
        self.assertEqual(items[5][3], "Đá cấp 6")
        self.assertEqual(items[48], (27, 2, 50, "Sách võ công Choukouhirenzo"))
        skills = load_skills(home)
        tid, name, max_point, kind, levels = skills[1][8]
        self.assertEqual((name, max_point, kind), ("Chiêu Choukouhirenzo", 12, 1))
        self.assertEqual(levels[:4], [50, 50, 51, 52])
        # Quy tắc chung Uplevel6xSkills.skill50: mỗi phái có đúng 1 skill type 1 với skills[0].level == 50, ở index 8.
        for class_id in range(1, 7):
            hits = [i for i, t in enumerate(skills[class_id]) if t[3] == 1 and t[4] and t[4][0] == 50]
            self.assertEqual(hits, [8], class_id)
        # Thức ăn lv50 (Uplevel35Support.foodLevelFor chặn ở 50) có trong dữ liệu.
        self.assertTrue(any(v[0] == 18 and v[2] == 50 for v in items.values()))

    def test_transforms_fail_loudly_on_missing_needle(self):
        with tempfile.TemporaryDirectory() as temp_dir:
            temp = Path(temp_dir)
            for name in ("Uplevel35to49.java", "As35.java", "AccountAutoManager.java", "M35HpPotions.java"):
                (temp / name).write_text("class X {}\n", encoding="utf-8")
            result = subprocess.run(["python3", str(RUNTIME / "transforms/apply.py"), str(temp)],
                                    capture_output=True, text=True)
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("uplevel49to6x transform lỗi", result.stderr)

    def test_build_reuses_uplevel35to49_without_touching_it(self):
        build = (RUNTIME / "scripts/build.sh").read_text(encoding="utf-8")
        self.assertIn('python3 "$UPLEVEL35TO49_DIR/transforms/apply.py" "$WORK_SRC_DIR"', build)
        self.assertIn('python3 "$RUNTIME_DIR/transforms/apply.py" "$WORK_SRC_DIR"', build)
        self.assertIn('copy_new_classes "$UPLEVEL35TO49_DIR/src" "uplevel35to49/src"', build)
        common = (RUNTIME / "scripts/common.sh").read_text(encoding="utf-8")
        self.assertIn("-Dnso.runtime=uplevel49to6x", common)
        self.assertIn("account-49to6x.csv", common)

    def test_build_workers_splits_round_robin_without_build(self):
        with tempfile.TemporaryDirectory() as temp_dir:
            temp = Path(temp_dir)
            account_csv = temp / "accounts.csv"
            workers_dir = temp / "workers"
            with account_csv.open("w", newline="") as output:
                writer = csv.writer(output, lineterminator="\n")
                writer.writerow(("username", "password"))
                for index in range(3):
                    writer.writerow((f"user{index}", f"pass{index}"))
            env = os.environ.copy()
            env.update(UPLEVEL49TO6X_ACCOUNT_CSV=str(account_csv), UPLEVEL49TO6X_WORKERS_DIR=str(workers_dir),
                       UPLEVEL49TO6X_SKIP_BUILD="1", UPLEVEL49TO6X_PROXY_FILE=str(temp / "no-proxy.txt"))
            subprocess.run([str(RUNTIME / "scripts/build-workers.sh"), "2"], cwd=ROOT, env=env,
                           check=True, stdout=subprocess.DEVNULL)
            self.assertEqual((workers_dir / "worker-01/account.csv").read_text().splitlines(),
                             ["username,password", "user0,pass0", "user2,pass2"])

    def test_windows_wrappers_and_monitor(self):
        for name in ("build", "build-workers", "start-workers", "stop-workers", "status-workers", "logs-workers"):
            data = (RUNTIME / "scripts" / f"{name}.cmd").read_bytes()
            self.assertIn(b"\r\n", data, name)
            self.assertIn(f"uplevel49to6x {name}".encode(), data)
        self.assertIn('elif name == "uplevel49to6x":', (ROOT / "windows/nso_win.py").read_text(encoding="utf-8"))
        server = (ROOT / "uplevel_monitor/server.py").read_text(encoding="utf-8")
        self.assertIn('"uplevel49to6x": Path(', server)
        self.assertIn('"uplevel49to6x": ("UPLEVEL35 STATE ",)', server)
        self.assertIn('data-rt="uplevel49to6x"', (ROOT / "uplevel_monitor/static/index.html").read_text(encoding="utf-8"))

    def test_java_pure_helpers(self):
        classes = RUNTIME / "build" / "classes"
        if not (classes / "Uplevel6xGear.class").is_file() or shutil.which("javac") is None:
            self.skipTest("chưa build uplevel49to6x")
        with tempfile.TemporaryDirectory() as temp_dir:
            temp = Path(temp_dir)
            (temp / "Gear6xPureTest.java").write_text('''
public class Gear6xPureTest {
    static void check(boolean ok, String what) { if (!ok) throw new RuntimeException("FAIL " + what); }
    // wantGear(id, type, gender, level, clevel, cgender, classId, equippedLevel)
    static boolean want(int id, int type, int gender, int level, int clevel, int cgender, int cls, int eq) {
        return Uplevel6xGear.wantGear(id, type, gender, level, clevel, cgender, cls, eq);
    }
    public static void main(String[] a) {
        // lv51 nam kiếm, đang mặc giày Thô Bố lv? (1x) + bùa 174: thiếu giày; bùa lv52 chưa đủ level
        check(want(132, 8, 1, 51, 51, 1, 1, 12), "lv51 cần giày");
        check(!want(178, 9, 2, 52, 51, 1, 1, 12), "lv51 chưa cần bùa");
        // lv52 chưa nhặt được giày: cần cả giày lẫn bùa
        check(want(132, 8, 1, 51, 52, 1, 1, 12) && want(178, 9, 2, 52, 52, 1, 1, 12), "lv52 giày + bùa");
        // đã mặc 5x thì không nhặt lại
        check(!want(132, 8, 1, 51, 55, 1, 1, 51), "đã mặc giày 5x");
        check(!want(98, 1, 2, 50, 55, 1, 1, 50), "đã mặc vũ khí 5x");
        check(want(98, 1, 2, 50, 50, 0, 1, 12), "vũ khí kiếm cho kiếm, giới tính nào cũng được");
        check(want(98, 1, 2, 50, 50, 1, 1, -1), "ô vũ khí trống");
        // sai phái / sai giới tính
        check(!want(118, 1, 2, 50, 60, 1, 1, 12), "tiêu cho kiếm");
        check(want(118, 1, 2, 50, 60, 1, 2, 12), "tiêu cho phái tiêu");
        check(!want(133, 8, 0, 51, 60, 1, 1, 12), "giày nữ cho nam");
        check(want(133, 8, 0, 51, 60, 0, 1, 12), "giày nữ cho nữ");
        check(!want(124, 8, 1, 10, 60, 1, 1, -1), "đồ ngoài bảng");
        // đá: chỉ 4, 5
        for (int id = 0; id < 12; id++) {
            check(Uplevel6xGear.wantStone(id) == (id == 4 || id == 5), "đá " + id);
        }
        // bán: chỉ đồ bảng 5x chưa khóa giá 5; đồ 1x (vũ khí 94, bùa 174, giày 124/125) không bao giờ bán
        check(Uplevel6xGear.isJunk(132, false, 5), "giày 5x rác");
        check(!Uplevel6xGear.isJunk(132, false, 6), "giày 5x có chỉ số");
        check(!Uplevel6xGear.isJunk(132, true, 5), "giày 5x đã khóa");
        int[] old = {94, 174, 124, 125, 4, 5};
        for (int i = 0; i < old.length; i++) {
            check(!Uplevel6xGear.isJunk(old[i], false, 5), "không bán " + old[i]);
        }
        System.out.println("OK");
    }
}
''', encoding="utf-8")
            cp = f"{classes}{os.pathsep}{temp}"
            subprocess.run(["javac", "-nowarn", "-cp", str(classes), "-d", str(temp), str(temp / "Gear6xPureTest.java")],
                           check=True, capture_output=True)
            result = subprocess.run(["java", "-cp", cp, "Gear6xPureTest"], capture_output=True, text=True)
            self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
            self.assertIn("OK", result.stdout)


if __name__ == "__main__":
    unittest.main()
