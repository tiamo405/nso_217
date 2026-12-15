# Uplevel49to6x — farm lên level sau nhiệm vụ 32 (lv49 → 6x)

Runtime tiếp nối `uplevel35to49/`: build = **uplevel35to49 y nguyên** (nhiệm vụ ctaskId 18..32 trên động cơ
As35) + giai đoạn farm cho nhân vật đã xong nhiệm vụ 32. Sau lv49 **không làm nhiệm vụ nữa** (không gặp
Guriin / NPC nhiệm vụ), chỉ đánh quái ở **map theo level** (`src/Uplevel6xMaps.java`), vừa đánh vừa nhặt đá cấp 5/6 + đồ 5x hợp level
rồi mặc, học + cộng skill lv50. Không có điểm dừng.
**Không sửa `src/`, `optimized-runtime/`, `uplevel/`, `uplevel35/`, `uplevel1to35/`, `uplevel35to49/`** — build
ghép trong thư mục tạm, mọi hook qua `transforms/apply.py`.

```
uplevel49to6x/
  src/Uplevel49to6x.java    giai đoạn farm: farmTick (bình HP/MP, đồ trong túi, đi map farm, đổi khu, nhặt, đánh)
  src/Uplevel6xMaps.java    BẢNG MAP FARM THEO LEVEL (sửa ở đây, build lại)
  (Uplevel6xGear.java nằm ở uplevel35/src, dùng chung: bảng đồ 3x/4x/5x, chọn món cần nhặt, hỏi giá -> bán (5 yên) / mặc, bán món cũ)
  src/Uplevel6xSkills.java  skill lv50: cộng điểm + đổi skill đánh từ lv53
  transforms/apply.py       hook Uplevel35to49.phase/hasTaskWork, As35.fieldAA/selectAttackSkill, UplevelStatus
  scripts/                  build / build-workers / start / stop / status / logs (.sh + .cmd Windows)
```

## Chạy

```bash
# account-49to6x.csv ở repo root, 2 cột: username,password (hoặc account,password)
./uplevel49to6x/scripts/build-workers.sh 2          # build (cả native nếu có GraalVM) + chia worker
./uplevel49to6x/scripts/start-workers.sh --no-proxy
./uplevel49to6x/scripts/status-workers.sh
./uplevel49to6x/scripts/logs-workers.sh 1 --grep    # chỉ dòng UPLEVEL*/AUTO
./uplevel49to6x/scripts/stop-workers.sh
./uplevel_monitor/run.sh                            # nút lọc "uplevel49to6x"
```

Windows: cùng tên `.cmd` (`uplevel49to6x\scripts\build-workers.cmd 2` ...) qua `windows/nso_win.py`.
Biến môi trường: tiền tố `UPLEVEL49TO6X_` (`_ACCOUNT_CSV`, `_SERVER`, `_PROXY`/`_PROXY_FILE`, `_SKIP_BUILD`,
`_KEEP_STAGING`, `_PROCESS_PER_CHARACTER`, `_BUILD_DIR`, `_WORKERS_DIR`), `JAVA_OPTS`.
Log: prefix `UPLEVEL49 FARM6X` (module này), `UPLEVEL GEAR LOOT/EQUIP/SELL` (Uplevel6xGear), `UPLEVEL35` (As35).

## Luồng

| ctaskId | Giai đoạn |
|---|---|
| `< 18` | bỏ qua (chạy `uplevel1to35` trước) |
| `18..32` | nhiệm vụ như `uplevel35to49` |
| `> 32` | **farm** (`Uplevel35to49.phase` → `PHASE_RUN`, `hasTaskWork` → true) |

Mỗi tick As35 vẫn chạy phần chung: hồi sinh → Nấm linh chi → Mũ Noel → thức ăn → sách võ công → chọn
skill đánh. Sau đó `Uplevel49to6x.farmTick` (chèn trước phần nhiệm vụ của As35):

1. bình HP 15 / MP 20 (lv30, 500 yên): **chỉ khi đang ở trường** (vừa chết hồi sinh, hoặc ghé mua thức ăn),
   kho dưới 50 HP / 25 MP thì mua bù ngay tại Kiriko (npc 3, shop 7) của trường, tối đa 50 bình/lần; không bao
   giờ bỏ map farm đi Làng chài. Chỉ tiêu phần yên **trên mức dự trữ cho thức ăn**. Dùng chung
   `Uplevel49Task.restockAtSchool` với nhiệm vụ 24..32 của uplevel35to49;
2. đồ 5x vừa vào túi: hỏi giá / bán / mặc (bên dưới);
3. chưa ở map farm của level hiện tại → `As35.grind(map, ...)` (đi map, chọn khu);
4. `Uplevel49ZoneHop`: exp đứng yên 3 phút (khu hết quái) hoặc khu đông → đổi khu;
5. `Picker` đi nhặt món trong danh sách "cần nhặt" (bán kính 600, hành trang đầy thì chỉ cảnh báo);
6. đánh: `As35.grind(map, mob, -1)` (MOB_GRIND: thường + tinh anh + thủ lĩnh), chỉ quái trong bảng: giữ quái
   đang đánh, không thì loại đang có con sống, không có thì chờ id đầu hồi sinh.

## Map farm theo level (`src/Uplevel6xMaps.java`)

| level | map | quái (MobTemplate id, vjmap.rs) |
|---|---|---|
| 49-50 | 68 Núi Anzen | 48 Rắn tía, 49 Quỷ mọi |
| 51-52 | 41 Khu đá đỏ Akai | 51 Mada, 52 Mada con |
| 53-55 | 42 Khu đá đỏ Aiko | 53 Nấm độc, 55 Kappa |
| 56-57 | 62 Hang Chi | 56 Omalai, 57 Oan hồn |
| 58-61 | 44 Đỉnh Okama | 58 Bọ xanh, 59 Sên |
| 62-65+ | 24 Đỉnh Ichidai | 62 Cá đèn, 65 Bò cạp lửa |

Lv60-61 gộp vào map 44: map 18 Sân đền Orochi (Ma đêm 60, Bướm phấn 61) chỉ đi qua làng 17, client chặn
làng 17 khi `ctaskId < 38` (giai đoạn farm ở ctaskId 33). Kiểm live 2026-12-13 (hn1, lglinhlinhmot): map 68, 41,
42, 62, 44, 24 có đúng quái trong bảng, level quái khớp dải level.

Level ngoài bảng: dưới 49 dùng dòng đầu, trên 65 dùng dòng cuối. Log DIAG mỗi phút có `quáiMap=[...]`: mọi loại
quái đang sống trên map kèm level, `*` = loại trong bảng (để soát bảng khi chạy live).

Tùy chọn: `-Dnso.uplevel6x.map=<id>` (ép 1 map, đánh mọi quái, bỏ qua bảng), `-Dnso.uplevel6x.stallMs=180000`, `-Dnso.uplevel6x.skillLevel=53`,
cùng các `-Dnso.uplevel49.hop.*` của uplevel35to49.

## Đồ 5x (vjitem.rs; type = ô `arrItemBody`)

| lv | ô | nam (gender 1) | nữ (gender 0) |
|---|---|---|---|
| 50 | 1 vũ khí | theo phái (gender 2): kiếm 98, tiêu 118, dao 103, cung 113, đao 108, quạt 123 | |
| 51 | 8 giày | 132 Kim Giáp Ngoa | 133 |
| 52 | 9 bùa | 178 Bùa Vạn Phước (cả hai) | |
| 53 | 6 quần | 142 Kim Giáp | 143 |
| 54 | 7 ngọc bội | 183 Thạch Anh Bội (cả hai) | |
| 55 | 4 găng | 152 Kim Triền Thủ | 153 |
| 56 | 5 nhẫn | 188 Nhẫn Kim cương (cả hai) | |
| 57 | 2 áo | 162 Kim Giáp Y | 163 |
| 58 | 3 dây chuyền | 193 Dây Chuyền Hồng Bảo (cả hai) | |
| 59 | 0 nón | 172 Ngân Bội Tuyến | 173 Ngân Hoa Trâm |

**Cần nhặt** (tính lại mỗi tick từ đồ đang mặc, không lưu state): đá **4 (cấp 5), 5 (cấp 6)**; đồ trong bảng
khi `level <= clevel`, đúng giới tính (`Char.cgender`), vũ khí đúng phái, và ô đó đang trống hoặc đang mặc món
level thấp hơn. Lv51 chưa nhặt được giày thì lv52 vẫn tìm cả giày lẫn bùa.

**Xem giá**: đồ dưới đất không có giá → món bảng 5x chưa khóa vào túi thì `requestItemInfo(3, ô)` (cmd 42,
Controller ghi `saleCoinLock`), chờ tối đa 3s × 3 lần:
- giá **5** (đồ rác, thiếu chỉ số) → `saleItem1(ô, 1)` bán ngay tại map (server trả -24 "Bán nhận được 5 yên");
  ô đó vẫn trong danh sách cần nhặt;
- giá khác → `useItem(ô)` mặc luôn (món cũ về túi); log `EQUIP xong` khi thấy trên người, thử tối đa 3 lần.

Chỉ bán món thuộc bảng 5x chưa khóa. Đồ 1x cũ (vũ khí, Bùa Hộ Thân 174, Giày Thô Bố 124/125, cũng 5 yên) không
bao giờ bị đụng tới. Không bật "Lọc đồ" (`CodePhu.fieldAH`): `Code.fieldAD` coi đồ < lv50 là rác. Không vứt đồ.
`Auto.fieldAC` của As35 vẫn nhặt yên / vật phẩm theo cài đặt game như các giai đoạn trước.

## Skill lv50 (vjskill.rs)

Mọi phái có đúng một skill tấn công (type 1) với `skills[0].level == 50`, ở index 8: kiếm Choukouhirenzo
(id 9, max 12, cooldown 1000 → 350, tối đa 4 mục tiêu), tiêu Choukou shuriken, dao Choukoukogo, cung
Chousoukinkinsa, đao Raikouto, quạt Tatsumaki. Mỗi điểm cần `skills[point].level <= clevel` (50, 50, 51, 52 ...).

- **Học**: sách 48 "Sách võ công Choukouhirenzo" (type 27, lv50) trong túi — `Uplevel35Support.ensureSkillBooks`
  tự dùng khi đủ lv50 (log `BOOK học ... id=48`).
- **Cộng điểm** (`Code.skillUpTarget = Uplevel6xSkills::upgradeTarget`, chỉ chạy khi `Char.fieldFH` bật — As35
  bật sẵn): giữ kế hoạch `UplevelSkillPlan` (kiếm {0,1,4}; phái khác = skill đang đánh); skill đó đã max thì
  điểm thừa vào skill lv50. Trước đây X Zangeki max → `sPoint` bị giữ (testmuoisau lv49 giữ 13 điểm).
- **Đánh quái**: giữ skill cũ (kiếm X Zangeki) tới **lv53** mới chuyển skill lv50 (mới 1-2 điểm đánh chậm, lan
  ít). `selectAttackSkill` chạy lại mỗi lần lên level / 5s.
- `account-35to49.csv` hiện chỉ có Ninja kiếm; phái khác dùng cùng quy tắc tổng quát.

## Buff / bình

- Thức ăn: `Uplevel35Support.foodLevelFor` chặn ở 50 → lv50+ dùng Đùi heo sữa (id 29, shop index 7). Lv60+
  vẫn dùng món lv50 (Gà Tây 409 lv60 có trong dữ liệu nhưng As35 không mua).
- Bình: chỉ mua lv30 (HP 15 / MP 20, 500 yên; shop có lv50 nhưng `bestOffer` ưu tiên đúng lv30), uống bằng
  tự uống gốc của game.
- Cân đối yên: bình chỉ mua bằng `yên - dự trữ` (`-Dnso.uplevel35.m35.reserveYen`, start-workers đặt từ
  `UPLEVEL49TO6X_RESERVE_YEN`, mặc định **300000**). Thức ăn lv40 đo live 2 món = 5000 yên, 1 món / 30 phút
  ≈ 120k yên/ngày (lv50 đắt hơn) → 300k đủ thức ăn ~1-2 ngày. Không đủ yên mua 10 bình thì đánh luôn, 10 phút
  sau xem lại; thức ăn không bị chặn bởi mức dự trữ.

## Kết quả live (2026-12-04, server 180.93.114.122:14444, acctest15 = accmuoilam, acctest16 = testmuoisau, lv49 ctaskId 33)

| Mục | Kết quả |
|---|---|
| Nhân vật ctaskId 33 không bị skip, không gặp Guriin | ✅ `GAME READY ... ctaskId=33 phase=run`, `FARM6X level=49 ... map farm=62` |
| Route tới map 62 | ✅ đường dịch chuyển của As35: map 1 (trường) → 72 → 62 ~3,4s; đứng ở (1035,288) |
| Quái map 62 | ✅ #56 Omalai ×23 (HP ~63k, có tinh anh), #57 Oan hồn ×19 |
| Thức ăn | ✅ mua thức ăn lv40 ở trường |
| Mua bình ở trường | ✅ Kiriko có ở Trường Hirosaki (map 1): `HPPOT ... mua bù ở map 1 npc 3`, kho 60 -> 110 (ép bằng `hpMin=150` để thử). testmuoisau tiêu ~40 bình HP trong ~10 phút |
| Tốc độ | ⚠️ chết ~15-25s/lần ("Bi TL Danh", đồ 1x: vũ khí lv10, giày lv11, bùa lv12), hồi sinh ở trường rồi quay lại. testmuoisau (4069 HP) ~13M exp/giờ, accmuoilam (1052 HP) ~2M/giờ. So sánh: uplevel35to49 ở map 41 lv48 cũng chết ~20s/lần, ~20M exp/giờ. Lv49 → 50 cần ~784M exp |
| Danh sách cần nhặt lv49 | ✅ chỉ đá 4, 5 (đồ 5x đều > lv49); chưa thấy đá rơi trong 6 phút đầu |
| Học sách 48, cộng điểm Choukouhirenzo, đổi skill lv53, bán đồ 5 yên, mặc đồ 5x | ⏳ chưa xác minh live: cần lv50+ (bán 5 yên tại map đánh quái đã test tay trước đó) |

Ép 1 map farm không cần sửa code: `JAVA_OPTS=-Dnso.uplevel6x.map=<id>`.

## Kiểm thử

```bash
python3 -m unittest tests.test_uplevel49to6x -v
```
Đối chiếu bảng đồ / đá / sách 48 / skill lv50 với `vjitem.rs` + `vjskill.rs`; helper chọn đồ (lv51 thiếu giày,
lv52 thiếu giày + bùa, đã mặc 5x, sai phái / giới tính, đá 0-3 và 6-11, đồ 1x không bao giờ bán) chạy trên bản build.

**Dọn hành trang** (`uplevel35/src/UplevelBagSell.java`, chung cho uplevel1to35 / 35to49 / 49to6x): mỗi lần vào game
và mỗi lần đổi bậc thức ăn (`foodLevelFor`: lv/10*10, tối đa 50) bán món có id trong `delllllllllll.txt` + thức
ăn (type 18) level thấp hơn bậc đang dùng (lv4x bán 1/10/20/30, lên lv50 bán thêm 40). Không bán 215/229/829/383/242/523
và món loại 27 (sách võ công...) có level cao hơn nhân vật. As35 chạy sau bước học sách; As20 chạy trước bước giftcode.
Log `UPLEVEL SELL`.
