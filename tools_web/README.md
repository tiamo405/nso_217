# NSO Tools web

Gom các script lẻ vào 1 web: đổi yên qua xu, điểm danh/hoạt động, giftcode, giao dịch (nhận / gửi / lọc lỗi), mở item + bỏ đồ, bỏ đồ, tạo nhân vật, gen file tài khoản.

## Chạy

Mở trình duyệt vào **http://127.0.0.1:8095** sau khi chạy. Tắt web: Ctrl+C. Chỉ listen 127.0.0.1.

**Linux** (chạy từ thư mục nào cũng được):

```bash
pip install fastapi uvicorn      # 1 lần; đã có nếu chạy được web_control
python3 tools_web/app.py
TOOLS_WEB_PORT=8096 python3 tools_web/app.py   # đổi cổng
```

**Windows** (cmd/PowerShell tại thư mục repo, hoặc bấm đúp `tools_web\run.cmd`):

```bat
py -3 -m pip install fastapi uvicorn
tools_web\run.cmd
set TOOLS_WEB_PORT=8096 & tools_web\run.cmd
```

`run.cmd` dùng `windows\py.cmd` (tự chọn `py -3`/`python`, bật UTF-8). Script con chạy với `PYTHONUTF8=1`
nên log tiếng Việt/emoji không lỗi mã hóa. Nút Dừng: Linux gửi SIGTERM cả nhóm tiến trình, Windows dùng TerminateProcess.

## Tính năng

- Mỗi chức năng là 1 màn hình, có form tham số, xem trước lệnh tương đương. Giá trị đã điền được nhớ trong trình duyệt.
- Mặc định các ô lấy thẳng từ argparse của từng script (tiến trình riêng), nên sửa mặc định trong script là web tự theo.
- Đổi yên và Chỉ bỏ đồ ra đất chạy được qua proxy SOCKS5 (chia đều luồng cho IP máy + từng proxy), có nút Kiểm tra proxy.
- Mọi ô thời gian trên web tính bằng **ms**; web tự đổi sang giây khi gọi script (chạy script bằng tay vẫn dùng giây).
- Xem nội dung CSV ở mọi chức năng; riêng `account-gd-nhan.csv` sửa/lưu được trên web (chạy khi chưa lưu sẽ hỏi lại).
- Log: tab Console (`log/tools_web/<giờ>-<chức năng>.log`) + tab từng file log luồng của script (đổi yên, giftcode, giao dịch). Bấm Dừng để tắt job.
- Job chạy trên web sẽ mất khi tắt web (tiến trình con vẫn chạy tiếp nếu chưa bấm Dừng).

## Server

Server chọn trên web chỉ được truyền cho tiến trình script qua biến môi trường `NSO_SERVER`
(`server_config.py` ưu tiên env). Web **không ghi** `server.conf`, nên nvhn / uplevel / web_control vẫn đọc `server.conf` như cũ.
Danh sách server thêm trên web lưu ở `tools_web/servers.json` (lần đầu lấy từ các dòng `NSO_SERVER=` trong `server.conf`).
