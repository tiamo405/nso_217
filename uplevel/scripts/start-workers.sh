#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
UPLEVEL_DIR=$(cd -- "$SCRIPT_DIR/.." && pwd)
REPO_DIR=$(cd -- "$UPLEVEL_DIR/.." && pwd)
BUILD_DIR=$(realpath -m -- "${UPLEVEL_BUILD_DIR:-"$UPLEVEL_DIR/build"}")
CLASSES_DIR="$BUILD_DIR/classes"
RUN_DIR=${UPLEVEL_RUN_DIR:-"$UPLEVEL_DIR/run"}
WORKERS_DIR=${UPLEVEL_WORKERS_DIR:-"$UPLEVEL_DIR/workers"}
source "$REPO_DIR/scripts/native-common.sh"
# Có binary native-image (build tạo khi có GraalVM) thì chạy nó thay java; JAVA_BIN=java hoặc NSO_NATIVE=0 để ép JVM.
NSO_NATIVE_ACTIVE=0
if nso_use_native "$BUILD_DIR/native/nso-uplevel"; then NSO_NATIVE_ACTIVE=1; fi
JAVA_BIN=${JAVA_BIN:-java}
JAVA_XMS=${JAVA_XMS:-8m}
JAVA_XMX=${JAVA_XMX:-36m}
START_DELAY=${UPLEVEL_START_DELAY:-3}
AS20_MODE=${UPLEVEL_MODE:-0}
NSO_SERVER=${NSO_SERVER:-$(sed -n 's/^NSO_SERVER=//p' "$SCRIPT_DIR/../../server.conf")}
SERVER_NAME=${UPLEVEL_SERVER:-$NSO_SERVER}
JAVA_OPTS=${JAVA_OPTS:-}
# Cờ JVM gọn: heap thật chỉ ~5-20MB, phần RAM còn lại là G1/JIT C2/thread -> SerialGC + C1 giảm RSS
# ~110MB -> ~55MB/worker (đo 2026-12-01). JAVA_TUNING= (rỗng) để dùng mặc định JVM; JAVA_OPTS đứng sau nên ghi đè được.
JAVA_TUNING=${JAVA_TUNING-"-XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:ReservedCodeCacheSize=16m -Xss256k -XX:MaxMetaspaceSize=32m"}
JAVA_OPTS="$JAVA_TUNING $JAVA_OPTS"
# Binary native không hiểu cờ -XX của JVM.
if (( NSO_NATIVE_ACTIVE )); then JAVA_OPTS=$(nso_strip_xx "$JAVA_OPTS"); fi
export MALLOC_ARENA_MAX=${MALLOC_ARENA_MAX:-2}
# true: mỗi nhân vật một JVM (worker-loop.sh), tránh static của nhân vật trước dính sang nhân vật sau.
PROCESS_PER_CHARACTER=${UPLEVEL_PROCESS_PER_CHARACTER:-true}
# Proxy SOCKS5 (server giới hạn số acc online/IP): có proxy trong proxy-tk.txt thì worker được chia đều
# theo khối liên tiếp cho các proxy; file trống thì chạy mạng máy. --no-proxy / UPLEVEL_PROXY=0 để ép tắt.
USE_PROXY=${UPLEVEL_PROXY:-1}
PROXY_FILE=${UPLEVEL_PROXY_FILE:-"$REPO_DIR/proxy-tk.txt"}

if [[ "$AS20_MODE" == 0 ]]; then
    AS20_MODE=1
fi

usage() {
    echo "Usage: $(basename "$0") [--mode 1..6] [--delay seconds] [--no-proxy] [worker_number...]" >&2
}

worker_args=()
while (( $# > 0 )); do
    case "$1" in
        --mode)
            (( $# >= 2 )) || { usage; exit 2; }
            AS20_MODE=$2
            shift 2
            ;;
        --mode=*)
            AS20_MODE=${1#--mode=}
            shift
            ;;
        --delay)
            (( $# >= 2 )) || { usage; exit 2; }
            START_DELAY=$2
            shift 2
            ;;
        --delay=*)
            START_DELAY=${1#--delay=}
            shift
            ;;
        --proxy)
            USE_PROXY=1
            shift
            ;;
        --no-proxy)
            USE_PROXY=0
            shift
            ;;
        --help|-h)
            usage
            exit 0
            ;;
        *)
            number=${1#worker-}
            [[ "$number" =~ ^[0-9]+$ ]] || { usage; exit 2; }
            worker_args+=("$number")
            shift
            ;;
    esac
done

if [[ "$AS20_MODE" == 0 ]]; then
    AS20_MODE=1
fi
if ! [[ "$AS20_MODE" =~ ^[1-6]$ ]]; then
    echo "Mode phai nam trong 1..6." >&2
    exit 1
fi
if ! [[ "$START_DELAY" =~ ^[0-9]+$ ]]; then
    echo "Delay phai la so nguyen khong am." >&2
    exit 1
fi
if [[ ! -d "$CLASSES_DIR" ]]; then
    echo "Chua co classes; chay build-workers.sh hoac build.sh truoc." >&2
    exit 1
fi

shopt -s nullglob
worker_dirs=()
if (( ${#worker_args[@]} > 0 )); then
    for number in "${worker_args[@]}"; do
        worker_name=$(printf 'worker-%02d' "$((10#$number))")
        worker_dir="$WORKERS_DIR/$worker_name"
        [[ -d "$worker_dir" ]] || { echo "Khong tim thay $worker_name." >&2; exit 1; }
        worker_dirs+=("$worker_dir")
    done
else
    worker_dirs=("$WORKERS_DIR"/worker-*)
    (( ${#worker_dirs[@]} > 0 )) || { echo "Chua co worker; chay build-workers.sh truoc." >&2; exit 1; }
fi

if [[ "$USE_PROXY" == 1 ]]; then
    python3 "$SCRIPT_DIR/proxy_assign.py" --workers-dir "$WORKERS_DIR" --proxy-file "$PROXY_FILE" \
        --server "$SERVER_NAME" || exit 1
else
    python3 "$SCRIPT_DIR/proxy_assign.py" --workers-dir "$WORKERS_DIR" --proxy-file "$PROXY_FILE" --clear
fi

read -r -a JAVA_OPTS_ARRAY <<< "$JAVA_OPTS"
mkdir -p "$RUN_DIR/nvhn-errors"
started=0
running=0
completed=0

is_worker_pid() {
    local pid=$1
    local worker_dir=$2
    local cmdline
    [[ "$pid" =~ ^[0-9]+$ && -r "/proc/$pid/cmdline" ]] || return 1
    cmdline=$(tr '\0' ' ' <"/proc/$pid/cmdline" 2>/dev/null || true)
    [[ "$cmdline" == *"OptimizedMain"* && "$cmdline" == *"$worker_dir"* ]]
}

for worker_dir in "${worker_dirs[@]}"; do
    worker_name=$(basename -- "$worker_dir")
    pid_file="$worker_dir/bot.pid"
    loop_pid_file="$worker_dir/loop.pid"
    if [[ -f "$worker_dir/home/worker.done" ]]; then
        echo "$worker_name da hoan tat"
        completed=$((completed + 1))
        continue
    fi
    if [[ -f "$pid_file" ]]; then
        pid=$(<"$pid_file")
        if is_worker_pid "$pid" "$worker_dir"; then
            echo "$worker_name dang chay (PID $pid)"
            running=$((running + 1))
            continue
        fi
        rm -f -- "$pid_file"
    fi
    if [[ -f "$loop_pid_file" ]]; then
        pid=$(<"$loop_pid_file")
        if is_worker_pid "$pid" "$worker_dir"; then
            echo "$worker_name dang chay (loop PID $pid)"
            running=$((running + 1))
            continue
        fi
        rm -f -- "$loop_pid_file"
    fi

    mkdir -p "$worker_dir/home"
    if [[ "${UPLEVEL_LOG_APPEND:-0}" != 1 ]]; then
        : >"$worker_dir/stdout.log"
        : >"$worker_dir/java-errors.log"
    fi
    printf '\n===== START UPLEVEL %s mode=%s =====\n' "$(date '+%F %T')" "$AS20_MODE" >>"$worker_dir/stdout.log"
    printf '\n===== START UPLEVEL %s mode=%s =====\n' "$(date '+%F %T')" "$AS20_MODE" >>"$worker_dir/java-errors.log"
    # NSO_SOCKS5_PROXY được Connector.java đọc; NSO_PROXY_REQUIRED=1 => không fallback IP máy.
    proxy_env=(env -u NSO_SOCKS5_PROXY NSO_PROXY_REQUIRED=0)
    proxy_label="IP may"
    if [[ -s "$worker_dir/.proxy" ]]; then
        proxy_value=$(<"$worker_dir/.proxy")
        proxy_env=(env NSO_PROXY_REQUIRED=1 "NSO_SOCKS5_PROXY=$proxy_value")
        proxy_label="proxy ${proxy_value%%:*}"
    fi
    printf 'network: %s\n' "$proxy_label" >>"$worker_dir/stdout.log"
    nohup "${proxy_env[@]}" "$SCRIPT_DIR/worker-loop.sh" "$worker_dir" \
        "$JAVA_BIN" "-Xms$JAVA_XMS" "-Xmx$JAVA_XMX" \
        "${JAVA_OPTS_ARRAY[@]}" \
        -Dnso.server="$SERVER_NAME" \
        -Dnso.as20.mode="$AS20_MODE" \
        -Dnso.worker.name="$worker_name" \
        -Dnso.nvhn.error.dir="$RUN_DIR/nvhn-errors" \
        -Dnso.uplevel.crystal="${UPLEVEL_CRYSTAL_ID:--1}" \
        -Dnso.uplevel.all.crystals="${UPLEVEL_ALL_CRYSTALS:-false}" \
        -Dnso.uplevel.duplicate="${UPLEVEL_UPGRADE_DUPLICATE:-false}" \
        -Dnso.uplevel.duplicate.count="${UPLEVEL_UPGRADE_DUPLICATE_COUNT:-5}" \
        -Dnso.uplevel.no.split="${UPLEVEL_NO_SPLIT:-false}" \
        -Dnso.uplevel.allow.stacks="${UPLEVEL_ALLOW_STACKS:-false}" \
        -Dnso.uplevel.upgrade.safe="${UPLEVEL_UPGRADE_SAFE:-false}" \
        -Dnso.process.per.character="$PROCESS_PER_CHARACTER" \
        -Duser.home="$worker_dir/home" \
        -Dnso.account.file="$worker_dir/account.csv" \
        -cp "$worker_dir:$CLASSES_DIR" \
        OptimizedMain \
        >>"$worker_dir/stdout.log" 2>>"$worker_dir/java-errors.log" &

    pid=$!
    printf '%s\n' "$pid" >"$loop_pid_file"
    sleep 0.5
    if is_worker_pid "$pid" "$worker_dir"; then
        echo "Da chay $worker_name (loop PID $pid, java PID $(cat "$pid_file" 2>/dev/null || echo ?), $proxy_label)"
        started=$((started + 1))
    else
        echo "$worker_name khoi dong loi; xem $worker_dir/java-errors.log" >&2
        rm -f -- "$loop_pid_file" "$pid_file"
    fi
    (( START_DELAY == 0 )) || sleep "$START_DELAY"
done

echo "Ket qua: moi=$started, dang chay=$running, hoan tat=$completed"
