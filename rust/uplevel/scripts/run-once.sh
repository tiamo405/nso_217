#!/usr/bin/env bash
# Chạy một lượt không có web rồi thoát (mã thoát 0 khi mọi tài khoản xong).
#   ./run-once.sh --workers 10             10 luồng, mỗi luồng chạy lần lượt tài khoản của nó
#   ./run-once.sh                          mỗi tài khoản một luồng (tất cả cùng lúc)
#   ./run-once.sh --workers 250 --proxy    thêm proxy trong proxy-tk.txt
#   ./run-once.sh --phai quat            phái chung cho tài khoản không ghi cột phái
#   ./run-once.sh --legs 1to35,35to49,49to6x   chạy liền các chặng (mặc định chỉ 1to35)
#   ./run-once.sh --resume                 bỏ qua tài khoản đã có worker.done
# Xem mọi tùy chọn: ./run-once.sh --help
set -euo pipefail
source "$(dirname -- "${BASH_SOURCE[0]}")/common.sh"

if pid=$(up_running_pid); then
    echo "nso-uplevel đang chạy (PID $pid) với thư mục $UP_RUN_DIR; không chạy hai tiến trình trên cùng thư mục." >&2
    exit 1
fi
up_ensure_built
cd -- "$REPO_DIR"
exec "$UP_BIN" --root "$REPO_DIR" --run-dir "$UP_RUN_DIR" "$@"
