#!/usr/bin/env python3
"""Lọc tài khoản gửi xu bị lỗi từ log luong*-gui.log (kể cả khi lần chạy bị dừng giữa chừng).

    python3 giaodich_loc_loi.py [log/giao-dich/<ngày>] [account-gd.csv]
    python3 giaodich_gui.py log/giao-dich/<ngày>/gui-loi-tu-log.csv

Một tài khoản lỗi nếu lần xử lý GẦN NHẤT của nó trong log có dòng ❌, nên chạy
lại thành công thì tài khoản tự biến khỏi danh sách ở lần lọc sau.
"""

import csv
import re
import sys
import time
from pathlib import Path

from nhanexp_and_doiyenquaxu import read_accounts

ROOT_DIR = Path(__file__).resolve().parent
ACCOUNT_LINE = re.compile(r"\] \[\d+/\d+\] (\S+)\s*$")


def failed_usernames(log_dir):
    status = {}
    for path in sorted(log_dir.glob("luong*-gui.log")):
        current = None
        for line in path.open(encoding="utf-8", errors="replace"):
            match = ACCOUNT_LINE.search(line)
            if match:
                current = match.group(1)
                status[current] = True
            elif current and "❌" in line:
                status[current] = False
    return [user for user, ok in status.items() if not ok]


def main(argv):
    log_dir = Path(argv[0]) if argv else ROOT_DIR / "log" / "giao-dich" / time.strftime("%Y%m%d")
    accounts_csv = Path(argv[1]) if len(argv) > 1 else ROOT_DIR / "account-gd.csv"
    if not log_dir.is_dir():
        print(f"❌ Chưa có thư mục log {log_dir} (ngày đó chưa chạy gửi xu?)")
        return 2
    passwords = dict(read_accounts(accounts_csv))
    failed = failed_usernames(log_dir)
    out = log_dir / "gui-loi-tu-log.csv"
    with out.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.writer(handle)
        writer.writerow(["username", "password"])
        writer.writerows((user, passwords[user]) for user in failed if user in passwords)
    missing = [user for user in failed if user not in passwords]
    print(f"{len(failed)} tài khoản lỗi -> {out}" + (f" (không có trong {accounts_csv.name}: {missing})" if missing else ""))
    print(f"Chạy lại: python3 giaodich_gui.py {out}")


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
