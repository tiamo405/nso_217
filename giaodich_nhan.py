#!/usr/bin/env python3
"""Nhân vật ĐÍCH: đứng ở map/khu cố định, tự chấp nhận mọi lời mời giao dịch.

    python3 giaodich_nhan.py

Giao thức (Service.java / Controller.java):
  43 mời (int charID)  -> 44 chấp nhận (int inviterID) -> 37 mở bảng giao dịch
  45 khóa (int xu, byte n, n*byte slot) -> 46 đồng ý -> 58 xong (int xu mới)
  57 hủy giao dịch. Client gốc chờ 5 giây sau khi cả hai khóa mới cho đồng ý.
"""

import time

from bo_do_ra_dat import DropItemClient, _INVENTORY_MODULE
from server_config import GAME_HOST as HOST, GAME_PORT as PORT

# ===== CẤU HÌNH NHÂN VẬT ĐÍCH =====
USER = "luongclone001"
PASS = "ngan2021"
INGAME = "fdyihr"
MAP_ID = 1
ZONE_ID = 20

CMD_CHAR_IN_MAP = 3
CMD_TRADE_INVITE = 43
CMD_TRADE_ACCEPT_INVITE = 44
CMD_TRADE_LOCK = 45
CMD_TRADE_ACCEPT = 46
CMD_TRADE_OPEN = 37
CMD_TRADE_CANCEL = 57
CMD_TRADE_DONE = 58
TRADE_ACCEPT_DELAY = 5.5  # client gốc chặn nút đồng ý 5 giây sau khi cả hai khóa


def log(*args):
    print(time.strftime("%H:%M:%S"), *args, flush=True)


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


def go_to_spot(client, map_id=MAP_ID, zone_id=ZONE_ID):
    if not client.move_to_map(map_id, max_steps=25):
        log(f"❌ Không đi được tới map {map_id} (đang ở {client.map_state.map_id})")
        return False
    return client.change_zone(zone_id, map_id)


def main():
    while True:
        client = enter_game(USER, PASS, INGAME)
        if client is None or not go_to_spot(client):
            if client:
                client.disconnect()
            log("⏳ Thử lại sau 15 giây")
            time.sleep(15)
            continue
        log(f"✅ {INGAME} đứng ở map {MAP_ID} khu {ZONE_ID}, xu={client.xu}. Chờ giao dịch...")
        serve(client)
        client.disconnect()
        log("⚠️ Mất kết nối, đăng nhập lại sau 5 giây")
        time.sleep(5)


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
            accept_at = None
        elif command == CMD_TRADE_CANCEL:
            log("↩️ Đóng giao dịch (57)")
            accept_at = None
        elif command == client.CMD_SERVER_ERROR:
            log(f"ℹ️ Server: {client._read_server_error(data)}")


if __name__ == "__main__":
    try:
        main()
    except KeyboardInterrupt:
        pass
