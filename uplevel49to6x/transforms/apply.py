#!/usr/bin/env python3
"""Vá nguồn đã ghép cho runtime uplevel49to6x (chạy SAU uplevel35to49/transforms/apply.py và SAU khi copy
uplevel35/src + uplevel35to49/src + uplevel49to6x/src vào thư mục staging). Không sửa file nào ngoài staging.

    python3 uplevel49to6x/transforms/apply.py <work_src_dir>

Mỗi bước tìm đúng 1 needle; không khớp -> thoát lỗi (module cũ đã đổi, cần cập nhật).

- Uplevel35to49: nhân vật ctaskId > 32 là giai đoạn farm (PHASE_RUN, hasTaskWork) thay vì bỏ qua.
- As35: farmTick sau phần chung (buff / sách / chọn skill), trước phần nhiệm vụ; chọn skill đánh qua
  Uplevel6xSkills.attackSkill (skill lv50 từ lv53); UplevelStatus runtime=uplevel49to6x.
- AccountAutoManager: UplevelStatus runtime=uplevel49to6x.
"""
from __future__ import annotations

import pathlib
import sys


def replace_once(path: pathlib.Path, source: str, needle: str, replacement: str, what: str) -> str:
    count = source.count(needle)
    if count != 1:
        raise SystemExit(f"uplevel49to6x transform lỗi: {path.name}: cần đúng 1 chỗ '{what}', thấy {count}")
    return source.replace(needle, replacement, 1)


def patch_uplevel35to49(path: pathlib.Path) -> None:
    src = path.read_text(encoding="utf-8")
    src = replace_once(path, src,
                       "        if (me.ctaskId > LAST_TASK) {\n            return PHASE_DONE;\n        }\n",
                       "        if (me.ctaskId > LAST_TASK) {\n"
                       "            return PHASE_RUN; // uplevel49to6x: farm map 62 (Uplevel49to6x.farmTick)\n"
                       "        }\n",
                       "Uplevel35to49.phase ctaskId > LAST_TASK")
    src = replace_once(path, src,
                       "        return me != null && me.ctaskId >= FIRST_TASK && me.ctaskId <= LAST_TASK;\n",
                       "        return me != null && me.ctaskId >= FIRST_TASK;\n",
                       "Uplevel35to49.hasTaskWork")
    path.write_text(src, encoding="utf-8")


def patch_as35(path: pathlib.Path) -> None:
    src = path.read_text(encoding="utf-8")
    src = replace_once(path, src, '        UplevelStatus.start("UPLEVEL35", "uplevel35to49");\n',
                       '        UplevelStatus.start("UPLEVEL35", "uplevel49to6x");\n', "As35 UplevelStatus")
    needle = "        if (Uplevel35.TEST_MAP >= 0) {\n"
    src = replace_once(path, src, needle,
                       "        if (Uplevel49to6x.farmTick(this, me)) {\n"
                       "            return;\n"
                       "        }\n" + needle,
                       "As35.fieldAA TEST_MAP")
    src = replace_once(path, src, "        Skill planned = UplevelSkillPlan.attackSkill(me);\n",
                       "        Skill planned = Uplevel6xSkills.attackSkill(me);\n", "As35.selectAttackSkill")
    path.write_text(src, encoding="utf-8")


def patch_account_manager(path: pathlib.Path) -> None:
    src = path.read_text(encoding="utf-8")
    src = replace_once(path, src, 'UplevelStatus.start("UPLEVEL", "uplevel35to49");',
                       'UplevelStatus.start("UPLEVEL", "uplevel49to6x");', "UplevelStatus uplevel35to49")
    path.write_text(src, encoding="utf-8")


def main(argv: list[str]) -> int:
    if len(argv) != 2:
        print(__doc__, file=sys.stderr)
        return 2
    work = pathlib.Path(argv[1])
    patch_uplevel35to49(work / "Uplevel35to49.java")
    patch_as35(work / "As35.java")
    patch_account_manager(work / "AccountAutoManager.java")
    print("uplevel49to6x transforms: Uplevel35to49, As35, AccountAutoManager")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
