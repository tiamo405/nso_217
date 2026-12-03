# Chạy worker bằng binary native (GraalVM native-image)

Tất cả runtime: **optimized-runtime** (nhiệm vụ hàng ngày/NVHN), **ta-thu-runtime**, **uplevel**,
**uplevel35**, **uplevel1to35**, **uplevel35to49** có thể chạy worker bằng một file chạy native thay vì
`java`. Code Java giữ nguyên, chỉ thêm một bước biên dịch AOT sau `javac`.

Đo trên uplevel35to49, 7 worker, ngày 2026-12-03:

| Mỗi worker | JVM | Native |
|---|---|---|
| RAM thật (PSS) | ~40MB | ~12MB |
| CPU | ~2.4% | ~1.2% |
| Số luồng | 18 | 7 |

Không có GraalVM thì mọi thứ chạy bằng `java` như trước, **không có gì hỏng**.

## Cần cài gì trên từng máy

### Máy Ubuntu/Linux: build và chạy

| Phần mềm | Bắt buộc? | Ghi chú |
|---|---|---|
| JDK 17+ (`java`, `javac`) | có | build classes (`javac`) và chạy JVM khi không có native |
| Python 3 | có | các script tiến trình/proxy |
| GraalVM JDK 21 | để có native | chỉ cần trên máy **build** |
| `gcc` | để có native | Ubuntu thường có sẵn; thiếu thì `sudo apt install build-essential` |
| zlib | để có native | có `zlib1g-dev` là tốt nhất; không có sudo cũng được, script tự xử lý |

Cài GraalVM, không cần sudo (khoảng 340MB):

```bash
mkdir -p ~/.local/opt && cd ~/.local/opt
curl -LO https://download.oracle.com/graalvm/21/latest/graalvm-jdk-21_linux-x64_bin.tar.gz
tar -xzf graalvm-jdk-21_linux-x64_bin.tar.gz && rm graalvm-jdk-21_linux-x64_bin.tar.gz
```

Script build tự tìm `~/.local/opt/graalvm*/bin/native-image`. Đặt chỗ khác thì khai báo
`GRAALVM_HOME=/đường/dẫn/graalvm` (hoặc `NATIVE_IMAGE=/.../bin/native-image`).
Tải từ GitHub (bản Community) có thể rất chậm; bản Oracle trên dùng giấy phép GFTC, miễn phí cả production.

Máy **chỉ chạy, không build**: copy cả thư mục `<runtime>/build/` từ máy build sang. Binary
`build/native/nso-<runtime>` chạy độc lập, **không cần cài Java** (chỉ cần Linux x86-64 có glibc
không cũ hơn máy build). Vẫn cần Python 3 và bash cho các script.

### Máy Windows: build và chạy

Ngoài những phần cài sẵn ở [windows/README.md](windows/README.md) (JDK, Python, Git for Windows), cần thêm:

| Phần mềm | Ghi chú |
|---|---|
| GraalVM JDK 21 cho Windows | https://download.oracle.com/graalvm/21/latest/graalvm-jdk-21_windows-x64_bin.zip, giải nén, ví dụ vào `C:\graalvm` |
| Visual Studio 2022 Build Tools | chọn workload **"Desktop development with C++"** (native-image cần trình biên dịch MSVC) |

Sau đó đặt biến môi trường (System Properties → Environment Variables), rồi mở lại cmd:

```bat
setx GRAALVM_HOME C:\graalvm\graalvm-jdk-21.0.x
```

Build như cũ, ví dụ `uplevel35\scripts\build-workers.cmd 4`. Build chạy `build.sh` qua Git Bash và
tạo `build\native\nso-<runtime>.exe`. Binary Windows phải build trên Windows, không dùng được binary build từ Ubuntu.
Không cài GraalVM/Visual Studio thì build chỉ tạo classes và worker chạy bằng `java.exe` như trước.
Bản build Python dự phòng (`NSO_WIN_BUILD=python`) không tạo binary native.

> Phần Windows **chưa được chạy thử trên máy Windows thật**. Nếu build native lỗi, xem
> `build\native\build.log` và đặt `NSO_NATIVE=0` để build/chạy bằng JVM.

## Cách dùng

Không cần đổi lệnh nào:

- `build.sh` / `build-workers.sh` (`.cmd` trên Windows) của từng runtime tự build thêm binary
  `build/native/nso-<runtime>` nếu tìm thấy GraalVM. Mất thêm ~2 phút và ~2GB RAM trong lúc build.
- `start-workers.sh` / `.cmd`, supervisor và web control tự chạy binary nếu có, không có thì chạy `java`.

Các biến môi trường:

| Biến | Tác dụng |
|---|---|
| `NSO_NATIVE=0` | khi build: bỏ bước native; khi start: chạy JVM dù đã có binary |
| `JAVA_BIN=java` | ép start bằng JVM (đặt `JAVA_BIN` bất kỳ là tắt native) |
| `GRAALVM_HOME`, `NATIVE_IMAGE` | chỉ đường tới GraalVM |

Kiểm tra worker đang chạy bản nào: tên tiến trình là `nso-<runtime>` thay vì `java`.

```bash
ps -eo pid,rss,pcpu,comm | grep -E 'nso-|java'
```

## Khi sửa code cần lưu ý gì

1. **Sửa `.java` xong phải build lại runtime đó** (giống trước đây). Bước native nằm sẵn trong
   build, không cần làm gì thêm. Binary chứa toàn bộ code, nên sửa code mà không build thì worker vẫn chạy code cũ.
   Nhớ khởi động lại worker sau khi build.
2. **Thêm file tài nguyên mới** (ngoài `map/`, `font/`, `x1/`, `*.txt`, `*.png`) mà code đọc bằng
   `getResourceAsStream`: phải thêm mẫu tên file vào `-H:IncludeResources` trong
   [scripts/native-build.sh](scripts/native-build.sh), nếu không binary sẽ không tìm thấy file đó.
3. **File riêng của từng worker** (như `account.csv`) không được đọc qua classpath. Binary không có
   classpath: hãy truyền đường dẫn bằng `-D...` như `-Dnso.account.file`.
4. **Không dùng reflection** (`Class.forName`, `getDeclaredMethod`...). Native-image chỉ biết những class
   được gọi trực tiếp. Code hiện tại không dùng reflection.
5. **Cờ JVM `-XX:...`**: launcher tự bỏ khi chạy native (binary báo lỗi nếu nhận cờ này).
   `-Xms`, `-Xmx`, `-Xss`, `-D...` vẫn dùng được.
6. **Thêm runtime mới**: gọi `scripts/native-build.sh <classes_staging> <staging>/native/nso-<tên>` trước
   bước đổi thư mục build. Trong `start-workers.sh`, dùng `scripts/native-common.sh` (`nso_use_native`,
   `nso_strip_xx`) như các runtime uplevel. Launcher Python (Windows) dùng `native_launch.launch_command`.
7. **Debug**: `jcmd`/`jstat` không dùng được với binary. Muốn soi heap/thread thì chạy JVM bằng
   `JAVA_BIN=java` (hoặc `NSO_NATIVE=0`).
8. Code vẫn tự rơi về `/account.csv` của build khi worker không có file riêng, giống classpath JVM.
