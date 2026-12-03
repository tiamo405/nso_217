#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
RUNTIME_DIR=$(cd -- "$SCRIPT_DIR/.." && pwd)
REPO_DIR=$(cd -- "$RUNTIME_DIR/.." && pwd)
WORKERS_DIR=${OPTIMIZED_WORKERS_DIR:-"$RUNTIME_DIR/workers"}
CLASSES_DIR=${OPTIMIZED_CLASSES_DIR:-"$RUNTIME_DIR/build/classes"}
START_DELAY=${START_DELAY:-3}
WORKER_NICE=${WORKER_NICE:-}
WORKER_TASKSET=${WORKER_TASKSET:-}
PROXY_FILE=${PROXY_TK_FILE:-"$REPO_DIR/proxy-tk.txt"}
PROXY_GROUP_SIZE=${NSO_PROXY_WORKERS_PER_PROXY:-6}
PROXY_SUPPORT_SCRIPT="$SCRIPT_DIR/proxy_support.py"

NSO_NATIVE_BIN="$(dirname -- "$CLASSES_DIR")/native/nso-optimized"
source "$SCRIPT_DIR/tuning-options.sh"
# Chỉ còn 1 server game duy nhất.
NSO_SERVER=${NSO_SERVER:-$(sed -n 's/^NSO_SERVER=//p' "$SCRIPT_DIR/../../server.conf")}
GAME_SERVER=$NSO_SERVER
SERVER_NAME=$GAME_SERVER

normalize_server() {
    # Giữ tham số --server để tương thích lệnh cũ; mọi giá trị đều dùng server duy nhất.
    SERVER_NAME=$GAME_SERVER
}

normalize_server "$SERVER_NAME"

if ! [[ "$PROXY_GROUP_SIZE" =~ ^[0-9]+$ ]]; then
    echo "NSO_PROXY_WORKERS_PER_PROXY phải là số nguyên không âm." >&2
    exit 1
fi

# Có proxy thì chia thêm worker cho mạng của máy (1 phần như 1 proxy); NSO_PROXY_USE_LOCAL=0 để tắt.
case "${NSO_PROXY_USE_LOCAL:-1}" in
    0|false|False|FALSE|no|No|NO) PROXY_USE_LOCAL=0 ;;
    *) PROXY_USE_LOCAL=1 ;;
esac

# Marker workers/.proxy-group-size do proxy_support.py ghi: even:<số proxy>[+local].
proxy_marker_stale() {
    local marker_file=$1 marker
    [[ -f "$marker_file" ]] || return 0
    marker=$(<"$marker_file")
    [[ "$marker" == even:* ]] || return 0
    [[ "$marker" == even:0 ]] && return 1
    if [[ "$PROXY_USE_LOCAL" == 1 ]]; then
        [[ "$marker" != *+local ]]
    else
        [[ "$marker" == *+local ]]
    fi
}

is_optimized_worker_pid() {
    local pid=$1
    local worker_dir=$2
    local cmdline

    [[ "$pid" =~ ^[0-9]+$ ]] || return 1
    [[ -r "/proc/$pid/cmdline" ]] || return 1
    cmdline=$(tr '\0' ' ' <"/proc/$pid/cmdline" 2>/dev/null || true)
    [[ "$cmdline" == *"OptimizedMain"* && "$cmdline" == *"$worker_dir"* ]]
}

usage() {
    cat >&2 <<EOF
Usage: $(basename "$0") [--delay seconds] [worker_number...]

Examples:
  $(basename "$0")                 # start all workers
  $(basename "$0") 3               # start only worker-03
  $(basename "$0") 3 8 10          # start worker-03, worker-08, worker-10
  $(basename "$0") --delay 5       # start all, wait 5s between workers
EOF
}

worker_args=()
while (( $# > 0 )); do
    case "$1" in
        --server)
            if (( $# < 2 )); then
                echo "Thiếu tên server sau --server." >&2
                usage
                exit 1
            fi
            normalize_server "$2"
            shift 2
            ;;
        --server=*)
            normalize_server "${1#--server=}"
            shift
            ;;
        --delay|-d)
            if (( $# < 2 )) || ! [[ "$2" =~ ^[0-9]+$ ]]; then
                echo "Delay phải là số giây không âm." >&2
                usage
                exit 1
            fi
            START_DELAY=$2
            shift 2
            ;;
        --help|-h)
            usage
            exit 0
            ;;
        *)
            worker_args+=("$1")
            shift
            ;;
    esac
done

if [[ ! -d "$CLASSES_DIR" ]]; then
    echo "Chưa có classes. Chạy ./optimized-runtime/build-optimized.sh trước." >&2
    exit 1
fi

shopt -s nullglob
worker_dirs=()
if (( ${#worker_args[@]} > 0 )); then
    for number in "${worker_args[@]}"; do
        number=${number#worker-}
        if ! [[ "$number" =~ ^[0-9]+$ ]]; then
            echo "Worker không hợp lệ: $number" >&2
            usage
            exit 1
        fi
        worker_name=$(printf 'worker-%02d' "$((10#$number))")
        worker_dir="$WORKERS_DIR/$worker_name"
        if [[ ! -d "$worker_dir" ]]; then
            echo "Không tìm thấy $worker_name tại $WORKERS_DIR" >&2
            exit 1
        fi
        worker_dirs+=("$worker_dir")
    done
else
    worker_dirs=("$WORKERS_DIR"/worker-*)
    if (( ${#worker_dirs[@]} == 0 )); then
        echo "Chưa có worker nào. Chạy ./optimized-runtime/scripts/build-workers.sh trước." >&2
        exit 1
    fi
fi

proxy_prepare_needed=false
if (( PROXY_GROUP_SIZE == 0 )) && [[ -f "$WORKERS_DIR/.proxy-group-size" ]]; then
    proxy_prepare_needed=true
elif (( PROXY_GROUP_SIZE > 0 )); then
    # Marker cũ / khác cấu hình mạng máy → chia lại (chia đều kiểu uplevel).
    if proxy_marker_stale "$WORKERS_DIR/.proxy-group-size"; then
        proxy_prepare_needed=true
    fi
    for worker_dir in "${worker_dirs[@]}"; do
        [[ -d "$worker_dir" ]] || continue
        [[ -f "$worker_dir/.paused" ]] && continue
        [[ -f "$worker_dir/home/worker.done" ]] && continue
        # Stop worker removes bot.pid but keeps its proxy assignment.
        if [[ ! -s "$worker_dir/.proxy" ]]; then
            proxy_prepare_needed=true
            break
        fi
    done
fi
if [[ "$proxy_prepare_needed" == "true" ]]; then
    python3 "$PROXY_SUPPORT_SCRIPT" \
        --workers-dir "$WORKERS_DIR" \
        --proxy-file "$PROXY_FILE" \
        --server "$SERVER_NAME" \
        --group-size "$PROXY_GROUP_SIZE"
fi

started=0
running=0
failed=0
completed=0

for worker_dir in "${worker_dirs[@]}"; do
    worker_name=$(basename -- "$worker_dir")
    pid_file="$worker_dir/bot.pid"

    if [[ -f "$worker_dir/.paused" ]]; then
        echo "$worker_name đang tạm dừng, không khởi động"
        continue
    fi

    # Tương thích worker cũ: bản Supervisor trước đây đổi worker.done thành
    # worker.first-pass.done để chạy lượt 2. Chính sách mới coi marker cũ là
    # đã hoàn thành, không khởi động thêm một lượt ngoài lịch định kỳ.
    legacy_done_marker="$worker_dir/home/worker.first-pass.done"
    if [[ -f "$legacy_done_marker" && ! -f "$worker_dir/home/worker.done" ]]; then
        mv -- "$legacy_done_marker" "$worker_dir/home/worker.done"
        echo "$worker_name đã hoàn tất theo marker cũ, không chạy lại ngoài lịch định kỳ"
    fi

    if [[ -f "$worker_dir/home/worker.done" ]]; then
        echo "$worker_name đã hoàn tất toàn bộ account, không khởi động lại"
        completed=$((completed + 1))
        continue
    fi

    if [[ -f "$pid_file" ]]; then
        pid=$(<"$pid_file")
        if is_optimized_worker_pid "$pid" "$worker_dir"; then
            echo "$worker_name đang chạy (PID $pid)"
            running=$((running + 1))
            continue
        fi
        rm -f -- "$pid_file"
    fi

    mkdir -p "$worker_dir/home"
    printf '\n===== START OPTIMIZED %s =====\n' "$(date '+%F %T')" >>"$worker_dir/stdout.log"
    printf '\n===== START OPTIMIZED %s =====\n' "$(date '+%F %T')" >>"$worker_dir/java-errors.log"

    read -r -a java_opts_array <<< "$JAVA_OPTS"
    command_prefix=()
    if [[ -n "$WORKER_NICE" ]]; then
        command_prefix+=(nice -n "$WORKER_NICE")
    fi
    if [[ -n "$WORKER_TASKSET" ]]; then
        command_prefix+=(taskset -c "$WORKER_TASKSET")
    fi

    proxy_env=(env -u NSO_SOCKS5_PROXY NSO_PROXY_REQUIRED=0)
    if (( PROXY_GROUP_SIZE > 0 )) && [[ -s "$worker_dir/.proxy" ]]; then
        proxy_value=$(<"$worker_dir/.proxy")
        # "direct" = worker được chia cho mạng của máy.
        if [[ "$proxy_value" != direct ]]; then
            proxy_env=(env NSO_PROXY_REQUIRED=1 "NSO_SOCKS5_PROXY=$proxy_value")
        fi
    elif (( PROXY_GROUP_SIZE > 0 )) && [[ "$(cat "$WORKERS_DIR/.proxy-group-size" 2>/dev/null)" != "even:0" ]]; then
        echo "$worker_name thiếu proxy assignment; không khởi động." >&2
        exit 1
    fi

    nohup "${proxy_env[@]}" "${command_prefix[@]}" "$JAVA_BIN" \
        "-Xms$JAVA_XMS" \
        "-Xmx$JAVA_XMX" \
        "${java_opts_array[@]}" \
        "${OPTIMIZED_SYSTEM_PROPS[@]}" \
        "-Dnso.server=$SERVER_NAME" \
        "-Dnso.worker.name=$worker_name" \
        "-Dnso.nvhn.error.dir=$RUNTIME_DIR/run/nvhn-errors" \
        "-Duser.home=$worker_dir/home" \
        "-Dnso.account.file=$worker_dir/account.csv" \
        -cp "$worker_dir:$CLASSES_DIR" \
        OptimizedMain \
        >>"$worker_dir/stdout.log" \
        2>>"$worker_dir/java-errors.log" &

    pid=$!
    printf '%s\n' "$pid" >"$pid_file"

    sleep 0.3

    if kill -0 "$pid" 2>/dev/null; then
        echo "Đã chạy $worker_name (PID $pid)"
        started=$((started + 1))
    else
        echo "$worker_name khởi động lỗi; xem $worker_dir/java-errors.log" >&2
        rm -f -- "$pid_file"
        failed=$((failed + 1))
    fi

    if (( START_DELAY > 0 )); then
        sleep "$START_DELAY"
    fi
done

echo "Kết quả: mới chạy=$started, đã chạy=$running, hoàn tất=$completed, lỗi=$failed"
(( failed == 0 ))
