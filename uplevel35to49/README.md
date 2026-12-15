# Uplevel35to49 — nhiệm vụ chính tuyến level 35 → 49

Runtime riêng, cùng kiến trúc `uplevel1to35/`: **động cơ là As35 của `uplevel35/`** (buff Nấm linh chi /
Mũ Noel / thức ăn theo level, học sách, nhận / trả nhiệm vụ theo bảng server, đi map, đổi khu, hồi sinh,
đăng nhập lại khi kẹt đường). Module chỉ thêm các lớp nhiệm vụ ctaskId 24..32 và hook lúc build.
**Không sửa `src/`, `optimized-runtime/`, `uplevel/`, `uplevel35/`, `uplevel1to35/`** — build ghép trong thư mục tạm.

```
uplevel35to49/
  src/Uplevel35to49.java     điều phối: chọn giai đoạn theo ctaskId, đăng ký nhiệm vụ, hook server text
  src/Uplevel49Session.java  mượn AutoNvhn (NVHN) / TaThu (Tà Thú) của client cho nhiệm vụ 30, trả quyền về As35
  src/Uplevel49Farm.java     một bước "đánh quái X ở map Y (+ nhặt Z)": tiến độ = task.count của server
  src/Uplevel49ZoneHop.java  đổi khu khi tiến độ đứng yên / khu đông (cooldown, giới hạn/giờ, pseudo-random)
  src/Uplevel49Kit.java      helper: đếm túi, quái/đồ trên đất, Picker nhặt đồ xa, map tăng cấp theo nhiệm vụ
  src/Uplevel49State.java    home/uplevel49-state/<acc>__<nv>.properties (thứ server không lưu)
  src/tasks/Task*.java       9 nhiệm vụ 24..32 (mỗi nhiệm vụ một file, kế thừa Uplevel35Task)
  transforms/apply.py        hook AccountAutoManager / Controller / As35 / Uplevel35 / AutoNvhn / TaThu
  scripts/                   build / build-workers / start / stop / status / logs (.sh + .cmd Windows)
```

## Chạy

```bash
# account-35to49.csv ở repo root, 2 cột: username,password (hoặc account,password)
./uplevel35to49/scripts/build-workers.sh 1          # build + chia worker (round-robin)
./uplevel35to49/scripts/start-workers.sh            # chạy tất cả (proxy-tk.txt nếu có)
./uplevel35to49/scripts/start-workers.sh --no-proxy 1
./uplevel35to49/scripts/status-workers.sh           # PID, RAM, dòng UPLEVEL35 STATE cuối
./uplevel35to49/scripts/logs-workers.sh 1 --grep    # chỉ dòng UPLEVEL*/AUTO
./uplevel35to49/scripts/stop-workers.sh
./uplevel_monitor/run.sh                            # web xem log/trạng thái, nút lọc "uplevel35to49"
```

Windows: cùng tên `.cmd` (`uplevel35to49\scripts\build-workers.cmd 1` ...), qua `windows/nso_win.py`.
Log: `workers/worker-XX/stdout.log` (prefix `UPLEVEL49` cho module này, `UPLEVEL35` cho As35).
Biến môi trường: `UPLEVEL35TO49_ACCOUNT_CSV`, `_SERVER`, `_PROXY`/`_PROXY_FILE`, `_SKIP_BUILD`,
`_KEEP_STAGING`, `_PROCESS_PER_CHARACTER` (mặc định true), `JAVA_OPTS` (thêm `-D` bên dưới).

## Luồng mỗi nhân vật

`AccountAutoManager.onGameReady` → `Uplevel35to49.phase(me)`:

| ctaskId | Giai đoạn |
|---|---|
| `< 18` | bỏ qua (chạy `uplevel1to35` trước) |
| `18..32` | **As35**: 18..23 dùng lớp cũ của uplevel35, 24..32 dùng lớp của module này |
| `> 32` | xong lộ trình (33 = Guriin, làng Sanzu — ngoài phạm vi) |

Mỗi tick As35: hồi sinh nếu chết → Nấm linh chi → Mũ Noel → thức ăn đúng level (30 cho lv30-39, 40 cho
lv40-49) → sách võ công → chọn skill → nhiệm vụ: `taskMaint == null` thì gặp NPC giao (bảng server),
bước cuối thì về NPC trả, bước giữa thì `Task*.tick()`. Bước 0 "Trình độ đạt cấp N" luôn là
`As35.levelUp` (đánh thường + tinh anh + thủ lĩnh ở map tăng cấp của nhiệm vụ đó, ưu tiên TA/TL).

Không nhận lại nhiệm vụ đang làm, không làm lại bước đã xong, không tự chuyển bước: **mọi điều kiện đọc từ
server** (`ctaskId`, `taskMaint.index`, `taskMaint.count`). Restart / mất kết nối / đổi JVM → đăng nhập lại
→ tiếp tục đúng bước và số lượng (đã chạy thật: dừng ở 46/500, chạy lại tiếp từ 49/500).

## Đồ 3x/4x (`uplevel35/src/Uplevel6xGear.java`, dùng chung mọi runtime uplevel; log `UPLEVEL GEAR`)

Mỗi tick nhiệm vụ 24..32 (`Uplevel49Task.tick`, kể cả lúc levelUp): món đã vào túi xử lý trước, rồi đi nhặt
đồ 3x/4x hợp level rơi trong bán kính 400 (hành trang còn chỗ). Món vào túi: hỏi giá → 5 yên (không chỉ số) thì bán,
khác thì mặc; mặc xong **bán món cũ vừa tháo** nếu là đồ chuẩn id 94..193 và chưa nâng cấp (`upgrade == 0`; đồ khóa vẫn bán
được tại chỗ, đồ +N thì server không mua → giữ trong túi) (không đụng đồ sự kiện/thời trang).
Chỉ nhặt khi `level <= clevel`, đúng giới tính (nam 1 / nữ 0; bùa, bội, nhẫn, dây chuyền, vũ khí = cả hai),
vũ khí đúng phái, ô đang trống hoặc đang mặc món level thấp hơn (lv36 nhẫn 36, lên 46 nhặt nhẫn 46 đè lên).

| ô | 3x nam / nữ | 4x nam / nữ |
|---|---|---|
| 1 vũ khí (lv30/40) | kiếm 96/97, tiêu 116/117, dao 101/102, cung 111/112, đao 106/107, quạt 121/122 | |
| 8 giày (31/41) | 128 / 129 | 130 / 131 |
| 9 bùa (32/42) | 176 | 177 |
| 6 quần (33/43) | 138 / 139 | 140 / 141 |
| 7 ngọc bội (34/44) | 181 | 182 |
| 4 găng (35/45) | 148 / 149 | 150 / 151 |
| 5 nhẫn (36/46) | 186 | 187 |
| 2 áo (37/47) | 158 / 159 | 160 / 161 |
| 3 dây chuyền (38/48) | 191 | 192 |
| 0 nón (39/49) | 168 / 169 | 170 / 171 |

## Bảng nhiệm vụ (ctaskId từ dữ liệu server)

ctaskId lấy từ `GameScr.tasks/mapTasks` mà server gửi (RMS `vjdata.rs`), không suy từ số thứ tự trên web.
Task ID cuối của module cũ: **23** (`TaskMatsurugi35`, uplevel35). Module mới: **24..32**.

| ctaskId | Lớp | NPC | Bước | Map tăng cấp |
|---|---|---|---|---|
| 24 | `TaskMatsurugiTreasure35` | Matsurugi 23 @ Oshin 48 | 0 lv35 · 1 "Tìm bảo vật." dùng Địa đồ 233/234/235 đúng chỗ · 2 báo cáo | 52 |
| 25 | `TaskKirin37` | Kirin 19 @ Kojin 10 | 0 lv37 · 1 500 Rết tinh (#37, map 13) · 2 500 Dơi vàng (#38, map 52) | 52 |
| 26 | `TaskKirin38` | Kirin | 0 lv38 · 1 100 Tinh thể băng (item 236) map 64 | 64 |
| 27 | `TaskKirin39` | Kirin | 0 lv39 · 1 100 Xác dơi lửa: Dơi lửa (#41) map 14, phải có Tinh thể băng 236/237 trong túi | 64 |
| 28 | `TaskSoba41` | Soba 20 @ Chakumi 38 | 0 lv41 · 1 500 Ốc ma (#42, map 14) · 2 500 Chuột chũi (#43, map 15) | 15 |
| 29 | `TaskSoba43` | Soba | 0 lv43 · 1 10 Dù ma tinh anh (#44 levelBoss=1, map 15); Lệnh bài 663 nếu có | 15 (map 41 cần lv45+) |
| 30 | `TaskSoba45` | Soba | 0 lv45 · NVHN ×10 (AutoNvhn) · Tà Thú ×1 (TaThu) | 15 |
| 31 | `TaskSoba47` | Soba | 0 lv47 · 1 200 Giỏ Cá hổ (item 264) từ Cá hổ #47 map 16 · 2 200 Giỏ Rắn tía (265) từ Rắn tía #48 map 68 | 41 |
| 32 | `TaskSoba49` | Soba | 0 lv49 · 1 "Tìm lại vật phẩm": câu ở thác (180,360) map 38 bằng Cần câu 266, trượt thì xin lại Soba | 41 |

Map tăng cấp đổi bằng `-Dnso.uplevel49.levelmap.<ctaskId>=<map>`.

### Cơ chế chung

- **Đánh / nhặt**: `As35.grind` (MOB_GRIND = thường + tinh anh + thủ lĩnh, `Char.fieldFC` ưu tiên TA/TL
  cùng template) + `Auto.fieldAC` nhặt; món Auto bỏ sót (xa / nhặt hụt) thì `Picker` tự đi nhặt. Hành trang
  đầy: chỉ cảnh báo, **không bao giờ vứt đồ**. Vật phẩm nhiệm vụ 236-239, 264, 265 xếp chồng nên chỉ cần 1 ô.
- **Đổi khu** (`Uplevel49ZoneHop`, dùng `Auto.fieldAB(int)` có sẵn — đi tới NPC 13, chọn khu kế / ít người):
  tiến độ đứng yên 3 phút (S43: 6 phút, hoặc không thấy tinh anh 4 phút), hoặc ≥6 người khác trong khu
  liên tục 1 phút. Cooldown 90s, tối đa 12 lần/giờ, timeout 30s; khu bắt đầu dò lệch theo hash tên nhân
  vật để nhiều bot không dồn một khu. `-Dnso.uplevel49.hop.cooldownMs/maxPerHour/crowd/crowdMs`.
- **Tinh anh**: cùng template quái, phân biệt bằng `Mob.levelBoss` (0 thường, 1 TA = maxHp 10× template,
  2 TL = 100×, 3 boss) — `Auto.fieldAA(Mob)` và mask của `Auto.fieldAB(mob, mask)`.
- **Log chênh lệch túi mỗi khi server đổi bước** (`UPLEVEL49 STEP a:b -> c:d túi: ...`) để xác minh vật
  phẩm server đưa / thu.
- **Lời server** (NPC, `-24` chữ vàng, `-25`, `-26` hộp thoại) chuyển cho nhiệm vụ đang chạy (`ServerTextListener`).

### Nhiệm vụ 30 (NVHN + Tà Thú)

`Uplevel49Session` đẩy `Code.fieldAD` (AutoNvhn của optimized-runtime) hoặc `Code.fieldAE` (TaThu) lên ngăn
xếp Auto; hook đầu `fieldAA()` của chúng trả quyền về As35 ngay khi server đổi bước / hết TaskOrder / quá
thời gian (NVHN 4 giờ, Tà Thú 45 phút). `onDailyTasksFinished/onDailyLimitReached` của runtime này không
lật hình / đi hang. Hết lượt NVHN hoặc Tà Thú hôm nay → ghi ngày vào `uplevel49-state`, dừng nhân vật
(server giữ tiến độ, chạy lại ngày sau). Bước nào là NVHN / Tà Thú đọc từ tên bước server gửi.
Tà Thú không giới hạn số phiên: hết 45 phút thì về tiếp tế rồi chạy phiên mới tới khi đủ 1/1.

## Xác minh dữ liệu

Nguồn: RMS server gửi về (`home/.nso-headless-rms/vjdata.rs` bảng nhiệm vụ, `vjmap.rs` tên map/NPC/quái,
`vjitem.rs` vật phẩm) — `tests/test_uplevel35to49.py` giải mã và đối chiếu với hằng số trong code; source
client (`Auto.java`, `Mob.java`, `TileMap.java`); và log chạy thật.

| Mục | Kết quả |
|---|---|
| ctaskId 24..32, NPC 23/19/20, map làng 48/10/38, map từng bước | ✅ bảng server |
| Quái 37 Rết tinh, 38 Dơi vàng, 41 Dơi lửa, 42 Ốc ma, 43 Chuột chũi, 44 Dù ma, 47 Cá hổ, 48 Rắn tía | ✅ RMS |
| Item 233-235 Địa đồ (type 24), 236/237 Tinh thể băng, 238/239 Xác dơi lửa, 264/265 Giỏ, 266 Cần câu, 267 Guốc gỗ, 663 Lệnh bài hoàn thành | ✅ RMS |
| Tên bước nhiệm vụ 24..27 | ✅ live: "NV truy tìm bảo vật" (Tìm bảo vật.), "NV Rèn luyện" (Tiêu diệt Rết tinh 500, Dơi vàng 500), "NV Thu thập tinh thể băng" (Nhặt tinh thể băng 100), "NV thu thập xác Dơi lửa" (Nhặt xác dơi lửa 100) |
| Nhiệm vụ 25 (500 Rết tinh map 13 + 500 Dơi vàng map 52) | ✅ live: hoàn thành, trả Kirin |
| Nhiệm vụ 26, 27 | ✅ live: hoàn thành, trả Kirin (Kirin thu 100 viên 236, rồi 100 viên 239) |
| Nhiệm vụ 28 tên bước | ✅ live: "NV kiên trì diệt ác" — "Tiêu diệt Ốc ma(500)", "Tiêu diệt **Chuột hoang**(500)" (server gọi Chuột hoang, dữ liệu quái client gọi mob 43 là "Chuột chũi"; bot nhận diện theo mob ID 43) |
| Bình HP | ✅ live: As35 không mua bình ngoài nhiệm vụ 23; nhân vật hết bình sau nhiệm vụ 25, chết ~1 lần/phút ở map 14 → `Uplevel49Task` dùng `M35HpPotions.ensureStock` mua bù ở Làng chài; tốc độ nhiệm vụ 27 tăng ~2 lần |
| Bình HP/MP: chỉ mua ở trường | ✅ 2026-12-04: bản cũ kiểm tra mọi tick, dưới 50 HP / 25 MP là bỏ map đi Làng chài (worker-01 lv48: 204 chuyến / 13 giờ, 198 chuyến từ map 41, 180 chuyến vì MP 24 -> 50). Giờ `Uplevel49Task.restockAtSchool` chỉ mua khi đang ở trường (vừa hồi sinh / ghé mua thức ăn), tại Kiriko npc 3 của trường (transform `M35HpPotions.shopMap`); live ở Trường Hirosaki map 1 qua uplevel49to6x. Kiriko ở trường Haruna 27 / Ookaza 72 chưa kiểm |
| Địa đồ **234** → map 66 (899,360) | ✅ live 2026-11-25: dùng 1 lần, server chuyển bước ngay. Game thật thường phải dùng nhiều lần dù đứng đúng chỗ: hết `m35b.maxUses` (4) lần → đăng xuất, vào lại thử tiếp (không giới hạn) |
| Địa đồ 233 → map 52 (1767,432), 235 → map 34 (253,288) | ⚠️ theo bảng tham chiếu, chưa gặp trong game |
| Tinh thể băng 236 (nhiệm vụ 26) | ✅ live: NẰM SẴN trên đất map 64, mỗi khu 3 viên tại (420,648) (60,336) (490,216); có viên không đứng tới được → bỏ, đổi khu. 100 viên / 16 phút / 16 lần đổi khu. Trả nhiệm vụ: Kirin thu cả 100 viên 236 |
| 238 hay 239 tính tiến độ nhiệm vụ 27 | ✅ live: nhận nhiệm vụ 27 Kirin đưa 100 viên **237**; nhặt **238** trên đất → mất 1 viên 237, được 1 viên **239** (đã đóng băng); tiến độ server = số 239 |
| Lệnh bài 663 có hoàn thành nhiệm vụ 29 không | ⚠️ chưa xác minh; dùng 1 lần nếu có trong túi, log kết quả |
| Câu cá nhiệm vụ 32 | ✅ live 2026-12-02 (acctest1): đứng mặt đất (180,360) map 38, `useItem` Cần câu → ~3s sau server gửi cmd 10 xóa cần (trượt); đứng lơ lửng (180,348) server chỉ trả cmd 11, không tác dụng. Soba menu 0/0 đưa lại cần (cmd 63 → cmd 8). Trúng (lần 7): cmd 8 thêm Guốc gỗ 267 + cmd 10 thu cần + server chuyển bước 2 (`STEP 32:1 -> 32:2 túi: +1 267; -1 266`), As35 về Soba trả → ctaskId 33 |

### Tùy chọn cho phần chưa xác minh

- `-Dnso.uplevel49.waterfall=x,y` — đổi chỗ câu (mặc định 180,360); `-Dnso.uplevel49.s49.maxCasts` (mặc định 300 lần/phiên).
- `-Dnso.uplevel49.lenhbai=false` — không dùng Lệnh bài hoàn thành ở nhiệm vụ 29.
- `-Dnso.uplevel49.k38.map / k38.noDataMs`, `-Dnso.uplevel49.s43.noEliteMs`, `-Dnso.uplevel49.m35b.maxUses`,
  `-Dnso.uplevel49.nvhn.maxMs`, `-Dnso.uplevel49.tathu.maxMs`, `-Dnso.uplevel49.task.<tên>=<ctaskId>`.

## Kiểm thử

```bash
python3 -m unittest tests.test_uplevel35to49 -v
```

**Dọn hành trang** (`uplevel35/src/UplevelBagSell.java`, chung cho uplevel1to35 / 35to49 / 49to6x): mỗi lần vào game
và mỗi lần đổi bậc thức ăn (`foodLevelFor`: lv/10*10, tối đa 50) bán món có id trong `delllllllllll.txt` + thức
ăn (type 18) level thấp hơn bậc đang dùng (lv4x bán 1/10/20/30, lên lv50 bán thêm 40). Không bán 215/229/829/383/242/523
và món loại 27 (sách võ công...) có level cao hơn nhân vật. As35 chạy sau bước học sách; As20 chạy trước bước giftcode.
Log `UPLEVEL SELL`.
