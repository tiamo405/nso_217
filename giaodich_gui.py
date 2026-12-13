#!/usr/bin/env python3
"""Gửi toàn bộ xu của các tài khoản trong account-gd.csv cho các nhân vật đích.

Số luồng = số nhân vật đích hợp lệ trong account-gd-nhan.csv; luồng i luôn gửi
cho đích i, các luồng cùng lấy tài khoản từ một hàng đợi chung. Mỗi tài khoản
xét tối đa 3 nhân vật: có xu thì tới map/khu của đích, mời giao dịch, gửi hết.
Các nhân vật đích phải đang chạy giaodich_nhan.py.

    python3 giaodich_gui.py [account-gd.csv]

Log: log/giao-dich/<ngày>/luong<i>-<ingame>-gui.log (+ gui-tong.log)
"""

import csv
import queue
import sys
import threading
import time
from pathlib import Path

from giaodich_nhan import (
    CMD_CHAR_IN_MAP, CMD_TRADE_ACCEPT, CMD_TRADE_CANCEL, CMD_TRADE_DONE,
    CMD_TRADE_INVITE, CMD_TRADE_LOCK, CMD_TRADE_OPEN, RECEIVER_CSV,
    TRADE_ACCEPT_DELAY, _INVENTORY_MODULE, enter_game, go_to_spot, log,
    read_int, read_receivers, send, setup_log, thread_name,
)
from nhanexp_and_doiyenquaxu import read_accounts

DEFAULT_CSV = Path(__file__).resolve().parent / "account-gd.csv"
CHARACTER_DELAY = 11.0  # đổi nhân vật cùng tài khoản: server chặn đăng nhập lại quá nhanh
ACCOUNT_DELAY = 3.0  # đổi sang tài khoản khác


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


def find_target_id(client, ingame, timeout=8.0):
    deadline = time.time() + timeout
    while client.connected and time.time() < deadline:
        command, data = client.receive(1.0)
        if command == CMD_CHAR_IN_MAP and data:
            char_id, name, x, y = parse_char_in_map(data)
            if name == ingame:
                client.move_character(x, y)  # giao dịch cần đứng gần
                time.sleep(1.0)
                return char_id
    return None


def locate_target(client, target):
    map_id, zone_id = int(target["idmap"]), int(target["khu"])
    target_id = find_target_id(client, target["ingame"])
    if target_id is None:
        # Packet nhân vật trong khu có thể đã bị đọc lướt lúc vào map: ra khu khác rồi vào lại.
        client.change_zone(zone_id + 1 if zone_id < 29 else zone_id - 1, map_id)
        client.change_zone(zone_id, map_id)
        target_id = find_target_id(client, target["ingame"])
    return target_id


BUSY_RETRY_DELAY = 5.0  # đích còn kẹt phiên cũ: chờ rồi mời lại


def give_all_xu(client, target_id, xu, timeout=30.0, busy_timeout=90.0):
    """Trả xu mới sau giao dịch, None nếu thất bại."""
    send(client, CMD_TRADE_INVITE, ("int", target_id))
    opened = other_locked = False
    accept_at = invite_at = None
    deadline = time.time() + timeout
    busy_deadline = time.time() + busy_timeout
    while client.connected and time.time() < deadline:
        if accept_at and time.time() >= accept_at:
            send(client, CMD_TRADE_ACCEPT)
            accept_at = None
        if invite_at and time.time() >= invite_at:
            send(client, CMD_TRADE_INVITE, ("int", target_id))
            invite_at = None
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
            send(client, CMD_TRADE_CANCEL)  # đóng bảng như client gốc trước khi thoát
            return read_int(data)
        elif command == CMD_TRADE_CANCEL:
            log("    ↩️ Giao dịch bị hủy")
            return None
        elif command == client.CMD_SERVER_ERROR:
            message = client._read_server_error(data)
            log(f"    ℹ️ Server: {message}")
            if "đang giao dịch" in message and not opened and time.time() < busy_deadline:
                invite_at = time.time() + BUSY_RETRY_DELAY
                deadline = max(deadline, invite_at + timeout)
                log(f"    ⏳ Đích đang bận, mời lại sau {BUSY_RETRY_DELAY:g} giây")
        if opened and other_locked and accept_at is None and command in (CMD_TRADE_OPEN, CMD_TRADE_LOCK):
            accept_at = time.time() + TRADE_ACCEPT_DELAY
    log(f"    ❌ Timeout giao dịch (mở={opened}, đích khóa={other_locked})")
    return None


def process_character(username, password, index, target):
    """Trả (tên nhân vật, số xu đã gửi | None nếu lỗi, danh sách nhân vật)."""
    client = enter_game(username, password, character_index=index)
    if client is None:
        return None, None, []
    try:
        name, xu = client.character_name, client.xu
        log(f"  👤 {username}[{index}] {name}: xu={xu}")
        if xu <= 0:
            return name, 0, client.characters
        if not go_to_spot(client, int(target["idmap"]), int(target["khu"])):
            return name, None, client.characters
        target_id = locate_target(client, target)
        if target_id is None:
            log(f"    ❌ Không thấy {target['ingame']} ở map {target['idmap']} khu {target['khu']}")
            return name, None, client.characters
        new_xu = give_all_xu(client, target_id, xu)
        if new_xu is None:
            return name, None, client.characters
        log(f"    ✅ {username}/{name} đã gửi {xu - new_xu} xu cho {target['ingame']}, còn {new_xu}")
        return name, xu - new_xu, client.characters
    finally:
        client.disconnect()


def run_sender(target, accounts, total_accounts, sent, failed):
    first = True
    while True:
        try:
            number, username, password = accounts.get_nowait()
        except queue.Empty:
            return
        log(f"[{number}/{total_accounts}] {username}")
        index, count = 0, 1
        while index < count:
            if index > 0:
                time.sleep(CHARACTER_DELAY)
            elif not first:
                time.sleep(ACCOUNT_DELAY)
            first = False
            try:
                name, xu, characters = process_character(username, password, index, target)
            except Exception as exc:  # một nhân vật lỗi không được làm chết cả luồng
                log(f"    ❌ Lỗi {username}[{index}]: {exc}")
                name, xu, characters = None, None, []
            count = min(3, len(characters)) if characters else count
            if xu is None:
                failed.append((username, password, name or index))
            else:
                sent.append(xu)
            index += 1


def main(argv):
    run_dir = setup_log("gui")
    log(f"📄 Log: {run_dir}")
    csv_path = Path(argv[0]) if argv else DEFAULT_CSV
    targets = [r for r in read_receivers() if r["ingame"] and r["idmap"].isdigit() and r["khu"].isdigit()]
    if not targets:
        log(f"❌ {RECEIVER_CSV.name} chưa có đích nào đủ ingame/idmap/khu (chạy giaodich_nhan.py trước)")
        return 2
    accounts = queue.Queue()
    rows = read_accounts(csv_path)
    for number, (username, password) in enumerate(rows, start=1):
        accounts.put((number, username, password))
    log(f"GIAO DỊCH XU: {len(rows)} tài khoản, {len(targets)} luồng -> "
        + ", ".join(f"{t['ingame']}(map {t['idmap']} khu {t['khu']})" for t in targets))
    sent, failed = [], []
    threads = [
        threading.Thread(target=run_sender, args=(t, accounts, len(rows), sent, failed), name=thread_name(number, t, "gui"), daemon=True)
        for number, t in enumerate(targets, start=1)
    ]
    for thread in threads:
        thread.start()
        time.sleep(2)  # giãn đăng nhập
    for thread in threads:
        while thread.is_alive():
            thread.join(1)
    log(f"=== XONG: tổng xu đã gửi={sum(sent)}, nhân vật lỗi={len(failed)} "
        f"{[f'{u}/{n}' for u, _, n in failed]} ===")
    if failed:
        retry_csv = run_dir / f"gui-loi-{time.strftime('%H%M%S')}.csv"
        write_accounts(retry_csv, failed)
        log(f"📝 Tài khoản lỗi: {retry_csv}\n   Chạy lại: python3 giaodich_gui.py {retry_csv}")
    return 1 if failed else 0


def write_accounts(path, failed):
    """CSV username,password của các tài khoản có nhân vật lỗi (mỗi tài khoản 1 dòng)."""
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.writer(handle)
        writer.writerow(["username", "password"])
        writer.writerows(dict.fromkeys((u, p) for u, p, _ in failed))


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
