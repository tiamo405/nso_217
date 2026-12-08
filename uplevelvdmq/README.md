# Uplevelvdmq — farm Vùng Đất Ma Quỷ (map 139 Quỷ Sơn)

Runtime = **uplevel49to6x y nguyên** (động cơ As35, skill lv50) + `VdmqFarm` chạy đầu mỗi tick (sau hồi sinh),
nên không làm nhiệm vụ, không Nấm linh chi, không Mũ Noel. Không sửa module cũ: ghép trong thư mục tạm, hook qua
`transforms/apply.py`. Mục tiêu: đánh quái nhặt đồ, không có điểm dừng.

```bash
# account-vdmq.csv ở repo root: username,password. Mỗi worker chỉ farm tài khoản ĐẦU TIÊN của nó (nhân vật đầu)
# -> số worker = số tài khoản.
./uplevelvdmq/scripts/build-workers.sh 2
UPLEVELVDMQ_SERVER=nsm1.ninjasm.net:14444 ./uplevelvdmq/scripts/start-workers.sh --no-proxy
./uplevelvdmq/scripts/status-workers.sh
./uplevelvdmq/scripts/logs-workers.sh 1 --grep
./uplevelvdmq/scripts/stop-workers.sh          # không tham số: dừng cả vòng điểm danh
./uplevel_monitor/run.sh                       # nút lọc "uplevelvdmq", cột "Vật phẩm VDMQ": số lượng trong túi
                                               # (+ tăng so với lúc start-workers), thẻ "VDMQ nhặt thêm (tổng)"
```
Không có bản `.cmd` Windows (windows/nso_win.py chưa biết runtime này). Log prefix: `UPLEVEL49 VDMQ`.

## Luồng mỗi tick

1. Chết -> hồi sinh về làng (As35). Login lỗi / bảo trì: AccountAutoManager tự thử lại mãi (10s, 20s ... tối đa 60s).
2. Thức ăn lv50 (`Uplevel35Support.ensureFood`, mua ở trường bằng yên). Bình HP/MP: chỉ **dùng** bình có sẵn
   (tự uống của game, < 50% HP/MP), không mua.
3. Mặt nạ: nam Jiraiya **613**, nữ Konan **614** (theo `gender` của template). Bot **không đếm 3 ngày** (ngắt / chạy
   lại không mất gì): mỗi tick xem đồ đang mặc (server gửi lúc vào game) có mặt nạ không; có thì hỏi server hạn dùng
   (cmd 42, `Item.expires` = thời điểm hết hạn, epoch ms; đo live: mua 07/12 11:32 -> 10/12 11:32) lúc mới thấy và
   **mỗi 30 phút** (`-Dnso.vdmq.maskCheckMs`), log `MASK đang đeo ... (còn 71h44m)`. Không đeo, hoặc quá hạn mà server
   chưa gỡ -> túi có thì dùng, không thì mua ở **Goosho (npc 26, Làng Tone)** shop Thời trang (32), 45 lượng.
4. Thiên nhãn phù **538**: hiệu ứng id **40** (5h, thời gian còn lại do server gửi nên chạy lại không sai). Hết -> túi
   có thì dùng, không thì mua ở Goosho shop Cửa hàng (14), 30 lượng.
   Server báo "Vui lòng chờ hết hiệu lực nhãn phù" thì 10 phút sau mới thử lại.
   Thiếu lượng: bỏ qua mua, vẫn đi đánh, 10 phút sau xem lại.
5. **Không nhận kinh nghiệm** (quái lv64 chỉ rớt đồ khi chênh ≤ 7 lv): level ≥ **71** thì bật, dưới 71 thì tắt
   (`-Dnso.vdmq.noExpLevel`). Như `nhanexp_and_doiyenquaxu.py`: Tajima (npc 12, Làng Tone) menu 6 là nút đảo, server
   chỉ báo trạng thái sau khi bấm (dialog "Đã bật/Đã tắt không nhận kinh nghiệm") -> mỗi tiến trình (start / restart /
   daily-loop) bấm 1 lần để đọc, chưa khớp thì bấm lần 2. Đã biết trạng thái thì không bấm lại khi về Tone.
   Đang đánh mà lên lv71: rời map 139 về Tone (139 không có đường đi -> `goMap` lỗi 2 lần rồi đăng nhập lại, về Tone),
   bật xong vào lại. Server không trả lời: log `NOEXP lỗi`, vẫn đi đánh, 10 phút sau thử lại.
   Live 2026-12-08 kembo001 lv69: đủ 4 trường hợp tắt/bật × muốn tắt/bật (1 hoặc 2 lần bấm), exp đứng yên khi bật,
   tăng khi tắt; rời map 139 -> đăng nhập lại -> Tone -> đặt lại đúng.
6. Chưa ở map 139: về Làng Tone (22) -> Kamakura (npc 5) -> mở menu, chọn mục chứa "ma quỷ" theo **chữ menu server**
   (cmd 63; nsm1 = index 2), không bấm mù.
7. Ở map 139: nhặt rồi đánh `Auto.fieldAB(-1, MOB_NORMAL)` — chỉ quái thường, `Char.fieldFC=false` (không săn tinh
   anh / thủ lĩnh), quái level ngoài **60..69** bị bỏ cả khi chọn mục tiêu lẫn mục tiêu phụ skill lan
   (`-Dnso.vdmq.minLevel/maxLevel`). Không đổi khu: vào khu nào đánh khu đó.

Nhặt (ngoài cài đặt nhặt của game): 455 Tử tinh thạch sơ cấp, 456 trung cấp, 454 Chuyển tinh thạch,
575 Linh lang hồ điệp, 573 Lục thanh hoa, 577 IK, 574 Tử linh liên hoa, 778 Thông linh thảo, vật phẩm sự kiện
(type 27, mô tả "Vật phẩm sự kiện"), bình HP/MP lv50. Hành trang ≤ 2 ô: chỉ nhặt thêm vào chồng đã có, log cảnh báo.

## Xóa đồ theo `delllllllllll.txt` (`VdmqClean`)

Id cách nhau bởi `;` (build copy file vào classes / binary native). "Xóa" = bán cho hệ thống (`saleItem1`, như
AutoPrepareNvhn). Chống đầy theo 3 lớp:
1. **Không nhặt** đồ trong danh sách (ưu tiên hơn cài đặt nhặt của game; yên vẫn nhặt).
2. **Túi**: lúc vào game, mỗi 10 phút, và ngay khi còn < 5 ô trống (`-Dnso.vdmq.bagMin`, tối đa 1 lần/phút).
3. **Rương**: mỗi tiến trình một lần, lúc đứng cạnh Kamakura ở Tone trước khi vào VDMQ (`requestItem(4)` không mở
   được rương; phải qua menu "Mở rương" -> menu con -> "Mở rương"). Rút từng món sang túi rồi bán, giữ ≥ 1 ô túi.
   daily-loop chạy lại worker mỗi ngày sau khi nhận thư quà -> rương được dọn hằng ngày.

Live 2026-12-07: túi xóa 31 / 28 món, rương 3 / 2 món. Món khóa server không cho bán thì log `CLEAN server không cho
xóa` (10 phút/lần) và bỏ qua. Test kiểm tra danh sách không chứa đồ VDMQ / mặt nạ / phù / bình.

Mốc "lúc khởi chạy": lần vào game đầu tiên sau `start-workers.sh` bot ghi `home/vdmq-start.properties`
(start-workers xóa file khi chạy mới; daily-loop chạy lại worker thì giữ mốc). Phần tăng chỉ tính đồ trong túi:
cất rương / dùng / bán tay sẽ làm số giảm.

## Điểm danh / nhận quà

`start-workers.sh` chạy nền `scripts/daily-loop.sh` (`run/daily.pid`, tắt: `UPLEVELVDMQ_DAILY=0`). Lần đầu và mỗi khi
sang ngày mới: dừng worker đang chạy -> `hoatdong.py` với `account.csv` của worker (điểm danh, phúc lợi, thư) ->
chạy lại worker. Phải dừng vì server từ chối đăng nhập trùng. Log: `workers/worker-XX/daily.log`.
Thư quà có thể làm đầy hành trang (live: còn 2 ô); món nằm trong `delllllllllll.txt` được VdmqClean xóa khi vào game.

## Map 139 (đo live nsm1, 2026-12-07)

| Quái | Level | Số lượng | |
|---|---|---|---|
| #184 Quỷ bùn | 64 | 31 | đánh |
| #170 Kền kền xám | 68 | 21 | đánh |
| #181 Cá răng cưa | 85 | 2 | bỏ |

Vào map ở (40,384), cửa ra (1416-1440, 528-552). Nhân vật test lv70 (~2000 HP) chết sau ~7-30s, hồi sinh ở làng
rồi tự vào lại (server: "Bạn cần chờ thêm 5 giây nữa" giữa hai lần vào).

## Kiểm thử

```bash
python3 -m unittest tests.test_uplevelvdmq -v
```
