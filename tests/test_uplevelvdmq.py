"""Kiểm thử tĩnh runtime uplevelvdmq (không cần server game).

- id vật phẩm / mặt nạ / phù trong VdmqFarm khớp vjitem.rs của worker đã đăng nhập (bỏ qua nếu chưa có);
- delllllllllll.txt không chứa đồ cần giữ;
- transform báo lỗi khi needle sai;
- monitor biết runtime uplevelvdmq và đọc vdmqItems.
"""
import re
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

from tests.test_uplevel49to6x import load_items

ROOT = Path(__file__).resolve().parents[1]
SRC = (ROOT / "uplevelvdmq" / "src" / "VdmqFarm.java").read_text(encoding="utf-8")
NAMES = {455: "tử tinh thạch sơ cấp", 456: "tử tinh thạch trung cấp", 454: "chuyển tinh thạch",
         575: "linh lang hồ điệp", 573: "lục thanh hoa", 574: "tử linh liên hoa", 778: "thông linh thảo",
         613: "jiraiya", 614: "konan", 538: "thiên nhãn phù"}


def rms_home() -> Path | None:
    for path in sorted(ROOT.glob("uplevelvdmq/workers/*/home/.nso-headless-rms")):
        if (path / "vjitem.rs").is_file():
            return path
    return None


class VdmqTest(unittest.TestCase):
    def test_item_list_in_source(self):
        ids = [int(x) for x in re.search(r"ITEMS = \{([^}]*)\}", SRC).group(1).split(",")]
        self.assertEqual(ids, [455, 456, 454, 575, 573, 577, 574, 778])

    def test_no_exp_threshold(self):
        # quái map 139 lv64, rớt đồ khi chênh <= 7 lv -> bật Không nhận kinh nghiệm từ lv71; Tajima npc 12 menu 6
        self.assertIn('getInteger("nso.vdmq.noExpLevel", 71)', SRC)
        self.assertIn("TAJIMA_NPC = 12", SRC)
        self.assertIn("NO_EXP_MENU = 6", SRC)

    def test_delete_list_keeps_farm_items(self):
        dell = {int(x) for x in re.split(r"[;\s]+", (ROOT / "delllllllllll.txt").read_text()) if x}
        keep = {455, 456, 454, 575, 573, 577, 574, 778, 613, 614, 538} | set(range(13, 23))
        self.assertFalse(dell & keep, "delllllllllll.txt chứa đồ VDMQ / mặt nạ / phù / bình")

    def test_ids_match_server_data(self):
        home = rms_home()
        if home is None:
            self.skipTest("chưa có worker uplevelvdmq đã đăng nhập")
        items = load_items(home)
        for item_id, name in NAMES.items():
            self.assertIn(name, items[item_id][3].lower(), item_id)
        self.assertEqual(items[613][1], 1)  # Jiraiya: nam
        self.assertEqual(items[614][1], 0)  # Konan: nữ

    def test_transform_fails_on_missing_needle(self):
        with tempfile.TemporaryDirectory() as tmp:
            for name in ("Uplevel35to49", "As35", "Auto", "Code", "Controller", "UplevelStatus",
                         "AccountAutoManager"):
                Path(tmp, name + ".java").write_text("class X {}\n", encoding="utf-8")
            run = subprocess.run([sys.executable, str(ROOT / "uplevelvdmq" / "transforms" / "apply.py"), tmp],
                                 capture_output=True, text=True)
            self.assertNotEqual(run.returncode, 0)
            self.assertIn("uplevelvdmq transform lỗi", run.stderr)

    def test_monitor(self):
        sys.path.insert(0, str(ROOT / "uplevel_monitor"))
        import server
        self.assertIn("uplevelvdmq", server.RUNTIMES)
        self.assertEqual(server.parse_vdmq_items("455:3,456:0,x"),
                         [{"id": 455, "name": "Tử tinh thạch sơ cấp", "qty": 3},
                          {"id": 456, "name": "Tử tinh thạch trung cấp", "qty": 0}])
        gains = [i["gain"] for i in server.parse_vdmq_items("455:5,456:2,454:0", "455:3,456:2")]
        self.assertEqual(gains, [2, 0, 0])


if __name__ == "__main__":
    unittest.main()
