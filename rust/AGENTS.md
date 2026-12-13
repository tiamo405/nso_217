# Hướng dẫn cho agent: chuyển một chức năng của bot Java sang Rust

Đọc file này khi nhận lệnh kiểu "convert `<chức năng>` sang Rust" (uplevel, tà thú, giao dịch…).
Bản mẫu đã làm xong là NVHN ở [`nvhn/`](nvhn/): [`nvhn/PLAN.md`](nvhn/PLAN.md) là bản đối chiếu Java ↔ Rust,
[`nvhn/README.md`](nvhn/README.md) là cách chạy, [`PROMPT_NVHN.md`](PROMPT_NVHN.md) là đề bài gốc. Làm chức
năng mới theo đúng cách đó.

## 1. Mục tiêu của mọi bản chuyển

Viết lại **hành vi**, không dịch từng dòng. Đúng nghĩa là: gói tin gửi lên server giống client Java về
nội dung, thứ tự và nhịp độ, và nhân vật làm xong việc. Cái được lợi là tài nguyên: một tiến trình, một
luồng hệ điều hành, mỗi tài khoản là một task async (NVHN đo được khoảng 3 MB RAM cho 11 tài khoản chạy
thật; `NATIVE.md` ghi khoảng 40 MB cho mỗi worker Java).

## 2. Luật cứng

1. **Chỉ viết trong `rust/`.** Không sửa `src/`, `optimized-runtime/`, `web_control/`, các runtime và
   script khác: bản Java đang được dùng thật. Ngoại lệ duy nhất là `.gitignore` khi cần thêm đường dẫn bỏ qua.
2. **Không suy diễn giao thức.** Mỗi gói gửi đi phải có nguồn là một hàm cụ thể trong `src/Service.java`
   (ghi `file:dòng` trong code hoặc PLAN). Server trả về thứ không hiểu thì đọc `src/Controller.java`,
   không thử các biến thể gói tin lên server thật.
3. **Nguồn hành vi là `optimized-runtime`**: file trong `optimized-runtime/overrides/` đè file cùng tên
   trong `src/`. Đọc bản override trước.
4. **Mật khẩu.** `account.csv`, `proxy-tk.txt` chứa mật khẩu thật: không in, không ghi log, không commit,
   không gửi đi đâu. Kiểu dữ liệu chứa mật khẩu phải tự viết `Debug` che mật khẩu (xem `config::Account`,
   `proxy::Proxy`) và có test kiểm tra chuỗi mật khẩu không xuất hiện trong log.
5. **Không chạy hai client trên một tài khoản.** Trước mỗi lần chạy thật, kiểm tra không có
   `OptimizedMain`, `nso-optimized` hay bản Rust khác đang chạy. Có thì hỏi người dùng, không tự tắt.
6. **Thao tác không hoàn tác được** (xoá/bán vật phẩm, mua đồ, giao dịch, dùng vật phẩm) phải port đúng
   từng ID và điều kiện như Java, và có cờ dòng lệnh để tắt riêng từng thứ.
7. **Chạy trên tài khoản thật là việc của người dùng quyết định.** Chỉ chạy khi họ yêu cầu, và dừng khi
   họ bảo dừng. Mọi thứ khác kiểm tra trên server kịch bản cục bộ (mục 6).
8. **Không commit, không push** trừ khi được yêu cầu. Không cần sudo; cần thì dừng lại hỏi.
9. Theo `CLAUDE.md` ở gốc repo về phân vai: việc đọc/quét diện rộng (log dài, lần theo tham chiếu qua
   nhiều file Java đã obfuscate) giao cho `agy-scout`; phần viết và review code tự làm.

## 3. Bố cục thư mục

```text
rust/
├── AGENTS.md            file này
├── PROMPT_NVHN.md       đề bài mẫu
├── nvhn/                chức năng NVHN (crate nso-nvhn)
│   ├── Cargo.toml  PLAN.md  README.md
│   ├── src/  web/  scripts/
│   └── target/  run/    (không commit)
└── <chức-năng-mới>/     mỗi chức năng một thư mục cùng cấu trúc
```

`.gitignore` đã bỏ qua `rust/*/target/` và `rust/*/run/`, và mở lại `rust/**/*.rs` (quy tắc `*.rs` phía
trên trong file đó là cache RecordStore của Java, không phải mã Rust).

### Dùng lại mã của NVHN

Phần lớn `nvhn/src` không riêng gì NVHN:

| Dùng chung được | Nội dung |
|---|---|
| `proto.rs`, `net.rs` | Khung gói tin, modified UTF-8, mã hoá XOR, kết nối |
| `proxy.rs` | SOCKS5, đọc `proxy-tk.txt`, chia tài khoản → luồng → proxy |
| `data.rs`, `tilemap.rs`, `route.rs` | Dữ liệu server, ô đất, tìm đường giữa các map |
| `game.rs`, `svc.rs` | State nhân vật + xử lý gói nhận; gói gửi (mỗi hàm = một hàm `Service.java`) |
| `auto.rs` | Lớp `Auto` của Java: đi map, đổi khu, chọn quái, đánh, nhặt đồ, hồi sinh |
| `runner.rs`, `hub.rs`, `web.rs`, `logx.rs`, `config.rs` | Luồng, vòng đời lượt chạy, watchdog, trạng thái cho web, web, log, cấu hình |
| `fake.rs` | Server kịch bản cục bộ để test |

| Riêng NVHN | Nội dung |
|---|---|
| `flow.rs` | `AccountAutoManager` + `AutoPrepareNvhn` + `AutoNvhn` + `AutoEnterCave` |
| Một phần `hub.rs`, `web/index.html` | Bộ đếm nhiệm vụ, các cột của bảng |

**Khi làm chức năng thứ hai, bước đầu tiên là tách phần dùng chung ra, không copy.** Cách làm:

1. Tạo workspace `rust/Cargo.toml` với các thành viên `core`, `nvhn`, `<chức-năng-mới>`.
2. Chuyển các module dùng chung sang crate `rust/core` (`nso-core`), `nvhn` phụ thuộc vào nó. Đây là
   bước chỉ di chuyển mã: không đổi hành vi, không đổi tên hàm.
3. Chỗ `auto.rs`/`game.rs` còn dính tới NVHN (`AutoKind`, `StopAfter`, các trường `nv_*`, `pr_*`, `cv_*`
   trong `Client`) thì tách phần riêng về crate của chức năng, để lại trong `core` phần `Auto` thuần.
4. `cargo test --release` của `nvhn` phải qua nguyên vẹn (kể cả hai test trên server kịch bản) trước khi
   viết dòng nào cho chức năng mới. Sau khi dời thư mục, kiểm tra các đường dẫn tương đối trong test
   (`CARGO_MANIFEST_DIR`): test dữ liệu **tự bỏ qua khi không thấy file**, nên "pass trong 0.00s" nghĩa là
   chúng không chạy.

Chưa tách ngay từ đầu vì chưa có chức năng thứ hai để biết ranh giới thật nằm ở đâu.

## 4. Kiến trúc phải giữ

- tokio `current_thread` + `LocalSet`; mọi thứ trên một luồng. State dùng chung là `Rc<RefCell<..>>`
  và **không giữ `borrow` qua `.await`**.
- Mỗi tài khoản một task, sở hữu socket và state của nó. Logic auto viết tuần tự kiểu `async`; mọi
  `Thread.sleep` / chờ của Java trở thành `pump(deadline, tín hiệu)`: trong lúc chờ task vẫn đọc và xử lý
  gói tin đến. Không tạo thread, không lock.
- Dữ liệu lớn nạp một lần, dùng chung qua `Arc` (dữ liệu server, map, bảng nối map).
- Gói nhận không cần dùng thì bỏ qua ở tầng đọc khung, không parse.
- **Luồng (worker)**: `account.csv` chia thành N khối liên tiếp, mỗi luồng chạy lần lượt tài khoản của
  nó (`runner.rs`). Đây là mô hình vận hành thật của người dùng (hàng nghìn tài khoản, 250 luồng × 4
  tài khoản, chạy lại toàn bộ theo chu kỳ), đừng thay bằng "chạy tất cả cùng lúc".
- **Proxy theo luồng**, chia như `proxy_support.py`. Chức năng mới phải đi qua `net::open_stream` với
  `Endpoint` của luồng, không tự mở socket.
- **Log** theo tài khoản, cùng định dạng dòng với worker Java (`HH:mm:ss nội dung`), giữ nguyên câu chữ
  các dòng Java in ra để còn so sánh được. Dòng chỉ bản Rust có thì bắt đầu bằng `RUST …`.
- **Marker** `worker.done` theo tài khoản và toàn cục; file trạng thái ghi kiểu ghi-tạm-rồi-đổi-tên.
- Server tắt hoặc đăng nhập lỗi: làm như Java (thử lại vài lần rồi sang tài khoản kế). Không thêm vòng
  thử lại dài: toàn bộ sẽ được chạy lại theo lịch.

## 5. Trình tự làm việc

1. **Đọc Java trước, viết sau.** Xác định các lớp của chức năng (auto, manager, hook trong
   `Controller.java`) và mọi hàm `Service.java` chúng gọi. Ghi lại hằng số, ID vật phẩm, ID map, độ trễ.
2. **Viết `PLAN.md`** trong thư mục chức năng: kiến trúc, bảng module, bảng gói gửi (hàm Java ↔ hàm
   Rust), gói nhận cần parse, những chỗ code khác tài liệu, các mốc. Mẫu: `nvhn/PLAN.md`.
3. **Port theo mốc**, mỗi mốc kiểm chứng được bằng log: kết nối và đăng nhập → vào game và đọc state →
   di chuyển → từng bước của chức năng → hết nhân vật/tài khoản → nhiều tài khoản một tiến trình → đo
   tài nguyên.
4. **Test** (mục 6) viết song song, không để cuối.
5. **Chạy thật** chỉ khi người dùng yêu cầu: bắt đầu từ một tài khoản với các cờ tắt thao tác không hoàn
   tác được, rồi mới bật dần. Theo dõi log tới khi xong; kẹt thì đọc lại Java trước khi sửa.
6. **Web và script**: thêm chức năng mới vào cùng kiểu điều khiển (`<chức-năng>/scripts/`, web nhúng
   trong tiến trình). Giao diện tự thiết kế cho hợp với dữ liệu của chức năng, không cần giống web Java.
7. **Báo cáo** (mục 8).

## 6. Kiểm thử

- Test đơn vị cho mọi thứ thuần: parse, mã hoá gói tin (so byte với bản chụp từ client Java), tìm đường,
  phân loại câu trả lời của NPC, quy tắc chia luồng/proxy.
- **Server kịch bản cục bộ** (`nvhn/src/fake.rs`, cờ `--fake-server PORT`): chạy trọn luồng với tài khoản
  giả, ghi lại mọi gói client gửi để so thứ tự với Java. Tải, luồng, proxy, web đều thử ở đây trước.
  Không bao giờ dùng tài khoản giả với server thật, không bao giờ thử tải lên server thật.
- Đối chiếu với Java: cho client Java và bản Rust cùng nói chuyện với server kịch bản rồi so hai bản ghi
  (`nvhn/PLAN.md` mục 8).
- Proxy: thử bằng một SOCKS5 cục bộ; không có proxy thật thì nói rõ là chưa thử với proxy thật.

## 7. Những điều đã học từ NVHN (đọc trước khi gặp lại)

- **Server có thể khác bảng trong client.** Server từ chối một cổng mà bảng chặn của client cho đi; Java
  thử lại mãi. Chỗ nào server có quyền từ chối thì phải có đường lui và dòng log, kèm cờ trả về hành vi
  Java (`--no-reroute`).
- **Đăng nhập lại khi nhân vật đang chết** làm auto chuẩn bị của Java đứng im. Kiểm tra `hp <= 0` ở đầu
  mỗi auto.
- **Chuỗi của server có thể khác chuỗi trong client** (thiếu dấu, khác khoảng trắng). So khớp theo đoạn
  đặc trưng, ghi lại chuỗi thật thấy trong log.
- **Đừng kết luận "server không gửi" khi mới chỉ xem các gói luồng bot dùng.** Với NVHN, lần đầu tôi kết luận
  server không cho biết đang ở nhiệm vụ thứ mấy vì gói nhiệm vụ không có số. Sai: con số nằm ở bảng Thông tin
  nhân vật (cmd 93), thứ bot Java không bao giờ mở. Muốn biết server có một thông tin hay không thì lần từ chỗ
  client **hiển thị** nó: nhãn trong `mResources.java` → nơi vẽ trong `GameScr.java` → trường của `Char` →
  nơi gán trong `Controller.java` → hàm `Service` gửi yêu cầu. Người dùng chơi game nên hỏi họ thấy số đó ở màn hình nào.
- **Số lấy thêm từ server chỉ để hiển thị.** Luồng làm việc giữ nguyên như Java (nhận → làm → tới khi NPC báo hết);
  không rẽ nhánh theo con số, vì số có thể bị đặt lại hoặc lệch sau khi build lại. Gói gửi thêm so với Java phải
  có cờ tắt (`--no-view-info`) và được ghi trong PLAN là chỗ khác Java.
- **Im lặng là lỗi khó tìm nhất.** Mỗi vòng chờ có thể kéo dài phải in một dòng log định kỳ; có watchdog
  cho trường hợp không tiến triển.
- Mốc đổi ngày của server được suy ra là nửa đêm GMT+7, chưa được xác nhận. Đừng xây logic gửi gói tin
  dựa trên nó.
- Vận hành: `pkill -f <mẫu>` giết luôn shell đang chạy lệnh nếu dòng lệnh chứa mẫu; dừng tiến trình theo
  PID trong `run/nso-nvhn.pid`. Chỉ dừng tiến trình do chính mình khởi động.

## 8. Báo cáo khi xong

- Từng mốc: đạt hay chưa, kèm dòng log làm bằng chứng.
- Bảng RAM / số luồng / CPU so với Java (nói rõ số nào đo, số nào lấy từ `NATIVE.md`).
- Danh sách chỗ **cố ý khác Java** và lý do.
- Tách bạch **đã kiểm chứng trên server thật**, **chỉ kiểm chứng trên server kịch bản**, và **suy ra từ code**.
- Lệnh build, lệnh chạy, vị trí log.

## 9. Lệnh

```bash
curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh -s -- -y --profile minimal   # một lần
cd rust/nvhn && ~/.cargo/bin/cargo build --release && ~/.cargo/bin/cargo test --release
rust/nvhn/scripts/run-web-control.sh      # web điều khiển
rust/nvhn/scripts/run-once.sh --help      # mọi cờ dòng lệnh
```
