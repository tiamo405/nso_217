#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
TA_THU_DIR=$(cd -- "$SCRIPT_DIR/.." && pwd)
WORKERS_DIR=${TA_THU_WORKERS_DIR:-${HEADLESS_WORKERS_DIR:-"$TA_THU_DIR/workers"}}
CLASSES_DIR=${TA_THU_CLASSES_DIR:-"$TA_THU_DIR/build/classes"}
NSO_NATIVE_BIN="$(dirname -- "$CLASSES_DIR")/native/nso-ta-thu"
JAVA_XMS=${JAVA_XMS:-8m}
JAVA_XMX=${JAVA_XMX:-48m}
JAVA_OPTS=${JAVA_OPTS:-"-XX:+UseSerialGC -XX:MinHeapFreeRatio=5 -XX:MaxHeapFreeRatio=10 -Djava.awt.headless=true -Xss256k -XX:CICompilerCount=2 -XX:TieredStopAtLevel=1 -XX:ReservedCodeCacheSize=16m"}
TA_THU_STAGE=${TA_THU_STAGE:-full}
# Tà Thú chạy trên nền optimized: dùng chung bộ -Dnso.* với NVHN (tick, skip paint,
# event sender...). JAVA_XMX/JAVA_OPTS đã đặt ở trên nên không bị ghi đè.
# shellcheck source=../../optimized-runtime/scripts/tuning-options.sh
source "$TA_THU_DIR/../optimized-runtime/scripts/tuning-options.sh"
# Chỉ còn 1 server game; giá trị tên cũ (tk, ninjamobile...) Java sẽ bỏ qua.
NSO_SERVER=${NSO_SERVER:-$(sed -n 's/^NSO_SERVER=//p' "$SCRIPT_DIR/../../server.conf")}
TA_THU_NVHN_WORKERS_DIR=${TA_THU_NVHN_WORKERS_DIR:-}
START_DELAY=${START_DELAY:-10}
WORKER_NICE=${WORKER_NICE:-}
WORKER_TASKSET=${WORKER_TASKSET:-}
# Proxy dùng chung cấu hình với NVHN: >0 = bật, chia đều worker cho proxy-tk.txt + mạng máy.
REPO_DIR=$(cd -- "$TA_THU_DIR/.." && pwd)
PROXY_FILE=${PROXY_TK_FILE:-"$REPO_DIR/proxy-tk.txt"}
PROXY_GROUP_SIZE=${NSO_PROXY_WORKERS_PER_PROXY:-6}
PROXY_SUPPORT_SCRIPT="$REPO_DIR/optimized-runtime/scripts/proxy_support.py"

usage() {
    cat >&2 <<EOF
Usage: $(basename "$0") [--delay seconds] [worker_number...]

Examples:
  $(basename "$0")                 # start all workers
  $(basename "$0") 3               # start only worker-03
  $(basename "$0") 3 8 10          # start worker-03, worker-08, worker-10
  $(basename "$0") --delay 10      # start all, wait 10s between workers
  START_DELAY=10 $(basename "$0") 3
EOF
}

worker_args=()
while (( $# > 0 )); do
    case "$1" in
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

if ! [[ "$START_DELAY" =~ ^[0-9]+$ ]]; then
    echo "START_DELAY phải là số giây không âm." >&2
    exit 1
fi

if [[ ! -d "$CLASSES_DIR" ]]; then
    echo "Chưa có Tà Thú classes. Chạy ta-thu-runtime/scripts/build-workers.sh trước." >&2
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
        echo "Chưa có Tà Thú worker. Chạy ta-thu-runtime/scripts/build-workers.sh trước." >&2
        exit 1
    fi
fi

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
proxy_prepare_needed=false
if (( PROXY_GROUP_SIZE == 0 )) && [[ -f "$WORKERS_DIR/.proxy-group-size" ]]; then
    proxy_prepare_needed=true
elif (( PROXY_GROUP_SIZE > 0 )); then
    if proxy_marker_stale "$WORKERS_DIR/.proxy-group-size"; then
        proxy_prepare_needed=true
    fi
    for worker_dir in "${worker_dirs[@]}"; do
        [[ -f "$worker_dir/.paused" || -f "$worker_dir/worker.done" || -f "$worker_dir/home/worker.done" ]] && continue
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
        --group-size "$PROXY_GROUP_SIZE"
fi

started=0
running=0
failed=0
completed=0
paused=0

for worker_dir in "${worker_dirs[@]}"; do
    worker_name=$(basename -- "$worker_dir")
    pid_file="$worker_dir/bot.pid"

    if [[ -f "$worker_dir/.paused" ]]; then
        echo "$worker_name đang tạm dừng, không khởi động"
        paused=$((paused + 1))
        continue
    fi

    if [[ -n "$TA_THU_NVHN_WORKERS_DIR" \
        && ! -f "$TA_THU_NVHN_WORKERS_DIR/$worker_name/home/worker.done" ]]; then
        continue
    fi

    worker_pass=1

    if [[ -f "$worker_dir/worker.done" || -f "$worker_dir/home/worker.done" ]]; then
        echo "$worker_name đã hoàn tất toàn bộ account, không khởi động lại"
        completed=$((completed + 1))
        continue
    fi

    if [[ -f "$pid_file" ]]; then
        pid=$(<"$pid_file")
        if [[ "$pid" =~ ^[0-9]+$ ]] && kill -0 "$pid" 2>/dev/null; then
            echo "$worker_name đang chạy (PID $pid)"
            running=$((running + 1))
            continue
        fi
        rm -f -- "$pid_file"
    fi

    mkdir -p "$worker_dir/home"
    printf '\n===== START OPTIMIZED TA THU %s PASS %s/1 =====\n' "$(date '+%F %T')" "$worker_pass" >>"$worker_dir/stdout.log"
    printf '\n===== START OPTIMIZED TA THU %s PASS %s/1 =====\n' "$(date '+%F %T')" "$worker_pass" >>"$worker_dir/java-errors.log"

    read -r -a java_opts_array <<< "$JAVA_OPTS"
    command_prefix=()
    if [[ -n "$WORKER_NICE" ]]; then
        command_prefix+=(nice -n "$WORKER_NICE")
    fi
    if [[ -n "$WORKER_TASKSET" ]]; then
        command_prefix+=(taskset -c "$WORKER_TASKSET")
    fi

    # Recheck immediately before launch so a web Stop racing this loop wins.
    if [[ -f "$worker_dir/.paused" ]]; then
        echo "$worker_name vừa được tạm dừng, không khởi động"
        paused=$((paused + 1))
        continue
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
        failed=$((failed + 1))
        continue
    fi

    nohup "${proxy_env[@]}" "${command_prefix[@]}" "$JAVA_BIN" \
        "-Xms$JAVA_XMS" \
        "-Xmx$JAVA_XMX" \
        "${java_opts_array[@]}" \
        "${OPTIMIZED_SYSTEM_PROPS[@]}" \
        -Dnso.runtime=ta-thu \
        "-Dnso.worker.name=$worker_name" \
        "-Dnso.server=$NSO_SERVER" \
        "-Dta.thu.stage=$TA_THU_STAGE" \
        "-Duser.home=$worker_dir/home" \
        "-Dnso.account.file=$worker_dir/account.csv" \
        -cp "$worker_dir:$CLASSES_DIR" \
        OptimizedMain \
        >>"$worker_dir/stdout.log" \
        2>>"$worker_dir/java-errors.log" &

    pid=$!
    printf '%s\n' "$pid" >"$pid_file"

    # If Stop arrived between the last check and PID creation, terminate the
    # new process now instead of leaving a paused worker running unmanaged.
    if [[ -f "$worker_dir/.paused" ]]; then
        "$SCRIPT_DIR/stop-workers.sh" "$worker_name"
        paused=$((paused + 1))
        continue
    fi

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

echo "Kết quả: mới chạy=$started, đã chạy=$running, tạm dừng=$paused, hoàn tất=$completed, lỗi=$failed"
(( failed == 0 ))
