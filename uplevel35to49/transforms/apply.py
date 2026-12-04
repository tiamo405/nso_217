#!/usr/bin/env python3
"""Vá nguồn đã ghép cho runtime uplevel35to49 (chạy SAU uplevel/scripts/apply-transforms.sh và SAU khi copy
uplevel35/src + uplevel35to49/src vào thư mục staging). Không sửa file nào ngoài thư mục staging.

    python3 uplevel35to49/transforms/apply.py <work_src_dir>

Mỗi bước tìm đúng 1 needle; không khớp -> thoát lỗi (src/, uplevel/ hoặc uplevel35/ đã đổi, cần cập nhật).

- AccountAutoManager (bản uplevel/overrides): header "account,password"; onGameReady chạy As35 cho
  ctaskId 18..32 (Uplevel35to49.phase), nhân vật ngoài phạm vi thì bỏ qua; thêm onUplevel35Finished (As35
  gọi); onDailyTasksFinished/onDailyLimitReached do Uplevel35to49 xử lý (NVHN của nhiệm vụ 30, không lật
  hình / đi hang); UplevelStatus runtime=uplevel35to49.
- Controller: lời NPC -> Uplevel35.onNpcMessage + Uplevel35to49.onServerText; chữ server -24/-26 ->
  Uplevel35to49.onServerText; chống NPE khi thiếu RMS skill (như uplevel1to35).
- As35: findTask tra thêm nhiệm vụ 24..32; báo Uplevel35to49 khi tạo; UplevelStatus runtime.
- Uplevel35.hasTaskWork: còn nhiệm vụ trong 18..32 thì chạy tiếp dù đủ level 35.
- AutoNvhn / TaThu: hook đầu fieldAA() để trả quyền về As35 khi server xác nhận xong bước.
- M35HpPotions: map mua bình đổi được (shopMap) để Uplevel49Task chỉ mua ở trường lúc hồi sinh, không bỏ
  map đang đánh đi Làng chài (nhiệm vụ 23 của uplevel35 vẫn mua ở Làng chài như cũ).
"""
from __future__ import annotations

import pathlib
import sys


def replace_once(path: pathlib.Path, source: str, needle: str, replacement: str, what: str) -> str:
    count = source.count(needle)
    if count != 1:
        raise SystemExit(f"uplevel35to49 transform lỗi: {path.name}: cần đúng 1 chỗ '{what}', thấy {count}")
    return source.replace(needle, replacement, 1)


def patch_account_manager(path: pathlib.Path) -> None:
    src = path.read_text(encoding="utf-8")

    src = replace_once(
        path, src,
        '        if (username.equalsIgnoreCase("username") && password.equalsIgnoreCase("password")) {\n',
        '        if ((username.equalsIgnoreCase("username") || username.equalsIgnoreCase("account"))\n'
        '                && password.equalsIgnoreCase("password")) {\n',
        "header account.csv")

    needle = ('        BotMetrics.event("game_ready", me.nClass == null ? "" : String.valueOf(me.nClass.classId), me.clevel);\n'
              '        int mode = Integer.getInteger("nso.as20.mode", 0);\n')
    dispatch = '''        BotMetrics.event("game_ready", me.nClass == null ? "" : String.valueOf(me.nClass.classId), me.clevel);
        int uplevelPhase = Uplevel35to49.phase(me);
        Uplevel35to49.log("GAME READY " + Uplevel35to49.describe(me));
        if (uplevelPhase != Uplevel35to49.PHASE_RUN) {
            skipCurrentCharacter("UPLEVEL35TO49: " + Uplevel35to49.skipReason(me));
            return;
        }
        startUplevel35to49(me);
        if (uplevelPhase == Uplevel35to49.PHASE_RUN) {
            return;
        }
        int mode = Integer.getInteger("nso.as20.mode", 0);
'''
    src = replace_once(path, src, needle, dispatch, "onGameReady game_ready + mode")

    needle = '    private static void skipCurrentCharacter(String reason) {\n'
    methods = '''    private static void startUplevel35to49(Char me) {
        System.out.println("UPLEVEL35: bắt đầu nhân vật " + me.cName + " level=" + me.clevel
                + " ctaskId=" + me.ctaskId);
        Code.fieldAA((Auto) new As35());
    }

    /** As35 báo xong nhân vật (hết lộ trình 32, thiếu dữ liệu, hết lượt NVHN/Tà Thú hôm nay...). */
    public static synchronized void onUplevel35Finished(String reason) {
        if (!enabled || switching) {
            return;
        }
        Char me = Char.getMyChar();
        Uplevel35to49.onFinished(me, reason);
        BotMetrics.event("uplevel35to49_done", me == null ? "" : String.valueOf(me.ctaskId),
                me == null ? 0 : me.clevel);
        skipCurrentCharacter(reason);
    }

'''
    src = replace_once(path, src, needle, methods + needle, "skipCurrentCharacter")

    for method, why in (("onDailyTasksFinished", "finished"), ("onDailyLimitReached", "limit")):
        needle = f'    public static synchronized void {method}() {{\n'
        hook = (needle
                + f'        if (Uplevel35to49.onDailyStopped("{why}")) {{\n'
                + '            return;\n'
                + '        }\n')
        src = replace_once(path, src, needle, hook, method)

    src = replace_once(path, src, 'UplevelStatus.start("UPLEVEL", "uplevel");',
                       'UplevelStatus.start("UPLEVEL", "uplevel35to49");', "UplevelStatus uplevel")
    path.write_text(src, encoding="utf-8")


def patch_controller(path: pathlib.Path) -> None:
    src = path.read_text(encoding="utf-8")
    needle = "                            ChatPopup.gameAA(utf13 = fieldAB.reader().readUTF(), var78);\n"
    src = replace_once(path, src, needle,
                       needle
                       + "                            Uplevel35.onNpcMessage(var78.template.npcTemplateId, utf13);\n"
                       + "                            Uplevel35to49.onServerText(\"npc\" + var78.template.npcTemplateId, utf13);\n",
                       "NPC popup handler")

    needle = "                    AccountAutoManager.onServerMessage(utf);\n"
    src = replace_once(path, src, needle,
                       needle + '                    Uplevel35to49.onServerText("dialog", utf);\n',
                       "server dialog -26")

    needle = "                    Info.gameAA(var188 = fieldAB.reader().readUTF(), 150, mFont.tahoma_7b_yellow);\n"
    src = replace_once(path, src, needle,
                       needle + '                    Uplevel35to49.onServerText("alert", var188);\n',
                       "server alert -25")

    needle = "                    InfoMe.gameAA(utf3, 50, mFont.tahoma_7_yellow);\n"
    src = replace_once(path, src, needle,
                       '                    Uplevel35to49.onServerText("info", utf3);\n' + needle,
                       "server info -24")

    needle = '''                    if (Char.getMyChar().gameBA()) {
                        gameAB(new DataInputStream(new ByteArrayInputStream(RMS.gameAA("skill"))));
                    } else {
                        gameAB(new DataInputStream(new ByteArrayInputStream(RMS.gameAA("skillnhanban"))));
                    }
'''
    replacement = '''                    String skillRmsKey = Char.getMyChar().gameBA() ? "skill" : "skillnhanban";
                    byte[] skillRmsData = RMS.gameAA(skillRmsKey);
                    if (skillRmsData != null && skillRmsData.length > 0) {
                        gameAB(new DataInputStream(new ByteArrayInputStream(skillRmsData)));
                    } else {
                        System.out.println("UPLEVEL49 WARN: thiếu RMS " + skillRmsKey + ", yêu cầu tải lại skill");
                        GameScr.vcSkill = -1;
                        Service.gI().updateSkill();
                    }
'''
    src = replace_once(path, src, needle, replacement, "load RMS skill")
    path.write_text(src, encoding="utf-8")


def patch_as35(path: pathlib.Path) -> None:
    src = path.read_text(encoding="utf-8")
    src = replace_once(path, src, '        UplevelStatus.start("UPLEVEL35", "uplevel35");\n',
                       '        UplevelStatus.start("UPLEVEL35", "uplevel35to49");\n'
                       '        Uplevel35to49.onBotCreated(this);\n', "As35 constructor")
    needle = '            Uplevel35.log("TASK " + handler.label() + " " + describeTask(me));\n'
    src = replace_once(path, src, needle, needle + '            Uplevel35to49.onTaskStep(me);\n', "As35 TASK log")
    needle = '    private static Uplevel35Task findTask(int taskId) {\n'
    src = replace_once(path, src, needle,
                       needle
                       + '        Uplevel35Task extra = Uplevel35to49.findTask(taskId);\n'
                       + '        if (extra != null) {\n'
                       + '            return extra;\n'
                       + '        }\n',
                       "As35.findTask")
    path.write_text(src, encoding="utf-8")


def patch_uplevel35(path: pathlib.Path) -> None:
    src = path.read_text(encoding="utf-8")
    src = replace_once(path, src, '        return me.ctaskId == TaskMatsurugi35.TASK_ID;\n',
                       '        return me.ctaskId == TaskMatsurugi35.TASK_ID || Uplevel35to49.hasTaskWork(me);\n',
                       "Uplevel35.hasTaskWork")
    path.write_text(src, encoding="utf-8")


def patch_auto_nvhn(path: pathlib.Path) -> None:
    src = path.read_text(encoding="utf-8")
    needle = "   public final void fieldAA() {\n      this.logStatus();\n"
    src = replace_once(path, src, needle,
                       "   public final void fieldAA() {\n"
                       "      if (Uplevel35to49.onNvhnTick(this)) {\n"
                       "         return;\n"
                       "      }\n"
                       "      this.logStatus();\n",
                       "AutoNvhn.fieldAA")
    path.write_text(src, encoding="utf-8")


def patch_ta_thu(path: pathlib.Path) -> None:
    src = path.read_text(encoding="utf-8")
    needle = "   public final void fieldAA() {\n      if (super.fieldAB >= 0"
    src = replace_once(path, src, needle,
                       "   public final void fieldAA() {\n"
                       "      if (Uplevel35to49.onTaThuTick(this)) {\n"
                       "         return;\n"
                       "      }\n"
                       "      if (super.fieldAB >= 0",
                       "TaThu.fieldAA")
    path.write_text(src, encoding="utf-8")


def patch_potions(path: pathlib.Path) -> None:
    src = path.read_text(encoding="utf-8")
    src = replace_once(path, src, "    static final int SHOP_MAP = 32;\n",
                       "    static final int SHOP_MAP = 32;\n"
                       "    /** Map mua bình (Uplevel49Task: trường lúc hồi sinh); -1 = SHOP_MAP. */\n"
                       "    static int shopMap = -1;\n", "M35HpPotions.SHOP_MAP")
    src = replace_once(path, src,
                       '                + " -> mua bù ở map " + SHOP_MAP + " npc " + SHOP_NPC);\n'
                       "        if (TileMap.mapID != SHOP_MAP) {\n"
                       "            bot.goMap(SHOP_MAP);\n",
                       '                + " -> mua bù ở map " + (shopMap >= 0 ? shopMap : SHOP_MAP) + " npc " + SHOP_NPC);\n'
                       "        if (TileMap.mapID != (shopMap >= 0 ? shopMap : SHOP_MAP)) {\n"
                       "            bot.goMap(shopMap >= 0 ? shopMap : SHOP_MAP);\n",
                       "M35HpPotions.ensureStock đi map shop")
    path.write_text(src, encoding="utf-8")


def main(argv: list[str]) -> int:
    if len(argv) != 2:
        print(__doc__, file=sys.stderr)
        return 2
    work = pathlib.Path(argv[1])
    patch_account_manager(work / "AccountAutoManager.java")
    patch_controller(work / "Controller.java")
    patch_as35(work / "As35.java")
    patch_uplevel35(work / "Uplevel35.java")
    patch_auto_nvhn(work / "AutoNvhn.java")
    patch_ta_thu(work / "TaThu.java")
    patch_potions(work / "M35HpPotions.java")
    print("uplevel35to49 transforms: AccountAutoManager, Controller, As35, Uplevel35, AutoNvhn, TaThu, M35HpPotions")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
