#!/usr/bin/env bash
# Chạy worker uplevel1to35 (nền, nohup).
#   ./uplevel1to35/scripts/start-workers.sh [--mode 1..6] [--delay giây] [--debug] [--no-proxy] [số_worker...]
# --mode: lớp chọn ở nhiệm vụ 9 (As20): 1 Kiếm, 2 Tiêu, 3 Kunai, 4 Cung, 5 Đao, 6 Quạt (hoặc --phai tieu...).
#         Không truyền thì lấy phái đã lưu lúc build-workers --phai, không có nữa thì Kiếm.
# --debug: log DEBUG của As35 (giai đoạn lv 25 -> 35).
# Proxy: có proxy trong proxy-tk.txt (UPLEVEL1TO35_PROXY_FILE) thì worker chia đều theo khối liên tiếp;
#        file trống thì chạy mạng máy; --no-proxy / UPLEVEL1TO35_PROXY=0 để ép tắt.
# Biến môi trường: UPLEVEL1TO35_SERVER, UPLEVEL1TO35_MODE, UPLEVEL1TO35_TARGET (=35), UPLEVEL1TO35_LOG_APPEND=1,
#                  UPLEVEL_CRYSTAL_ID / UPLEVEL_ALL_CRYSTALS / UPLEVEL_UPGRADE_* / UPLEVEL_NO_SPLIT /
#                  UPLEVEL_ALLOW_STACKS (nhiệm vụ 12, giống uplevel),
#                  JAVA_BIN, JAVA_XMS, JAVA_XMX, JAVA_OPTS (thêm -D tùy ý).
set -euo pipefail
source "$(dirname -- "${BASH_SOURCE[0]}")/common.sh"

source "$REPO_DIR/scripts/native-common.sh"
# Có binary native-image (build tạo khi có GraalVM) thì chạy nó thay java; JAVA_BIN=java hoặc NSO_NATIVE=0 để ép JVM.
NSO_NATIVE_ACTIVE=0
if nso_use_native "$BUILD_DIR/native/nso-uplevel1to35"; then NSO_NATIVE_ACTIVE=1; fi
JAVA_BIN=${JAVA_BIN:-java}
JAVA_XMS=${JAVA_XMS:-8m}
JAVA_XMX=${JAVA_XMX:-36m}
START_DELAY=${UPLEVEL1TO35_START_DELAY:-3}
NSO_SERVER=${NSO_SERVER:-$(sed -n 's/^NSO_SERVER=//p' "$SCRIPT_DIR/../../server.conf")}
SERVER_NAME=${UPLEVEL1TO35_SERVER:-$NSO_SERVER}
# Thứ tự: --mode > UPLEVEL1TO35_MODE > workers/phai (build-workers --phai) > 1 Kiếm.
AS20_MODE=${UPLEVEL1TO35_MODE:-$(cat "$PHAI_FILE" 2>/dev/null || echo 1)}
DEBUG=${UPLEVEL1TO35_DEBUG:-false}
JAVA_OPTS=${JAVA_OPTS:-}
# Cờ JVM gọn: heap thật chỉ ~5-20MB, phần RAM còn lại là G1/JIT C2/thread -> SerialGC + C1 giảm RSS
# ~110MB -> ~55MB/worker (đo 2026-12-01). JAVA_TUNING= (rỗng) để dùng mặc định JVM; JAVA_OPTS đứng sau nên ghi đè được.
JAVA_TUNING=${JAVA_TUNING-"-XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:ReservedCodeCacheSize=16m -Xss256k -XX:MaxMetaspaceSize=32m"}
JAVA_OPTS="$JAVA_TUNING $JAVA_OPTS"
# Binary native không hiểu cờ -XX của JVM.
if (( NSO_NATIVE_ACTIVE )); then JAVA_OPTS=$(nso_strip_xx "$JAVA_OPTS"); fi
export MALLOC_ARENA_MAX=${MALLOC_ARENA_MAX:-2}
# true: mỗi nhân vật một JVM (worker-loop.sh), tránh static của nhân vật trước dính sang nhân vật sau;
# cũng dùng để chuyển As20 -> As35 bằng JVM mới.
PROCESS_PER_CHARACTER=${UPLEVEL1TO35_PROCESS_PER_CHARACTER:-true}
USE_PROXY=${UPLEVEL1TO35_PROXY:-1}

usage() {
    echo "Usage: $(basename "$0") [--mode 1..6 | --phai tieu] [--delay seconds] [--debug] [--no-proxy] [worker_number...]"
}

args=()
while (( $# > 0 )); do
    case "$1" in
        --mode) (( $# >= 2 )) || { usage >&2; exit 2; }; AS20_MODE=$2; shift 2 ;;
        --mode=*) AS20_MODE=${1#--mode=}; shift ;;
        --phai) (( $# >= 2 )) || { usage >&2; exit 2; }; AS20_MODE=$(phai_mode "$2") || { usage >&2; exit 2; }; shift 2 ;;
        --delay) (( $# >= 2 )) || { usage >&2; exit 2; }; START_DELAY=$2; shift 2 ;;
        --delay=*) START_DELAY=${1#--delay=}; shift ;;
        --debug) DEBUG=true; shift ;;
        --no-proxy) USE_PROXY=0; shift ;;
        --proxy) USE_PROXY=1; shift ;;
        -h|--help) usage; exit 0 ;;
        *) args+=("$1"); shift ;;
    esac
done
[[ "$AS20_MODE" == 0 ]] && AS20_MODE=1
[[ "$AS20_MODE" =~ ^[1-6]$ ]] || { echo "Mode phải nằm trong 1..6." >&2; exit 1; }
[[ "$START_DELAY" =~ ^[0-9]+$ ]] || { echo "Delay phải là số nguyên không âm." >&2; exit 1; }
[[ -d "$CLASSES_DIR" ]] || { echo "Chưa có classes; chạy build-workers.sh trước." >&2; exit 1; }

select_workers "${args[@]+"${args[@]}"}"
(( ${#WORKER_DIRS[@]} > 0 )) || { echo "Chưa có worker; chạy build-workers.sh trước." >&2; exit 1; }

if [[ "$USE_PROXY" == 1 ]]; then
    python3 "$PROXY_ASSIGN" --workers-dir "$WORKERS_DIR" --proxy-file "$PROXY_FILE" \
        --server "$SERVER_NAME" || exit 1
else
    python3 "$PROXY_ASSIGN" --workers-dir "$WORKERS_DIR" --proxy-file "$PROXY_FILE" --clear
fi

read -r -a JAVA_OPTS_ARRAY <<<"$JAVA_OPTS"
mkdir -p "$RUNTIME_DIR/run/errors"
started=0 running=0 completed=0
for worker_dir in "${WORKER_DIRS[@]}"; do
    name=$(basename -- "$worker_dir")
    if [[ -f "$worker_dir/home/worker.done" ]]; then
        echo "$name đã hoàn tất (xóa home/worker.done để chạy lại)"
        completed=$((completed + 1))
        continue
    fi
    if pid=$(loop_pid "$worker_dir") || pid=$(worker_pid "$worker_dir"); then
        echo "$name đang chạy (PID $pid)"
        running=$((running + 1))
        continue
    fi
    rm -f -- "$worker_dir/bot.pid" "$worker_dir/loop.pid"
    mkdir -p "$worker_dir/home"
    if [[ "${UPLEVEL1TO35_LOG_APPEND:-0}" != 1 ]]; then
        : >"$worker_dir/stdout.log"
        : >"$worker_dir/java-errors.log"
    fi
    banner="===== START UPLEVEL1TO35 $(date '+%F %T') mode=$AS20_MODE ====="
    printf '\n%s\n' "$banner" >>"$worker_dir/stdout.log"
    printf '\n%s\n' "$banner" >>"$worker_dir/java-errors.log"
    # NSO_SOCKS5_PROXY được Connector.java đọc; NSO_PROXY_REQUIRED=1 => không fallback IP máy.
    proxy_env=(env -u NSO_SOCKS5_PROXY NSO_PROXY_REQUIRED=0)
    proxy_label="IP máy"
    if [[ -s "$worker_dir/.proxy" ]]; then
        proxy_value=$(<"$worker_dir/.proxy")
        proxy_env=(env NSO_PROXY_REQUIRED=1 "NSO_SOCKS5_PROXY=$proxy_value")
        proxy_label="proxy ${proxy_value%%:*}"
    fi
    printf 'network: %s\n' "$proxy_label" >>"$worker_dir/stdout.log"
    nohup "${proxy_env[@]}" "$SCRIPT_DIR/worker-loop.sh" "$worker_dir" \
        "$JAVA_BIN" "-Xms$JAVA_XMS" "-Xmx$JAVA_XMX" \
        ${JAVA_OPTS_ARRAY[@]+"${JAVA_OPTS_ARRAY[@]}"} \
        -Dnso.runtime=uplevel1to35 \
        -Dnso.server="$SERVER_NAME" \
        -Dnso.as20.mode="$AS20_MODE" \
        -Dnso.worker.name="$name" \
        -Dnso.nvhn.error.dir="$RUNTIME_DIR/run/errors" \
        -Dnso.uplevel.crystal="${UPLEVEL_CRYSTAL_ID:--1}" \
        -Dnso.uplevel.all.crystals="${UPLEVEL_ALL_CRYSTALS:-false}" \
        -Dnso.uplevel.duplicate="${UPLEVEL_UPGRADE_DUPLICATE:-false}" \
        -Dnso.uplevel.duplicate.count="${UPLEVEL_UPGRADE_DUPLICATE_COUNT:-5}" \
        -Dnso.uplevel.no.split="${UPLEVEL_NO_SPLIT:-false}" \
        -Dnso.uplevel.allow.stacks="${UPLEVEL_ALLOW_STACKS:-false}" \
        -Dnso.uplevel.upgrade.safe="${UPLEVEL_UPGRADE_SAFE:-false}" \
        -Dnso.uplevel35.target="${UPLEVEL1TO35_TARGET:-35}" \
        -Dnso.uplevel35.debug="$DEBUG" \
        -Dnso.process.per.character="$PROCESS_PER_CHARACTER" \
        -Duser.home="$worker_dir/home" \
        -Dnso.account.file="$worker_dir/account.csv" \
        -cp "$worker_dir:$CLASSES_DIR" \
        OptimizedMain \
        >>"$worker_dir/stdout.log" 2>>"$worker_dir/java-errors.log" &
    pid=$!
    printf '%s\n' "$pid" >"$worker_dir/loop.pid"
    sleep 0.5
    if is_worker_pid "$pid" "$worker_dir"; then
        echo "Đã chạy $name (loop PID $pid, java PID $(cat "$worker_dir/bot.pid" 2>/dev/null || echo ?), $proxy_label)"
        started=$((started + 1))
    else
        echo "$name khởi động lỗi; xem $worker_dir/java-errors.log" >&2
        rm -f -- "$worker_dir/bot.pid" "$worker_dir/loop.pid"
    fi
    (( START_DELAY == 0 )) || sleep "$START_DELAY"
done
echo "Kết quả: mới=$started, đang chạy=$running, hoàn tất=$completed"
