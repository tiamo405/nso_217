#!/usr/bin/env python3
"""Vá nguồn đã ghép cho runtime uplevelvdmq (chạy SAU uplevel49to6x/transforms/apply.py và sau khi copy
uplevelvdmq/src vào staging). Không sửa file nào ngoài staging.

    python3 uplevelvdmq/transforms/apply.py <work_src_dir>

Mỗi bước tìm đúng số chỗ cần thay; không khớp -> thoát lỗi (module cũ đã đổi, cần cập nhật).

- Uplevel35to49: mọi nhân vật đều PHASE_RUN / hasTaskWork (farm VDMQ, không làm nhiệm vụ, không bỏ qua).
- As35: VdmqFarm.tick ngay sau hồi sinh (trước Nấm linh chi / Mũ Noel / nhiệm vụ); UplevelStatus runtime.
- Auto: bỏ quái ngoài lv6x ở map VDMQ (chọn mục tiêu + mục tiêu phụ của skill lan).
- Code.fieldAA(ItemTemplate): nhặt vật phẩm VDMQ / sự kiện / bình 5x.
- Controller: menu động cmd 63 -> VdmqFarm.onServerMenu (chọn "Vùng Đất Ma Quỷ" theo chữ).
- UplevelStatus: thêm vdmqItems (số lượng vật phẩm trong túi) và vdmqNoExp (on/off) cho uplevel_monitor.
- AccountAutoManager: UplevelStatus runtime=uplevelvdmq.
- Controller: danh sách nhân vật xếp level giảm dần (VdmqRoster) -> luôn chơi nhân vật level cao nhất.
"""
from __future__ import annotations

import pathlib
import sys


def replace(path: pathlib.Path, needle: str, replacement: str, what: str, count: int = 1) -> None:
    src = path.read_text(encoding="utf-8")
    found = src.count(needle)
    if found != count:
        raise SystemExit(f"uplevelvdmq transform lỗi: {path.name}: cần đúng {count} chỗ '{what}', thấy {found}")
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
            "            Uplevel49Session.onServerText(kind, safe);\n            VdmqFarm.onServerText(kind, safe);\n",
            "Uplevel35to49.onServerText")

    as35 = w / "As35.java"
    replace(as35, '        UplevelStatus.start("UPLEVEL35", "uplevel49to6x");\n',
            '        UplevelStatus.start("UPLEVEL35", "uplevelvdmq");\n', "As35 UplevelStatus")
    needle = "        if (!this.support.ensureMushroom(me)) {\n"
    replace(as35, needle,
            "        if (VdmqFarm.tick(this, this.support, me)) {\n            return;\n        }\n" + needle,
            "As35.fieldAA ensureMushroom")

    auto = w / "Auto.java"
    replace(auto, "        if (var0.templateId == 202 && var0.status == 8 || var0.templateId == 224) {\n",
            "        if (var0.templateId == 202 && var0.status == 8 || var0.templateId == 224 || VdmqFarm.skipMob(var0)) {\n",
            "Auto.fieldAA(Mob, int)")
    replace(auto, "(var1 == -1 || var23.templateId == var1)", "fieldAA(var23, var1)",
            "Auto mục tiêu phụ skill lan", count=2)

    replace(w / "Code.java", "    public static boolean fieldAA(ItemTemplate var0) {\n",
            "    public static boolean fieldAA(ItemTemplate var0) {\n"
            "        if (VdmqClean.skipPick(var0)) {\n            return false;\n        }\n"
            "        if (VdmqFarm.wantPick(var0)) {\n            return true;\n        }\n",
            "Code.fieldAA(ItemTemplate)")

    replace(w / "Controller.java",
            "                            if (Code.fieldAB instanceof As20) As20.uplevelServerMenu(63, var195);\n",
            "                            if (Code.fieldAB instanceof As20) As20.uplevelServerMenu(63, var195);\n"
            "                            VdmqFarm.onServerMenu(var195);\n",
            "Controller menu cmd 63")

    replace(w / "Controller.java", "AccountAutoManager.onCharacterList(var49.name);",
            "AccountAutoManager.onCharacterList(VdmqRoster.byLevelDesc(var49.name, var49.level));",
            "Controller onCharacterList")

    replace(w / "UplevelStatus.java", '        writeAtomic("status.properties", p.toString());\n',
            '        prop(p, "vdmqItems", inGame ? VdmqFarm.itemCounts(me) : "");\n'
            '        prop(p, "vdmqNoExp", inGame ? VdmqFarm.noExpStatus() : "");\n'
            '        writeAtomic("status.properties", p.toString());\n', "UplevelStatus status.properties")

    replace(w / "AccountAutoManager.java", 'UplevelStatus.start("UPLEVEL", "uplevel49to6x");',
            'UplevelStatus.start("UPLEVEL", "uplevelvdmq");', "AccountAutoManager UplevelStatus")
    print("uplevelvdmq transforms: Uplevel35to49, As35, Auto, Code, Controller, UplevelStatus, AccountAutoManager")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
