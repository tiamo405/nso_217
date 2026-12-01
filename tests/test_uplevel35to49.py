"""Kiểm thử tĩnh runtime uplevel35to49 (không cần server game).

- chia account / wrapper Windows / transform báo lỗi khi needle sai (như test_uplevel1to35);
- ctaskId của các nhiệm vụ mới: liên tiếp 24..32, không trùng nhiệm vụ cũ 18..23 của uplevel35;
- đối chiếu hằng số NPC/map/quái/vật phẩm trong code với dữ liệu server cache trong RMS (vjdata/vjmap/vjitem)
  nếu máy có sẵn một home worker đã đăng nhập (bỏ qua nếu không có);
- logic thuần Java (đọc gợi ý Địa đồ) chạy trên bản build (bỏ qua nếu chưa build).
"""
import csv
import os
import re
import shutil
import struct
import subprocess
import tempfile
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
RUNTIME = ROOT / "uplevel35to49"
TASK_DIR = RUNTIME / "src" / "tasks"

# ctaskId -> (lớp, NPC giao/trả, map làng, [map của từng bước giữa theo bảng server])
EXPECTED = {
    24: ("TaskMatsurugiTreasure35", 23, 48, [-2, -2]),
    25: ("TaskKirin37", 19, 10, [-2, 13, 52]),
    26: ("TaskKirin38", 19, 10, [-2, 64]),
    27: ("TaskKirin39", 19, 10, [-2, 14]),
    28: ("TaskSoba41", 20, 38, [-2, 14, 15]),
    29: ("TaskSoba43", 20, 38, [-2, 15]),
    30: ("TaskSoba45", 20, 38, [-2, -2, -2]),
    31: ("TaskSoba47", 20, 38, [-2, 16, 68]),
    32: ("TaskSoba49", 20, 38, [-2, 38]),
}
MOBS = {37: "Rết tinh", 38: "Dơi vàng", 41: "Dơi lửa", 42: "Ốc ma", 43: "Chuột chũi", 44: "Dù ma",
        47: "Cá hổ", 48: "Rắn tía"}
ITEMS = {233: "Địa đồ", 234: "Địa đồ", 235: "Địa đồ", 236: "Tinh thể băng", 237: "Tinh thể băng",
         238: "Xác dơi lửa", 239: "Xác dơi lửa", 264: "Giỏ Cá hổ", 265: "Giỏ Rắn tía", 266: "Cần câu",
         267: "Guốc gỗ", 663: "Lệnh bài hoàn thành"}
NPCS = {19: "Kirin", 20: "Soba", 23: "Matsurugi", 25: "Rikudou"}


def task_ids_in(directory: Path) -> dict[str, int]:
    out = {}
    for path in directory.glob("*.java"):
        match = re.search(r'TASK_ID = Integer\.getInteger\("[^"]+", (\d+)\)', path.read_text(encoding="utf-8"))
        if match:
            out[path.stem] = int(match.group(1))
    return out


def find_rms_home() -> Path | None:
    for pattern in ("uplevel35to49/workers/*/home/.nso-headless-rms", "uplevel1to35/workers/*/home/.nso-headless-rms",
                    "uplevel35/workers/*/home/.nso-headless-rms"):
        for path in sorted(ROOT.glob(pattern)):
            if (path / "vjdata.rs").is_file() and (path / "vjmap.rs").is_file() and (path / "vjitem.rs").is_file():
                return path
    return None


class Reader:
    def __init__(self, data: bytes) -> None:
        self.b, self.p = data, 0

    def i8(self) -> int:
        v = struct.unpack_from(">b", self.b, self.p)[0]
        self.p += 1
        return v

    def u8(self) -> int:
        v = self.b[self.p]
        self.p += 1
        return v

    def i16(self) -> int:
        v = struct.unpack_from(">h", self.b, self.p)[0]
        self.p += 2
        return v

    def i32(self) -> int:
        v = struct.unpack_from(">i", self.b, self.p)[0]
        self.p += 4
        return v

    def utf(self) -> str:
        n = struct.unpack_from(">H", self.b, self.p)[0]
        self.p += 2
        v = self.b[self.p:self.p + n].decode("utf-8")
        self.p += n
        return v


def load_rms(home: Path) -> dict:
    """Giải mã giống Controller.gameAA/gameAC/gameAD (item, map/npc/mob, bảng nhiệm vụ)."""
    r = Reader((home / "vjitem.rs").read_bytes())
    r.i8()
    for _ in range(r.u8()):
        r.utf()
        r.i8()
    items = {}
    for i in range(r.i16()):
        r.i8(); r.i8()
        name = r.utf(); r.utf()
        r.i8(); r.i16(); r.i16(); r.u8()
        items[i] = name
    r = Reader((home / "vjmap.rs").read_bytes())
    r.i8()
    maps = [r.utf() for _ in range(r.u8())]
    npcs = {}
    for i in range(r.i8()):
        npcs[i] = r.utf()
        r.i16(); r.i16(); r.i16()
        for _ in range(r.i8()):
            for _ in range(r.i8()):
                r.utf()
    mobs = {}
    for i in range(r.i16()):
        r.i8()
        mobs[i] = r.utf()
        r.i32(); r.i8(); r.i8()
    r = Reader((home / "vjdata.rs").read_bytes())
    r.i8()
    for _ in range(5):
        r.p += 4 + r.i32()
    tasks = []
    for _ in range(r.i8()):
        tasks.append([(r.i8(), r.i8()) for _ in range(r.i8())])
    return {"items": items, "maps": maps, "npcs": npcs, "mobs": mobs, "tasks": tasks}


class Uplevel35to49Test(unittest.TestCase):
    def test_task_ids_are_contiguous_and_unique(self):
        new_ids = task_ids_in(TASK_DIR)
        old_ids = task_ids_in(ROOT / "uplevel35" / "src" / "tasks")
        self.assertEqual(sorted(new_ids.values()), list(range(24, 33)))
        self.assertEqual(len(set(new_ids.values())), len(new_ids))
        self.assertEqual(max(old_ids.values()), 23)
        self.assertFalse(set(new_ids.values()) & set(old_ids.values()))
        for task_id, (cls, *_rest) in EXPECTED.items():
            self.assertEqual(new_ids[cls], task_id, cls)

    def test_all_tasks_registered(self):
        main = (RUNTIME / "src" / "Uplevel35to49.java").read_text(encoding="utf-8")
        for cls, *_ in EXPECTED.values():
            self.assertIn(f"new {cls}()", main)

    def test_code_matches_server_task_table(self):
        home = find_rms_home()
        if home is None:
            self.skipTest("chưa có home worker đã tải dữ liệu game (RMS)")
        data = load_rms(home)
        for task_id, (cls, npc, village, step_maps) in EXPECTED.items():
            row = data["tasks"][task_id]
            self.assertEqual(row[0], (npc, village), f"ctaskId {task_id} NPC giao")
            self.assertEqual(row[-1], (npc, village), f"ctaskId {task_id} NPC trả")
            self.assertEqual([m for _npc, m in row[1:-1]], step_maps, f"ctaskId {task_id} map từng bước")
            source = (TASK_DIR / f"{cls}.java").read_text(encoding="utf-8")
            for step_map in step_maps:
                if step_map >= 0:
                    self.assertRegex(source, rf"(= {step_map};|, {step_map}\)\.intValue\(\);)", f"{cls} thiếu map {step_map}")
        self.assertEqual(data["tasks"][33][0][0], 22, "ctaskId 33 (ngoài phạm vi) là Guriin")
        for mob_id, name in MOBS.items():
            self.assertEqual(data["mobs"][mob_id], name)
        for item_id, name in ITEMS.items():
            self.assertEqual(data["items"][item_id], name)
        for npc_id, name in NPCS.items():
            self.assertEqual(data["npcs"][npc_id], name)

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
            env.update(
                UPLEVEL35TO49_ACCOUNT_CSV=str(account_csv),
                UPLEVEL35TO49_WORKERS_DIR=str(workers_dir),
                UPLEVEL35TO49_SKIP_BUILD="1",
                UPLEVEL35TO49_PROXY_FILE=str(temp / "no-proxy.txt"),
            )
            subprocess.run([str(RUNTIME / "scripts/build-workers.sh"), "2"], cwd=ROOT, env=env,
                           check=True, stdout=subprocess.DEVNULL)
            first = (workers_dir / "worker-01/account.csv").read_text().splitlines()
            second = (workers_dir / "worker-02/account.csv").read_text().splitlines()
            self.assertEqual(first, ["username,password", "user0,pass0", "user2,pass2"])
            self.assertEqual(second, ["username,password", "user1,pass1"])

    def test_transforms_fail_loudly_on_missing_needle(self):
        with tempfile.TemporaryDirectory() as temp_dir:
            temp = Path(temp_dir)
            for name in ("AccountAutoManager.java", "Controller.java", "As35.java", "Uplevel35.java",
                         "AutoNvhn.java", "TaThu.java"):
                (temp / name).write_text("class X {}\n", encoding="utf-8")
            result = subprocess.run(["python3", str(RUNTIME / "transforms/apply.py"), str(temp)],
                                    capture_output=True, text=True)
            self.assertNotEqual(result.returncode, 0)
            self.assertIn("uplevel35to49 transform lỗi", result.stderr)

    def test_old_modules_untouched_by_build(self):
        build = (RUNTIME / "scripts/build.sh").read_text(encoding="utf-8")
        # Chỉ ghi vào thư mục staging; đọc (không sửa) uplevel/, uplevel35/, optimized-runtime/.
        self.assertIn('"$UPLEVEL_DIR/scripts/apply-transforms.sh" "$WORK_SRC_DIR"', build)
        self.assertIn('python3 "$RUNTIME_DIR/transforms/apply.py" "$WORK_SRC_DIR"', build)
        self.assertNotIn("uplevel35/patches", build.replace("# ", ""))

    def test_windows_wrappers_exist_with_crlf(self):
        for name in ("build", "build-workers", "start-workers", "stop-workers", "status-workers", "logs-workers"):
            data = (RUNTIME / "scripts" / f"{name}.cmd").read_bytes()
            self.assertIn(b"\r\n", data, name)
            self.assertIn(f"uplevel35to49 {name}".encode(), data)
        win = (ROOT / "windows/nso_win.py").read_text(encoding="utf-8")
        self.assertIn('"uplevel35to49"', win)

    def test_monitor_knows_runtime(self):
        server = (ROOT / "uplevel_monitor/server.py").read_text(encoding="utf-8")
        self.assertIn('"uplevel35to49": Path(', server)
        self.assertIn('"uplevel35to49": ("UPLEVEL35 STATE ",)', server)

    def test_java_pure_helpers(self):
        classes = RUNTIME / "build" / "classes"
        if not (classes / "TaskMatsurugiTreasure35.class").is_file() or shutil.which("javac") is None:
            self.skipTest("chưa build uplevel35to49")
        with tempfile.TemporaryDirectory() as temp_dir:
            temp = Path(temp_dir)
            (temp / "Uplevel49PureTest.java").write_text('''
public class Uplevel49PureTest {
    static void check(boolean ok, String what) { if (!ok) throw new RuntimeException("FAIL " + what); }
    public static void main(String[] a) {
        TileMap.mapNames = new String[70];
        TileMap.mapNames[66] = "Khe núi Chorochoro";
        TileMap.mapNames[52] = "Rừng Kappa";
        int[] p = TaskMatsurugiTreasure35.parseHint("Hãy đến Khe núi Chorochoro tọa độ X: 899 Y: 360", 34);
        check(p != null && p[0] == 66 && p[1] == 899 && p[2] == 360, "parseHint map+xy");
        p = TaskMatsurugiTreasure35.parseHint("(1767, 432)", 52);
        check(p != null && p[0] == 52 && p[1] == 1767 && p[2] == 432, "parseHint default map");
        check(TaskMatsurugiTreasure35.parseHint("không có số", 52) == null, "parseHint none");
        check(TaskMatsurugiTreasure35.spotFor(233)[1] == 52 && TaskMatsurugiTreasure35.spotFor(234)[1] == 66
                && TaskMatsurugiTreasure35.spotFor(235)[1] == 34 && TaskMatsurugiTreasure35.spotFor(232) == null,
                "spotFor");
        check(Uplevel49Kit.today().length() == 8, "today");
        System.out.println("OK");
    }
}
''', encoding="utf-8")
            subprocess.run(["javac", "-encoding", "UTF-8", "-cp", str(classes), "-d", str(temp),
                            str(temp / "Uplevel49PureTest.java")], check=True, capture_output=True)
            result = subprocess.run(["java", "-Djava.awt.headless=true", "-cp", f"{temp}{os.pathsep}{classes}",
                                     "Uplevel49PureTest"], capture_output=True, text=True, timeout=60)
            self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
            self.assertIn("OK", result.stdout)


if __name__ == "__main__":
    unittest.main()
