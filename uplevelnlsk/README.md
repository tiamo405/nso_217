# Uplevelnlsk — farm vật phẩm sự kiện ở map 53 Động Tamatamo

Runtime = **uplevel49to6x y nguyên** (động cơ As35, skill lv50) + `NlskFarm` chạy đầu mỗi tick (sau hồi sinh), cùng
khung với `uplevelvdmq` (mặt nạ, Thiên nhãn phù, Không nhận kinh nghiệm, dọn đồ, điểm danh hằng ngày). Không sửa
module cũ: ghép trong thư mục tạm, hook qua `transforms/apply.py`.

```bash
# account-nlsk.csv ở repo root: username,password. Mỗi worker farm tài khoản ĐẦU TIÊN (nhân vật level cao nhất).
./uplevelnlsk/scripts/build-workers.sh 1
./uplevelnlsk/scripts/start-workers.sh --no-proxy      # UPLEVELNLSK_DAILY=0 để tắt điểm danh hằng ngày
./uplevelnlsk/scripts/status-workers.sh
./uplevelnlsk/scripts/logs-workers.sh 1 --grep
./uplevelnlsk/scripts/stop-workers.sh
./uplevel_monitor/run.sh                               # nút lọc "uplevelnlsk", cột "Vật phẩm VDMQ/NLSK"
```
Log prefix: `UPLEVEL49 NLSK`. Mốc vật phẩm lúc khởi chạy: `home/nlsk-start.properties`.

## Vật phẩm: `item-nlsk.txt`

Id cách nhau bởi `;` ở repo root, build copy vào classes. Sửa file thì phải build lại. Hiện tại:
481 Trái châu, 482 Dây kim tuyến, 831 Chuông vàng, 666 Bơ, 667 Kem, 668 Đường bột.
Phải liệt kê id vì bộ lọc "Nhặt VP Sự Kiện" của game (type 27 + mô tả bắt đầu "Vật phẩm sự kiện") chỉ khớp 831:
481/482 có mô tả rỗng, 666-668 có mô tả "… làm bánh". Ngoài danh sách, bot vẫn nhặt vật phẩm sự kiện theo mô tả và
bình HP/MP lv50.

## Luồng mỗi tick

1. Dọn túi theo `delllllllllll.txt`, thức ăn lv50, **mặt nạ** Jiraiya 613 / Konan 614 (45 lượng ở Goosho) và
   **Thiên nhãn phù** 538 (30 lượng): giống hệt uplevelvdmq.
2. Chưa ở map 53: chỉ ghé Làng Tone khi cần đổi **Không nhận kinh nghiệm** (Tajima npc 12 menu 6) hoặc dọn rương
   lần đầu mỗi tiến trình (Kamakura, menu "Mở rương"). Sau đó `goMap(53)` theo đường thường 45 Hang núi Kurai -> 53.
3. Ở map 53: đánh quái thường (`Char.fieldFC=false`), nhặt đồ. **Đổi khu** (`Uplevel49ZoneHop`, NPC 13):
   - khu có ≥ 6 người khác (`-Dnso.nlsk.crowd`) liên tục 3s;
   - không còn quái đánh được trong 20s (`-Dnso.nlsk.emptyMs`);
   - tổng số vật phẩm trong túi đứng yên 10 phút (`-Dnso.nlsk.stallMs`).
   Cooldown 20s, tối đa 40 lần/giờ (`-Dnso.nlsk.hopCooldownMs`, `-Dnso.nlsk.hopsPerHour`).

Cấu hình khác: `-Dnso.nlsk.noExpLevel` (mặc định 71 như uplevelvdmq, ≤ 0 = không đụng tới Tajima), `-Dnso.nlsk.minLevel/maxLevel`
(lọc level quái, mặc định không lọc), `-Dnso.nlsk.map` (mặc định 53).

## Map 53 (đo live nsm1, 2026-12-19, nhân vật lv69 ~2300-2500 HP)

| Quái | Level |
|---|---|
| #66 Hoa ăn thịt | 66 |
| #67 Xương mắt đỏ | 67 |
| #68 Ong lửa | 68 |

- Vào map luôn rơi vào khu 0, khu này đông 11-15 người. Khu khác vắng (0 người, tới ~100 quái).
- Nhân vật lv69 chết khoảng 20-30s một lần, hồi sinh ở map 1 rồi tự quay lại map 53.
- Không nhận kinh nghiệm từ lv71, **giống hệt uplevelvdmq** (dùng chung bộ tài khoản farm VDMQ, quái lv64, nên
  không cho lên quá 71). Ở map 53, lv71 chênh với quái lv66-68 tối đa 5.
- Rớt đồ: ~11 phút nhặt được Trái châu ×3, Chuông vàng ×1, Bơ ×2, Kem ×7, Đường bột ×2, Dây kim tuyến ×0.

## Kiểm thử

```bash
python3 -m unittest tests.test_uplevelnlsk -v
```
