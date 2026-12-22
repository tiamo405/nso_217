#!/usr/bin/env python3
"""Web gom các script lẻ (đổi yên, hoạt động, giftcode, giao dịch, bỏ đồ, tạo NV, gen acc).

Chạy: python3 tools_web/app.py (cần fastapi + uvicorn như web_control)  ->  http://127.0.0.1:8095

Server: mỗi lần chạy, server đã chọn được truyền cho script qua biến môi trường
NSO_SERVER của RIÊNG tiến trình đó (server_config.py ưu tiên env). Web KHÔNG ghi
server.conf, nên nvhn/uplevel vẫn đọc server.conf như cũ. Danh sách server thêm
trên web lưu ở tools_web/servers.json.
"""
from __future__ import annotations

import csv
import json
import os
import re
import signal
import subprocess
import sys
import threading
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

from fastapi import Body, FastAPI
from fastapi.responses import FileResponse, JSONResponse

ROOT = Path(__file__).resolve().parent.parent
HERE = Path(__file__).resolve().parent
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))
SERVERS_FILE = HERE / "servers.json"
SERVER_CONF = ROOT / "server.conf"
LOG_DIR = ROOT / "log" / "tools_web"
ADDR_RE = re.compile(r"^[A-Za-z0-9.-]+:\d{1,5}$")


def F(name, label, kind="text", arg=None, default="", help="", choices=None, required=False):
    """kind: csv | int | ms | text | check | select | items. arg=None -> tham số vị trí.
    ms: trên web nhập mili giây, script vẫn nhận giây (build_args/fill_script_defaults tự đổi).
    items: danh sách ID item, mặc định = nội dung file của tham số; sửa trên web chỉ áp cho lần chạy đó."""
    return {"name": name, "label": label, "kind": kind, "arg": arg, "default": default,
            "help": help, "choices": choices, "required": required}


ITEMS_HELP = "Sửa ở đây chỉ áp cho lần chạy này, file gốc không đổi"
DELAYS = [
    F("login_delay", "Nghỉ sau đăng nhập (ms)", "ms", "--login-delay", help="Trống = mặc định script"),
    F("character_delay", "Nghỉ giữa 2 nhân vật (ms)", "ms", "--character-delay", help="Trống = mặc định script"),
    F("account_delay", "Nghỉ giữa 2 tài khoản (ms)", "ms", "--account-delay", help="Trống = mặc định script"),
]
PROXY_FIELDS = [
    F("use_proxy", "Chạy qua proxy (chia đều luồng cho IP máy + từng proxy)", "check"),
    F("proxies", "Proxy SOCKS5, mỗi dòng host:port:user:pass", "proxies", "--proxy-file", "proxy-tk.txt",
      help="Chỉ dùng khi tích 'Chạy qua proxy'. Sửa ở đây chỉ áp cho lần chạy này, file gốc không đổi"),
]
DROP_COMMON = [
    F("luong", "Số luồng", "int", "--luong", 1),
    F("max_accounts", "Giới hạn số tài khoản", "int", "--max-accounts", help="0/trống = tất cả"),
    F("account_delay", "Nghỉ giữa tài khoản (ms)", "ms", "--account-delay", help="Mặc định 11000"),
    F("drop_delay", "Nghỉ giữa mỗi item bỏ (ms)", "ms", "--drop-delay", help="Mặc định 1000"),
    F("drop_retries", "Số lần thử bỏ mỗi slot", "int", "--drop-retries", help="Mặc định 3"),
    F("drop_retry_delay", "Nghỉ giữa lần thử bỏ (ms)", "ms", "--drop-retry-delay", help="Mặc định 1000"),
    F("ready_delay", "Chờ sau khi vào khu (ms)", "ms", "--ready-delay", help="Mặc định 1000"),
    F("login_timeout", "Timeout đăng nhập (ms)", "ms", "--login-timeout", help="Mặc định 25000"),
    F("zone_timeout", "Timeout đổi khu (ms)", "ms", "--zone-timeout", help="Mặc định 12000"),
    F("throw_timeout", "Timeout bỏ item (ms)", "ms", "--throw-timeout", help="Mặc định 8000"),
    F("max_map_steps", "Số bước đi map tối đa", "int", "--max-map-steps", help="Mặc định 25"),
    F("dry_run", "Dry-run (chỉ đọc bag, không bỏ)", "check", "--dry-run"),
]

TASKS = [
    {"id": "doiyen", "group": "Tài nguyên", "title": "Đổi yên qua xu / nhận EXP",
     "logs": ["{log_dir}/*.log", "{log_file}"],
     "script": "nhanexp_and_doiyenquaxu.py",
     "desc": "Triệu hồi Vĩ thú miễn phí (0 lượng), đặt trạng thái không nhận EXP theo level, nhận EXP Offline miễn phí và đổi Yên qua Xu.",
     "fields": [
         F("csv_file", "File tài khoản", "csv", None, "account-nhanexp_and_doiyenquaxu.csv"),
         F("luong", "Số luồng", "int", "--luong", 10, required=True),
         F("exp_mode", "Nhận EXP Offline?", "select", "", "", choices=[["", "Có — nhận EXP rồi đổi yên"], ["--bo-qua-exp", "KHÔNG — chỉ đổi yên qua xu"]],
           help="Khi nhận EXP: lv ≥ 42 bật 'Không nhận kinh nghiệm', lv < 42 tắt"),
         F("vithu_mode", "Nhận Vĩ thú miễn phí?", "select", "", "", choices=[["", "Có — triệu hồi lượt 0 lượng (x1)"], ["--bo-qua-vi-thu", "KHÔNG — bỏ qua Vĩ thú"]],
           help="Chỉ triệu hồi khi lượt miễn phí sẵn sàng; nếu x1 đã tốn lượng thì bỏ qua"),
         F("max_characters", "Số nhân vật/tài khoản (lv giảm dần)", "int", "--max-characters", help="0 = tất cả"),
         F("max_accounts", "Giới hạn số tài khoản", "int", "--max-accounts", help="0/trống = tất cả"),
         F("character_name", "Chỉ tên nhân vật", "text", "--character-name"),
         F("character_index", "Chỉ index nhân vật", "int", "--character-index"),
         F("retry_attempts", "Số lần retry", "int", "--retry-attempts", help="Trống = mặc định script"),
         F("retry_delay", "Nghỉ giữa retry (ms)", "ms", "--retry-delay", help="Trống = mặc định script"),
         F("failed_csv", "File lưu tài khoản lỗi", "text", "--failed-csv", help="Trống = <tên input>-failed.csv"),
         F("log_dir", "Thư mục log từng luồng", "text", "--log-dir", "log/nhanexp_and_doiyenquaxu"),
         F("log_file", "File log tổng", "text", "--log-file", help="Trống = <tên input>.log"),
         *DELAYS,
         F("dry_run", "Dry-run (chỉ xem, không bấm NPC)", "check", "--dry-run"),
         *PROXY_FIELDS,
     ]},
    {"id": "hoatdong", "group": "Tài nguyên", "title": "Điểm danh / Hoạt động",
     "script": "hoatdong.py",
     "desc": "Nhận quà Hoạt Động, Điểm Danh, Phúc Lợi và Thư cho mọi nhân vật.",
     "fields": [
         F("luong", "Số luồng", "int", None, 10, required=True),
         F("csv_file", "File tài khoản", "csv", None, "account-hoatdong.csv"),
         F("max_characters", "Số nhân vật/tài khoản", "int", "--max-characters", help="0/trống = tất cả"),
         F("max_accounts", "Giới hạn số tài khoản", "int", "--max-accounts", help="0/trống = tất cả"),
         F("character_index", "Chỉ index nhân vật", "int", "--character-index"),
         *DELAYS,
         F("dry_run", "Dry-run (chỉ xem trạng thái)", "check", "--dry-run"),
     ]},
    {"id": "giftcode", "group": "Tài nguyên", "title": "Nhận giftcode",
     "logs": ["log/nhangiftcode/*.log"],
     "script": "nhangiftcode.py",
     "desc": "Nhập mã quà cho nhân vật level cao nhất mỗi tài khoản, nhận thư và xóa item rác.",
     "fields": [
         F("csv_file", "File tài khoản", "csv", None, "account-giftcode.csv"),
         F("code", "Mã quà tặng", "text", "--code", "tanthu", required=True),
         F("luong", "Số luồng", "int", "--luong", 10),
         F("max_accounts", "Giới hạn số tài khoản", "int", "--max-accounts", help="0/trống = tất cả"),
         F("thread_delay", "Giãn khởi động giữa luồng (ms)", "ms", "--thread-delay", help="Mặc định 2000"),
     ]},
    {"id": "gd_nhan", "group": "Giao dịch", "title": "1. Bật nhân vật nhận xu",
     "logs": ["log/giao-dich/*/*-nhan.log", "log/giao-dich/*/nhan-tong.log"],
     "script": "giaodich_nhan.py",
     "desc": "Nhân vật đích trong account-gd-nhan.csv (username,password,ingame,idmap,khu) đứng chờ và tự chấp nhận giao dịch. "
             "Chạy mãi tới khi bấm Dừng. Bật cái này TRƯỚC khi gửi.",
     "csv_edit": "account-gd-nhan.csv",
     "fields": []},
    {"id": "gd_gui", "group": "Giao dịch", "title": "2. Gửi xu",
     "logs": ["log/giao-dich/*/*-gui.log", "log/giao-dich/*/gui-tong.log"],
     "script": "giaodich_gui.py",
     "desc": "Gửi toàn bộ xu của tài khoản trong CSV cho các nhân vật đích (số luồng = số đích trong account-gd-nhan.csv).",
     "fields": [F("csv_file", "File tài khoản gửi", "csv", None, "account-gd.csv")]},
    {"id": "gd_loc", "group": "Giao dịch", "title": "3. Lọc tài khoản gửi lỗi",
     "script": "giaodich_loc_loi.py",
     "desc": "Đọc log luong*-gui.log, xuất gui-loi-tu-log.csv để chạy gửi lại.",
     "fields": [
         F("log_dir", "Thư mục log", "text", None, "log/giao-dich/" + time.strftime("%Y%m%d"), required=True),
         F("csv_file", "File tài khoản gốc", "csv", None, "account-gd.csv"),
     ]},
    {"id": "open_bodo", "group": "Vật phẩm", "title": "Mở item + bỏ đồ ra đất",
     "script": "open_item_and_bo_do_ra_dat.py",
     "desc": "1) BÁN/xóa item trong danh sách bán (lệnh 14). 2) Đi tới Map/Khu bỏ đồ. "
             "3) Mở từng item trong danh sách mở; sau MỖI lần mở bỏ TOÀN BỘ đồ không khóa ra đất "
             "(đồ khóa giữ lại). Nếu hành trang đầy thì xóa đồ mới nhận từ việc mở (đồ có sẵn trong túi "
             "từ trước không đụng) rồi mở tiếp.",
     "fields": [
         F("csv_file", "File tài khoản", "csv", None, "account-bodo.csv"),
         F("sell_items", "ID item BÁN/xóa trước khi mở", "items", "--sell-items-file", help=ITEMS_HELP),
         F("open_items", "ID item cần MỞ", "items", "--open-items-file", help=ITEMS_HELP),
         F("map_id", "Map bỏ đồ ra đất", "int", "--map-id", help="Mặc định 22"),
         F("zone_id", "Khu bỏ đồ ra đất", "int", "--zone-id", help="Mặc định 85"),
         F("max_opens", "Giới hạn số lần mở/tài khoản", "int", "--max-opens", help="0/trống = không giới hạn"),
         *DROP_COMMON,
     ]},
    {"id": "bodo", "group": "Vật phẩm", "title": "Chỉ bỏ đồ ra đất",
     "script": "bo_do_ra_dat.py",
     "desc": "Bỏ vật phẩm không khóa ra đất (không mở item, không bán).",
     "fields": [
         F("csv_file", "File tài khoản", "csv", None, "account-bodo.csv"),
         F("permanent_items", "ID item chỉ bỏ khi VĨNH VIỄN (có hạn thì giữ)", "items", "--permanent-items-file",
           help=ITEMS_HELP + ". Không dùng khi tích ô 'Bỏ theo danh sách ID' bên dưới"),
         F("use_drop_items", "Bỏ theo danh sách ID, KHÔNG check hạn (chỉ bỏ các ID trong danh sách dưới)", "check"),
         F("drop_items", "ID item bỏ, không check hạn", "items", "--drop-items-file", "item_bo_dat.txt",
           help="Chỉ dùng khi tích ô trên; item khóa vẫn giữ. " + ITEMS_HELP) | {"when": "use_drop_items"},
         F("max_characters", "Số nhân vật/tài khoản", "select", "--max-characters",
           choices=[["1", "1 nhân vật đầu"], ["2", "2 nhân vật đầu"], ["3", "3 nhân vật đầu"], ["0", "Tất cả"]],
           help="Theo thứ tự nhân vật trong game"),
         F("character_delay", "Nghỉ giữa 2 nhân vật (ms)", "ms", "--character-delay", help="Mặc định 11000"),
         F("map_id", "Map bỏ đồ ra đất", "int", "--map-id", help="Mặc định 69"),
         F("zone_id", "Khu bỏ đồ ra đất", "int", "--zone-id", help="Mặc định 22"),
         *DROP_COMMON,
         *PROXY_FIELDS,
     ]},
    {"id": "tao_nv", "group": "Tài khoản", "title": "Tạo nhân vật",
     "script": "tao_nhan_vat.py",
     "desc": "Tạo nhân vật cho tài khoản trắng, tên = số cuối tài khoản đọc thành chữ (namtp7 -> lglinhlinhbay).",
     "fields": [
         F("csv_file", "File tài khoản", "csv", None, "account-tao-nv.csv"),
         F("output", "File kết quả", "text", "--output", "ket-qua-tao-nv.csv"),
         F("mode", "Chế độ", "select", "", "", choices=[["", "Tạo thật"], ["--check", "Check (đăng nhập, không tạo)"], ["--dry-run", "Dry-run (không đăng nhập)"]]),
         F("gender", "Giới tính", "select", "--gender", "", choices=[["", "Ngẫu nhiên"], ["0", "Nữ"], ["1", "Nam"]]),
         F("prefix", "Tiền tố tên", "text", "--prefix", "lg"),
         F("pad", "Đệm số (chữ số)", "int", "--pad", 3),
         F("so_nv", "Số nhân vật/tài khoản", "select", "--so-nv", "", choices=[["", "Mặc định script"], ["1", "1"]],
           help="tao_nhan_vat.py đang để MAX_CHARS = 1; muốn 2-3 nv thì sửa MAX_CHARS trong script"),
         F("workers", "Số luồng", "int", "--workers", 6),
         F("delay", "Nghỉ sau mỗi tài khoản (ms)", "ms", "--delay", help="Mặc định 2000"),
         F("create_delay", "Nghỉ giữa 2 lần tạo (ms)", "ms", "--create-delay", help="Mặc định 1500"),
     ]},
    {"id": "gen_acc", "group": "Tài khoản", "title": "Gen file tài khoản",
     "builtin": True,
     "desc": "Sinh CSV username,password. Kiểu đệm: luonghihi001..100; kiểu thường: namtp1..100.",
     "fields": [
         F("prefix", "Tiền tố", "text", None, "namtp", required=True),
         F("style", "Kiểu số", "select", None, "pad", choices=[["pad", "Đệm số 0 (001 … 100)"], ["plain", "Không đệm (1 … 100)"]]),
         F("width", "Độ dài khi đệm", "int", None, 3),
         F("start", "Từ số", "int", None, 1, required=True),
         F("end", "Đến số", "int", None, 100, required=True),
         F("password", "Mật khẩu", "text", None, "ngan2021", required=True),
         F("output", "File xuất (trong thư mục gốc)", "csv", None, "account.csv", required=True),
     ]},
]
for _t in TASKS:  # DELAYS/DROP_COMMON dùng chung: tách bản riêng để điền mặc định không lẫn giữa script
    _t["fields"] = [dict(f) for f in _t["fields"]]
TASK_BY_ID = {t["id"]: t for t in TASKS}


# Chạy trong tiến trình riêng cho từng script: các script import lẫn nhau và ghi đè hằng số của nhau.
_DUMP_DEFAULTS = """
import argparse, importlib, json, sys
from pathlib import Path
parser = importlib.import_module(sys.argv[1]).build_parser()
out = {}
for a in parser._actions:
    d = a.default
    if a.option_strings and d is not None and not isinstance(d, bool) and d is not argparse.SUPPRESS:
        out.update({o: str(d) for o in a.option_strings})
print(json.dumps(out))
"""


def fill_script_defaults() -> None:
    """Điền mặc định thật của từng tham số --xxx từ argparse của script (không chép tay)."""
    for task in TASKS:
        if not task.get("script"):
            continue
        res = subprocess.run([sys.executable, "-c", _DUMP_DEFAULTS, task["script"][:-3]], cwd=ROOT,
                             capture_output=True, text=True, timeout=30)
        if res.returncode != 0:  # script không có build_parser (giao dịch)
            continue
        by_flag = json.loads(res.stdout.strip().splitlines()[-1])
        for f in task["fields"]:
            value = by_flag.get(f["arg"] or "")
            if f["default"] not in ("", None) or value is None:
                continue
            if f["kind"] == "ms":
                value = str(round(float(value) * 1000))
            path = Path(value)
            f["default"] = path.relative_to(ROOT).as_posix() if path.is_absolute() and ROOT in path.parents else value
            if f["help"].startswith(("Trống = mặc định script", "Mặc định ")):
                f["help"] = ""


fill_script_defaults()
for _t in TASKS:
    for _f in _t["fields"]:
        if _f["kind"] in ("items", "proxies"):
            _f["file"] = _f["default"]  # đường file gốc; default thật = nội dung file, đọc mỗi lần /api/meta


def ms_to_seconds(raw: str) -> str:
    """'1500' ms -> '1.5' giây cho tham số dòng lệnh."""
    ms = int(raw)
    if ms < 0:
        raise ValueError("Thời gian (ms) không được âm")
    return f"{ms / 1000:.3f}".rstrip("0").rstrip(".")


def item_ids(text: str) -> set[str]:
    return set(re.findall(r"\d+", text))


def items_text(f: dict) -> str:
    path = ROOT / f["file"]
    return path.read_text(encoding="utf-8").strip() if path.is_file() else ""

app = FastAPI(title="NSO Tools")
jobs: dict[int, dict] = {}
jobs_lock = threading.Lock()


# ---------- server ----------
def conf_server() -> str:
    """Server đang dùng trong server.conf (chỉ đọc)."""
    try:
        from server_config import DEFAULT_SERVER
        return DEFAULT_SERVER
    except Exception:
        return ""


def load_servers() -> list[dict]:
    if SERVERS_FILE.is_file():
        return json.loads(SERVERS_FILE.read_text(encoding="utf-8"))
    # Lần đầu: lấy cả các dòng NSO_SERVER= (kể cả dòng đã comment) trong server.conf
    found = []
    if SERVER_CONF.is_file():
        for m in re.finditer(r"NSO_SERVER=(\S+)", SERVER_CONF.read_text(encoding="utf-8")):
            if ADDR_RE.match(m.group(1)) and m.group(1) not in found:
                found.append(m.group(1))
    return [{"name": a.split(".")[0] if not a[0].isdigit() else a, "addr": a} for a in found]


def save_servers(servers: list[dict]) -> None:
    SERVERS_FILE.write_text(json.dumps(servers, ensure_ascii=False, indent=2), encoding="utf-8")


# ---------- file ----------
def safe_root_file(name: str) -> Path:
    """Chỉ cho phép file nằm trong thư mục gốc repo."""
    path = (ROOT / name).resolve()
    if ROOT not in path.parents and path != ROOT:
        raise ValueError(f"Đường dẫn ngoài thư mục dự án: {name}")
    return path


def csv_rows(path: Path) -> int:
    try:
        with path.open(encoding="utf-8", errors="replace") as fh:
            return max(sum(1 for line in fh if line.strip()) - 1, 0)
    except OSError:
        return 0


CSV_VIEW_LIMIT = 3000
EDITABLE_CSV = {t["csv_edit"] for t in TASKS if t.get("csv_edit")}


def read_csv_table(path: Path) -> dict:
    with path.open(encoding="utf-8-sig", newline="") as fh:
        rows = list(csv.reader(fh))
    header, body = (rows[0], rows[1:]) if rows else ([], [])
    return {"header": header, "rows": body[:CSV_VIEW_LIMIT], "total": len(body)}


def write_csv_table(path: Path, header: list, rows: list) -> None:
    """Ghi qua file tạm rồi thay thế để không làm hỏng CSV nếu lỗi giữa chừng."""
    tmp = path.with_suffix(".csv.tmp")
    with tmp.open("w", encoding="utf-8", newline="") as fh:
        writer = csv.writer(fh)
        writer.writerow(header)
        writer.writerows(rows)
    tmp.replace(path)


# ---------- build lệnh ----------
def build_args(task: dict, values: dict, run_tag: str = "") -> list[str]:
    positional, options = [], []
    for f in task["fields"]:
        raw = values.get(f["name"], "")
        raw = raw.strip() if isinstance(raw, str) else raw
        if f["kind"] == "items":
            when = f.get("when")  # danh sách chỉ dùng khi tích ô này; lúc đó luôn truyền file
            if when and values.get(when) not in (True, "1", "true", "on"):
                continue
            raw = str(raw or "")
            if not re.fullmatch(r"[\d\s,;]*", raw):
                raise ValueError(f"{f['label']}: chỉ gồm số ID, ngăn cách bằng ; , dấu cách hoặc xuống dòng")
            if when and not item_ids(raw):
                raise ValueError(f"{f['label']}: danh sách trống")
            if item_ids(raw) != item_ids(items_text(f)):  # giống file gốc thì để script đọc file gốc
                LOG_DIR.mkdir(parents=True, exist_ok=True)
                tmp = LOG_DIR / f"{run_tag or time.strftime('%Y%m%d-%H%M%S')}-{f['name']}.txt"
                tmp.write_text(";".join(sorted(item_ids(raw), key=int)), encoding="utf-8")
                options += [f["arg"], tmp.relative_to(ROOT).as_posix()]
            elif when:
                options += [f["arg"], f["file"]]
            continue
        if f["kind"] == "proxies":
            if values.get("use_proxy") not in (True, "1", "true", "on"):
                continue
            import proxy_util  # nạp muộn: kéo theo hoatdong/server_config
            raw = str(raw or "").strip()
            if not proxy_util.parse_proxies(raw):  # sai định dạng -> ValueError
                raise ValueError("Đã tích 'Chạy qua proxy' nhưng danh sách proxy trống")
            if raw == items_text(f):  # giống file gốc thì để script đọc file gốc
                options += [f["arg"], f["file"]]
            else:
                LOG_DIR.mkdir(parents=True, exist_ok=True)
                tmp = LOG_DIR / f"{run_tag or time.strftime('%Y%m%d-%H%M%S')}-{f['name']}.txt"
                tmp.write_text(raw + "\n", encoding="utf-8")
                options += [f["arg"], tmp.relative_to(ROOT).as_posix()]
            continue
        if f["kind"] == "check":
            if f["arg"] and raw in (True, "1", "true", "on"):
                options.append(f["arg"])
            continue
        if raw in ("", None):
            if f["required"]:
                raise ValueError(f"Thiếu: {f['label']}")
            continue
        raw = str(raw)
        if f["kind"] == "int":
            int(raw)
        elif f["kind"] == "ms":
            raw = ms_to_seconds(raw)
        elif f["kind"] == "select" and raw not in [c[0] for c in f["choices"]]:
            raise ValueError(f"Giá trị không hợp lệ: {f['label']}")
        elif f["kind"] == "csv":
            safe_root_file(raw)
        if f["arg"] is None:
            positional.append(raw)
        elif f["arg"] == "":  # select mà giá trị chính là cờ
            options.append(raw)
        else:
            options += [f["arg"], raw]
    return positional + options


def gen_accounts(values: dict) -> str:
    prefix = values["prefix"].strip()
    start, end = int(values["start"]), int(values["end"])
    width = int(values.get("width") or 0) if values.get("style") == "pad" else 0
    password = values["password"].strip()
    out = safe_root_file(values["output"].strip())
    if not prefix or not password or not re.fullmatch(r"[A-Za-z0-9_]+", prefix):
        raise ValueError("Tiền tố chỉ gồm chữ/số/_; mật khẩu không được trống")
    if out.suffix != ".csv":
        raise ValueError("File xuất phải là .csv")
    if start < 0 or end < start or end - start > 100000:
        raise ValueError("Khoảng số không hợp lệ")
    with out.open("w", newline="", encoding="utf-8") as fh:
        writer = csv.writer(fh)
        writer.writerow(["username", "password"])
        for i in range(start, end + 1):
            writer.writerow([f"{prefix}{i:0{width}d}", password])
    first, last = f"{prefix}{start:0{width}d}", f"{prefix}{end:0{width}d}"
    return f"Đã ghi {end - start + 1} tài khoản ({first} … {last}) vào {out.name}"


def job_view(job: dict) -> dict:
    proc = job["proc"]
    if job["rc"] is None and proc.poll() is not None:
        job["rc"] = proc.returncode
        job["ended"] = time.time()
    return {k: job[k] for k in ("id", "task", "title", "server", "cmd", "started", "ended", "rc", "log")} | {
        "running": job["rc"] is None}


# ---------- routes ----------
def err(message: str, code: int = 400):
    return JSONResponse({"error": message}, status_code=code)


@app.get("/")
def index():
    return FileResponse(HERE / "index.html")


@app.get("/api/meta")
def meta():
    files = sorted(ROOT.glob("*.csv"))
    tasks = [t | {"fields": [f | {"default": items_text(f)} if f["kind"] in ("items", "proxies") else f
                             for f in t["fields"]]}
             for t in TASKS]
    return {"tasks": tasks, "conf_server": conf_server(), "servers": load_servers(),
            "csv": [{"name": p.name, "rows": csv_rows(p)} for p in files]}


@app.get("/api/csv/{name}")
def get_csv(name: str):
    try:
        path = safe_root_file(name)
    except ValueError as exc:
        return err(str(exc))
    if path.suffix != ".csv" or not path.is_file():
        return err(f"Không có file {name}", 404)
    return read_csv_table(path) | {"name": path.name, "editable": path.name in EDITABLE_CSV}


@app.put("/api/csv/{name}")
def put_csv(name: str, data: dict = Body(...)):
    if name not in EDITABLE_CSV:
        return err("File này không cho sửa trên web")
    header, rows = data.get("header"), data.get("rows")
    if not (isinstance(header, list) and header and isinstance(rows, list)
            and all(isinstance(r, list) and len(r) == len(header) and all(isinstance(c, str) for c in r) for r in rows)):
        return err("Dữ liệu CSV không hợp lệ")
    rows = [[c.strip() for c in r] for r in rows if any(c.strip() for c in r)]
    write_csv_table(safe_root_file(name), [str(h) for h in header], rows)
    return {"ok": True, "rows": len(rows)}


@app.post("/api/servers")
def add_server(data: dict = Body(...)):
    addr, name = str(data.get("addr", "")).strip(), str(data.get("name", "")).strip()
    if not ADDR_RE.match(addr):
        return err("Server phải dạng host:port")
    servers = [s for s in load_servers() if s["addr"] != addr]
    servers.append({"name": name or addr, "addr": addr})
    save_servers(servers)
    return {"servers": servers}


@app.delete("/api/servers/{addr:path}")
def del_server(addr):
    servers = [s for s in load_servers() if s["addr"] != addr]
    save_servers(servers)
    return {"servers": servers}


@app.post("/api/proxy-check")
def proxy_check(data: dict = Body(...)):
    """Thử mở kết nối tới server game qua IP máy + từng proxy (song song)."""
    server = str(data.get("server", "")).strip()
    if not ADDR_RE.match(server):
        return err("Chưa chọn server hợp lệ (host:port)")
    import proxy_util
    try:
        proxies = proxy_util.parse_proxies(str(data.get("proxies", "")))
    except ValueError as exc:
        return err(str(exc))
    host, _, port = server.rpartition(":")

    def check(proxy):
        started = time.time()
        try:
            proxy_util.open_socket(host, int(port), proxy, timeout=10).close()
            return {"name": proxy_util.label(proxy), "ok": True, "ms": round((time.time() - started) * 1000)}
        except Exception as exc:
            return {"name": proxy_util.label(proxy), "ok": False, "error": str(exc) or type(exc).__name__}

    with ThreadPoolExecutor(max_workers=min(32, len(proxies) + 1)) as pool:
        return {"server": server, "results": list(pool.map(check, [None, *proxies]))}


@app.post("/api/run/{task_id}")
def run_task(task_id: str, data: dict = Body(...)):
    task = TASK_BY_ID.get(task_id)
    if not task:
        return err("Không có chức năng này", 404)
    values = data.get("values", {})
    try:
        if task.get("builtin"):
            return {"message": gen_accounts(values)}
        if not values.get("_ms"):  # trang mở từ bản cũ còn gửi thời gian theo giây
            raise ValueError("Trang web đang là bản cũ, bấm F5 tải lại rồi chạy")
        server = str(data.get("server", "")).strip()
        if not ADDR_RE.match(server):
            raise ValueError("Chưa chọn server hợp lệ (host:port)")
        run_tag = f"{time.strftime('%Y%m%d-%H%M%S')}-{task_id}"
        args = build_args(task, values, run_tag)
    except (ValueError, KeyError) as exc:
        return err(str(exc))

    LOG_DIR.mkdir(parents=True, exist_ok=True)
    log_path = LOG_DIR / f"{run_tag}.log"
    # NSO_SERVER chỉ áp cho tiến trình con này; server.conf không bị đổi.
    env = os.environ | {"NSO_SERVER": server, "PYTHONUNBUFFERED": "1", "PYTHONIOENCODING": "utf-8",
                         "PYTHONUTF8": "1"}  # Windows: log tiếng Việt/emoji không lỗi cp1252
    cmd = [sys.executable, "-u", task["script"], *args]
    log_fh = log_path.open("wb")
    log_fh.write(f"$ NSO_SERVER={server} python3 {' '.join(cmd[2:])}\n\n".encode())
    log_fh.flush()
    extra = {"start_new_session": True} if os.name == "posix" else {
        "creationflags": subprocess.CREATE_NEW_PROCESS_GROUP}
    proc = subprocess.Popen(cmd, cwd=ROOT, env=env, stdout=log_fh, stderr=subprocess.STDOUT,
                            stdin=subprocess.DEVNULL, **extra)
    log_fh.close()
    with jobs_lock:
        job_id = max(jobs, default=0) + 1
        jobs[job_id] = {"id": job_id, "task": task_id, "title": task["title"], "server": server,
                        "cmd": "python3 " + " ".join(cmd[2:]), "started": time.time(), "ended": None,
                        "rc": None, "log": log_path.relative_to(ROOT).as_posix(), "proc": proc,
                        "patterns": log_patterns(task, values)}
    return {"job": job_view(jobs[job_id])}


@app.get("/api/jobs")
def list_jobs():
    with jobs_lock:
        return {"jobs": [job_view(j) for j in sorted(jobs.values(), key=lambda j: -j["id"])]}


def log_patterns(task: dict, values: dict) -> list[str]:
    defaults = {f["name"]: f["default"] for f in task["fields"]}
    out = []
    for pattern in task.get("logs", []):
        filled = re.sub(r"\{(\w+)\}", lambda m: str(values.get(m.group(1)) or defaults.get(m.group(1)) or ""), pattern)
        if filled and not filled.startswith("/") and ".." not in filled:
            out.append(filled)
    return out


def job_files(job: dict) -> list[str]:
    """File log riêng của script (theo luồng) được ghi trong lúc job chạy."""
    found = set()
    for pattern in job["patterns"]:
        for path in ROOT.glob(pattern):
            if path.is_file() and path.stat().st_mtime >= job["started"] - 2:
                found.add(path.relative_to(ROOT).as_posix())  # "/" cả trên Windows
    # luong2 đứng trước luong10; file tổng (không có số) xếp đầu
    return sorted(found, key=lambda n: (bool(re.search(r"\d", Path(n).name)),
                                        [int(x) if x.isdigit() else x for x in re.split(r"(\d+)", Path(n).name)]))


@app.get("/api/jobs/{job_id}/files")
def list_job_files(job_id: int):
    job = jobs.get(job_id)
    if not job:
        return err("Không có job", 404)
    return {"files": job_files(job)}


@app.get("/api/jobs/{job_id}/log")
def job_log(job_id: int, offset: int = 0, file: str = ""):
    job = jobs.get(job_id)
    if not job:
        return err("Không có job", 404)
    if file and file not in job_files(job):
        return err("File log không thuộc job này", 404)
    with (ROOT / (file or job["log"])).open("rb") as fh:
        if offset == 0:  # lần đầu chỉ lấy 200KB cuối
            fh.seek(0, 2)
            offset = max(fh.tell() - 200_000, 0)
        fh.seek(offset)
        chunk = fh.read(500_000)
    return {"text": chunk.decode("utf-8", errors="replace"), "offset": offset + len(chunk), "job": job_view(job)}


@app.post("/api/jobs/{job_id}/stop")
def stop_job(job_id: int):
    job = jobs.get(job_id)
    if not job:
        return err("Không có job", 404)
    proc = job["proc"]
    if proc.poll() is None:
        if os.name == "posix":
            os.killpg(proc.pid, signal.SIGTERM)
        else:
            proc.terminate()
    return {"job": job_view(job)}


if __name__ == "__main__":
    port = int(os.environ.get("TOOLS_WEB_PORT", "8095"))
    print(f"Tools web: http://127.0.0.1:{port}")
    import uvicorn
    uvicorn.run(app, host="127.0.0.1", port=port, log_level="warning")
