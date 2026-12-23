# Uplevel 1 → 35: Java ↔ Rust

Nguồn hành vi: `uplevel1to35/` (ghép `uplevel/` và `uplevel35/`) phủ lên `optimized-runtime/overrides` rồi `src/`.

## Cấu trúc

`rust/uplevel` là workspace riêng cho uplevel; `core` không phụ thuộc và không sửa `rust/nvhn`. Mỗi chặng là một thư viện
(`enter`, `tick`, `stage`); `app/src/bot.rs` cài đặt trait `core::flow::Feature`, chọn chặng theo `ctaskId` và các ô được
tích. Chặng sau (`49to6x`) thêm một thư mục cạnh `35to49`, một dòng trong `core::config::LEGS` (và `LEGS` của trang web)
và một nhánh trong `app/src/bot.rs`.

| Rust | Java |
|---|---|
| `core/auto.rs` | `Auto`, phần sau tick của `Code.run` |
| `core/flow.rs`, `runner.rs` | `AccountAutoManager`, chia luồng của `run-optimized.sh` |
| `core/quest.rs` | `As35.goMap/grind/talkToTaskNpc` (kẹt đường → đăng nhập lại → đi bộ) |
| `core/upkeep.rs`, `skill.rs` | `Uplevel35Support`, `Uplevel6xGear`, `UplevelBagSell`, `Uplevel1to35GiftSell`, kế hoạch skill |
| `core/svc.rs` | `Service.java`, mỗi hàm ghi số dòng gốc |
| `core/game.rs` | `Controller.java` |
| `1to35/bot.rs` | `Uplevel1to35` (chọn giai đoạn theo `ctaskId`) |
| `1to35/as20.rs` | `As10` (nhiệm vụ 0–8), `As20` (9–17) |
| `1to35/gift.rs`, `task12.rs`, `task17.rs` | phần giftcode, nhiệm vụ 12 và 17 của `As20` |
| `1to35/as35.rs` | `As35`, `TaskBaRei26/27/29`, `TaskMatsurugi30/32/35`, `M35HpPotions` |

## Cố ý khác Java

| Chỗ | Java | Rust | Vì sao |
|---|---|---|---|
| Phái | cấu hình chung | thêm cột 3 trong CSV | yêu cầu của người dùng |
| Chuyển 17 → 18 | mở lại JVM | đổi giai đoạn tại chỗ | không cần tiến trình mới |
| Dịch chuyển ngay sau khi nói chuyện với NPC khác | gửi thẳng `menu(0,7,…)` | `openMenu` NPC dịch chuyển trước, chọn làng theo tên | server thật coi lệnh đó là chọn mục trong menu cũ còn mở (cmd 63), nhân vật kẹt tới khi đăng nhập lại |
| Đường đi nhiệm vụ 0–17 | thử mãi một đường | dùng luôn cách thoát kẹt của As35 | bớt đứng im |
| Không có đường nào | đứng im | tự sát một lần về điểm lưu (`--no-ts` để tắt) | như bản NVHN |
| Cổng bị server từ chối | thử lại mãi | tìm đường khác (`--no-reroute` để tắt) | như bản NVHN |
| Câu đố nhiệm vụ 1, 7 | gửi lại mỗi 100 ms | gửi một lần rồi chờ | câu trả lời thừa không rơi vào câu sau |
| Jaian không trả lời 3 lần | đứng im | đổi khu, thử lại | |
| Bán đồ cũ khi vào lớp | gửi số ô làm số lượng | gửi đúng số lượng | lỗi Java |
| Nhiệm vụ 12, không có đá cấp 6 | farm cả đồ lẫn đá ở map 39 | có xu thì mua trang sức/giày ở map 27 ngay (3 lần không được thì farm); đá lấy quà Okanechan trước, thiếu mới farm | yêu cầu của người dùng |
| `--no-buy`, `--no-upgrade` | không có | dừng nhân vật ở nhiệm vụ 3 / 12 | |

Dòng log của phần quản lý tài khoản vẫn là `AUTO NVHN: …` như Java, vì hai bản Java dùng chung lớp đó.

## Kiểm chứng

- **Server kịch bản** (`app/src/fake.rs`, `app/src/e2e.rs`, thời gian ảo): đi hết 0 → 23 từ nhân vật level 1; nhiệm vụ 12 theo
  cả lối shop và lối farm (khoá exp, quà Okanechan, đá bị từ chối, nâng hụt); chết, rớt mạng, map ẩn, hộ tống Jaian; bốn
  cờ tắt không để lọt gói mua/bán/nâng/giftcode nào.
- **Luật của server kịch bản suy ra từ code client**: số lượng, giá, câu chữ và lúc server đưa nhân vật ra khỏi map ẩn
  có thể khác thật. Test chứng minh bot gửi đúng thứ, đúng chỗ, không chứng minh server thật trả lời như vậy.
- **Server thật** (2026-12-23, một Kiếm và một Tiêu, từ level 1): cả hai xong nhiệm vụ 0–23, dừng ở level 34 sau khoảng
  1 giờ 30 phút. Gồm giftcode, nhập học, nhiệm vụ 12 (farm, và mua trang sức bằng xu), Jaian, hai map ẩn 74 và 78 (thoát
  bằng đăng nhập lại). Chưa gặp trên server thật: lối đá cấp 6, mua giày bằng xu, proxy, bốn phái còn lại.
