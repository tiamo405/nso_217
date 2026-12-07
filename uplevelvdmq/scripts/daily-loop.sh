#!/usr/bin/env bash
# Điểm danh + nhận quà hằng ngày (hoatdong.py) cho tài khoản của các worker uplevelvdmq.
# start-workers.sh tự chạy nền script này (run/daily.pid); stop-workers.sh (không tham số) dừng nó.
# Server không cho đăng nhập trùng nên mỗi ngày (lần đầu và khi sang ngày mới): dừng worker đang chạy ->
# hoatdong.py cho account.csv của worker -> chạy lại worker. Log: workers/worker-XX/daily.log.
# Biến: UPLEVELVDMQ_SERVER (host:port), UPLEVELVDMQ_PROXY (0/1, giữ như lúc start), UPLEVELVDMQ_DAILY_CHECK (giây, 600).
set -uo pipefail
source "$(dirname -- "${BASH_SOURCE[0]}")/common.sh"

SERVER=${UPLEVELVDMQ_SERVER:?thiếu UPLEVELVDMQ_SERVER}
HOST=${SERVER%:*}
PORT=${SERVER##*:}
CHECK=${UPLEVELVDMQ_DAILY_CHECK:-600}
STAMP="$RUNTIME_DIR/run/daily.date"
proxy_arg=--proxy
[[ "${UPLEVELVDMQ_PROXY:-1}" == 1 ]] || proxy_arg=--no-proxy

while :; do
    today=$(date +%F)
    if [[ "$(cat "$STAMP" 2>/dev/null)" != "$today" ]]; then
        select_workers
        for worker_dir in "${WORKER_DIRS[@]}"; do
            name=$(basename -- "$worker_dir")
            running=0
            if loop_pid "$worker_dir" >/dev/null || worker_pid "$worker_dir" >/dev/null; then
                running=1
                "$SCRIPT_DIR/stop-workers.sh" "$name" >/dev/null
                sleep 15 # server nhả phiên cũ
            fi
            printf '\n===== DAILY %s %s =====\n' "$name" "$(date '+%F %T')" >>"$worker_dir/daily.log"
            python3 "$REPO_DIR/hoatdong.py" 1 "$worker_dir/account.csv" --host "$HOST" --port "$PORT" \
                >>"$worker_dir/daily.log" 2>&1
            if (( running )); then
                UPLEVELVDMQ_DAILY=0 UPLEVELVDMQ_LOG_APPEND=1 UPLEVELVDMQ_KEEP_BASE=1 UPLEVELVDMQ_SERVER="$SERVER" \
                    "$SCRIPT_DIR/start-workers.sh" "$proxy_arg" "$name" >/dev/null
            fi
        done
        printf '%s\n' "$today" >"$STAMP"
    fi
    sleep "$CHECK"
done
