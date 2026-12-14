#!/usr/bin/env bash
# Tóm tắt trạng thái từ web điều khiển đang chạy (cần curl và python3).
#   ./status.sh           bảng tóm tắt
#   ./status.sh --json    JSON thô của /api/state
set -euo pipefail
source "$(dirname -- "${BASH_SOURCE[0]}")/common.sh"

url="http://$([[ "$NVHN_WEB_HOST" == "0.0.0.0" ]] && echo 127.0.0.1 || echo "$NVHN_WEB_HOST"):$NVHN_WEB_PORT/api/state"
if ! json=$(curl -fsS --max-time 5 "$url" 2>/dev/null); then
    if pid=$(nvhn_running_pid); then
        echo "nso-nvhn đang chạy (PID $pid) nhưng không có web ở $url (đang chạy kiểu một lượt?)."
    else
        echo "Web điều khiển chưa chạy. Mở bằng: $NVHN_SCRIPT_DIR/run-web-control.sh"
    fi
    exit 1
fi
if [[ "${1:-}" == "--json" ]]; then
    printf '%s\n' "$json"
    exit 0
fi
PY=$(command -v python3 || command -v python)  # Windows thường chỉ có python
printf '%s' "$json" | PYTHONIOENCODING=utf-8 "$PY" -c '
import json, sys, collections
j = json.load(sys.stdin)
names = {"idle": "chưa chạy", "queued": "chờ", "connecting": "đăng nhập", "running": "đang chạy",
         "reconnecting": "kết nối lại", "done": "xong", "failed": "lỗi", "stopped": "đã dừng"}
c = collections.Counter(a["ph"] for a in j["accounts"])
p, r = j["proc"], j["run"]
print("Máy chủ %s | PID %s | RAM %.1f MB | CPU %.1f%% | %d luồng HĐH" % (j["server"], j["pid"], p["rss_kb"] / 1024, p["cpu_pct"], p["threads"]))
print("Lượt chạy: %s | %d/%d luồng hoạt động | watchdog %d lần" % ("đang chạy (%s)" % r["kind"] if r["active"] else "không chạy", j["lanes_alive"], j["lanes"], r["watchdog_hits"]))
print("Tài khoản: %d — " % j["total"] + ", ".join("%s %d" % (names[k], v) for k, v in sorted(c.items())))
print(j["proxy_note"])
today = j["today"]
for a in j["accounts"]:
    if a["ph"] not in ("running", "connecting", "reconnecting"):
        continue
    ch = a["chars"][a["cur"]] if a["cur"] >= 0 else None
    n = ""
    if ch and ch["day"] == today and (ch["dn"] or ch["c"] > 0):
        n = "20/20" if ch["dn"] else ("" if ch["ex"] else ">=") + "%d/20" % ch["c"]
    goal = "%d/%d" % (a["pc"], a["pm"]) if a["pm"] > 0 else "-"
    print("  L%-3d %-18s %-12s %-16s nv=%-7s %-7s %s" % (a["lane"], a["u"], names[a["ph"]], ch["n"] if ch else "-", n or "?", goal, a["st"]))
'
