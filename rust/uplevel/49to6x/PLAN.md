# Uplevel 49 → 6x: Java ↔ Rust

Nguồn hành vi: `uplevel49to6x/src` chạy trên `uplevel35to49/src`, `uplevel35/src`, `uplevel/overrides`, `optimized-runtime/overrides`, `src/`.

| Rust | Java |
|---|---|
| `src/bot.rs` | `Uplevel49to6x`, `Uplevel6xMaps` |
| `core/skill.rs` (`skill50`, `SKILL50_LEVEL`) | `Uplevel6xSkills` |
| `core/upkeep.rs` (`gear`, `want_gear`, `stock`) | `Uplevel6xGear`, `M35HpPotions` |
| `35to49/farm.rs` (`Hop`, `Picker`) | `Uplevel49ZoneHop`, `Uplevel49Kit.Picker` |

Gói gửi: không có gói mới. Gói nhận thêm: 60 (`Controller.java` 1844), chỉ để ghi log.

| Level | Map | Quái |
|---|---|---|
| tới 50 | 68 | 48, 49 |
| 51–52 | 41 | 51, 52 |
| 53–55 | 42 | 53, 55 |
| 56–57 | 62 | 56, 57 |
| 58–61 | 44 | 58, 59 |
| 62 trở lên | 24 | 62, 65 |

Skill đánh: skill lv30 tới hết level 53, từ 54 dùng skill lv50 nếu đã học (Java: từ 53). Mua bình chừa lại 300.000 yên cho thức ăn.

## Lỗi của bản Java không mang sang: đứng im sau khi ẩn thân

`Auto.fieldAL()` coi là đang nghỉ, không đánh, khi máu chưa đầy và còn hiệu ứng type 12 trong `vEff`. Hiệu ứng đó là
ẩn thân của Hoshitama (skill lv35 của Phi tiêu), bản Java tự dùng mỗi 45 giây. Bản headless không tự xoá hiệu ứng hết hạn, nên
lỡ gói báo hết hiệu ứng là nhân vật đứng im mỗi khi mất máu. Log của tetsau (2026-12-21 → 23): 702 cặp trạng thái liền nhau ở trong
tình trạng đó thì 581 cặp exp không tăng; ngoài tình trạng đó là 3 trên 1300. Rust so với đồng hồ (`Game::eff_active`).

## Cố ý khác Java

| Chỗ | Java | Rust | Vì sao |
|---|---|---|---|
| Chỉ tích `49 → 6x`, chưa xong nhiệm vụ 32 | làm luôn nhiệm vụ 18–32 | để lại, báo cần tích `35 → 49` | việc đó là của chặng kia |
| Hoshitama (ẩn thân) của Phi tiêu, mọi chặng | tự dùng mỗi khi hồi, cộng điểm sau cùng | không dùng, không cộng | người dùng yêu cầu; trong 5 giây ẩn thân nhân vật không đánh |
| Skill lv50 | đánh từ level 53 | từ 54 | người dùng yêu cầu |
| Nhặt đồ | luôn bật | bật/tắt từng level trên web (`Opts::pick6x`, `Client::loot`); tắt vẫn nhặt yên | người dùng yêu cầu |
| Dòng DIAG mỗi phút | quái, đồ dưới đất | level, exp, khu, số phát đánh theo skill mà **server** báo về | biết chắc skill nào đang được dùng |
| Tuỳ chọn `-Dnso.uplevel6x.*` | có | không | chưa ai cần |

## Kiểm chứng

- **Server kịch bản** (`app/src/e2e.rs`): từ nhiệm vụ 32 sang farm, đi hết 6 map theo level, đổi skill ở 54, nhặt đá cấp 6, tắt nhặt đồ theo level.
- **Map, quái**: bản Java đã kiểm trên server thật ngày 2026-12-13.
- **Bản Rust trên server thật**: chưa chạy.
