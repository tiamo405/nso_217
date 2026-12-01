#!/usr/bin/env bash
# Chạy 1 worker AUTO50 nền:  ./auto50-runtime/scripts/start.sh <tên_worker> <user> <pass> [server=1]
# Log: auto50-runtime/workers/<tên>/stdout.log. JAVA_XMS/JAVA_XMX/JAVA_OPTS như uplevel35to49.
set -euo pipefail
RUNTIME_DIR=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
name=$1 user=$2 pass=$3 server=${4:-1}
dir=$RUNTIME_DIR/workers/$name
mkdir -p "$dir/home"
printf '%s,%s,%s\n' "$user" "$pass" "$server" >"$dir/acc.txt"
read -r -a opts <<<"${JAVA_OPTS:-}"
cd "$dir"
nohup java "-Xms${JAVA_XMS:-8m}" "-Xmx${JAVA_XMX:-36m}" ${opts[@]+"${opts[@]}"} \
    -Duser.home="$dir/home" -Dpb.logdir="$dir" -cp "$dir:$RUNTIME_DIR/build/classes" Auto50Main \
    >"$dir/stdout.log" 2>&1 &
echo $! >"$dir/bot.pid"
echo "Đã chạy $name PID $(cat "$dir/bot.pid")"
