# AUTO50_X1 J2ME trên NetBeans

1. Giải nén ZIP. Trong NetBeans có hỗ trợ **Java with Ant**, chọn **File → Open Project** và mở thư mục `AUTO50_X1-NetBeans-FullSource` chứa `nbproject/`.
2. Mở **Source Packages** để sửa Java và **MIDlet Resources** để xem tài nguyên.
3. Bấm chuột phải lên project, chọn **Build** hoặc **Clean and Build**. JAR và JAD xuất hiện trong `dist/`.

Project dùng cấu hình Ant Free-Form để đóng gói MIDlet mà không cần plugin Mobility. Build từ NetBeans dùng Java 11 trở lên, trình biên dịch ECJ và các API đi kèm. Không cần Python khi build bằng Ant. Có thể chạy `ant rebuild` ngoài IDE nếu đã cài Ant. Để chạy game, mở JAR hoặc JAD trong trình giả lập J2ME tương thích với bytecode Java 8.

## Nội dung project

- `src/` chứa 211 tệp Java có thể sửa và biên dịch.
- `resources/` chứa toàn bộ 341 mục tài nguyên, kể cả manifest MIDlet gốc.
- `src/nso/protocol/Controller.java` chứa cả `onMessage(Message)`. Phương thức này được khôi phục bằng Procyon, đối chiếu với CFR và bytecode gốc. Ant biên dịch toàn bộ lớp từ Java.
- `dist/` chứa cặp JAR và JAD đã build.

## Build bằng Python (tùy chọn)

Cần Python 3 và Java 11 trở lên để chạy trình biên dịch đi kèm. Không cần tải thêm thư viện.

```sh
python3 build.py
```

Dùng `python3 build.py --output <thư-mục>` để chọn nơi xuất file.
Manifest khai báo CLDC 1.1, MIDP 2.0 và điểm vào `nso.GameMidlet`.
Trình biên dịch xuất bytecode Java 8 (major 52) giống JAR đầu vào.
Các JAR API chỉ dùng lúc biên dịch. Trình giả lập cần cung cấp API khi chạy.

## Kiểm tra đã thực hiện

JAR đầu ra có đúng 214 lớp và 341 tài nguyên, với cùng danh sách mục như JAR gốc.
Toàn bộ tài nguyên khớp từng byte. Đã nạp và xác minh cả 214 lớp trên JVM với
API MicroEmulator. Kết quả đọc, đóng luồng và báo lỗi khớp với lớp gốc trong 1.280 lượt thử offline, gồm 256 giá trị mã lệnh với payload toàn số 0 dài 0, 1, 2, 4 và 8 byte. Chưa chạy qua đăng nhập hoặc chơi thử trên điện thoại hay giả lập.

## Công cụ đi kèm

- Eclipse Compiler for Java 3.32.0 (`org.eclipse.jdt:ecj`).
- MicroEmulator SDK CLDC 1.1 và MIDP 2.0 API stubs 2.0.4 (`org.microemu:cldcapi11`, `org.microemu:midpapi20`).
