# NVHN bằng Rust

Chạy nhiệm vụ hàng ngày (NVHN) cho nhiều tài khoản trong **một tiến trình, một luồng hệ điều hành**.
Hành vi theo đúng bản Java (`optimized-runtime`); chi tiết đối chiếu ở [PLAN.md](PLAN.md).

## Chạy nhanh

```bash
rust/nvhn/scripts/build.sh                 # build (cần Rust; cài bằng rustup, không cần sudo)
rust/nvhn/scripts/run-web-control.sh       # web điều khiển: http://127.0.0.1:8090
```

Trên web: mở **Cấu hình** → đặt số luồng, proxy, lịch → **Lưu cấu hình** → **▶ Chạy tiếp**.

Không cần web:

```bash
rust/nvhn/scripts/run-once.sh --workers 10          # 10 luồng, chạy một lượt rồi thoát
rust/nvhn/scripts/run-once.sh --workers 250 --proxy # 250 luồng, có proxy
```

## "Luồng" ở bản Rust nghĩa là gì

Giống cách chia của bản Java: `account.csv` được cắt thành N khối liên tiếp (khối đầu nhận phần dư), mỗi
luồng chạy **lần lượt** các tài khoản trong khối của nó. 1.000 tài khoản với 250 luồng = 250 tài khoản
chạy cùng lúc, mỗi luồng 4 tài khoản nối tiếp nhau. Khác ở chỗ luồng chỉ là một hàng đợi trong tiến
trình, không phải một JVM: thêm luồng không thêm luồng hệ điều hành và gần như không thêm RAM.

`--workers 0` (mặc định): mỗi tài khoản một luồng, tức chạy tất cả cùng lúc.

## Script (`rust/nvhn/scripts/`)

| Script | Việc |
|---|---|
| `build.sh` | `cargo build --release` |
| `run-web-control.sh [--daemon] [tùy chọn]` | Mở web điều khiển. `--daemon` chạy nền, log tiến trình ở `run/web.out` |
| `stop-web-control.sh` | Dừng tiến trình (mọi tài khoản bị ngắt) |
| `status.sh [--json]` | Tóm tắt trạng thái lấy từ web đang chạy |
| `run-once.sh [tùy chọn]` | Chạy một lượt không có web |
| `nso-nvhn-web.service.example` | Mẫu unit systemd |

Biến môi trường (đặt trực tiếp hoặc trong `.env` ở gốc repo):

| Biến | Mặc định | Ý nghĩa |
|---|---|---|
| `NSO_RUST_WEB_HOST` | `127.0.0.1` | Địa chỉ web nghe. Web **không có mật khẩu**: chỉ đặt `0.0.0.0` khi máy không mở thẳng ra Internet; nên đi qua Tailscale hoặc SSH tunnel |
| `NSO_RUST_WEB_PORT` | `8090` | Cổng web (khác cổng 8080 của `web_control` bản Java) |
| `NSO_RUST_RUN_DIR` | `rust/nvhn/run` | Thư mục log và trạng thái |
| `NSO_SERVER` | lấy từ `server.conf` | `host:port` của server game |
| `PROXY_TK_FILE` | `<gốc repo>/proxy-tk.txt` | File proxy |
| `NSO_PROXY_USE_LOCAL` | `1` | `0` = không chia luồng nào cho mạng của máy |

## Chạy trên Windows

Mỗi script `.sh` có một file `.cmd` cùng tên trong `rust/nvhn/scripts/`, nhấp đúp chuột hoặc gõ trong CMD
đều chạy được (bên trong `.cmd` gọi Git Bash để chạy `.sh`). Cần Windows 10/11 hoặc Server 2016 trở lên:
Rust hiện tại không còn hỗ trợ Windows 8.1 / Server 2012 R2.

Cài một lần:
1. [Git for Windows](https://git-scm.com/download/win), và Python 3 (chỉ `status.cmd` cần).
2. Visual Studio Build Tools có thành phần C++: chạy `rustup-init.exe` (bước 3), khi nó báo thiếu Visual
   Studio thì chọn `1) Quick install via the Visual Studio Community installer`. Hoặc tự cài bằng lệnh
   `winget install Microsoft.VisualStudio.2022.BuildTools --override "--passive --add Microsoft.VisualStudio.Workload.VCTools --includeRecommended"`.
   Bản Rust `gnu` không dùng được: thư viện `windows-sys` cần `dlltool.exe`
   mà bản đó không kèm (lỗi `error calling dlltool 'dlltool.exe': program not found`).
3. Rust: tải `rustup-init.exe` ở https://rustup.rs, chạy với cài đặt mặc định (`x86_64-pc-windows-msvc`),
   rồi mở lại cửa sổ CMD. Máy đã lỡ cài bản `gnu` thì chuyển sang msvc:
   ```cmd
   rustup default stable-x86_64-pc-windows-msvc
   ```

| File | Việc |
|---|---|
| `build.cmd` | Build ra `target\release\nso-nvhn.exe` (`run-web-control.cmd` tự build nếu chưa có) |
| `run-web-control.cmd` | Mở web http://127.0.0.1:8090; giữ cửa sổ này mở, đóng nó là dừng |
| `status.cmd` | Tóm tắt trạng thái |
| `stop-web-control.cmd` | Dừng tiến trình |
| `run-once.cmd [tùy chọn]` | Chạy một lượt không có web, vd `run-once.cmd --workers 10` |

`account.csv`, `.env`, `proxy-tk.txt` để ở gốc repo như bản Linux.

Khác Linux: ô RAM/CPU trên web hiện 0 (không có `/proc`).
Không dùng `--daemon` trên Windows.

## Web điều khiển

Web chạy chung tiến trình với các tài khoản nên đọc trạng thái thẳng từ bộ nhớ, không phân tích log.

- **▶ Chạy tiếp**: chạy các tài khoản chưa xong; tài khoản đã có `worker.done` được bỏ qua.
- **↻ Chạy lại từ đầu**: dừng, xoá đánh dấu đã xong, chạy lại toàn bộ `account.csv`.
- **■ Dừng tất cả**: ngắt mọi tài khoản và ghi nhớ "không muốn chạy" (khởi động lại tiến trình không tự chạy).
- **Cấu hình**: số luồng, giãn cách, watchdog, bật/tắt xoá đồ và mua Mũ Noel, proxy, lịch chạy lại từ
  đầu mỗi N giờ (GMT+7), nạp `account.csv` mới. Đổi số luồng/proxy và nạp CSV chỉ làm được khi đã dừng.
  Cấu hình lưu ở `run/web-config.txt` và được ưu tiên hơn cờ dòng lệnh ở lần mở sau.
- **Bảng tài khoản**: luồng và vị trí trong luồng, trạng thái, nhân vật đang chơi, số nhiệm vụ hôm nay,
  mục tiêu đang đánh, map, HP, yên, sự kiện cuối. Lọc theo trạng thái, tìm kiếm, chọn nhiều để
  Chạy / Chạy lại / Dừng. "Có vấn đề" = lỗi, rớt mạng từ 3 lần, hoặc đang chơi mà 5 phút không tiến triển.
- **Bấm một dòng**: bảng nhân vật của tài khoản (cấp, phái, số nhiệm vụ hôm nay, lý do bỏ qua) và log
  trực tiếp của tài khoản đó. Liên kết thẳng: `http://127.0.0.1:8090/#u=<username>`.
- Tiến trình bị dừng rồi mở lại (hoặc systemd bật lại) sẽ tự chạy tiếp nếu trước đó đang chạy.

Lệnh làm thay đổi trạng thái phải có header `X-NSO: 1` (trang web tự gửi), ví dụ:

```bash
curl -X POST -H 'X-NSO: 1' -d 'fresh=0' http://127.0.0.1:8090/api/start
curl -X POST -H 'X-NSO: 1' http://127.0.0.1:8090/api/stop
curl http://127.0.0.1:8090/api/state
```

## Proxy

Như bản Java: `proxy-tk.txt`, mỗi dòng `host:port:user:password` (SOCKS5 có xác thực), dòng trống và
dòng `#` được bỏ qua. Khi bắt đầu chạy, từng proxy được thử kết nối tới server game; proxy hỏng bị bỏ
qua. Các luồng được chia đều cho các proxy còn tốt **cộng thêm mạng của máy như một phần cuối**
(ví dụ 10 luồng, 4 proxy: 2+2+2+2 và 2 luồng mạng máy). Tắt phần mạng máy bằng
`NSO_PROXY_USE_LOCAL=0`, cờ `--no-proxy-local` hoặc bỏ tick trên web.

- Luồng đã được chia proxy chỉ đi qua proxy đó, không bao giờ tự chuyển sang mạng máy.
- File không có hoặc trống: mọi luồng chạy mạng máy (web và log ghi rõ điều này).
- Có proxy trong file nhưng không cái nào hoạt động: không chạy, báo lỗi.
- Mật khẩu proxy không được ghi vào log hay trả ra web (hiển thị `host:port:user:***`).

## Số nhiệm vụ, điểm hoạt động (chỉ để xem)

Mỗi lần vào một nhân vật, và sau mỗi lần server cấp nhiệm vụ mới, bản Rust gửi yêu cầu xem bảng
**Thông tin** của chính nhân vật đó (`Service.viewInfo`, đúng gói client gửi khi người chơi mở tab này)
và đọc:

| Trên bảng Thông tin | Ý nghĩa | Trên web |
|---|---|---|
| Hoàn thành NV mỗi ngày: N/20 | số lượt nhận **còn lại** hôm nay; nhiệm vụ đang làm là lần thứ 20 − N | cột "NV hôm nay" |
| Điểm hoạt động | điểm hoạt động của nhân vật | cột "Điểm HĐ" |
| Vào hang động còn, Truy bắt Tà Thú còn | lượt còn lại | bảng nhân vật khi bấm vào tài khoản |

Đã đối chiếu trên server thật: hai nhân vật đang ở nhiệm vụ thứ 15 và 16 trả về 5/20 và 4/20.

Các số này **chỉ để hiển thị**. Bot vẫn nhận → làm → trả cho tới khi NPC báo hết lượt, đúng như Java;
không có quyết định nào dựa trên con số, nên server có đặt lại số hay build lại giữa chừng cũng không ảnh
hưởng việc chạy. Số được lưu ở `run/<username>/nvhn-state.tsv` để web còn hiển thị khi tài khoản không
đăng nhập.

Bot Java không gửi gói này. Muốn giữ đúng từng gói như Java thì thêm `--no-view-info`: khi đó bộ đếm
quay về cách cũ (bắt đầu từ số đã lưu của lần chạy trước, hiển thị `≥` khi chỉ biết mức tối thiểu,
`?/20` khi chưa biết gì).

## Điểm danh và gift code (tuỳ chọn, mặc định tắt)

Bật trên web (**Cấu hình → Trước khi làm nhiệm vụ**) hoặc bằng cờ `--checkin`, `--gift-code CODE`. Mỗi
lần một nhân vật vào game, trước khi làm nhiệm vụ:

1. **Điểm danh** (mọi nhân vật): mở Hoạt Động (cmd -46), tìm mục "Hàng ngày" kiểu Điểm Danh, nhận mọi ngày
   server cho nhận, đọc lại lịch để xác minh. Ngày đã điểm danh lưu ở cột `checkin_day` của
   `nvhn-state.tsv`, nên trong cùng một ngày (GMT+7) đăng nhập lại / chạy lại từ đầu không gửi gì thêm.
2. **Gift code** (một lần mỗi tài khoản, trên nhân vật cấp cao nhất): về Làng Tone → Okanechan → "Mã quà
   tặng" → gửi mã → mở hộp thư (cmd -40) → nhận các thư giftcode về hành trang. Thư không xoá.
   Hành trang không đủ ô cho số vật phẩm trong thư (hoặc server báo đầy) thì **không nhận**: tài khoản bị
   gắn ⚠ trên web (lọc "Có vấn đề"), thư vẫn nằm trong hộp thư; ngày hôm sau mới thử lấy thư lại.
   Không đứng ở làng/trường thì tự sát, hồi sinh ở điểm lưu rồi mới đi về Làng Tone.
   Trạng thái lưu ở `run/<username>/giftcode.tsv` (`used` = đã nhập mã, chưa lấy thư; `done`; `bagfull`;
   `failed` = server từ chối mã, hôm sau thử lại; `retry` = chưa nhập được do lỗi tạm thời, lần đăng nhập
   sau thử lại). `done` chỉ ghi khi đã lấy được thư, hoặc server báo mã đã dùng và không còn thư quà. Đổi sang mã khác thì chạy lại từ đầu cho mã mới. Muốn thử lại ngay: xoá file đó.

Thử riêng hai bước này, không làm nhiệm vụ: `run-once.sh --only <user> --checkin --stop-after extras`.

Cả hai không có trong bot Java: gói -46/-40 lấy từ client mobile 4.1.1 qua các script Python
(`hoatdong.py`, `mail_client.py`, `nhangiftcode.py`), log bắt đầu bằng `RUST ĐIỂM DANH` / `RUST GIFTCODE`.

## Thư mục `run/`

| Đường dẫn | Nội dung |
|---|---|
| `<username>/stdout.log` | Log của tài khoản, cùng định dạng dòng với worker Java |
| `<username>/worker.done` | Tài khoản đã chạy hết nhân vật |
| `<username>/nvhn-state.tsv` | Nhân vật và bộ đếm nhiệm vụ theo ngày, ngày đã điểm danh |
| `<username>/giftcode.tsv` | Trạng thái gift code của tài khoản |
| `<username>/random` | Mã thiết bị 12 chữ số của tài khoản |
| `worker.done` | Mọi tài khoản trong `account.csv` đã xong |
| `controller.log` | Nhật ký điều khiển (bắt đầu, dừng, proxy, watchdog) |
| `web-config.txt` | Cấu hình lưu từ web |
| `nvhn-errors/<username>.csv` | NPC báo không có nhiệm vụ phù hợp |
| `cache/` | Dữ liệu game tải từ server, dùng chung |
| `nso-nvhn.pid`, `web.out` | PID và stdout của tiến trình |

## Lưu ý an toàn

- Không có chốt chặn chạy trùng với worker Java/native: tự tránh chạy cùng tài khoản ở hai nơi (server đá
  phiên cũ, thao tác mua/chuyển đồ có thể bị cắt giữa chừng).
- Xoá đồ theo `delllllllllll.txt` và mua Mũ Noel là thao tác không hoàn tác được; tắt bằng `--no-delete`,
  `--no-hat` hoặc trên web.
- Mua Tuần lộc (id 742, Goosho -> Cửa hàng, 1000 lượng, hạn 1 tháng) mặc định tắt; bật bằng `--reindeer`
  hoặc trên web. Thiếu lượng thì bỏ qua.
- `account.csv` và `proxy-tk.txt` chứa mật khẩu thật: không commit. Mật khẩu không bao giờ vào log.

## Kiểm thử

```bash
cd rust/nvhn && ~/.cargo/bin/cargo test --release
```

Gồm test đơn vị và hai test chạy trọn luồng trên server kịch bản cục bộ (`--fake-server`), không chạm
server thật. Hai test đó cần `run/cache/` (có sau một lần đăng nhập server thật) và tự bỏ qua kèm dòng
`bỏ qua: chưa có dữ liệu game` nếu thiếu.
