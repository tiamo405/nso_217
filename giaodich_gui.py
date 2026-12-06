#!/usr/bin/env python3
"""Lần lượt từng tài khoản trong account-gd.csv, từng nhân vật (tối đa 3):
có xu trong hành trang thì tới map/khu của nhân vật đích, mời giao dịch và
gửi toàn bộ xu. Nhân vật đích phải đang chạy giaodich_nhan.py.

    python3 giaodich_gui.py [account-gd.csv]
"""

import sys
import time
from pathlib import Path

from giaodich_nhan import (
    CMD_CHAR_IN_MAP, CMD_TRADE_ACCEPT, CMD_TRADE_CANCEL, CMD_TRADE_DONE,
    CMD_TRADE_INVITE, CMD_TRADE_LOCK, CMD_TRADE_OPEN, INGAME, MAP_ID, ZONE_ID,
    TRADE_ACCEPT_DELAY, _INVENTORY_MODULE, enter_game, go_to_spot, log,
    read_int, send,
)
from nhanexp_and_doiyenquaxu import read_accounts

DEFAULT_CSV = Path(__file__).resolve().parent / "account-gd.csv"
ACCOUNT_DELAY = 11.0  # server chặn đăng nhập quá nhanh


def parse_char_in_map(data):
    """Packet 3 (Controller.gameAA(Char, Message)): trả (charID, tên, x, y)."""
    reader = _INVENTORY_MODULE.NSOReader(data)
    char_id = reader.read_int()
    if reader.read_utf():
        reader.read_byte()
    reader.read_boolean()
    reader.read_byte()
    reader.read_byte()
    reader.read_byte()
    reader.read_short()
    name = reader.read_utf()
    reader.read_int(), reader.read_int(), reader.read_ubyte()  # hp, maxHp, level
    reader.read_short(), reader.read_short(), reader.read_short()  # wp, body, leg
    reader.read_byte()  # mobMe
    return char_id, name, reader.read_short(), reader.read_short()


def find_target_id(client, timeout=8.0):
    deadline = time.time() + timeout
    while client.connected and time.time() < deadline:
        command, data = client.receive(1.0)
        if command == CMD_CHAR_IN_MAP and data:
            char_id, name, x, y = parse_char_in_map(data)
            if name == INGAME:
                client.move_character(x, y)  # giao dịch cần đứng gần
                time.sleep(1.0)
                return char_id
    return None


def locate_target(client):
    target_id = find_target_id(client)
    if target_id is None:
        # Packet nhân vật trong khu có thể đã bị đọc lướt lúc vào map: ra khu khác rồi vào lại.
        client.change_zone(ZONE_ID + 1 if ZONE_ID < 29 else ZONE_ID - 1, MAP_ID)
        client.change_zone(ZONE_ID, MAP_ID)
        target_id = find_target_id(client)
    return target_id


def give_all_xu(client, target_id, xu, timeout=30.0):
    """Trả xu mới sau giao dịch, None nếu thất bại."""
    send(client, CMD_TRADE_INVITE, ("int", target_id))
    opened = other_locked = False
    accept_at = None
    deadline = time.time() + timeout
    while client.connected and time.time() < deadline:
        if accept_at and time.time() >= accept_at:
            send(client, CMD_TRADE_ACCEPT)
            accept_at = None
        command, data = client.receive(1.0)
        if command is None:
            continue
        if command == CMD_TRADE_OPEN:
            opened = True
            send(client, CMD_TRADE_LOCK, ("int", xu), ("byte", 0))
            log(f"    🔒 Khóa {xu} xu")
        elif command == CMD_TRADE_LOCK:
            other_locked = True
        elif command == CMD_TRADE_DONE and data:
            return read_int(data)
        elif command == CMD_TRADE_CANCEL:
            log("    ↩️ Giao dịch bị hủy")
            return None
        elif command == client.CMD_SERVER_ERROR:
            log(f"    ℹ️ Server: {client._read_server_error(data)}")
        if opened and other_locked and accept_at is None and command in (CMD_TRADE_OPEN, CMD_TRADE_LOCK):
            accept_at = time.time() + TRADE_ACCEPT_DELAY
    log(f"    ❌ Timeout giao dịch (mở={opened}, đích khóa={other_locked})")
    return None


def process_character(username, password, index):
    """Trả (tên nhân vật, số xu đã gửi | None nếu lỗi, danh sách nhân vật)."""
    client = enter_game(username, password, character_index=index)
    if client is None:
        return None, None, []
    try:
        name, xu = client.character_name, client.xu
        log(f"  👤 [{index}] {name}: xu={xu}")
        if xu <= 0:
            return name, 0, client.characters
        if not go_to_spot(client):
            return name, None, client.characters
        target_id = locate_target(client)
        if target_id is None:
            log(f"    ❌ Không thấy {INGAME} ở map {MAP_ID} khu {ZONE_ID}")
            return name, None, client.characters
        new_xu = give_all_xu(client, target_id, xu)
        if new_xu is None:
            return name, None, client.characters
        log(f"    ✅ Đã gửi {xu - new_xu} xu cho {INGAME}, còn {new_xu}")
        return name, xu - new_xu, client.characters
    finally:
        client.disconnect()


def main(argv):
    csv_path = Path(argv[0]) if argv else DEFAULT_CSV
    accounts = read_accounts(csv_path)
    log(f"GIAO DỊCH XU -> {INGAME} (map {MAP_ID} khu {ZONE_ID}): {len(accounts)} tài khoản")
    total, failed = 0, []
    for number, (username, password) in enumerate(accounts, start=1):
        log(f"[{number}/{len(accounts)}] {username}")
        index, count = 0, 1
        while index < count:
            if number > 1 or index > 0:
                time.sleep(ACCOUNT_DELAY)
            name, sent, characters = process_character(username, password, index)
            count = min(3, len(characters)) if characters else count
            if sent is None:
                failed.append(f"{username}/{name or index}")
            else:
                total += sent
            index += 1
    log(f"=== XONG: tổng xu đã gửi={total}, lỗi={len(failed)} {failed} ===")
    return 1 if failed else 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
