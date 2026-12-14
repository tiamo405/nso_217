#!/usr/bin/env bash
# Dùng chung cho các script trong rust/nvhn/scripts (source, không chạy trực tiếp).
# Đường dẫn và cấu hình lấy từ biến môi trường, hoặc từ <gốc repo>/.env như các script Java.

NVHN_SCRIPT_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
NVHN_DIR=$(cd -- "$NVHN_SCRIPT_DIR/.." && pwd)
REPO_DIR=$(cd -- "$NVHN_DIR/../.." && pwd)
ENV_FILE=${NSO_ENV_FILE:-"$REPO_DIR/.env"}

if [[ -f "$ENV_FILE" ]]; then
    set -a
    # shellcheck disable=SC1090
    source "$ENV_FILE"
    set +a
fi

# Cổng riêng (8090) để không đụng web_control của bản Java (NSO_WEB_PORT, mặc định 8080).
NVHN_WEB_HOST=${NSO_RUST_WEB_HOST:-127.0.0.1}
NVHN_WEB_PORT=${NSO_RUST_WEB_PORT:-8090}
NVHN_RUN_DIR=${NSO_RUST_RUN_DIR:-"$NVHN_DIR/run"}
# Windows: chạy các script này trong Git Bash (MSYS); binary có đuôi .exe, PID là PID Windows.
NVHN_WIN=0 NVHN_EXE=
if [[ "${OSTYPE:-}" == msys* || "${OSTYPE:-}" == cygwin* ]]; then NVHN_WIN=1 NVHN_EXE=.exe; fi
NVHN_BIN=${NSO_RUST_BIN:-"$NVHN_DIR/target/release/nso-nvhn$NVHN_EXE"}
NVHN_PID_FILE="$NVHN_RUN_DIR/nso-nvhn.pid"

if ! [[ "$NVHN_WEB_PORT" =~ ^[0-9]+$ ]] || (( NVHN_WEB_PORT < 1 || NVHN_WEB_PORT > 65535 )); then
    echo "NSO_RUST_WEB_PORT không hợp lệ: $NVHN_WEB_PORT" >&2
    exit 1
fi

nvhn_cargo() {
    if command -v cargo >/dev/null 2>&1; then
        command -v cargo
    elif [[ -x "$HOME/.cargo/bin/cargo" ]]; then
        echo "$HOME/.cargo/bin/cargo"
    else
        return 1
    fi
}

# In PID của nso-nvhn đang dùng thư mục run này (nếu còn sống), không in gì nếu không có.
nvhn_running_pid() {
    local pid
    [[ -f "$NVHN_PID_FILE" ]] || return 1
    pid=$(tr -dc '0-9' <"$NVHN_PID_FILE")
    [[ -n "$pid" ]] || return 1
    if ((NVHN_WIN)); then
        tasklist //FI "PID eq $pid" //NH 2>/dev/null | grep -q "nso-nvhn" || return 1
        echo "$pid"
        return 0
    fi
    [[ -r "/proc/$pid/cmdline" ]] || return 1
    tr '\0' ' ' <"/proc/$pid/cmdline" | grep -q "nso-nvhn" || return 1
    echo "$pid"
}

# Dừng tiến trình theo PID (PID Windows trên Git Bash).
nvhn_kill() {
    if ((NVHN_WIN)); then taskkill //F //PID "$1" >/dev/null; else kill "$1"; fi
}

# Windows: binary không đọc được /proc nên không tự thấy worker Java (OptimizedMain); kiểm tra ở đây.
nvhn_check_java() {
    ((NVHN_WIN)) || return 0
    local found
    found=$(powershell -NoProfile -Command "Get-CimInstance Win32_Process -Filter \"Name='java.exe' or Name='javaw.exe'\" | Where-Object { \$_.CommandLine -match 'OptimizedMain' } | ForEach-Object { \$_.ProcessId }" 2>/dev/null | tr -d '\r')
    if [[ -n "$found" ]]; then
        echo "Worker Java (OptimizedMain) đang chạy, PID: $found. Dừng nó trước (optimized-runtime/windows/stop.bat)." >&2
        exit 1
    fi
}

nvhn_ensure_built() {
    if [[ ! -x "$NVHN_BIN" ]]; then
        echo "Chưa có $NVHN_BIN, đang build..." >&2
        "$NVHN_SCRIPT_DIR/build.sh" >&2
    fi
}
