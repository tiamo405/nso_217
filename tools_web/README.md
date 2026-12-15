# NSO Tools web

Gom các script lẻ vào 1 web: đổi yên qua xu, điểm danh/hoạt động, giftcode, giao dịch (nhận / gửi / lọc lỗi), mở item + bỏ đồ, bỏ đồ, tạo nhân vật, gen file tài khoản.

```bash
python3 tools_web/app.py        # http://127.0.0.1:8095  (đổi cổng: TOOLS_WEB_PORT=...)
```

Cần `fastapi` + `uvicorn` (đã có nếu chạy được web_control). Chỉ listen 127.0.0.1.

- Mỗi chức năng là 1 màn hình, có form tham số, xem trước lệnh tương đương. Giá trị đã điền được nhớ trong trình duyệt.
- Mặc định các ô lấy thẳng từ argparse của từng script (tiến trình riêng), nên sửa mặc định trong script là web tự theo.
- Xem nội dung CSV ở mọi chức năng; riêng `account-gd-nhan.csv` sửa/lưu được trên web (chạy khi chưa lưu sẽ hỏi lại).
- Log: tab Console (`log/tools_web/<giờ>-<chức năng>.log`) + tab từng file log luồng của script (đổi yên, giftcode, giao dịch). Bấm Dừng để tắt job.
- Job chạy trên web sẽ mất khi tắt web (tiến trình con vẫn chạy tiếp nếu chưa bấm Dừng).

## Server

Server chọn trên web chỉ được truyền cho tiến trình script qua biến môi trường `NSO_SERVER`
(`server_config.py` ưu tiên env). Web **không ghi** `server.conf`, nên nvhn / uplevel / web_control vẫn đọc `server.conf` như cũ.
Danh sách server thêm trên web lưu ở `tools_web/servers.json` (lần đầu lấy từ các dòng `NSO_SERVER=` trong `server.conf`).
