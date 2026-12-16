# Uplevel1to35 — nhiệm vụ chính tuyến level 1 → 35 liền một mạch

Ghép `uplevel/` (As20, nhiệm vụ 0 → 17, lv 1 → ~25) và `uplevel35/` (As35, nhiệm vụ 18 → 23,
lv 25 → 35) thành một runtime: tài khoản chạy hết As20 rồi tự sang As35, không phải chuyển CSV sang
runtime khác.

**Không chứa logic nhiệm vụ.** Logic vẫn nằm ở `uplevel/` và `uplevel35/`; build đọc trực tiếp hai
folder đó, nên sửa nhiệm vụ ở folder gốc thì build lại `uplevel1to35` là có. Folder này chỉ có:

```
uplevel1to35/
  src/Uplevel1to35.java     chọn giai đoạn theo ctaskId (as20 / as35 / done)
  transforms/apply.py       vá AccountAutoManager, Controller, As35 (tìm needle, sai là dừng build)
  scripts/                  build / build-workers / start / stop / status / logs (.sh + .cmd Windows)
```

## Chạy

```bash
# account-1to35.csv ở repo root, 2 cột: username,password
./uplevel1to35/scripts/build-workers.sh --luong 4 --phai tieu   # bắt buộc cả --luong và --phai
./uplevel1to35/scripts/start-workers.sh                 # chạy tất cả với phái đã lưu lúc build
./uplevel1to35/scripts/start-workers.sh --mode 1        # hoặc ép phái: 1 Kiếm, 2 Tiêu, 3 Kunai, 4 Cung, 5 Đao, 6 Quạt
./uplevel1to35/scripts/start-workers.sh 2 --debug       # chỉ worker-02, bật log DEBUG của As35
./uplevel1to35/scripts/status-workers.sh                # PID, RAM, dòng STATE cuối ([as20] / [as35])
./uplevel1to35/scripts/logs-workers.sh 1 --grep         # chỉ dòng UPLEVEL*/AUTO của worker-01
./uplevel1to35/scripts/logs-workers.sh --errors         # java-errors.log
./uplevel1to35/scripts/stop-workers.sh                  # dừng tất cả
```

Windows: cùng tên file `.cmd`, cùng tham số (vd. `uplevel1to35\scripts\build-workers.cmd --luong 4 --phai tieu` rồi
`uplevel1to35\scripts\start-workers.cmd --mode 1`), xem `windows/README.md`.

- Phái (`--phai kiem|tieu|kunai|cung|dao|quat`, hoặc số 1..6) lưu ở `workers/phai`; `start-workers` dùng khi
  không có `--mode`/`--phai`/`UPLEVEL1TO35_MODE`. Build bắt buộc truyền `--luong N --phai X`, thiếu là báo Usage và không build.
- Log: `uplevel1to35/workers/worker-XX/stdout.log`, `java-errors.log` (start xóa log cũ;
  `UPLEVEL1TO35_LOG_APPEND=1` để giữ).
- Hết account → `workers/worker-XX/home/worker.done`; start bỏ qua worker này.
- Biến môi trường: `UPLEVEL1TO35_ACCOUNT_CSV` (mặc định `account-1to35.csv`), `UPLEVEL1TO35_SERVER`
  (mặc định `180.93.114.122:14444`), `UPLEVEL1TO35_MODE`, `UPLEVEL1TO35_TARGET`=35,
  `UPLEVEL1TO35_PROCESS_PER_CHARACTER`=true, `UPLEVEL1TO35_PROXY`/`_PROXY_FILE`, `UPLEVEL1TO35_SKIP_BUILD=1`
  (build-workers chỉ chia lại account), `UPLEVEL1TO35_KEEP_STAGING=1` (giữ `build/src` đã ghép để soi),
  `JAVA_XMX`=36m, `JAVA_OPTS`. Biến nhiệm vụ 12 của uplevel (`UPLEVEL_CRYSTAL_ID`, `UPLEVEL_UPGRADE_SAFE`...)
  và `-Dnso.uplevel35.*` của uplevel35 dùng y như ở folder gốc.
- Proxy: giống uplevel (`proxy-tk.txt`, chia đều theo khối worker cho P proxy + mạng máy, probe trước
  khi start, proxy lỗi → không start; `--no-proxy` để chạy IP máy; `NSO_PROXY_USE_LOCAL=0` để không
  chia worker cho mạng máy).
- Web monitor: `./uplevel_monitor/run.sh` có thêm nút lọc `uplevel1to35`.

## Luồng mỗi nhân vật

`AccountAutoManager.onGameReady` → `Uplevel1to35.phase(me)`:

| ctaskId | Level | Giai đoạn |
|---|---|---|
| `< 18` | bất kỳ | **as20**: `As20(mode)` như `uplevel/` (quà tân thủ, NV12 đập đồ, NV17 hộ tống Jaian...) |
| `18..23` | `< 35`, hoặc đang NV23 | **as35**: `As35` như `uplevel35/` |
| còn lại | | **done**: bỏ qua nhân vật, log `UPLEVEL1TO35 GAME READY ... phase=done` |

Giftcode (khác `uplevel/` gốc): As20 nhập `tanthu` từ nhiệm vụ 0 (gốc chờ `ctaskId >= 6`;
`-Dnso.uplevel1to35.gift.minTask=6` để quay lại). Nhận thư xong thì `Uplevel1to35GiftSell` bán ngay đồ có
id trong `delllllllllll.txt` (trừ 215/229/829/742/383/242/523 mà luồng gift cần), rồi cất 383/242/523 vào rương
luôn ở NPC 5 tại map đang đứng (Làng Tone có sẵn, không có mới về trường); mua/dùng túi vải + pet vẫn chờ NV9. Log: `UPLEVEL1TO35 GIFT SELL ...`, `UPLEVEL GIFT BOX ...`.

Chuyển giai đoạn: As20 trả xong NV17 (server chuyển `ctaskId` 18) → `onAs20Finished` ghi
`home/uplevel-progress.properties` với **đúng nhân vật hiện tại** rồi thoát mã 3 → `worker-loop.sh` chạy
JVM mới → đăng nhập lại chính nhân vật đó → `phase=as35` → As35. Đổi JVM để static của As20
(giftcode, shop, rương, skill...) không dính sang As35. Log: `UPLEVEL1TO35 PHASE as20 -> as35`,
`UPLEVEL1TO35 RELAUNCH ...`, `===== NEXT PROCESS #n =====`. Nếu tắt
`UPLEVEL1TO35_PROCESS_PER_CHARACTER` thì chuyển As35 ngay trong JVM hiện tại.

As35 xong (đủ lv35 và đã trả NV23, hoặc gặp nhiệm vụ chưa có logic) → nhân vật/tài khoản tiếp theo.
Đăng nhập lại giữa chừng (mất kết nối, As35 kẹt đường) cũng đi qua `phase()` nên luôn vào đúng giai đoạn.

## Build ghép những gì

`scripts/build.sh` ghép trong thư mục tạm, không sửa folder nào khác:

1. `src/` + `optimized-runtime/src` + `optimized-runtime/overrides`
2. `uplevel/scripts/apply-transforms.sh`: `uplevel/overrides/*` + toàn bộ vá As20/As10/Controller/...
   (cũng chính là bước mà `uplevel/scripts/build.sh` dùng)
3. `uplevel35/src/**` và `uplevel1to35/src/**` (class mới; trùng tên file có sẵn → lỗi build)
4. `transforms/apply.py`
5. `javac`, map, `account.csv`

Patch trong `uplevel35/patches/` **không** dùng ở đây: 001/004 nhắm `src/AccountAutoManager.java` nhưng
uplevel thay cả file đó (004 = chế độ JVM riêng, uplevel đã có); 002 (log lời NPC) và nửa sau của 003
(NPE khi thiếu RMS skill) được viết lại trong `transforms/apply.py`; nửa đầu 003 (lưu cả 2 khóa RMS
skill) uplevel đã làm. Sửa patch ở `uplevel35/` mà liên quan tới 4 chỗ đó thì sửa cả `apply.py`.

Hai bản logic buff (Nấm linh chi / Mũ Noel / thức ăn) vẫn để riêng: As20 dùng bản trong `As20`,
As35 dùng `Uplevel35Support`. As35 nhận ra buff còn hiệu lực (nấm 5 giờ, mũ đang đội) nên không mua lại.

**Dọn hành trang** (`uplevel35/src/UplevelBagSell.java`, chung cho uplevel1to35 / 35to49 / 49to6x): mỗi lần vào game
và mỗi lần đổi bậc thức ăn (`foodLevelFor`: lv/10*10, tối đa 50) bán món có id trong `delllllllllll.txt` + thức
ăn (type 18) level thấp hơn bậc đang dùng (lv4x bán 1/10/20/30, lên lv50 bán thêm 40). Không bán 215/229/829/742/383/242/523
và món loại 27 (sách võ công...) có level cao hơn nhân vật. As35 chạy sau bước học sách; As20 chạy trước bước giftcode.
Log `UPLEVEL SELL`.

## Phái Tiêu, nhặt đồ, tự uống bình (chung mọi runtime uplevel)

- **Nhập học (NV9)**: NPC trường → Nhập học → server trả menu động "Ninja Kiếm | Ninja Phi Tiêu"; Controller
  (`uplevel/scripts/apply-transforms.sh`) tự chọn đúng phái theo `nso.as20.mode` (trước đây luôn chọn Kiếm). Chưa có
  vũ khí sau 15s thì tick sau làm lại; vào lớp rồi mà còn sách lv10 / vũ khí phái trong túi thì dùng trước khi đi map 28.
  Dò lỗi: `JAVA_OPTS=-Dnso.trace.menu=true` in mọi gói menu gửi đi (`TRACE MENU`) và lúc đổi phái (`TRACE CLASS`).
- **Sách võ công**: không bán sách của phái mình chưa học (trước đây `delllllllllll.txt` bán luôn sách lv10 → NV9 kẹt).
- **Pet giftcode**: dùng Pet Yêu Tinh id 829, server nào không có thì 742 (dùng id nào có trong hành trang).
- **Skill Ninja phi tiêu** (`uplevel/overrides/UplevelSkillPlan.java`): cộng theo thứ tự lv50 Choukou shuriken →
  lv30 Bikoushuriken → lv10 Otama (3 skill đánh quái, max 12) → lv15 Itotama (6) → lv60 Totogai (15) → lv25
  Taiyoutama (6) → lv35 Hoshitama (6). Điểm thứ n của skill cần level = level học + n − 1, nên skill đánh chỉ nhận
  ~1 điểm/level; điểm dư (bị chặn level) sang skill kế tiếp. Đánh quái: Bikoushuriken nếu đã học, không thì Otama
  (từ lv53 skill lv50 của uplevel49to6x). Không cộng Kasoushuriken/Hinotama/Hijoukai.
- **Tiềm năng**: Ninja phi tiêu cộng hết vào Chakra (lớp khác giữ 7 Sức mạnh : 2 Thể lực : 1 Chakra) — `src/Code.java`.
- **Tự uống bình**: từ lv30 HP < 50%, MP < 20%; dưới lv30 giữ như cũ.
- **Nhặt đồ** (`uplevel35/src/Uplevel6xGear.java`, trước ở uplevel35to49): lúc đánh quái nhặt đồ 0x..5x hợp level
  (đúng giới tính, vũ khí đúng phái, cao level hơn món đang mặc / ô trống), mặc vào rồi bán món cũ (đồ đã nâng cấp
  thì giữ). Nhiệm vụ ≤ 13 không thay vũ khí / giày / bùa (nhiệm vụ 12/13 cần). Log `UPLEVEL GEAR`.
