#!/usr/bin/env python3
"""Vá nguồn đã ghép cho runtime uplevelnlsk (chạy SAU uplevel49to6x/transforms/apply.py và sau khi copy
uplevelnlsk/src vào staging). Không sửa file nào ngoài staging.

    python3 uplevelnlsk/transforms/apply.py <work_src_dir>

Mỗi bước tìm đúng số chỗ cần thay; không khớp -> thoát lỗi (module cũ đã đổi, cần cập nhật).

- Uplevel35to49: mọi nhân vật đều PHASE_RUN / hasTaskWork (farm NLSK, không làm nhiệm vụ, không bỏ qua).
- As35: NlskFarm.tick ngay sau hồi sinh (trước Nấm linh chi / Mũ Noel / nhiệm vụ); UplevelStatus runtime.
- Auto: bỏ quái ngoài khoảng level cấu hình ở map farm (chọn mục tiêu + mục tiêu phụ của skill lan).
- Code.fieldAA(ItemTemplate): nhặt đồ trong item-nlsk.txt / vật phẩm sự kiện / bình 5x.
- Controller: menu động cmd 63 -> NlskFarm.onServerMenu (chọn "Mở rương" ở Kamakura theo chữ).
- UplevelStatus: vdmqItems (số lượng vật phẩm trong túi) và vdmqNoExp (on/off) — dùng chung khóa với
  uplevelvdmq để uplevel_monitor hiện cột vật phẩm.
- AccountAutoManager: UplevelStatus runtime=uplevelnlsk.
- Controller: danh sách nhân vật xếp level giảm dần (NlskRoster) -> luôn chơi nhân vật level cao nhất.
"""
from __future__ import annotations

import pathlib
import sys


def replace(path: pathlib.Path, needle: str, replacement: str, what: str, count: int = 1) -> None:
    src = path.read_text(encoding="utf-8")
    found = src.count(needle)
    if found != count:
        raise SystemExit(f"uplevelnlsk transform lỗi: {path.name}: cần đúng {count} chỗ '{what}', thấy {found}")
    path.write_text(src.replace(needle, replacement), encoding="utf-8")


def main(argv: list[str]) -> int:
    if len(argv) != 2:
        print(__doc__, file=sys.stderr)
        return 2
    w = pathlib.Path(argv[1])
    replace(w / "Uplevel35to49.java",
            "        if (me.ctaskId < FIRST_TASK) {\n            return PHASE_BEFORE;\n        }\n", "",
            "Uplevel35to49.phase PHASE_BEFORE")
    replace(w / "Uplevel35to49.java", "        return me != null && me.ctaskId >= FIRST_TASK;\n",
            "        return me != null;\n", "Uplevel35to49.hasTaskWork (bản 49to6x)")

    replace(w / "Uplevel35to49.java", "            Uplevel49Session.onServerText(kind, safe);\n",
            "            Uplevel49Session.onServerText(kind, safe);\n            NlskFarm.onServerText(kind, safe);\n",
            "Uplevel35to49.onServerText")

    as35 = w / "As35.java"
    replace(as35, '        UplevelStatus.start("UPLEVEL35", "uplevel49to6x");\n',
            '        UplevelStatus.start("UPLEVEL35", "uplevelnlsk");\n', "As35 UplevelStatus")
    needle = "        if (!this.support.ensureMushroom(me)) {\n"
    replace(as35, needle,
            "        if (NlskFarm.tick(this, this.support, me)) {\n            return;\n        }\n" + needle,
            "As35.fieldAA ensureMushroom")

    auto = w / "Auto.java"
    replace(auto, "        if (var0.templateId == 202 && var0.status == 8 || var0.templateId == 224) {\n",
            "        if (var0.templateId == 202 && var0.status == 8 || var0.templateId == 224 || NlskFarm.skipMob(var0)) {\n",
            "Auto.fieldAA(Mob, int)")
    replace(auto, "(var1 == -1 || var23.templateId == var1)", "fieldAA(var23, var1)",
            "Auto mục tiêu phụ skill lan", count=2)

    replace(w / "Code.java", "    public static boolean fieldAA(ItemTemplate var0) {\n",
            "    public static boolean fieldAA(ItemTemplate var0) {\n"
            "        if (NlskClean.skipPick(var0)) {\n            return false;\n        }\n"
            "        if (NlskFarm.wantPick(var0)) {\n            return true;\n        }\n",
            "Code.fieldAA(ItemTemplate)")

    replace(w / "Controller.java",
            "                            if (Code.fieldAB instanceof As20) As20.uplevelServerMenu(63, var195);\n",
            "                            if (Code.fieldAB instanceof As20) As20.uplevelServerMenu(63, var195);\n"
            "                            NlskFarm.onServerMenu(var195);\n",
            "Controller menu cmd 63")

    replace(w / "Controller.java", "AccountAutoManager.onCharacterList(var49.name);",
            "AccountAutoManager.onCharacterList(NlskRoster.byLevelDesc(var49.name, var49.level));",
            "Controller onCharacterList")

    replace(w / "UplevelStatus.java", '        writeAtomic("status.properties", p.toString());\n',
            '        prop(p, "vdmqItems", inGame ? NlskFarm.itemCounts(me) : "");\n'
            '        prop(p, "vdmqNoExp", inGame ? NlskFarm.noExpStatus() : "");\n'
            '        writeAtomic("status.properties", p.toString());\n', "UplevelStatus status.properties")

    replace(w / "AccountAutoManager.java", 'UplevelStatus.start("UPLEVEL", "uplevel49to6x");',
            'UplevelStatus.start("UPLEVEL", "uplevelnlsk");', "AccountAutoManager UplevelStatus")
    print("uplevelnlsk transforms: Uplevel35to49, As35, Auto, Code, Controller, UplevelStatus, AccountAutoManager")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
