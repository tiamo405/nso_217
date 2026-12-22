# Kế hoạch: NVHN bằng Rust (một process, nhiều account)

Nguồn hành vi: `optimized-runtime` (overrides đè `src/`). Ghi chú `file:dòng` trỏ về mã Java gốc.

## 1. Kiến trúc

- **Runtime**: tokio `current_thread` + 1 luồng ghi log/blocking tối thiểu → số luồng cố định, không phụ thuộc số account.
- **Mỗi account = 1 task**, sở hữu trọn socket + state. Logic auto viết tuần tự kiểu `async`
  (tương đương luồng `Code.run`), mọi `Thread.sleep`/`LockGame.wait` trở thành `pump(deadline | điều kiện)`:
  trong lúc chờ, task đọc và xử lý gói tin đến. Không lock, không luồng tạm.
  *Khác kiến trúc gợi ý*: không tách task đọc/ghi riêng — một task duy nhất là đủ và rẻ hơn; thứ tự gói
  gửi vẫn đúng vì mọi gói đi qua một hàng đợi `Out` được flush tại mỗi điểm chờ.
- **Dùng chung qua `Arc`** (nạp một lần): 4 khối dữ liệu server (item/skill/map/data) đã parse gọn,
  bảng nối map, ô đất từng map (nạp lười), bảng `types` theo `(map, tileID, locationStand)`,
  danh sách ID xóa, cấu hình.
- **Cache dữ liệu server**: client tự quyết định có xin tải hay không (`Controller.java:3411-3513`,
  server không biết version của client). Account đầu tiên tải 4 khối rồi ghi `rust/nvhn/run/cache/*-v<ver>.bin`;
  các account sau (và lần chạy sau) thấy version khớp thì gửi thẳng `clientOk`, giống client Java ở lần đăng nhập thứ hai.
- **Bỏ qua payload không dùng**: bộ đọc khung quyết định theo `cmd` (và `sub-cmd` với -28/-29/-30);
  gói không cần thì chỉ dịch con trỏ khóa XOR, không copy, không cấp phát.

## 2. Module (`rust/nvhn/src`)

| File | Nội dung |
|---|---|
| `main.rs` | CLI, runtime một luồng, chọn chế độ chạy một lượt hay `web` |
| `runner.rs` | Luồng (worker) = hàng đợi account, vòng đời một lượt chạy, chia proxy, watchdog, cô lập panic, marker `worker.done` |
| `proxy.rs` | SOCKS5 (`Connector.openSocks5Socket`), đọc `proxy-tk.txt`, chia account → luồng → proxy như script Java |
| `hub.rs` | Trạng thái từng account cho web; bộ đếm NVHN theo nhân vật lưu giữa các lần chạy |
| `web.rs`, `web/index.html` | Web điều khiển nhúng trong process (`nso-nvhn web`), lịch chạy lại |
| `config.rs` | `server.conf`/`NSO_SERVER`, `account.csv`, `delllllllllll.txt`, cờ dòng lệnh |
| `proto.rs` | `Rd`/`Out` (DataInput/DataOutput + modified UTF-8), khung gói tin |
| `net.rs` | Kết nối TCP (thẳng hoặc qua proxy của luồng), XOR hai con trỏ, đọc khung an toàn khi hủy, bỏ qua payload |
| `data.rs` | Parse + cache 4 khối dữ liệu; template vật phẩm/skill/quái/hiệu ứng, bảng exp |
| `tilemap.rs` | Đọc `src/map/<id>`, tính `types` theo `tileID`, truy vấn ô đất |
| `route.rs` | `fieldBZ`, Dijkstra `fieldAK`, mã hóa cạnh NPC |
| `game.rs` | State theo account + xử lý gói nhận |
| `svc.rs` | Gói gửi (mỗi hàm = một hàm `Service.java`) |
| `auto.rs` | Lớp `Auto`: đi map, đổi khu, chọn quái, đánh, nhặt đồ; phần tick của `Code.run` |
| `flow.rs` | `AccountAutoManager` + `AutoPrepareNvhn` + `AutoNvhn` + `AutoEnterCave` |
| `fake.rs`, `e2e.rs` | Server kịch bản cục bộ (`--fake-server`) và test tích hợp chạy trọn luồng trên đó |
| `logx.rs` | Log theo account `rust/nvhn/run/<username>/stdout.log`, tiền tố `HH:mm:ss` |

## 3. Gói gửi (nguồn `src/Service.java`)

| Gói | cmd | dòng |
|---|---|---|
| handshake | -27 (len 0, không mã hóa) | `Session_ME.java:399` |
| setClientType | -29/-125 | 55 |
| login | -29/-127 | 78 |
| updateData/Map/Skill/Item | -28/-122..-119 | 1004-1046 |
| clientOk | -28/-101 | 1060 |
| selectCharToPlay | -28/-126 | 159 |
| requestModTemplate | -28/-108 | 187 |
| loadRMS | -30/-65 | 1507 |
| charMove | 1 | 141 |
| requestChangeMap | -17 | 123 |
| requestChangeZone | 28 | 129 |
| openUIZone | 36 | 440 |
| openMenu | 40 | 469 |
| menu | 29 | 483 |
| requestItem | -30/-103 | 530 |
| getTask | 47 | 958 |
| selectSkill | 41 | 412 |
| sendUseSkillMyBuff | 74 | 1243 |
| sendPlayerAttack (chỉ quái) | 60 (byte mobId mỗi quái, không có count; cmd 4 chỉ dùng khi có cả nhân vật) | 847 |
| useItem | 11 | 317 |
| buyItem/buyItem1 | 13 | 373/393 |
| saleItem1 | 14 | 355 |
| itemBoxToBag | 16 | 289 |
| pickItem | -14 | 898 |
| returnTownFromDead | -9 | 930 |
| upPotential / upSkill | -30/-109, -30/-108 | 231/246 |

Byte của `setClientType` và `login` đã đối chiếu bằng cách cho client Java đăng nhập (tài khoản giả)
vào một fake server cục bộ: type=1 zoom=1 gprs=1 w=240 h=320 platform=`NSOUltraOptimized` agent=`"0"`,
version `2.1.7`, chuỗi `random` 12 chữ số, `VALID_CLIENT_KEY`.

## 4. Gói nhận cần parse (nguồn `src/Controller.java`)

- Đăng nhập: -27 khóa (`MessageCollector.java:139`); -28/-123 version (3411), -122..-119 dữ liệu (3514-3606),
  -126 danh sách nhân vật (3343); -26 thông báo server (217).
- Nhân vật: -30/-127 me load all (4039), 115 (5059), -126/-125/-124/-109 chỉ số+skill (4252-4449),
  -123 tiền/HP/captcha (4328), -122/-121 HP/MP, -101/-100/-99 hiệu ứng (4492-4603), -91 mở rộng túi,
  -80 gỡ đồ body, -75 gỡ đồ rương, -72/-71 lượng, -94/-90 trạng thái NPC, -92 typePk.
- Map: -18 + `gameAD` (354, 3169), -16, 52 vị trí, 36 danh sách khu (1515).
- Quái: -5 hồi sinh, -4 chết, -1 máu, 51, 78, 85/86/89/90/91 cờ trạng thái; -3 quái đánh mình.
- Vật phẩm đất: -15, -14, -13, -12, -6, 6. Túi: 7, 8, 9, 10, 11, 13, 14, 15, 16, 17, 18, 102, 31 rương, 33 shop.
- Tiền/exp: -8, -7, 95, 5, -11 chết, -10 sống lại, 72, 88.
- NPC/nhiệm vụ: 38 thoại (1526), 40 menu (1606, nơi cập nhật `fieldGH`), 63 menu động (2009),
  96/97/98 TaskOrder (2552-2602), 49 `ctaskId`, -24 thông báo nhỏ (277).
- Mọi cmd khác (chat, nhân vật khác di chuyển/đánh, ảnh quái -28/-108, icon, clan…): bỏ qua payload, đếm.

## 5. Những điểm đọc code thấy khác tài liệu

- `fieldGH` khởi tạo `1` (`GameScr.java:483`); chỉ đổi khi `npcFocus.charID == 25` (`Controller.java:1627`),
  nhưng `Npc` không bao giờ gán `charID` (`Npc.java:6-11`) → trong bản Java đang chạy `fieldGH` luôn là 1.
  Rust giữ đúng hành vi đó (biến theo account, khởi tạo 1, cùng điều kiện cập nhật), không hardcode 0.
- Sau me-load Java gửi 6 gói `loadRMS` (`GameScr.gameAG` 3 gói + 3 gói ở `Controller.java:4248-4250`).
  Riêng nhân vật đầu tiên của một worker home mới tinh chỉ gửi 3: lần đó RMS `skill` chưa có nên
  `Controller.java:4243` ném NPE (dòng `AUTO LOGIN/CONTROLLER ERROR` trong log mẫu). Lần đăng nhập kế tiếp
  Java tự xin lại dữ liệu skill (`-28/-120`) và từ đó luôn gửi đủ 6. Rust gửi 6 ngay từ đầu và không xin lại skill.
- Cấu hình auto thật sự lấy từ `RecordStore.defaultV7ProSetting`: tự HP/MP tắt, buff bật, nhặt yên + thuốc
  cấp ≥30 + đồ sự kiện, tự đổi khu khi hết quái bật.

- **"TS khi hết MP"** (`Char.fieldEZ`, mặc định bật; nhãn ở `mResources.gameVZ[23]`): khi server báo
  `Không đủ MP để sử dụng`, `Auto.fieldAH()` (`Auto.java:208`) cố ý đi cách cột "Khu vực" (NPC 13) 400px để
  nhân vật chết, rồi `returnTownFromDead` và quay lại map nhiệm vụ. Worker Java không bật "Dùng MP"
  (`isAMP=false`) nên đây là cách hồi MP duy nhất của nó. Rust giữ nguyên; có thêm cờ tùy chọn
  `--auto-mp N` / `--auto-hp N` (port `Code.java:489-512`), mặc định tắt.
- Server này trả menu NPC 25 bằng cmd 63 (`NV mỗi ngày | NV Truy bắt Tà Thú | …`) khi gọi `openMenu(25)`,
  không dùng cmd 40. Luồng NVHN của Java không bao giờ mở menu này mà gửi thẳng `menu(0, 25, 1, action)`:
  số 1 trùng chỉ số tĩnh của nhóm `NV mỗi ngày` trong template NPC 25
  (`[Shop Acc] [NV mỗi ngày: Nhận, Hủy, Hoàn thành, Đi làm NV] …`). Rust gửi đúng như vậy.
- Java không tạo lại `Char.myChar` giữa các nhân vật trong cùng worker (chỉ `GameCanvas.fieldAE()` mới gọi
  `Char.gameAE()`, và luồng account runner không đi qua đó), nên `vEff`, `taskOrders`, rương… của nhân vật
  trước còn sót lại. Rust tạo state mới cho mỗi lần đăng nhập (khác có chủ ý).

### Hai chỗ kẹt gặp khi chạy thật, Rust xử lý khác Java (có chủ ý)

- **Cổng bị server từ chối.** Bảng chặn theo `ctaskId` trong `TileMap.java:1437-1468` cho phép đi 66 → 67 → 38
  khi `ctaskId >= 28`, nhưng server này từ chối cổng 66 → 67 với nhân vật `ctaskId=29`
  (`Bạn chưa thể đến khu vực này. Hãy hoàn thành nhiệm vụ trước.`). Java chỉ dừng chờ khi gặp đúng chuỗi gốc
  (`Controller.java:21,241`, chuỗi của server này khác chữ) rồi thử lại đúng cổng đó mãi. Rust ghi nhớ cạnh
  `(map, map kế)` bị từ chối cho nhân vật đang chơi và tìm đường bỏ qua cạnh đó
  (`route::find_raw_avoiding`, dòng log `RUST ROUTE: server từ chối cổng …`). Không có gói tin mới: vẫn là
  `requestChangeMap` qua cổng còn lại. Cờ `--no-reroute` trả về hành vi Java.
- **Đăng nhập khi nhân vật đang chết.** `AutoPrepareNvhn` không kiểm tra `cHP <= 0` (chỉ `AutoNvhn.java:97-98`
  có), nên nhân vật đăng nhập lại trong lúc nằm chết (server tắt giữa chừng) đứng im ở bước chuẩn bị.
  Rust gọi `returnTownFromDead` trước khi chuẩn bị (dòng log `RUST PREP: nhân vật đang chết …`).
- Mỗi lần `go()` không tới được map đích, Rust in một dòng `RUST ROUTE: chưa tới được map …` (30 giây một lần);
  Java im lặng.
- Kiểm tra worker Java/native lúc khởi động xét tên chương trình (`java … OptimizedMain`, `nso-optimized*`),
  không xét cả dòng lệnh, để một shell chỉ nhắc tới các tên này không bị nhận nhầm.

### Luồng, proxy, bộ đếm, web (thêm sau bản đầu; không đổi gói tin gửi lên server)

- **Luồng (worker).** `--workers N` chia `account.csv` thành N khối liên tiếp đúng như `build-workers.sh`
  (khối đầu nhận phần dư), mỗi luồng chạy lần lượt account của nó, các luồng khởi động cách nhau `--stagger-ms`.
  `0` = mỗi account một luồng. Dòng `đăng nhập tài khoản X (i/n)` giờ là vị trí trong luồng, như log worker Java.
  Username lặp lại trong CSV chỉ chạy một lần (hai phiên trên một account sẽ đá nhau).
- **Proxy.** `--proxy` đọc `proxy-tk.txt` (`host:port:user:password`), thử từng proxy tới server game (8 giây),
  bỏ proxy hỏng, rồi chia luồng đều cho các proxy + mạng máy (phần cuối) như `proxy_support.py`. Byte SOCKS5 gửi đi
  giống `Connector.java`. Luồng đã được chia proxy thì chỉ đi qua proxy đó (`NSO_PROXY_REQUIRED=1`): proxy chết giữa
  chừng → kết nối thất bại 3 lần → sang account kế, như Java. File trống/không có → chạy mạng máy (như Java).
  *Khác Java*: Java để lại `setSoTimeout(15000)` trên socket đi qua proxy (im lặng 15 giây là đứt); Rust không đặt
  giới hạn này. Việc chia proxy được tính lại mỗi lần bắt đầu chạy thay vì ghi vào `workers/*/.proxy`.
- **Bộ đếm NVHN và điểm hoạt động (chỉ hiển thị).** Java về 0 mỗi lần chạy lại vì trong luồng bot, server chỉ báo
  số thứ tự khi nhận nhiệm vụ bằng tay (`Đây là lần nhận nhiệm vụ thứ N…`); gói nhiệm vụ (cmd 96) chỉ có tên
  `Nhiệm vụ hàng ngày` và mô tả `Ghi chú: đi đến <map> để làm nhiệm vụ.` Con số nằm ở bảng **Thông tin** nhân vật:
  `Service.viewInfo(name, 0)` (`Service.java:1403`, cmd 93: UTF tên + byte 0; client gửi khi mở tab này,
  `GameScr.java:1349-1351`) → server trả cmd 93 (`Controller.java:2426-2487`) có `pointUydanh` (Điểm hoạt động),
  `countFinishDay` (Hoàn thành NV mỗi ngày), `countLoopBoos` (Tà Thú còn), `countPB` (hang còn).
  Đã đối chiếu trên server thật: `countFinishDay` là số lượt **còn lại** (nhân vật đang ở lần nhận thứ 15 và 16 trả
  về 5 và 4), nên nhiệm vụ đang làm là lần thứ `20 - countFinishDay`.
  Rust gửi `viewInfo` cho chính nhân vật ngay sau khi vào game, sau mỗi lần server cấp nhiệm vụ mới và khi NPC báo
  hết lượt (dòng log `RUST INFO: …`). **Đây là gói duy nhất bot Java không gửi**; `--no-view-info` bỏ nó đi và quay
  về bộ đếm tự lưu (`hub::restore_count`, hiển thị `≥` khi chỉ biết mức tối thiểu).
  Con số không tham gia quyết định nào: hết lượt vẫn do câu của NPC 25 (`nv_count` lấy từ server luôn ≤ 20, chỉ câu
  "Hôm nay con đã làm hết…" mới đặt 21). Số được lưu theo nhân vật ở `run/<username>/nvhn-state.tsv` cho web.
- **Watchdog.** Account đang chơi mà trạng thái/tiến độ/map không đổi quá `--watchdog-secs` (mặc định 600) thì bị
  ngắt phiên và chính luồng đó đăng nhập lại (`RUST WATCHDOG`). Tương ứng việc `supervise-workers.sh` khởi động lại JVM.
- **Web.** `nso-nvhn web` phục vụ trang điều khiển trong chính process (HTTP/1.1 tự viết, không thêm thư viện),
  đọc trạng thái trực tiếp từ bộ nhớ thay vì phân tích log. Lịch "chạy lại từ đầu mỗi N giờ" theo cách tính của
  `web_control/scheduler.py`.

## 5b. Điểm danh / gift code (`extras.rs`, cố ý khác Java)

Bot Java không có hai bước này. Chỉ chạy khi bật `--checkin` / `--gift-code` (web: Cấu hình).

| Gói gửi | Rust | Nguồn |
|---|---|---|
| -46: byte action, int… (0 danh mục, 1 chi tiết subId, 3 nhận điểm danh activityId, day) | `svc::activity` | `hoatdong.py` (client mobile 4.1.1) |
| -40: byte action, int mailId (0 danh sách, 1 đọc, 3 nhận quà) | `svc::mail` | `mail_client.py` (client mobile 4.1.1) |
| 40 openMenu(24), 29 menu(0, 24, idx, 0) | `svc::open_menu`, `svc::menu` | Service.java:469, 483 |
| 92 short id, UTF mã | `svc::text_box_id` | Service.java:514 `textBoxId` |

Gói nhận: -46 action 0/1/3, -40 action 0/1/3, 92 (UTF prompt + short id, Controller.java:2421) và chữ của
-24/-26, chỉ được giữ lại trong lúc `Game::capture` bật. Bản Rust đăng nhập như client Java (2.1.7), còn
-46/-40 vốn là gói của client mobile: nếu server không trả lời thì bước đó chỉ ghi log rồi bỏ qua.

## 5c. Không nhận kinh nghiệm, farm sau NVHN (`noexp.rs`, `farm.rs`, cố ý khác Java)

Bot NVHN Java không có. Hành vi lấy từ `uplevelvdmq/src/VdmqFarm.java`, `uplevelnlsk/src/NlskFarm.java`,
`nhanexp_and_doiyenquaxu.py`; mọi gói gửi đã có sẵn ở `svc.rs`:

| Việc | Gói | Nguồn |
|---|---|---|
| Tajima đổi Không nhận kinh nghiệm | 29 `menu(0, 12, 6, 0)` | Service.java:483, VdmqFarm.ensureNoExp |
| Kamakura → VĐMQ | 40 `openMenu(5)`, 29 `menu(0, 5, idx, 0)` (idx theo chữ cmd 63) | Service.java:469/483, VdmqFarm.enter |
| Bảng khu (đếm người) | 36 `openUIZone` **khi đứng ở NPC 13** | Service.java:440, Auto.fieldAB(int) |
| Mua / dùng mặt nạ, phù | 13 `buyItem`, 11 `useItem` | Service.java:373/317, VdmqFarm.Buy |
| Xoá đồ | 14 `saleItem1` | Service.java:355 |

Gói nhận mới: không có; câu `Đã bật/Đã tắt không nhận kinh nghiệm` là -26 (đã bắt qua `Game::capture`), level quái
đọc thêm từ gói quái có sẵn (`Mob.level`). Dữ liệu: tên vật phẩm, tên map, chữ menu tĩnh của NPC (`data.rs`).

Đã học khi chạy thật: mở bảng khu (cmd 36) khi đứng xa NPC 13 thì server cho nhân vật chết (đây chính là cách
"TS" của `Auto.fieldAH`) — đếm người phải đi tới NPC 13 trước.

## 6. Mốc

1. Kết nối + đăng nhập + `AUTO ROSTER` (so với `examples.py`).
2. Vào game, parse me/túi/skill/task/map, in `AUTO NVHN STATUS`.
3. Đi map (về trường, tới Okaza), mở NPC 25.
4. Chuẩn bị (xóa đồ + mua mũ tắt bằng cờ trước).
5. Một vòng nhiệm vụ đủ checklist.
6. Hết nhân vật → hang → nhân vật kế → account kế → marker.
7. Cả `account.csv` trong một process, thử đóng socket một account.
8. Đo RSS/luồng/CPU.

## 7. Build và chạy

```bash
curl --proto '=https' --tlsv1.2 -sSf https://sh.rustup.rs | sh -s -- -y --profile minimal   # một lần, không cần sudo
cd rust/nvhn && ~/.cargo/bin/cargo build --release && ~/.cargo/bin/cargo test --release
cd ../.. && rust/nvhn/target/release/nso-nvhn                 # toàn bộ account.csv, server lấy từ server.conf / NSO_SERVER
rust/nvhn/target/release/nso-nvhn --help                   # cờ: --workers, --proxy, --resume, --only, --limit, --stagger-ms, --no-delete, --no-hat, --stop-after …
rust/nvhn/scripts/run-web-control.sh                       # web điều khiển, xem rust/nvhn/README.md
```

Kết quả: `rust/nvhn/run/<username>/stdout.log` (định dạng dòng như worker Java), `rust/nvhn/run/<username>/worker.done`,
`rust/nvhn/run/worker.done` khi mọi account xong, `rust/nvhn/run/nvhn-errors/<username>.csv`, cache dữ liệu ở `rust/nvhn/run/cache/`.

## 8. Đối chiếu gói tin với client Java

`fake.rs` là một server kịch bản chạy cục bộ: đăng nhập, đồng bộ dữ liệu, 3 nhân vật (một nhân vật đánh quái,
hết MP một lần, nhặt đồ, trả nhiệm vụ, nhận nhiệm vụ thứ hai, hết lượt, vào hang; một nhân vật level 20; một
nhân vật hết lượt hang). Nó ghi lại mọi gói client gửi. Cho cả hai client chạy vào cùng kịch bản rồi so:

```bash
# 1) Java (tài khoản giả, user.home tạm)
rust/nvhn/target/release/nso-nvhn --fake-server 14998 --dump /tmp/java.dump &
(cd optimized-runtime && java -Dnso.optimized=true -Dnso.tick.ms=100 -Dnso.skip.paint=true -Dnso.skip.decorations=true \
   -Dnso.lazy.map=true -Dnso.event.sender=true -Dnso.nvhn.headless=true -Dnso.skip.auto.popup=true \
   -Dnso.server=127.0.0.1:14998 -Duser.home=/tmp/jhome -Dnso.account.file=/tmp/acc.csv -cp /tmp/jw:build/classes OptimizedMain)
# 2) Rust
rust/nvhn/target/release/nso-nvhn --fake-server 14998 --dump /tmp/rust.dump &
NSO_SERVER=127.0.0.1:14998 rust/nvhn/target/release/nso-nvhn --root . --run-dir /tmp/rrun --accounts /tmp/acc.csv
```

Kết quả ngày 2026-12-13 (bỏ qua chuỗi `random` 12 số trong gói login):

| Lần đăng nhập | Java | Rust | Trùng theo thứ tự | Khác |
|---|---|---|---|---|
| 1 (nhân vật đánh quái) | 154 gói | 157 gói | 146 | Rust +3 `loadRMS` (mục 5); 8 tọa độ x trung gian của đợt `charMove` "TS khi hết MP" |
| 2 (level 20) | 13 | 12 | 12 | Java +1 `-28/-120` (xin lại skill, chỉ một lần trong đời worker home) |
| 3 (hết lượt) | 31 | 31 | 31 | không |

Thời lượng lần 1: Java 16,7 s, Rust 16,0 s. Đợt `charMove` lệch là do vòng vật lý `Char.update()` của Java dịch
`cx` thật của nhân vật trước khi `Char.fieldAC` tính các bước 50px; điểm đầu và điểm cuối của đợt đi trùng nhau.
Rust không mô phỏng vòng vật lý đó, chỉ mô phỏng việc báo vị trí khi đứng yên ở tọa độ server vừa đặt
(`Char.java:1000-1013`).
