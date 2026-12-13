#!/usr/bin/env python3
"""Các nhân vật ĐÍCH (account-gd-nhan.csv, mỗi dòng 1 luồng): đứng ở map/khu
cố định, tự chấp nhận mọi lời mời giao dịch.

    python3 giaodich_nhan.py

CSV: username,password,ingame,idmap,khu. Dòng thiếu ingame sẽ được đăng nhập để
lấy nhân vật đầu tiên rồi ghi lại vào CSV.
Log: log/giao-dich/<ngày>/luong<i>-<ingame>-nhan.log (+ nhan-tong.log)

Giao thức (Service.java / Controller.java):
  43 mời (int charID)  -> 44 chấp nhận (int inviterID) -> 37 mở bảng giao dịch
  45 khóa (int xu, byte n, n*byte slot) -> 46 đồng ý -> 58 xong (int xu mới)
  57 hủy giao dịch. Client gốc chờ 5 giây sau khi cả hai khóa mới cho đồng ý.
"""

import csv
import sys
import threading
import time
from pathlib import Path

from bo_do_ra_dat import DropItemClient, _INVENTORY_MODULE
from server_config import GAME_HOST as HOST, GAME_PORT as PORT

ROOT_DIR = Path(__file__).resolve().parent
RECEIVER_CSV = ROOT_DIR / "account-gd-nhan.csv"
LOG_DIR = ROOT_DIR / "log" / "giao-dich"

CMD_CHAR_IN_MAP = 3
CMD_TRADE_INVITE = 43
CMD_TRADE_ACCEPT_INVITE = 44
CMD_TRADE_LOCK = 45
CMD_TRADE_ACCEPT = 46
CMD_TRADE_OPEN = 37
CMD_TRADE_CANCEL = 57
CMD_TRADE_DONE = 58
TRADE_ACCEPT_DELAY = 5.5  # client gốc chặn nút đồng ý 5 giây sau khi cả hai khóa


class _Tee:
    """Ghi stdout ra console + file riêng của từng luồng (<tên luồng>.log),
    kể cả print của bo_do_ra_dat."""

    def __init__(self, run_dir, main_name):
        self.console, self.run_dir, self.main_name = sys.stdout, run_dir, main_name
        self.files, self.lock = {}, threading.Lock()

    def _file(self):
        name = threading.current_thread().name
        name = self.main_name if name == "MainThread" else name
        if name not in self.files:
            self.files[name] = (self.run_dir / f"{name}.log").open("a", encoding="utf-8")
        return self.files[name]

    def write(self, text):
        with self.lock:
            self.console.write(text)
            self._file().write(text)

    def flush(self):
        with self.lock:
            self.console.flush()
            self._file().flush()


def setup_log(side):
    """Log vào log/giao-dich/<ngày>/: luong<i>-<ingame>-<side>.log và <side>-tong.log."""
    run_dir = LOG_DIR / time.strftime("%Y%m%d")
    run_dir.mkdir(parents=True, exist_ok=True)
    sys.stdout = _Tee(run_dir, f"{side}-tong")
    return run_dir


def thread_name(number, row, side):
    return f"luong{number}-{row['ingame']}-{side}"


def log(*args):
    line = " ".join(str(a) for a in args)
    sys.stdout.write(f"{time.strftime('%H:%M:%S')} [{threading.current_thread().name}] {line}\n")
    sys.stdout.flush()


def read_receivers(path=RECEIVER_CSV):
    with path.open(encoding="utf-8-sig", newline="") as handle:
        rows = [row for row in csv.DictReader(handle) if (row.get("username") or "").strip()]
    for row in rows:
        for key in ("username", "password", "ingame", "idmap", "khu"):
            row[key] = (row.get(key) or "").strip()
    return rows


def fill_missing_ingame(rows, path=RECEIVER_CSV):
    """Đăng nhập dòng thiếu ingame, lấy nhân vật đầu tiên rồi ghi lại CSV."""
    changed = False
    for row in rows:
        if row["ingame"]:
            continue
        client = DropItemClient(HOST, PORT)
        try:
            if client.connect() and client.login(row["username"], row["password"], login_timeout=25.0) and client.characters:
                row["ingame"] = client.characters[0]
                changed = True
                log(f"📝 {row['username']} -> ingame={row['ingame']}")
            else:
                log(f"❌ Không lấy được ingame cho {row['username']}")
        finally:
            client.disconnect()
    if changed:
        with path.open("w", encoding="utf-8", newline="") as handle:
            writer = csv.DictWriter(handle, fieldnames=["username", "password", "ingame", "idmap", "khu"], extrasaction="ignore")
            writer.writeheader()
            writer.writerows(rows)
    return [row for row in rows if row["ingame"] and row["idmap"].isdigit() and row["khu"].isdigit()]


def send(client, command, *fields):
    """fields: ('int'|'byte', value)."""
    message = _INVENTORY_MODULE.NSOMessage(command)
    for kind, value in fields:
        getattr(message, f"write_{kind}")(value)
    client.send(message)


def read_int(data):
    return _INVENTORY_MODULE.NSOReader(data).read_int()


def enter_game(username, password, character_name=None, character_index=0):
    """Đăng nhập + chọn nhân vật. Trả client (đã có .characters, .xu) hoặc None."""
    client = DropItemClient(HOST, PORT)
    if not client.connect() or not client.login(username, password, login_timeout=25.0):
        log(f"❌ Đăng nhập {username} thất bại {client.last_server_message}")
        client.disconnect()
        return None
    if not client.characters:
        log(f"❌ {username} không có nhân vật")
        client.disconnect()
        return None
    name = character_name or client.characters[character_index]
    if not client.select_character_and_load_map(name):
        client.disconnect()
        return None
    client.character_name = name
    return client


def go_to_spot(client, map_id, zone_id):
    if not client.move_to_map(map_id, max_steps=25):
        log(f"❌ Không đi được tới map {map_id} (đang ở {client.map_state.map_id})")
        return False
    return client.change_zone(zone_id, map_id)


def run_receiver(row):
    map_id, zone_id = int(row["idmap"]), int(row["khu"])
    while True:
        client = None
        try:
            client = enter_game(row["username"], row["password"], row["ingame"])
            if client is None or not go_to_spot(client, map_id, zone_id):
                log("⏳ Thử lại sau 15 giây")
                time.sleep(15)
                continue
            log(f"✅ {row['ingame']} đứng ở map {map_id} khu {zone_id}, xu={client.xu}. Chờ giao dịch...")
            serve(client)
        except Exception as exc:  # luồng đích không được chết, thử lại
            log(f"❌ Lỗi: {exc!r}")
        finally:
            if client:
                client.disconnect()
        log("⚠️ Mất kết nối, đăng nhập lại sau 5 giây")
        time.sleep(5)


def main():
    log(f"📄 Log: {setup_log('nhan')}")
    receivers = fill_missing_ingame(read_receivers())
    if not receivers:
        log(f"❌ {RECEIVER_CSV.name} không có dòng đủ ingame/idmap/khu")
        return 2
    for number, row in enumerate(receivers, start=1):
        threading.Thread(target=run_receiver, args=(row,), name=thread_name(number, row, "nhan"), daemon=True).start()
        time.sleep(2)  # giãn đăng nhập
    while True:
        time.sleep(3600)


def serve(client):
    accept_at = None  # thời điểm gửi 46 sau khi bên kia đã khóa
    while client.connected:
        if accept_at and time.time() >= accept_at:
            send(client, CMD_TRADE_ACCEPT)
            accept_at = None
        command, data = client.receive(1.0)
        if command is None:
            continue
        if command == CMD_TRADE_INVITE and data:
            inviter = read_int(data)
            log(f"📨 Lời mời giao dịch từ charID={inviter} -> chấp nhận")
            send(client, CMD_TRADE_ACCEPT_INVITE, ("int", inviter))
        elif command == CMD_TRADE_OPEN:
            log(f"🤝 Mở giao dịch với {_INVENTORY_MODULE.NSOReader(data).read_utf()} -> khóa 0 xu")
            send(client, CMD_TRADE_LOCK, ("int", 0), ("byte", 0))
        elif command == CMD_TRADE_LOCK and data:
            log(f"🔒 Bên kia khóa {read_int(data)} xu")
            accept_at = time.time() + TRADE_ACCEPT_DELAY
        elif command == CMD_TRADE_DONE and data:
            log(f"✅ Giao dịch xong, xu hiện tại={read_int(data)}")
            send(client, CMD_TRADE_CANCEL)  # đóng bảng như client gốc, không thì server có thể giữ phiên ~16 phút
            accept_at = None
        elif command == CMD_TRADE_CANCEL:
            log("↩️ Đóng giao dịch (57)")
            accept_at = None
        elif command == client.CMD_SERVER_ERROR:
            log(f"ℹ️ Server: {client._read_server_error(data)}")


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except KeyboardInterrupt:
        pass
