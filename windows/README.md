# Chạy uplevel / uplevel35 / uplevel1to35 / uplevel35to49 / uplevel_monitor trên Windows

Mỗi script `.sh` có bản `.cmd` cùng tên, cùng tham số và cùng biến môi trường. File pid/log/home giữ
nguyên vị trí (`workers\worker-XX\stdout.log`, `bot.pid`, `loop.pid`, `home\status.properties`) nên
web monitor đọc được như trên Ubuntu. Các script `.sh` cũ không bị sửa.

## Cần cài

| Phần mềm | Dùng cho | Ghi chú |
|---|---|---|
| JDK 8+ (`java`, `javac`) | build + chạy bot | thêm `bin` vào PATH hoặc đặt `JAVA_HOME` |
| Python 3.8+ | mọi lệnh `.cmd`, monitor | bản python.org, tick "Add to PATH" (dùng `py -3` nếu có) |
| Git for Windows | chỉ lệnh **build** | build chạy chính `build.sh` cũ bằng Git Bash (cần `bash`, `sed`, `find`, `patch`) |
| `psutil` (tùy chọn) | xác minh PID đúng worker, CPU/RAM | `py -3 -m pip install psutil`; không có thì dùng Win32 API |
| GraalVM 21 + VS Build Tools (tùy chọn) | worker chạy bằng binary native, RAM ~1/3 so với `java` | xem [NATIVE.md](../NATIVE.md) |

Git Bash tự tìm theo `git.exe` hoặc `C:\Program Files\Git\bin\bash.exe`; đường khác thì
`set NSO_BASH=D:\Git\bin\bash.exe`. Không dùng `bash` của WSL.

### Xuống dòng (quan trọng)

Git for Windows mặc định `core.autocrlf=true` đổi file sang CRLF → bash báo `$'\r': command not found`
và patch uplevel35 không khớp. Repo đã có `.gitattributes` giữ nguyên LF cho `*.sh *.java *.patch *.py`.
Nếu đã clone trước khi có file này:

```bat
git config core.autocrlf false
git rm -r --cached -q .
git reset --hard
```

(Copy thư mục từ Ubuntu sang thì không bị.) Lệnh build tự báo lỗi nếu `build.sh` còn CRLF.

## Lệnh (chạy trong cmd/PowerShell tại thư mục repo)

```bat
rem ===== uplevel (lv 1 -> 25, account-as20.csv) =====
uplevel\scripts\build-workers.cmd 4
uplevel\scripts\start-workers.cmd --mode 1
uplevel\scripts\status-workers.cmd
uplevel\scripts\logs-workers.cmd 1
uplevel\scripts\stop-workers.cmd

rem ===== uplevel35 (lv 25 -> 35, account-35.csv) =====
uplevel35\scripts\build-workers.cmd 4
uplevel35\scripts\start-workers.cmd
uplevel35\scripts\start-workers.cmd 2 --debug
uplevel35\scripts\status-workers.cmd
uplevel35\scripts\logs-workers.cmd 1 --grep
uplevel35\scripts\logs-workers.cmd --errors
uplevel35\scripts\stop-workers.cmd
uplevel35\scripts\check-patches.cmd

rem ===== uplevel1to35 (lv 1 -> 35 liền mạch: As20 rồi As35, account-1to35.csv) =====
uplevel1to35\scripts\build-workers.cmd --luong 4 --phai tieu
uplevel1to35\scripts\start-workers.cmd --mode 1
uplevel1to35\scripts\start-workers.cmd 2 --debug
uplevel1to35\scripts\status-workers.cmd
uplevel1to35\scripts\logs-workers.cmd 1 --grep
uplevel1to35\scripts\logs-workers.cmd --errors
uplevel1to35\scripts\stop-workers.cmd

rem ===== uplevel35to49 (nhiệm vụ chính tuyến ctaskId 24..32, lv 35 -> 49, account-35to49.csv) =====
uplevel35to49\scripts\build-workers.cmd 1
uplevel35to49\scripts\start-workers.cmd --no-proxy
uplevel35to49\scripts\status-workers.cmd
uplevel35to49\scripts\logs-workers.cmd 1 --grep
uplevel35to49\scripts\stop-workers.cmd

rem ===== web monitor =====
uplevel_monitor\run.cmd            &rem http://127.0.0.1:8190
```

```bat
rem ===== optimized-runtime (NVHN) =====
optimized-runtime\build-optimized.cmd
optimized-runtime\scripts\build-workers.cmd 10
optimized-runtime\scripts\start-workers.cmd
optimized-runtime\scripts\supervise-workers.cmd --delay 30 --interval 20
optimized-runtime\scripts\status-workers.cmd
optimized-runtime\scripts\logs-workers.cmd 1
optimized-runtime\scripts\restart-workers.cmd 3
optimized-runtime\scripts\stop-workers.cmd
optimized-runtime\scripts\reset-completed-workers.cmd
optimized-runtime\scripts\run-web-control.cmd   &rem Web Dashboard Windows, port 8080

rem ===== ta-thu-runtime =====
ta-thu-runtime\build-ta-thu.cmd
ta-thu-runtime\scripts\build-workers.cmd 10
ta-thu-runtime\scripts\start-workers.cmd
ta-thu-runtime\scripts\supervise-workers.cmd --delay 30 --interval 20
ta-thu-runtime\scripts\status-workers.cmd
ta-thu-runtime\scripts\logs-workers.cmd 1
ta-thu-runtime\scripts\stop-workers.cmd
```

optimized-runtime và Tà Thú: **build** (kể cả Build trên Web Dashboard Windows) chạy CHÍNH
`optimized-runtime/build-optimized.sh` / `ta-thu-runtime/build-ta-thu.sh` bằng Git Bash qua
`windows/gitbash.py` (dùng chung với uplevel), nên classes giống hệt bản Ubuntu. Không có Git Bash thì
tự dùng bản build Python cũ và in CẢNH BÁO; ép bản Python bằng `set NSO_WIN_BUILD=python`.
start/stop/status/supervise vẫn do `win_manager.py` / `ta_thu_manager.py` (Python) làm vì bản `.sh`
dùng `/proc`, `nohup`, `kill`. Worker chạy trong console ẩn (`CREATE_NO_WINDOW`), không bật cửa sổ.

Biến môi trường đặt bằng `set` trước lệnh (cmd) hoặc `$env:X="..."` (PowerShell):

```bat
set UPLEVEL_SERVER=180.93.114.122:14444
set JAVA_OPTS=-Dnso.uplevel35.testmap=63
uplevel35\scripts\start-workers.cmd 1
```

Monitor: giống `run.sh`, nghe `0.0.0.0:8190` (lần đầu Windows Firewall hỏi cho phép Python; chỉ xem trên
máy này thì `set UPLEVEL_MONITOR_HOST=127.0.0.1`). Đổi cổng: `set UPLEVEL_MONITOR_PORT=8091`.

## Khác bản Linux ở đâu

| Linux (.sh) | Windows | Lý do |
|---|---|---|
| `-cp "$worker:$classes"` | `-cp worker;classes` (`os.pathsep`) | Java trên Windows tách classpath bằng `;` |
| `/proc/<pid>/cmdline`, `/proc/<pid>/stat` | psutil hoặc Win32 API (`uplevel_monitor/winproc.py`) | Windows không có `/proc` |
| `nohup worker-loop.sh ... &` | `python windows/nso_win.py _loop` chạy ẩn (CREATE_NO_WINDOW) | đóng cửa sổ cmd không làm chết worker |
| `kill -TERM` rồi `kill -KILL` | `taskkill /PID <loop> /T /F` (cả cây: loop + java) | Windows không có signal |
| `tail -f` | Python đọc theo dõi file, Ctrl+C để thoát | |
| stdout Java mặc định | thêm `-Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 ...` | Windows mặc định cp1252 → log/acc tiếng Việt hỏng |
| `python3 - file <<EOF` trong build.sh | shim `windows/shims/python3` → python thật, `-X utf8`, `write_text` ghi LF | Windows thường không có `python3`, mặc định cp1252 + CRLF |
| `javac @sources.txt` | shim `windows/shims/javac` đổi `/c/...` → `C:/...` trong file @ | MSYS không đổi đường dẫn bên trong file |

Đường dẫn trong Java (`user.home`, `nso.nvhn.error.dir`) truyền dạng Windows (`C:\...`); Java tự xử lý.
`UplevelStatus.java` và `AccountAutoManager` đã có fallback `delete()` + `renameTo()` nên ghi
`status.properties` / tiến độ trên Windows vẫn chạy.

Đã kiểm tra trên Linux: build qua `nso_win.py` (đi qua shim) cho `build/` giống hệt `build.sh` gốc ở cả
uplevel và uplevel35; start/handoff mã 3/status/logs/stop và monitor chạy với java giả.
Nhánh Win32 API (ctypes, taskkill) chưa chạy thử trên máy Windows thật.
