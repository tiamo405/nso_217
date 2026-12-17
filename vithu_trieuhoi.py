#!/usr/bin/env python3
"""Nhận lượt triệu hồi Vĩ thú MIỄN PHÍ (nút "0 x1"), NSO mobile 4.1.1/5.1.1.

Giao thức giải mã từ BijuuSummonPopup / Service (dump il2cpp 4.1.1, đã chạy thật trên 5.1.1):
  Gửi  cmd 117: byte 11            -> hỏi trạng thái triệu hồi
       cmd 117: byte 1, byte n     -> triệu hồi n lần (summonBijuu)
  Nhận cmd 117: byte -1, sub 12    -> short trứng, int giá lượng, long giá yên,
                                      int giây còn lại tới lượt miễn phí (<=0: sẵn sàng)
       cmd 117: byte -1, sub 2     -> short trứng, ubyte n, n x short itemId
Chỉ triệu hồi khi lượt miễn phí sẵn sàng; đã dùng (nút hiện 1200 lượng) thì bỏ qua.
nhanexp_and_doiyenquaxu.py gọi claim_free() cho từng nhân vật.

Chạy riêng: python3 vithu_trieuhoi.py --user tetbon --password 000111
            python3 vithu_trieuhoi.py accounts.csv     (username,password mỗi dòng)
"""

import argparse
import struct
import time
from pathlib import Path

from hoatdong import NSOActivityClient, NSOMessage, NSOReader, read_accounts

SERVERS = {1: "s1.nsomobile.com", 234: "s234.nsomobile.com"}
PORT = 14444
CMD_BIJUU = 117
SUB_SUMMON = 1
SUB_RESULT = 2
SUB_STATE_REQ = 11
SUB_STATE = 12


def parse_state(data):
    """data đã bỏ 2 byte đầu (-1, sub)."""
    tokens, luong, yen, free_wait = struct.unpack(">hiqi", data[:18])
    return {"tokens": tokens, "luong": luong, "yen": yen, "free_wait": free_wait}


def parse_result(data):
    r = NSOReader(data)
    tokens = r.read_short()
    return tokens, [r.read_short() for _ in range(r.read_ubyte())]


def wait_bijuu(client, sub, log, timeout=10):
    deadline = time.time() + timeout
    while time.time() < deadline:
        cmd, data = client.receive(max(0.2, deadline - time.time()))
        if cmd is None:
            if client.last_receive_error != "timeout":
                break
            continue
        if cmd in (-26, -24):
            log(f"    ← Server: {client._read_server_error(data)}")
        elif cmd == CMD_BIJUU and len(data) >= 2 and data[0] == 0xFF and data[1] == sub:
            return data[2:]
    return None


def send_bijuu(client, *payload):
    msg = NSOMessage(CMD_BIJUU)
    for b in payload:
        msg.write_byte(b)
    client.send(msg)


def claim_free(client, log=print):
    """Trả 'claimed' / 'skip'; raise RuntimeError nếu lỗi."""
    send_bijuu(client, SUB_STATE_REQ)
    data = wait_bijuu(client, SUB_STATE, log)
    if data is None:
        raise RuntimeError("Không nhận được trạng thái triệu hồi Vĩ thú")
    st = parse_state(data)
    log(f"    🥚 Vĩ thú: trứng={st['tokens']}, giá={st['luong']} lượng + {st['yen']:,} yên, "
        f"miễn phí sau {st['free_wait']}s")
    if st["free_wait"] > 0:
        log(f"    ⏭️ Đã dùng lượt triệu hồi miễn phí (x1 mất {st['luong']} lượng) -> bỏ qua")
        return "skip"
    send_bijuu(client, SUB_SUMMON, 1)
    data = wait_bijuu(client, SUB_RESULT, log)
    if data is None:
        raise RuntimeError("Không nhận được kết quả triệu hồi Vĩ thú")
    _, ids = parse_result(data)
    log(f"    ✅ Đã triệu hồi Vĩ thú miễn phí, nhận itemId={ids}")
    send_bijuu(client, SUB_STATE_REQ)  # xác nhận lượt miễn phí đã chuyển sang trả phí
    data = wait_bijuu(client, SUB_STATE, log)
    if data is not None and parse_state(data)["free_wait"] <= 0:
        raise RuntimeError("Sau triệu hồi vẫn báo còn lượt miễn phí")
    return "claimed"


def process_account(host, port, username, password):
    """Mỗi nhân vật đăng nhập lại một phiên."""
    stats = {"claimed": 0, "skip": 0, "failed": 0}
    names = None
    index = 0
    while names is None or index < len(names):
        client = NSOActivityClient(host, port)
        try:
            if not client.connect() or not client.login(username, password):
                raise RuntimeError("Không kết nối/đăng nhập được")
            current = [c[0] for c in client.characters]
            names = names or current
            print(f"  👤 {names[index]}")
            if names[index] not in current or not client.select_character(current.index(names[index])):
                raise RuntimeError("Không vào được nhân vật")
            client.drain(2)
            stats[claim_free(client)] += 1
        except Exception as exc:
            print(f"  ❌ {username}: {exc}")
            stats["failed"] += 1
            if names is None:
                break
        finally:
            client.disconnect()
        index += 1
    return stats


def main(argv=None):
    p = argparse.ArgumentParser(description="Nhận lượt triệu hồi Vĩ thú miễn phí")
    p.add_argument("csv_file", nargs="?", type=Path)
    p.add_argument("--user")
    p.add_argument("--password")
    p.add_argument("--server", type=int, default=1, choices=sorted(SERVERS))
    p.add_argument("--host", help="ghi đè --server")
    p.add_argument("--port", type=int, default=PORT)
    p.add_argument("--delay", type=float, default=3.0, help="giây chờ giữa các tài khoản")
    args = p.parse_args(argv)
    if args.user and args.password:
        accounts = [(args.user, args.password)]
    elif args.csv_file:
        accounts = read_accounts(args.csv_file)
    else:
        p.error("cần --user/--password hoặc file CSV")
    host = args.host or SERVERS[args.server]
    total = {"claimed": 0, "skip": 0, "failed": 0}
    for i, (user, pwd) in enumerate(accounts, 1):
        if i > 1:
            time.sleep(args.delay)
        print(f"\n[{i}/{len(accounts)}] {user} @ {host}:{args.port}")
        for k, v in process_account(host, args.port, user, pwd).items():
            total[k] += v
    print(f"\nTỔNG: nhận={total['claimed']}, bỏ qua={total['skip']}, lỗi={total['failed']}")
    return 1 if total["failed"] else 0


if __name__ == "__main__":
    raise SystemExit(main())
