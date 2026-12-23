#!/usr/bin/env bash
# Mở web điều khiển uplevel (Rust). Web và các tài khoản chạy chung một tiến trình.
#
#   ./run-web-control.sh              chạy ở foreground (dùng cho systemd, tmux)
#   ./run-web-control.sh --daemon     chạy nền, log tiến trình ở run/web.out
#   ./run-web-control.sh [tùy chọn]   mọi tùy chọn khác chuyển thẳng cho `nso-uplevel web`
#                                     (vd --workers 250 --proxy --legs 1to35,35to49 --phai quat --no-gift)
#
# Cấu hình qua môi trường hoặc <gốc repo>/.env:
#   NSO_UPLEVEL_WEB_HOST  mặc định 127.0.0.1 (đặt 0.0.0.0 chỉ khi máy không mở thẳng ra Internet:
#                      web không có mật khẩu; nên đi qua Tailscale hoặc SSH tunnel)
#   NSO_UPLEVEL_WEB_PORT  mặc định 8091
#   NSO_UPLEVEL_RUN_DIR   mặc định rust/uplevel/run/uplevel
#   NSO_SERVER, PROXY_TK_FILE, NSO_PROXY_USE_LOCAL: như bản Java
set -euo pipefail
source "$(dirname -- "${BASH_SOURCE[0]}")/common.sh"

daemon=0
args=()
for a in "$@"; do
    if [[ "$a" == "--daemon" ]]; then daemon=1; else args+=("$a"); fi
done

if pid=$(up_running_pid); then
    echo "nso-uplevel đang chạy (PID $pid) với thư mục $UP_RUN_DIR. Dừng nó trước: $UP_SCRIPT_DIR/stop-web-control.sh" >&2
    exit 1
fi
up_ensure_built
mkdir -p -- "$UP_RUN_DIR"
cd -- "$REPO_DIR"

cmd=("$UP_BIN" web --root "$REPO_DIR" --run-dir "$UP_RUN_DIR" --host "$UP_WEB_HOST" --port "$UP_WEB_PORT" "${args[@]}")
if (( daemon )); then
    nohup "${cmd[@]}" >>"$UP_RUN_DIR/web.out" 2>&1 &
    pid=$!
    # Phân giải tên server có thể mất hàng chục giây khi DNS lỗi: chỉ báo "đã chạy" khi cổng web đã mở.
    probe=$UP_WEB_HOST
    [[ "$probe" == 0.0.0.0 ]] && probe=127.0.0.1
    for ((i = 0; i < 60; i++)); do
        sleep 1
        if ! kill -0 "$pid" 2>/dev/null; then
            echo "Không khởi động được, xem $UP_RUN_DIR/web.out:" >&2
            tail -n 5 "$UP_RUN_DIR/web.out" >&2
            exit 1
        fi
        if (exec 3<>"/dev/tcp/$probe/$UP_WEB_PORT") 2>/dev/null; then
            echo "Đã chạy nền (PID $pid): http://$UP_WEB_HOST:$UP_WEB_PORT — log tiến trình: $UP_RUN_DIR/web.out"
            exit 0
        fi
    done
    echo "Tiến trình (PID $pid) còn chạy nhưng web chưa mở sau 60 giây, xem $UP_RUN_DIR/web.out" >&2
    exit 1
else
    exec "${cmd[@]}"
fi
