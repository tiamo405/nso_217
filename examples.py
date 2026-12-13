#!/usr/bin/env python3
"""Test đăng nhập một tài khoản vào server NSO."""

from hoatdong import NSOActivityClient


# Sửa trực tiếp thông tin test tại đây.
from server_config import GAME_HOST as HOST, GAME_PORT as PORT
USERNAME = "luongclone1"
PASSWORD = "cuibapvh123"


def main():
    print(f"Đang kết nối {HOST}:{PORT}...")
    print(f"Tài khoản: {USERNAME}")

    client = NSOActivityClient(HOST, PORT)
    try:
        if not client.connect():
            print("❌ Không thể kết nối hoặc key exchange thất bại")
            return 1

        print("✅ Kết nối và key exchange thành công")
        if not client.login(USERNAME, PASSWORD):
            print("❌ Login thất bại")
            return 1

        print(f"✅ LOGIN THÀNH CÔNG: {len(client.characters)} nhân vật")
        for index, (name, level, school) in enumerate(client.characters):
            print(f"  [{index}] {name} - level {level} - {school}")
        return 0
    finally:
        client.disconnect()


if __name__ == "__main__":
    raise SystemExit(main())
