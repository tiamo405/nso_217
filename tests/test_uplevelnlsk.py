"""Kiểm thử tĩnh runtime uplevelnlsk (không cần server game).

- item-nlsk.txt đọc được, id khớp vjitem.rs (bỏ qua nếu chưa có worker đã đăng nhập);
- delllllllllll.txt không chứa đồ cần giữ;
- transform báo lỗi khi needle sai;
- monitor biết runtime uplevelnlsk và tên vật phẩm.
"""
import re
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

from tests.test_uplevel49to6x import load_items

ROOT = Path(__file__).resolve().parents[1]
SRC = (ROOT / "uplevelnlsk" / "src" / "NlskFarm.java").read_text(encoding="utf-8")
NAMES = {481: "trái châu", 482: "dây kim tuyến", 831: "chuông vàng", 666: "bơ", 667: "kem", 668: "đường bột",
         613: "jiraiya", 614: "konan", 538: "thiên nhãn phù"}


def item_ids() -> list[int]:
    return [int(x) for x in re.split(r"[;,\s]+", (ROOT / "item-nlsk.txt").read_text()) if x]


def rms_home() -> Path | None:
    for pattern in ("uplevelnlsk/workers/*/home/.nso-headless-rms", "*/workers/*/home/.nso-headless-rms"):
        for path in sorted(ROOT.glob(pattern)):
            if (path / "vjitem.rs").is_file():
                return path
    return None


class NlskTest(unittest.TestCase):
    def test_item_file(self):
        self.assertEqual(item_ids(), [481, 482, 831, 666, 667, 668])
        self.assertIn('getResourceAsStream("/item-nlsk.txt")', SRC)

    def test_map_and_defaults(self):
        self.assertIn('getInteger("nso.nlsk.map", 53)', SRC)
        self.assertIn("TAJIMA_NPC = 12", SRC)
        self.assertIn("NO_EXP_MENU = 6", SRC)
        self.assertIn("PHU_ID = 538", SRC)
        self.assertIn('getInteger("nso.nlsk.noExpLevel", 71)', SRC)

    def test_delete_list_keeps_farm_items(self):
        dell = {int(x) for x in re.split(r"[;\s]+", (ROOT / "delllllllllll.txt").read_text()) if x}
        keep = set(item_ids()) | {613, 614, 538} | set(range(13, 23))
        self.assertFalse(dell & keep, "delllllllllll.txt chứa đồ NLSK / mặt nạ / phù / bình")

    def test_ids_match_server_data(self):
        home = rms_home()
        if home is None:
            self.skipTest("chưa có worker đã đăng nhập")
        items = load_items(home)
        for item_id, name in NAMES.items():
            self.assertIn(name, items[item_id][3].lower(), item_id)

    def test_transform_fails_on_missing_needle(self):
        with tempfile.TemporaryDirectory() as tmp:
            for name in ("Uplevel35to49", "As35", "Auto", "Code", "Controller", "UplevelStatus",
                         "AccountAutoManager"):
                Path(tmp, name + ".java").write_text("class X {}\n", encoding="utf-8")
            run = subprocess.run([sys.executable, str(ROOT / "uplevelnlsk" / "transforms" / "apply.py"), tmp],
                                 capture_output=True, text=True)
            self.assertNotEqual(run.returncode, 0)
            self.assertIn("uplevelnlsk transform lỗi", run.stderr)

    def test_monitor(self):
        sys.path.insert(0, str(ROOT / "uplevel_monitor"))
        import server
        self.assertIn("uplevelnlsk", server.RUNTIMES)
        self.assertEqual([i["name"] for i in server.parse_vdmq_items("481:2,668:0")], ["Trái châu", "Đường bột"])


if __name__ == "__main__":
    unittest.main()
