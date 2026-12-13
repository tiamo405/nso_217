# Prompt: viết lại luồng Nhiệm vụ hàng ngày (NVHN) bằng Rust

> Cách dùng: mở session mới tại gốc repo và gõ
> `Đọc rust/PROMPT_NVHN.md và làm theo toàn bộ nội dung trong đó.`

---

## 1. Bối cảnh

Repo này là client J2ME của Ninja School Online bản 217 (`src/*.java`, khoảng 67 nghìn dòng, tên hàm đã bị obfuscate kiểu `fieldAB`, `gameAA`). Nó đã được gỡ phần vẽ để chạy bot không màn hình. Runtime đang dùng cho nhiệm vụ hàng ngày là `optimized-runtime/`: khi build, nó copy `src/` rồi đè bằng `optimized-runtime/overrides/*.java` và `optimized-runtime/src/*.java`. Khi một file có ở cả hai nơi, bản trong `overrides/` mới là bản đang chạy.

Mô hình hiện tại là **một process cho mỗi worker**, mỗi worker chạy lần lượt các account trong `account.csv` riêng của nó. Lý do phải tách process: gần như toàn bộ state của game nằm trong biến `static` (`Char.myChar`, `GameScr.vMob`, `TileMap.mapID`, `Session_ME.instance`, `Code.*`…), nên một JVM chỉ giữ được một nhân vật. Số đo trong `NATIVE.md` (2026-12-03): mỗi worker tốn khoảng 40MB RAM và 18 luồng khi chạy JVM, khoảng 12MB và 7 luồng khi chạy GraalVM native, CPU 1,2–2,4%.

## 2. Mục tiêu

Viết một chương trình Rust trong thư mục `rust/` làm đúng việc mà `optimized-runtime` đang làm cho NVHN, nhưng **một process chạy đồng thời nhiều account**, mỗi account chỉ là một tác vụ async nhẹ, và mọi dữ liệu không đổi được dùng chung.

Đây là viết lại theo hành vi, không phải dịch từng dòng. Chỉ port những gì luồng NVHN thật sự cần; phần vẽ, hiệu ứng, UI, clan, giao dịch, SMS thì bỏ. Tiêu chí đúng là: gói tin gửi lên server giống client Java về nội dung, thứ tự và nhịp thời gian, và nhân vật làm xong nhiệm vụ.

Mục tiêu tài nguyên, dùng để đo và báo cáo chứ không phải cam kết cứng:

- Số luồng hệ điều hành cố định, không tăng theo số account.
- Mỗi account thêm vào chỉ tốn cỡ vài trăm KB đến khoảng 1MB RAM; 9 account trong `account.csv` chạy cùng lúc dưới khoảng 15MB RSS tổng.
- CPU khi đang đánh quái thấp hơn bản native hiện tại tính trên mỗi account.

## 3. Phạm vi đợt này

Trong phạm vi, theo đúng trình tự mà Java đang chạy:

1. Đọc `account.csv`, kết nối, trao đổi khóa, đăng nhập, đồng bộ dữ liệu, nhận danh sách nhân vật.
2. Với từng nhân vật theo thứ tự ban đầu của danh sách: vào game, bỏ qua nếu level dưới 30.
3. Chuẩn bị (`AutoPrepareNvhn`): bật tự cộng điểm, chọn skill đánh, cấu hình thức ăn, dọn hành trang/rương theo `delllllllllll.txt`, tới trường Okaza (map 72) mua và dùng thức ăn, kiểm tra Mũ Noel, về trường của phái, lưu tọa độ ở NPC 5.
4. Vòng NVHN (`AutoNvhn`): nhận nhiệm vụ ở NPC 25, đi tới map nhiệm vụ, đánh đúng loại quái tới đủ số lượng, về trường trả, lặp tới khi hết 20 lần hoặc server báo hết.
5. Sau NVHN (`AutoEnterCave`): vào hang qua Kanata rồi chuyển nhân vật. Lật thẻ (`AutoFlipNvhn`) đang bị tắt trong Java nên không cần port.
6. Chuyển nhân vật, chuyển account, tự kết nối lại khi rớt mạng, ghi marker khi xong hết.

Ngoài phạm vi: tà thú, các thư mục `uplevel*`, giftcode, giao dịch, `web_control`, Windows, proxy. Với proxy, chỉ cần để chỗ kết nối TCP đủ tách bạch để sau này gắn proxy theo từng account.

## 4. Tài liệu và mã nguồn cần đọc trước

Đọc theo thứ tự này trước khi lên kế hoạch:

| File | Vai trò |
|---|---|
| `AUTO_NVHN_NPC25.md` | Mapping menu NPC 25 và các lỗi đã từng gặp. Bắt buộc đọc, phần 7 là checklist nghiệm thu. |
| `src/AutoNvhn.java` | State machine NVHN. |
| `optimized-runtime/overrides/AutoPrepareNvhn.java` | Bước chuẩn bị (bản đang chạy, khác bản trong `src/`). |
| `src/AccountAutoManager.java` | Xoay account/nhân vật, kết nối lại, điều kiện bỏ qua, marker `worker.done`, CSV lỗi. |
| `src/AutoEnterCave.java` | Vào hang sau khi hết nhiệm vụ. |
| `optimized-runtime/overrides/Auto.java` | Lớp cha: đi map (`fieldAA(map, zone, x, y)`), chọn và áp sát quái, đánh. |
| `src/Code.java` | Vòng lặp auto (`run()` từ dòng 426): tick, dùng thuốc, thức ăn, nhặt đồ, xử lý chết. |
| `optimized-runtime/overrides/TileMap.java` | Bảng nối map `fieldBZ` (từ dòng 62), tìm đường `fieldAK` (dòng 1288), đọc file `src/map/<id>`, các hàm truy vấn ô đất. |
| `src/Char.java` dòng 10057–10182 | `fieldAM` (lấy TaskOrder), `fieldAC`/`fieldAD` (di chuyển trong map). |
| `src/Session_ME.java`, `src/MessageCollector.java`, `src/Sender.java`, `src/Message.java` | Tầng mạng. |
| `src/Service.java` | Mọi gói tin gửi đi. |
| `src/Controller.java` | Mọi gói tin nhận về. Đoạn đăng nhập và đồng bộ dữ liệu nằm quanh dòng 2920–3620. |
| `hoatdong.py` dòng 245–436 | Bản Python gọn của bắt tay, mã hóa, đăng nhập, chọn nhân vật. Dùng để đối chiếu nhanh. |
| `SOCKET_ENCRYPTION_ANALYSIS.md`, `DOC_NSO_CLIENT.md` | Tài liệu cũ, tham khảo, có thể lệch so với code. |

`GameScr.java` (gần 20 nghìn dòng), `Char.java` (10 nghìn) và `Controller.java` (6 nghìn) quá lớn để đọc hết. Hãy lần theo lời gọi từ các file ở trên và chỉ đọc đúng hàm cần. `CLAUDE.md` của repo quy định giao việc quét diện rộng cho `agy-scout`; hãy làm vậy với các câu hỏi kiểu "liệt kê mọi cmd mà Controller xử lý và trường của chúng", rồi tự mở lại đúng dòng để kiểm chứng trước khi dựa vào.

## 5. Những điều tôi đã kiểm chứng trong code

Phần này để bạn khỏi phải dò lại. Nếu code nói khác thì tin code.

**Khung gói tin** (`Session_ME.writeMessage`, `MessageCollector.run`):

- Gói tin là `cmd (1 byte) + độ dài (2 byte big-endian) + payload`.
- Sau khi kết nối, client gửi cmd `-27` với độ dài 0, không mã hóa. Server trả cmd `-27`, payload là `n (1 byte) + n byte khóa`. Khóa thật có được bằng cách XOR dồn: `key[i+1] ^= key[i]`.
- Từ đó mọi byte (cả cmd, cả hai byte độ dài, cả payload) được XOR với khóa. Có hai con trỏ vòng riêng biệt, một cho chiều gửi và một cho chiều nhận.
- Chiều nhận: nếu cmd sau giải mã là `-32` thì đó là gói lớn, đọc tiếp 1 byte cmd thật và 4 byte độ dài.
- Chiều gửi: cmd `-31` ghi độ dài không mã hóa (xem `writeMessage`).
- Chuỗi dùng `writeUTF`/`readUTF` của Java (modified UTF-8, 2 byte độ dài phía trước).

**Đăng nhập** (`Service.login`, `Service.setClientType`, `AccountAutoManager.loginCurrentAccount`): gọi `setClientType()` trước, rồi gửi gói đăng nhập với version `"2.1.7"`. Gói đăng nhập có thêm một chuỗi khóa client ở cuối (`Service.java` dòng 78–94), gửi đúng như Java. Các script Python của repo (`hoatdong.py`) dùng một biến thể khác (version `"4.1.1"`, client type khác, không có chuỗi khóa); lấy bản Java làm chuẩn vì đó là bản đang chạy NVHN.

**Đồng bộ dữ liệu**: sau đăng nhập server gửi sub-cmd `-123` kèm bốn số version (data, map, skill, item). Client so với version đang giữ, yêu cầu tải lại phần lệch, rồi gửi `clientOk` (cmd `-101`). Log mẫu cho thấy client Java báo version `0/0/0/0`, tức là đang tải lại toàn bộ ở mỗi lần đăng nhập. Bản cache của Java nằm ở `<user.home>/.nso-headless-rms/*.rs`.

**Menu NPC**: `GameScr.fieldAB(npcId, menuIndex, actionIndex)` rốt cuộc gọi `Service.menu((byte)0, npcId, menuIndex, actionIndex)`. `GameScr.fieldGH` là số menu động server gửi đứng trước nhóm menu tĩnh, được cập nhật ở `Controller.java` dòng 1628. Không được hardcode bằng 0. Chi tiết trong `AUTO_NVHN_NPC25.md`.

**Di chuyển trong map** (`Char.fieldAC`): không mô phỏng vật lý theo từng tick. Bot gửi liên tiếp các gói `charMove` cách nhau 50 pixel theo trục x, tra độ cao mặt đất từ dữ liệu ô đất, rồi gán thẳng tọa độ đích. Vì vậy Rust cần dữ liệu ô đất và các hàm truy vấn va chạm của `TileMap`, nhưng không cần vòng lặp vật lý của `Char`.

**Đi giữa các map** (`TileMap.fieldAK`): Dijkstra trên bảng nối map tĩnh `fieldBZ`. Chỉ số của map kề trong `fieldBZ[map]` chính là chỉ số cổng chuyển map. Một số cạnh không phải cổng mà là dịch chuyển qua menu NPC, được mã hóa bằng các bit cao trong một số int (npc ở bit 24–30, menuIndex ở bit 20–23, actionIndex ở bit 16–19). Cạnh từ trường tới map nhiệm vụ chính là nút "Đi làm NV" của NPC 25. Có các điều kiện chặn theo tiến trình nhiệm vụ chính tuyến (`ctaskId`).

**Trường theo phái**: `classId <= 2` là map 1, `<= 4` là map 27, còn lại là map 72.

**Luồng trong Java**: mỗi worker có luồng tick `MotherCanvas` (80–100ms), luồng auto `Code.run`, luồng đọc `MessageCollector`, luồng gửi `Sender`, các luồng giám sát kết nối, cộng thêm luồng tạm cho mỗi lần đổi map, đổi khu, đăng nhập lại.

**Log mà công cụ khác đang đọc**: `web_control/workerdetail.py`, `optimized-runtime/scripts/status_workers_json.py` và `supervise-workers.sh` parse các dòng `AUTO NVHN STATUS: username=… nv=… level=… map=…(…) state=… nvhn=a/20 progress=x/y …`, `AUTO ROSTER: chars=tên:level:phái|…`, `AUTO NVHN: chọn nhân vật …`, `AUTO NVHN: chuẩn bị nhân vật …`, và marker `worker.done`. Log mẫu của Java, nếu còn, nằm ở `optimized-runtime/workers/worker-01/stdout.log`.

## 6. Kiến trúc đích

Đây là hướng tôi muốn, bạn được điều chỉnh sau khi đọc code nhưng phải nêu lý do trong kế hoạch.

- **Một runtime async** (tokio) với số luồng nhỏ và cố định. Mỗi account là một task. Không tạo luồng hệ điều hành theo account, không tạo luồng tạm cho đổi map hay kết nối lại; các chỗ Java dùng `Thread.sleep` hoặc `wait/notify` trở thành `sleep` async hoặc chờ sự kiện.
- **Không dùng state toàn cục có thể thay đổi.** Mọi thứ Java để trong `static` mà thuộc về một nhân vật (nhân vật, túi đồ, quái/NPC/vật phẩm trên map hiện tại, map hiện tại, `fieldGH`, trạng thái auto, khóa mã hóa và hai con trỏ) nằm trong một struct theo account.
- **Dữ liệu bất biến dùng chung qua `Arc`, nạp một lần cho cả process**: bảng nối map, dữ liệu ô đất của từng map (nạp lười khi có account đầu tiên bước vào map đó), template quái/vật phẩm/skill/NPC nhận từ server, danh sách ID cần xóa trong `delllllllllll.txt`, cấu hình.
- **Tải dữ liệu từ server một lần.** Kiểm tra trong `Controller.java` xem client báo version cho server thế nào. Nếu được, lưu bốn khối dữ liệu xuống đĩa theo version và dùng chung cho mọi account, để chỉ account đầu tiên phải tải. Các account khác chờ account đầu tải xong chứ không tải song song. Nếu giao thức không cho phép bỏ qua bước tải, vẫn chỉ parse một lần và bỏ qua payload ở các account sau.
- **Chỉ parse gói tin mà logic cần.** Gói nào không dùng thì bỏ qua cả payload; khung có độ dài nên việc này an toàn. Gói chưa biết thì bỏ qua và đếm, không coi là lỗi.
- **Tiết kiệm cấp phát**: dùng lại buffer đọc/ghi theo kết nối, không giữ tên hay mô tả dạng chuỗi nếu logic không đọc, dùng kiểu số nhỏ vừa đủ cho các bảng lớn.
- **Cô lập lỗi theo account.** Một account lỗi parse, rớt mạng hay panic thì chỉ account đó kết nối lại hoặc bị bỏ qua; các account khác không bị ảnh hưởng.
- **Giữ nhịp như client thật.** Tick auto khoảng 100ms, và các khoảng chờ có trong Java (700ms, 1200ms, 1500ms, chờ đổi map…) giữ nguyên. Tối ưu ở đây là bớt RAM và CPU, không phải gửi gói nhanh hơn. Đăng nhập các account giãn cách nhau (Java đang giãn 3–30 giây giữa các worker), có tham số cho khoảng giãn và số account chạy đồng thời tối đa.
- **Log tương thích.** Giữ nguyên chữ của các dòng nêu ở mục 5. Vì nhiều account chung một process, ghi log riêng từng account vào `rust/run/<username>/stdout.log` với định dạng dòng như Java, kèm marker hoàn tất tương đương `worker.done`, để các công cụ hiện có vẫn đọc được. Không bao giờ ghi mật khẩu vào log.

## 7. Cách làm

Lên kế hoạch trước, ghi ngắn gọn vào `rust/PLAN.md` (cấu trúc module, danh sách cmd nhận/gửi cần port kèm `file:dòng` nguồn, thứ tự các mốc). Viết xong thì làm tiếp luôn, không cần chờ tôi duyệt.

Làm theo từng mốc. Mỗi mốc phải chạy thật với server và có log chứng minh trước khi sang mốc sau:

1. **Kết nối và đăng nhập**: một account, ra được dòng `AUTO ROSTER` khớp với kết quả của `python3 examples.py`.
2. **Vào game**: chọn nhân vật, parse đủ thông tin nhân vật, túi đồ, skill, danh sách nhiệm vụ, dữ liệu map đang đứng. In một dòng `AUTO NVHN STATUS` có số liệu hợp lý.
3. **Đi lại và NPC**: đi được từ map bất kỳ về trường của phái và tới Okaza; mở menu NPC 25 và đọc đúng `fieldGH`.
4. **Chuẩn bị**: chạy trọn bước chuẩn bị. Riêng hai việc xóa đồ và mua Mũ Noel để sau cùng (xem mục 8).
5. **Một vòng nhiệm vụ hoàn chỉnh**: đúng checklist ở phần 7 của `AUTO_NVHN_NPC25.md` — nhận `0/x`, rời trường, tiến độ tăng, đủ `x/x`, về trường, nhận nhiệm vụ mới.
6. **Trọn một nhân vật rồi xoay vòng**: hết 20 lần hoặc gặp thông báo hết lượt, vào hang, sang nhân vật kế, sang account kế, ghi marker khi xong.
7. **Nhiều account**: chạy toàn bộ `account.csv` trong một process. Thử rút mạng giả (đóng socket của một account) để kiểm tra kết nối lại không ảnh hưởng account khác.
8. **Đo**: RSS, số luồng, %CPU của process Rust khi cả 9 account đang đánh quái (`ps -o rss,nlwp,pcpu`), so với số trong `NATIVE.md`.

Viết unit test cho những phần thuần logic không cần server: mã hóa và khung gói tin, đọc/ghi modified UTF-8, đọc file map và truy vấn ô đất, tìm đường trên bảng nối map (so kết quả với vài tuyến tính tay từ `fieldBZ`), parse `account.csv`.

## 8. Ràng buộc và điều cần biết khi test

- **Chỉ viết trong `rust/`.** Không sửa `src/`, `optimized-runtime/`, các script và thư mục runtime khác; bản Java vẫn đang được dùng thật. Ngoại lệ duy nhất là `.gitignore`: file này đang có `*.rs` (để chặn file cache RecordStore của Java) nên sẽ bỏ qua toàn bộ mã Rust. Thêm ngoại lệ `!rust/**/*.rs`, và thêm `rust/target/`, `rust/run/` vào danh sách bỏ qua.
- **Máy chưa cài Rust.** Cài bằng `rustup` vào thư mục người dùng, không dùng sudo. Nếu cần sudo cho việc gì thì dừng lại hỏi.
- **Server và account.** Server lấy từ `server.conf` (dòng `NSO_SERVER=host:port`), biến môi trường `NSO_SERVER` ghi đè. `account.csv` ở gốc repo có dòng tiêu đề `username,password` và 9 account. Bỏ qua dòng trống và dòng bắt đầu bằng `#`. File này chứa mật khẩu thật: không commit, không in ra, không gửi đi đâu.
- **Không chạy hai client trên cùng một account.** Server sẽ đá kết nối cũ. Trước mỗi lần test, kiểm tra có process `OptimizedMain` hay `nso-optimized` nào đang chạy không; nếu có thì đừng tự tắt mà hỏi tôi.
- **Hạn mức 20 nhiệm vụ mỗi ngày cho mỗi nhân vật là thật.** Mỗi lần test đều tiêu hạn mức. Dùng một account cho các mốc 1–5, giữ các account còn lại cho mốc 6–8. Nếu nhân vật đã hết lượt trong ngày thì kiểm tra nhánh xử lý thông báo "Hôm nay con đã làm hết nhiệm vụ ta giao", ghi rõ trong báo cáo là vòng đầy đủ chưa kiểm được, rồi chuyển sang nhân vật hoặc account khác.
- **Một số thao tác không hoàn tác được trên account thật**: xóa vật phẩm theo `delllllllllll.txt` (gọi `saleItem1`), mua thức ăn, mua Mũ Noel. Port đúng từng ID và từng chỉ số như Java. Thêm cờ dòng lệnh để tắt riêng việc xóa đồ và mua mũ; chạy các mốc đầu với cờ tắt, chỉ bật sau khi đã chắc chắn việc đọc túi đồ là đúng (so số ô trống và danh sách vật phẩm với log Java).
- **Không suy diễn giao thức.** Mọi gói tin gửi đi phải có nguồn là một hàm cụ thể trong `Service.java`. Khi server trả về điều không hiểu, đọc lại `Controller.java` thay vì thử các biến thể gói tin lên server thật.
- **Không commit, không push** trừ khi tôi yêu cầu.

Chỉ dừng lại hỏi khi thật sự không đi tiếp được: server không kết nối được, mọi account đều sai mật khẩu hoặc bị khóa, cần sudo, hoặc có worker Java đang chạy trên các account cần test. Các lỗi thông thường thì tự chẩn đoán và làm tiếp.

## 9. Kết quả cần báo lại

Khi xong, hoặc khi phải dừng, báo cho tôi:

- Mốc nào đã chạy thật với server, kèm vài dòng log chứng minh; mốc nào chưa và vì sao.
- Bảng số đo RAM, số luồng, CPU của bản Rust với số account tương ứng, đặt cạnh số của Java.
- Những chỗ hành vi khác bản Java, kể cả khác có chủ ý.
- Phần nào bạn đã kiểm chứng bằng chạy thật, phần nào mới chỉ suy ra từ đọc code.
- Lệnh build và lệnh chạy.
