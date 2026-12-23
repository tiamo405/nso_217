# Uplevel 1 → 35 bằng Rust

Làm nhiệm vụ chính 0 → 23 và lên level 35 cho nhiều tài khoản trong **một tiến trình, một luồng hệ điều hành**.
Hành vi theo bản Java `uplevel1to35/`; đối chiếu và những chỗ cố ý khác: [PLAN.md](PLAN.md).

```text
rust/uplevel/
├── core/      phần chung của mọi bản uplevel (mạng, map, đánh, đồ, web, log…)
├── 1to35/     bản này: src/, web/, scripts/
└── run/1to35/ log và trạng thái (không commit)
```

Không dùng chung gì với `rust/nvhn`: tiến trình, cổng web, thư mục chạy đều riêng, chạy song song được
(miễn là **không cùng tài khoản**).

## Chạy nhanh

```bash
rust/uplevel/1to35/scripts/build.sh             # build (cần Rust; cài bằng rustup, không cần sudo)
rust/uplevel/1to35/scripts/run-web-control.sh   # web điều khiển: http://127.0.0.1:8091
```

Trên web: **Cấu hình** → chọn phái, số luồng, proxy → **Lưu cấu hình** → **▶ Chạy tiếp**.

Không cần web:

```bash
rust/uplevel/1to35/scripts/run-once.sh --phai quat --workers 10
rust/uplevel/1to35/scripts/run-once.sh --only ten_tai_khoan --no-gift --no-sell   # thử một tài khoản
```

Trước khi chạy: tắt mọi client khác (Java, native, Rust) đang giữ cùng tài khoản.

## File tài khoản: `account-1to35.csv` ở gốc repo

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
Tools; cách cài y như [rust/nvhn/README.md](../../nvhn/README.md#chạy-trên-windows). Giữ cửa sổ mở, đóng là dừng.

## Tắt các thao tác không hoàn tác được

| Cờ (và ô trên web) | Tắt gì | Hệ quả |
|---|---|---|
| `--no-gift` | Giftcode `tanthu`, thư, rương quà, túi, thú | Nhiệm vụ 12 phải đi farm |
| `--no-sell` | Mọi lần bán | Túi có thể đầy |
| `--no-buy` | Thức ăn, bình, nấm x2 exp (10 lượng), mũ Noel, túi, đồ nhiệm vụ 12 | Dừng ở nhiệm vụ 3 (bắt buộc mua) |
| `--no-upgrade` | Nâng cấp đồ | Dừng ở nhiệm vụ 12 (bắt buộc nâng) |

Nhân vật bị dừng kiểu này được bỏ qua kèm dòng `RUST DỪNG nhân vật …`.

## Log

`rust/uplevel/run/1to35/`: `<username>/stdout.log` (cùng câu chữ với worker Java; dòng chỉ bản Rust có bắt đầu bằng
`RUST`), `<username>/worker.done` (đã xong), `controller.log`, `web-config.txt` (cấu hình web, được ưu tiên hơn cờ
dòng lệnh ở lần mở sau).

## Thử không cần server thật

```bash
rust/uplevel/target/release/nso-uplevel1to35 --fake-server 14499
```

```bash
NSO_SERVER=127.0.0.1:14499 rust/uplevel/target/release/nso-uplevel1to35 web --run-dir /tmp/thu --accounts /tmp/thu.csv
```

Tên tài khoản giả chọn điểm bắt đầu: `t00` từ đầu, `t12` từ nhiệm vụ 12, `t12f` là nhiệm vụ 12 theo lối farm.
