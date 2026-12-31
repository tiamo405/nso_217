# Uplevel bằng Rust: 1 → 35 → 49 → 6x

Làm nhiệm vụ chính và lên level cho nhiều tài khoản trong **một tiến trình, một luồng hệ điều hành, một web**.
Đường đi chia thành chặng; mỗi tài khoản chạy những chặng được tích, chặng này xong thì sang ngay chặng sau.

| Chặng | Nhiệm vụ | Theo bản Java | Đối chiếu, chỗ cố ý khác |
|---|---|---|---|
| `1to35` | 0 → 23 | `uplevel1to35/` | [1to35/PLAN.md](1to35/PLAN.md) |
| `35to49` | 24 → 32 | `uplevel35to49/` | [35to49/PLAN.md](35to49/PLAN.md) |
| `49to6x` | sau 32, chỉ đánh quái lên level | `uplevel49to6x/` | [49to6x/PLAN.md](49to6x/PLAN.md) |

```text
rust/uplevel/
├── core/      phần chung (mạng, map, đánh, đồ, web, log…)
├── 1to35/     chặng 1 → 35 (thư viện)
├── 35to49/    chặng 35 → 49 (thư viện)
├── 49to6x/    chặng 49 → 6x (thư viện)
├── app/       chương trình nso-uplevel: nối các chặng, trang web, server kịch bản
├── scripts/   build, chạy, dừng, xem trạng thái
└── run/uplevel/  log và trạng thái (không commit)
```

Không dùng chung gì với `rust/nvhn`: tiến trình, cổng web, thư mục chạy đều riêng, chạy song song được
(miễn là **không cùng tài khoản**).

## Chạy nhanh

```bash
rust/uplevel/scripts/build.sh             # build (cần Rust; cài bằng rustup, không cần sudo)
rust/uplevel/scripts/run-web-control.sh   # web điều khiển: http://127.0.0.1:8091
```

Trên web: **Cấu hình** → tích chặng chung, chọn phái, số luồng, proxy → **Lưu cấu hình** → **▶ Chạy tiếp**.

## Chọn chặng

- **Chung**: ô tích trong phần Cấu hình (hoặc `--legs 1to35,35to49,49to6x`). Mặc định chỉ `1 → 35`.
- **Riêng từng tài khoản**: tích ngay ở cột **Chặng**. Chọn nhiều dòng thì đổi một lượt bằng nút **Áp dụng**; **Theo chung**
  bỏ lựa chọn riêng. Lưu ở `run/uplevel/legs.txt`.
- Đổi lúc đang chạy có tác dụng ngay: tích thêm `35 → 49` thì nhân vật làm tiếp luôn, không đăng nhập lại.
- Tài khoản đã xong `1 → 35` mà tích thêm `35 → 49` thì trở lại "chưa chạy"; bấm **Chạy tiếp**.
- Chỉ tích `35 → 49`: nhân vật chưa tới nhiệm vụ 18 bị bỏ qua (như bản Java), từ 18 trở lên thì làm tiếp tới 32.
- `49 → 6x` **không có điểm dừng**: tài khoản có tích chặng này giữ luồng của nó mãi, tài khoản xếp sau trong cùng luồng không
  tới lượt, nhân vật thứ hai cũng vậy. Đặt số luồng bằng số tài khoản, hoặc bỏ tích khi đủ level. Chỉ tích riêng chặng này thì
  nhân vật chưa xong nhiệm vụ 32 bị để lại.
- Nhiệm vụ 30 cần 10 NVHN và 1 Tà Thú. Hết lượt trong ngày thì nhân vật để lại, tài khoản hiện "Đã dừng" chứ không phải
  "Xong"; hôm sau bấm **Chạy tiếp**.

Không cần web:

```bash
rust/uplevel/scripts/run-once.sh --legs 1to35,35to49,49to6x --phai quat --workers 10
rust/uplevel/scripts/run-once.sh --only ten_tai_khoan --no-gift --no-sell   # thử một tài khoản
```

Trước khi chạy: tắt mọi client khác (Java, native, Rust) đang giữ cùng tài khoản.

## File tài khoản: `account-uplevel.csv` ở gốc repo

Tự tạo file này rồi chép tài khoản vào (git bỏ qua mọi `*.csv`), hoặc nạp file trên web. Các file `account-1to35.csv`,
`account-35to49.csv` của bản Java không được đọc.

```csv
username,password,phai
acc1,matkhau1
acc2,matkhau2,quat
```

Cột thứ 3 không bắt buộc: `kiem`, `tieu`, `kunai`, `cung`, `dao`, `quat`. Có thì tài khoản đó theo cột này,
không có thì theo phái chung (web hoặc `--phai`, mặc định kiếm). Nhân vật đã vào lớp thì giữ nguyên phái.
**Vào lớp là không đổi lại được**, nên xem kỹ trước khi chạy. Gõ sai tên phái thì phần đó bị coi là mật khẩu
(đăng nhập sẽ hỏng) và Nhật ký điều khiển có dòng `RUST CSV: …`.

## Script

Mỗi script có bản `.sh` và bản `.cmd` cho Windows.

| Script | Việc |
|---|---|
| `build` | `cargo build --release` |
| `run-web-control [--daemon] [tùy chọn]` | Mở web điều khiển. `--daemon` (chỉ Linux) chạy nền |
| `stop-web-control` | Dừng tiến trình, mọi tài khoản bị ngắt |
| `status [--json]` | Tóm tắt trạng thái lấy từ web đang chạy |
| `run-once [tùy chọn]` | Chạy một lượt không có web; `--help` in mọi tùy chọn |

Biến môi trường (hoặc `.env` ở gốc repo): `NSO_UPLEVEL_WEB_HOST` (`127.0.0.1`), `NSO_UPLEVEL_WEB_PORT` (`8091`),
`NSO_UPLEVEL_RUN_DIR`, `NSO_SERVER`, `PROXY_TK_FILE`. Web **không có mật khẩu**: đừng mở thẳng ra Internet.

**Windows**: nhấp đúp file `.cmd` hoặc gõ trong CMD. Cần Git for Windows, Rust bản `msvc` và Visual Studio Build
Tools; cách cài y như [rust/nvhn/README.md](../nvhn/README.md#chạy-trên-windows). Giữ cửa sổ mở, đóng là dừng.

## Tắt các thao tác không hoàn tác được

| Cờ (và ô trên web) | Tắt gì | Hệ quả |
|---|---|---|
| `--no-gift` | Giftcode `tanthu`, thư, rương quà, túi, thú | Nhiệm vụ 12 phải đi farm |
| `--no-sell` | Mọi lần bán (kể cả đồ rác 5 yên cấp 30+ đang nằm trong túi, không hơn đồ đang mặc) | Túi có thể đầy |
| `--no-buy` | Mọi thứ mua: thức ăn, bình, nấm x2 exp (10 lượng), mũ Noel, tuần lộc, túi, đồ nhiệm vụ 12 | Dừng ở nhiệm vụ 3 (bắt buộc mua) |
| `--no-upgrade` | Nâng cấp đồ | Dừng ở nhiệm vụ 12 (bắt buộc nâng) |
| `--no-hat` | Mua mũ Noel (có sẵn vẫn đội) | |
| `--no-token` | Dùng Lệnh bài hoàn thành (663) ở nhiệm vụ 29 | Đi săn 10 Dù ma tinh anh |

Nhân vật bị dừng kiểu này được bỏ qua kèm dòng `RUST DỪNG nhân vật …`.

## Tuần lộc, mũ Noel, lãnh dược, bơm HP/MP, điểm danh

Cùng cách làm với `rust/nvhn`; ô tích nằm trong **Cấu hình**, áp dụng từ lần Chạy kế tiếp.

| Cờ | Mặc định | Việc |
|---|---|---|
| `--no-hat` để tắt | bật | Mũ Noel 351/352 ở Goosho. **Chỉ từ level 21** |
| `--reindeer` | tắt | Tuần lộc 742 ở Goosho, 1000 lượng, hạn 1 tháng. **Chỉ từ level 21**; thiếu lượng thì bỏ qua |
| `--lanh` | tắt | Lãnh dược 1080 ở Goosho, 50 lượng, hiệu lực 6 tiếng: từ 18h đến 6h, chưa có hiệu ứng thì mua và dùng (tối đa 2 lần mỗi đêm). **Chỉ từ level 21**. Dùng 3 lần liền không thấy hiệu ứng thì thôi |
| `--checkin` | tắt | Điểm danh mỗi nhân vật một lần một ngày, **mọi level**. Chạy qua nửa đêm thì điểm danh ngày mới |
| `--auto-hp N --hp-item 15/16` | như Java: dưới 50%, bình lv30 | Uống khi HP dưới N %, dùng loại bình đã chọn |
| `--auto-mp N --mp-item 20/21` | như Java: dưới 20%, bình lv30 | Như trên cho MP |
| `--pot-stock N` | 50 | Bơm theo cài đặt riêng: còn dưới 10 bình thì mua bù tới N khi đang ở trường hoặc làng |

Cài đặt bơm có tác dụng từ level 30; dưới level 50 luôn dùng bình lv30. Mũ và tuần lộc có sẵn trong túi hoặc rương thì
đeo luôn dù đang tắt mua. Log: `NOEL`, `TUAN LOC`, `HPPOT`, `RUST LANH DUOC`, `RUST ĐIỂM DANH`.

Phi tiêu không dùng và không cộng điểm vào Hoshitama (ẩn thân).

## Map farm chặng 49 → 6x

Trong **Cấu hình** có mục "Chặng 49 → 6x: map và nhặt đồ theo level": mỗi level từ 49 đến 69 và ô `≥70` một ô, ghi số map
(`24`: đánh mọi quái) hoặc `map:quái,quái` (`68:48,49`: chỉ đánh các loại đó, giữ con đang đánh, không thì loại
đang có con sống). Lưu trong `web-config.txt` (khóa `m49`..`m70`), áp dụng từ lần Chạy kế tiếp. Mặc định:

| lv | map | quái |
|---|---|---|
| 49-50 | 68 Núi Anzen | 48, 49 |
| 51-52 | 41 Khu đá đỏ Akai | 51, 52 |
| 53-55 | 42 Khu đá đỏ Aiko | 53, 55 |
| 56-57 | 62 Hang Chi | 56, 57 |
| 58-61 | 44 Đỉnh Okama | 58, 59 (map 18 cần nhiệm vụ 38) |
| 62-≥70 | 24 Đỉnh Ichidai | 62, 65 |

Ô tích cạnh map: nhặt đồ ở level đó (trang bị, đá cấp 5-6, bình, sách sự kiện). Bỏ tích thì chỉ nhặt yên; đồ có sẵn
trong túi vẫn mặc và bán như thường. Khóa `p49`..`p70`, mặc định bật hết, áp dụng từ lần Chạy kế tiếp.

## Log

`rust/uplevel/run/uplevel/`: `<username>/stdout.log` (cùng câu chữ với worker Java; dòng chỉ bản Rust có bắt đầu bằng
`RUST`), `<username>/worker.done` (đã xong), `controller.log`, `web-config.txt` (cấu hình web, được ưu tiên hơn cờ
dòng lệnh ở lần mở sau).

## Thử không cần server thật

```bash
rust/uplevel/target/release/nso-uplevel --fake-server 14499
```

```bash
NSO_SERVER=127.0.0.1:14499 rust/uplevel/target/release/nso-uplevel web --run-dir /tmp/thu --accounts /tmp/thu.csv
```

Tên tài khoản giả chọn điểm bắt đầu: `t00` từ đầu, `t12` từ nhiệm vụ 12, `t12f` là nhiệm vụ 12 theo lối farm,
`t24` từ nhiệm vụ 24, `t33` đã xong nhiệm vụ 32, `t30d` là nhiệm vụ 30 khi hết lượt NVHN, `t26r` là
nhiệm vụ 26 mà Tinh thể băng mọc lại sau 2 giây.
