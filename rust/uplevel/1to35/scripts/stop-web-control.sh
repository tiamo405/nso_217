#!/usr/bin/env bash
# Dừng tiến trình nso-uplevel1to35 (web hoặc chạy một lượt) đang dùng thư mục run này.
# Mọi tài khoản đang chạy bị ngắt kết nối. Cấu hình web vẫn nhớ "đang muốn chạy":
# lần mở web sau sẽ tự chạy tiếp; muốn dừng hẳn thì bấm "Dừng tất cả" trên web trước.
set -euo pipefail
source "$(dirname -- "${BASH_SOURCE[0]}")/common.sh"

if ! pid=$(up_running_pid); then
    echo "Không có nso-uplevel1to35 nào đang chạy với $UP_RUN_DIR."
    exit 0
fi
up_kill "$pid"
for _ in $(seq 1 50); do
    up_running_pid >/dev/null || { echo "Đã dừng nso-uplevel1to35 (PID $pid)."; exit 0; }
    sleep 0.1
done
echo "PID $pid chưa thoát sau 5 giây; kiểm tra lại rồi tự kill -9 nếu cần." >&2
exit 1
