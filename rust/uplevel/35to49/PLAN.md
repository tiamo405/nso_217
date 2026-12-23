# Uplevel 35 → 49: Java ↔ Rust

Nguồn hành vi: `uplevel35to49/src` chạy trên `uplevel35/src`, `optimized-runtime/overrides`, `src/`.

| Rust | Java |
|---|---|
| `src/bot.rs` | `Uplevel35to49`, `Uplevel49Task`, `TaskKirin37/38/39`, `TaskSoba41/43/47/49` |
| `src/treasure.rs` | `TaskMatsurugiTreasure35` (nhiệm vụ 24) |
| `src/daily.rs` | `TaskSoba45`, `Uplevel49Session`, `AutoNvhn`, `TaThu` (nhiệm vụ 30) |
| `src/farm.rs` | `Uplevel49Farm`, `Uplevel49ZoneHop`, `Uplevel49Kit.Picker` |
| `core/upkeep.rs` (`round`, `stock`) | phần chăm sóc của `As35`, `M35HpPotions` |

Gói gửi: không có gói mới. `useItem` (317), `openMenu` (469), `menu` (483), `getTask` (958), `pickItem` (898),
`requestChangeZone` (129), `viewInfo` (1403) của `src/Service.java`.

| ctaskId | Level, map tăng cấp | Việc |
|---|---|---|
| 24 | 35, map 52 | Địa đồ 233/234/235: dùng tại đúng chỗ, 4 lần chưa ra thì đăng nhập lại |
| 25 | 37, map 52 | Rết tinh 37 @ 13, Dơi vàng 38 @ 52 |
| 26 | 38, map 64 | Nhặt 236 trên đất map 64, hết thì đổi khu (20 giây một lần, 60 lần/giờ) |
| 27 | 39, map 64 | Dơi lửa 41 @ 14, nhặt 238/239; không có 236/237 thì không đi |
| 28 | 41, map 15 | Ốc ma 42 @ 14, Chuột chũi 43 @ 15 |
| 29 | 43, map 15 | Lệnh bài 663 nếu có (một lần), không thì Dù ma tinh anh 44 @ 15 |
| 30 | 45, map 15 | 10 NVHN (NPC 25 dòng `fieldGH`), 1 Tà Thú (dòng `fieldGH`+1), khu 5, 10, 15… |
| 31 | 47, map 41 | Cá hổ 47 @ 16 → 264, Rắn tía 48 @ 68 → 265 |
| 32 | 49, map 41 | Câu ở (180,360) map 38 bằng 266; trượt thì xin lại Soba |

## Cố ý khác Java

| Chỗ | Java | Rust | Vì sao |
|---|---|---|---|
| NVHN, Tà Thú | mượn auto khác, trả quyền lại; giới hạn 4 giờ và 45 phút mỗi phiên | một nhánh của bước | vẫn ăn, mua nấm, đổi đồ giữa chừng nên không cần cắt phiên |
| Hết lượt trong ngày | ghi file, coi như xong | để lại nhân vật, tài khoản **không** đánh dấu xong | bấm Chạy tiếp hôm sau là đủ |
| Khu Tà Thú đầy | xin mãi một khu | 5 lần không vào được thì sang khu kế | bớt đứng im |
| Đổi khu khi farm | khu dò theo hash tên | khu ít người nhất, dò từ khu đang đứng | cùng mục đích tránh dồn khu |
| Gợi ý toạ độ của Địa đồ | đọc cả tên map | chỉ đọc toạ độ, map theo bảng | client Rust không giữ bảng tên map; lời server vẫn ghi vào log |
| Tuỳ chọn `-Dnso.uplevel49.*` | có | không, trừ `--no-token` | chưa ai cần |

## Kiểm chứng

- **Server kịch bản** (`app/src/e2e.rs`): từ nhiệm vụ 23 đi liền tới hết 32; Tà Thú chỉ có ở khu 10, tinh anh không có ở khu
  đầu, Địa đồ phải dùng hai lần, câu trượt hai lần, dùng Lệnh bài, hết lượt NVHN; chỉ tích `35 → 49`.
- **Log chạy thật của bản Java** (`uplevel35to49/workers`, đọc lại 2026-12-23): xác nhận Lệnh bài kết thúc nhiệm vụ 29, menu nhận
  và trả Tà Thú, tên hai bước của nhiệm vụ 30, vật phẩm 264/265/266/267 và cách câu.
- **Bản Rust trên server thật**: chưa chạy. Địa đồ 233 và 235 chưa ai gặp, toạ độ lấy từ bảng tham chiếu của Java.
