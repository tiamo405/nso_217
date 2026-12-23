#!/usr/bin/env bash
# Dùng chung cho các script trong rust/uplevel/1to35/scripts (source, không chạy trực tiếp).
# Đường dẫn và cấu hình lấy từ biến môi trường, hoặc từ <gốc repo>/.env như các script Java.

UP_SCRIPT_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
UP_DIR=$(cd -- "$UP_SCRIPT_DIR/.." && pwd)
WORKSPACE_DIR=$(cd -- "$UP_DIR/.." && pwd)
REPO_DIR=$(cd -- "$WORKSPACE_DIR/../.." && pwd)
ENV_FILE=${NSO_ENV_FILE:-"$REPO_DIR/.env"}

if [[ -f "$ENV_FILE" ]]; then
    set -a
    # shellcheck disable=SC1090
    source "$ENV_FILE"
    set +a
fi

# Cổng riêng (8091): web_control của bản Java dùng 8080, NVHN (Rust) dùng 8090.
UP_WEB_HOST=${NSO_UPLEVEL_WEB_HOST:-127.0.0.1}
UP_WEB_PORT=${NSO_UPLEVEL_WEB_PORT:-8091}
UP_RUN_DIR=${NSO_UPLEVEL_RUN_DIR:-"$WORKSPACE_DIR/run/1to35"}
# Windows: chạy các script này trong Git Bash (MSYS); binary có đuôi .exe, PID là PID Windows.
UP_WIN=0 UP_EXE=
if [[ "${OSTYPE:-}" == msys* || "${OSTYPE:-}" == cygwin* ]]; then UP_WIN=1 UP_EXE=.exe; fi
UP_BIN=${NSO_UPLEVEL_BIN:-"$WORKSPACE_DIR/target/release/nso-uplevel1to35$UP_EXE"}
UP_PID_FILE="$UP_RUN_DIR/nso-uplevel1to35.pid"

if ! [[ "$UP_WEB_PORT" =~ ^[0-9]+$ ]] || (( UP_WEB_PORT < 1 || UP_WEB_PORT > 65535 )); then
    echo "NSO_UPLEVEL_WEB_PORT không hợp lệ: $UP_WEB_PORT" >&2
    exit 1
fi

up_cargo() {
    if command -v cargo >/dev/null 2>&1; then
        command -v cargo
    elif [[ -x "$HOME/.cargo/bin/cargo" ]]; then
        echo "$HOME/.cargo/bin/cargo"
    else
        return 1
    fi
}

# In PID của nso-uplevel1to35 đang dùng thư mục run này (nếu còn sống), không in gì nếu không có.
up_running_pid() {
    local pid
    [[ -f "$UP_PID_FILE" ]] || return 1
    pid=$(tr -dc '0-9' <"$UP_PID_FILE")
    [[ -n "$pid" ]] || return 1
    if ((UP_WIN)); then
        tasklist //FI "PID eq $pid" //NH 2>/dev/null | grep -q "nso-uplevel1to35" || return 1
        echo "$pid"
        return 0
    fi
    [[ -r "/proc/$pid/cmdline" ]] || return 1
    tr '\0' ' ' <"/proc/$pid/cmdline" | grep -q "nso-uplevel1to35" || return 1
    echo "$pid"
}

# Dừng tiến trình theo PID (PID Windows trên Git Bash).
up_kill() {
    if ((UP_WIN)); then taskkill //F //PID "$1" >/dev/null; else kill "$1"; fi
}

up_ensure_built() {
    if [[ ! -x "$UP_BIN" ]]; then
        echo "Chưa có $UP_BIN, đang build..." >&2
        "$UP_SCRIPT_DIR/build.sh" >&2
    fi
}
