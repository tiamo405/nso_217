#!/usr/bin/env bash
# Mở web điều khiển NVHN (Rust). Web và các tài khoản chạy chung một tiến trình.
#
#   ./run-web-control.sh              chạy ở foreground (dùng cho systemd, tmux)
#   ./run-web-control.sh --daemon     chạy nền, log tiến trình ở run/web.out
#   ./run-web-control.sh [tùy chọn]   mọi tùy chọn khác chuyển thẳng cho `nso-nvhn web`
#                                     (vd --workers 250 --proxy --no-delete --no-hat)
#
# Cấu hình qua môi trường hoặc <gốc repo>/.env:
#   NSO_RUST_WEB_HOST  mặc định 127.0.0.1 (đặt 0.0.0.0 chỉ khi máy không mở thẳng ra Internet:
#                      web không có mật khẩu; nên đi qua Tailscale hoặc SSH tunnel)
#   NSO_RUST_WEB_PORT  mặc định 8090
#   NSO_RUST_RUN_DIR   mặc định rust/nvhn/run
#   NSO_SERVER, PROXY_TK_FILE, NSO_PROXY_USE_LOCAL: như bản Java
set -euo pipefail
source "$(dirname -- "${BASH_SOURCE[0]}")/common.sh"

daemon=0
args=()
for a in "$@"; do
    if [[ "$a" == "--daemon" ]]; then daemon=1; else args+=("$a"); fi
done

if pid=$(nvhn_running_pid); then
    echo "nso-nvhn đang chạy (PID $pid) với thư mục $NVHN_RUN_DIR. Dừng nó trước: $NVHN_SCRIPT_DIR/stop-web-control.sh" >&2
    exit 1
fi
nvhn_check_java
nvhn_ensure_built
mkdir -p -- "$NVHN_RUN_DIR"
cd -- "$REPO_DIR"

cmd=("$NVHN_BIN" web --root "$REPO_DIR" --run-dir "$NVHN_RUN_DIR" --host "$NVHN_WEB_HOST" --port "$NVHN_WEB_PORT" "${args[@]}")
if (( daemon )); then
    nohup "${cmd[@]}" >>"$NVHN_RUN_DIR/web.out" 2>&1 &
    pid=$!
    sleep 1
    if kill -0 "$pid" 2>/dev/null; then
        echo "Đã chạy nền (PID $pid): http://$NVHN_WEB_HOST:$NVHN_WEB_PORT — log tiến trình: $NVHN_RUN_DIR/web.out"
    else
        echo "Không khởi động được, xem $NVHN_RUN_DIR/web.out:" >&2
        tail -n 5 "$NVHN_RUN_DIR/web.out" >&2
        exit 1
    fi
else
    exec "${cmd[@]}"
fi
