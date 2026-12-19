# Báo cáo review & kiểm thử — CMP381 (Bài 2–7)

Ngày kiểm thử: 19/12/2026 · macOS 15.7.3 (arm64) · Temurin JDK 25.0.5.1, `javac.source/target=21`
Phạm vi: `ThucHanh2` … `ThucHanh7`, đối chiếu `CMP381.md` (Bài 2 dòng 467–577, Bài 3 578–724, Bài 4 725–857, Bài 5 858–1649, Bài 6 1650–1998, Bài 7 1999–2130) và các hình trong `hinh-anh/`.

*Ghi chú cập nhật 19/12/2026: mục 1–7 là báo cáo của lần review trước. Sau đó 4.2.1 đã được sửa lại theo đúng mẫu SingleThread của giáo trình (mục 8), 4.2.2 đã được sửa lại theo đúng mẫu MultiThread của giáo trình (mục 9), nút **Start** của 4.2.1 đã được sửa để spam click trong lúc đang chạy không tạo lượt xếp hàng (mục 10), và cách vẽ của 4.2.2 đã được sửa để banh không bị cắt thành vệt vuông/không giật khi spam nhiều banh (mục 11); các mục 8–11 thay thế mô tả 4.2.1/4.2.2 cũ ở các mục 1, 2, 3, 7.*

## 1. Kết quả kiểm thử tự động (headless)

Chạy sạch (`rm -rf build`, biên dịch lại toàn bộ) và lặp lại 2 lần, tất cả exit 0:

| Project | TestSuite | Kết quả | Ghi chú thay đổi so với trước review |
|---|---|---:|---|
| ThucHanh2 | 21 pass, 0 fail | PASS | +1 test dấu phân cách thừa; `MangIO` bỏ token rỗng; siết assertion mảng 0/1/2 |
| ThucHanh3 | 41 pass, 0 fail | PASS | không đổi code; bổ sung ghi chú DNS trong README |
| ThucHanh4 | 31 pass, 0 fail | PASS | +13 test: luồng banh bật/dừng/bật lại, 3 reader, đồng bộ có reader song song, khóa cross-instance, dòng duy nhất |
| ThucHanh5 | 59 pass, 0 fail | PASS | +7 test: FTP từ chối tên xấu/trùng thư mục nhưng giữ phiên, 4 phép toán qua socket, trạng thái SocketInfo |
| ThucHanh6 | 53 pass, 0 fail | PASS | +6 test: mất READY, mất DONE (relay UDP), lỗi giữa chừng giữ file cũ/xóa file tạm, cổng 70000, host rỗng |
| ThucHanh7 | 30 pass, 0 fail | PASS | +6 test biên ATM: thiếu thông tin, lãi suất ngoài 0..100, biên 0/100, gửi/rút 0 hoặc âm, rút vượt số dư không đổi trạng thái |
| **Tổng** | **235 pass, 0 fail** | **PASS** | |

37 file `.form` đều parse XML hợp lệ; `nbproject/project.properties` các bài đều `javac.source=21`, `javac.target=21`.

## 2. Kiểm thử bằng DSH computer use (GUI thật)

Đã dùng DSH CUA trên cửa sổ Java Swing thật: đọc accessibility tree, bấm nút bằng `invoke`, nhập liệu bằng bàn phím app-level, đọc ô kết quả/trạng thái/hộp thoại `JOptionPane`, kiểm tra file trên đĩa bằng shell. Chi tiết từng ca nằm ở mục **DSH computer use** trong `TEST_CASES.md` của từng bài.

| Bài | Nội dung đã chạy bằng CUA | Kết quả |
|---|---|---|
| 2 | 2.1 liệt kê + lọc; mở hộp thoại Chọn đường dẫn (Cancel); 2.2 ghi/đọc nhị phân + văn bản; 2.3.1 tạo/lọc phân số; 2.3.2 tách 250 số → `Mang.txt` | PASS |
| 3 | 3.2.1 IPv4/IPv6/sai; 3.2.2 google/localhost/lỗi; 3.2.3 reverse IP; 3.2.4 IP máy; 3.2.5 4 loại + lỗi; 3.2.6 cùng/khác/URL/lỗi; subnet /25, /0, /32, /33, octet 256 | PASS |
| 4 | 4.2.1 Start×2 (vẫn 1 banh) + Stop; 4.2.2 Start→3, Start→6, Stop→6; 4.3.1 ghi 3 file; 4.3.2 đọc 30 dòng + nội dung; 4.3.3 đồng bộ 60 dòng | PASS |
| 5 | 5.3.1 gửi chuỗi + cổng đóng; 5.3.2 +,−,×,÷ (7/2→3.5), chia 0, số sai; 5.3.3 chat hai app; 5.3.4 quét cổng mở/đóng/khoảng sai; 5.3.5 cục bộ + kết nối 5001/5900; 5.3.6 FTP đăng nhập/tải/upload/sai mật khẩu/traversal/từ chối tên thư mục rồi tải tiếp | PASS |
| 6 | 6.2.1 chữ hoa + cổng sai; 6.2.2 7+6, 7×6, 7/2→3.5, 5/0; 6.2.3 chat hai app; 6.2.4 multicast hai app; 6.3.1 receiver+sender 8000 byte, sha256 khớp; 6.3.2 tự nhận multicast + nhóm sai | PASS |
| 7 | 7.2.1 28+(−9)=19, 3/4+1/6=11/12, mẫu 0; 7.2.2 thêm An, gửi 100, rút 40, rút 999, lịch sử, tìm, sai mật khẩu, đúng lại | PASS |

Ghi chú CUA: các lần chạy sau tinh chỉnh tập trung vào phần đã sửa (toàn bộ Bài 4; 5.3.2/5.3.5/5.3.6; 6.2.1/6.2.2/6.2.3/6.3.1). Ảnh chụp cửa sổ CUA bị `CAPTURE_BUSY` sau vài lần đầu nên việc xác minh chủ yếu dựa trên accessibility tree, text field/hộp thoại và file thực tế; không có bộ ảnh PNG mới cho mọi form.

## 3. Các lỗi/điểm yếu đã sửa

### Bài 2
- `MangIO.tach`: `",1;2, 3;"` trước đây lỗi vì token rỗng đầu tiên; nay bỏ qua token rỗng. Bổ sung test biên mảng 0/1/2/chỉ mục 0.

### Bài 4 (một phần thay đổi code do reviewer đề xuất, đã review + build + test lại)
- `FrmSingleBall`: trước đây mỗi lần Start tạo thêm banh + thread → không còn là SingleThread. Nay tối đa một `Ball`/một thread; Start lại khi đang chạy không tạo thêm; Stop gỡ banh. TestSuite kiểm tra `batDau()`, `dung()`, bật lại, biên trái/trên/dưới.
- `FrmMultiBall`: Start lần 2 trước đây thay thế banh cũ; nay cộng thêm banh (3 → 6) đúng ý "nhấp nhiều lần vào Start".
- `Ball`: đồng bộ hóa state, cập nhật Swing trên EDT bằng `invokeLater`; `batDau()`/`dung()` chờ thread cũ kết thúc.
- `FrmDongBo`: reader trước đây có thể chưa đọc dòng nào nhưng status vẫn báo "đọc đồng bộ 60 dòng" (lấy nhầm `cuoi.size()`). Nay status báo **tổng số dòng reader thực đọc** qua các snapshot; `FileSync` dùng khóa static để instance khác cũng tôn trọng. CUA sau tinh chỉnh tiếp tục bắt được trường hợp chỉ đọc 39 dòng do thoát trước snapshot cuối — đã sửa để reader luôn đọc thêm snapshot bắt đầu sau khi writer join; đo lại 5 lần liên tiếp đều 60 dòng, lần chạy lại sau khôi phục quyền ghi ra 106 dòng (luôn >= 60).
- `FrmFileTReader`: hiển thị nội dung đọc được trong text area, phân biệt file rỗng với file lỗi/thiếu (`FileTReader.loi()`); `FrmFileTWrite`/`FrmDongBo` gom lỗi từ worker thay vì báo thành công.
- `FileTWrite`/`FileTReader`/`FileSync`: bổ sung `main()` theo yêu cầu đề ("Viết hàm main tạo 3 đối tượng…").

### Bài 5
- `FtpServer`: upload từng bị lệch giao thức khi server từ chối tên xấu (server trả `LOI` trước khi đọc độ dài/payload, client vẫn gửi payload). Nay server **luôn đọc hết payload** vào file tạm, rồi mới kiểm tra tên, từ chối thư mục trùng tên, rồi `move` thay thế; từ chối tên xấu/đường dẫn thoát gốc/trùng thư mục không làm lệch phiên. Có test raw protocol kiểm tra tải tiếp sau khi bị từ chối.
- `SocketInfo.thongTinCucBo`: bỏ câu "đang mở và chờ kết nối" khi socket tạm đã đóng; nay ghi rõ "socket tạm đã đóng sau khi đọc thông tin".
- `TcpCalculatorServer.tinh`: phép chia trả về `float` giống code mẫu sách (`7 / 2` → `3.5`, `7 / 5` → `1.4`), thay vì chia nguyên.
- `ThucHanh5` (cửa sổ chính): đặt kích thước 1000×680 để form FTP rộng không bị cắt.
- README: sửa mô tả CSDL/jar JDBC cho đúng thực tế repo (không kèm driver, chế độ CSDL chưa kiểm chứng).

### Bài 6
- `UdpFileReceiver`: xử lý `START` lặp lại (trả lại `READY`) khi `READY` bị mất; ghi file tạm rồi `move` thay thế nên lỗi giữa chừng giữ nguyên file cũ và dọn file tạm; chịu được mất `END` sau khi đã nhận đủ byte.
- `UdpFileSender`: `END/DONE` best-effort sau khi mọi DATA đã được ACK (không còn báo lỗi giả khi `DONE` mất); validate cổng/host.
- `PhepTinh`: phép chia trả `float` theo sách (`7/2` → `3.5`).
- `UdpClient`, `ChatPeer`, `FrmFileTransfer`: chặn host rỗng (không rơi về loopback) và cổng ngoài 1..65535, báo lỗi thay vì ném `IllegalArgumentException` làm chết worker.
- Test mới dùng relay UDP mô phỏng mất `READY`/`DONE` và kiểm tra file cũ/file tạm.

### Bài 7
- Bổ sung 6 test biên ATM còn thiếu (thiếu thông tin, lãi suất ngoài 0..100, biên 0/100, gửi/rút 0 hoặc âm, rút vượt số dư không đổi số dư/lịch sử). Sửa lại mô tả test trong `TEST_CASES.md` cho khớp số test thực tế.

## 4. Chưa kiểm chứng / giới hạn còn lại
- FTP xác thực bằng MariaDB thật (`FtpAuthDatabase`): máy không chạy MariaDB, repo không còn driver JDBC (`ThucHanh1` đã xoá) → chưa chạy; form mặc định dùng demo `tu/tu` đã kiểm chứng bằng CUA. Nếu dùng CSDL cần thêm driver vào classpath và đối chiếu tên cột `duongdan`/`path` với schema lớp.
- Chưa build bằng Ant (máy không có Ant), chưa chạy trên Ubuntu/Windows.
- Chat/multicast hai máy LAN thật: chỉ kiểm tra bằng hai process trên cùng máy (loopback); multicast dùng interface mặc định, TTL=1.
- Layout sau khi thêm text area vào `FrmFileTReader` chưa render lại PNG; đã thấy control và nội dung qua CUA.
- Một số ca lỗi biên chỉ kiểm bằng headless TestSuite (không lặp lại bằng CUA), ghi rõ trong `TEST_CASES.md`.
- Các thay đổi đang nằm trong working tree (nhánh `bai7-rmi`), **chưa commit/push** theo quy tắc chỉ commit khi được yêu cầu.

## 5. File tài liệu đã cập nhật
- `AGENTS.md` — cập nhật trạng thái repo (ThucHanh2..7 có trong working tree).
- `ThucHanh2..7/README.md` — số test kỳ vọng, mô tả hành vi đã sửa, kết quả CUA.
- `ThucHanh2..7/TEST_CASES.md` — bảng kết quả CUA thật + các ca hồi quy mới.

## 6. Những điểm review còn tồn tại (chưa sửa, mức thấp/ngoài phạm vi lab)
- **Bài 2:** `MangIO.tach` giả định file đầu vào là văn bản số nguyên (đề không nêu rõ định dạng); đã ghi chú trong README. TestSuite không đọc file `.form` nên không tự phát hiện lệch `.form`/`.java` — lỗi này được kiểm bằng CUA + parse XML thủ công. Một số form gọi I/O/DNS trực tiếp trên EDT (chấp nhận cho lab).
- **Bài 3:** `loaiDiaChi` coi "địa chỉ cục bộ" = IP của chính máy (`equals(getLocalHost())`) như code mẫu sách, không phải `isSiteLocalAddress()`; đã ghi rõ trong TEST_CASES. `cungIP` so sánh đúng tập IP (không phải subset); `tenMienCuaIP` trả lại IP nếu không có PTR.
- **Bài 5:** `FrmFtpClient` chưa có busy guard — bấm đúp Login/Tải/Upload có thể gửi hai lệnh song song trên cùng socket (nên bấm chờ trạng thái). `ChatPeer` chưa đóng `ServerSocket` sau khi accept (chỉ đóng khi `dong()`); chấp nhận 1 listener tới khi đóng form. Xác thực CSDL chưa chạy được do thiếu driver/MariaDB.
- **Bài 6:** `FrmChat.gui`/`FrmMulticastChat.gui` và ngắt kết nối multicast chưa hoàn toàn rời EDT; `FrmMulticastChat` chưa chống bấm Kết nối đúp trong lúc join; `UdpServer` giữ tham chiếu Thread đã xong đến khi close; `6.3.2` là one-shot gửi-rồi-nhận-một-gói (loopback multicast khiến form thường nhận lại tin của chính mình) — đúng phạm vi minh họa, chưa phải listener liên tục.
- **Bài 7:** ATM xác thực bằng tên + mật khẩu; phương án "hoặc CMND" của đề chưa làm (README đã nêu). Một số exception runtime khác ngoài `IllegalArgumentException` trong worker RMI chưa được bắt riêng.

## 7. Chạy lại CUA toàn bộ lần 2 (macOS, 19/12/2026, sau khi goal hoàn tất)

Đã chạy lại kịch bản DSH computer use từ đầu cho cả 6 bài trên build sạch mới nhất (sau khi chạy lại TestSuite headless 235 pass): 92 bước kiểm tra CUA được ghi nhận, không lỗi.

| Bài | Số bước CUA | Nội dung chính đã chạy lại |
|---|---:|---|
| 2 | 10 | 2.1 liệt kê + lọc + hộp thoại chọn đường dẫn; 2.2 ghi/đọc nhị phân & văn bản; 2.3.1 tạo 20 phân số + lọc mẫu nguyên tố; 2.3.2 tách 250 số thành 3 mảng |
| 3 | 20 | 3.2.1 IPv4/IPv6/sai; 3.2.2 google 16 IP + localhost 2 IP; 3.2.3 reverse; 3.2.4 IP máy 192.168.1.55; 3.2.5 loopback/multicast/localhost/không đặc biệt; 3.2.6 cùng/khác/sai; subnet /25, /0, /32, /33 |
| 4 | 9 | 4.2.1 Start×2 vẫn 1 banh + Stop; 4.2.2 Start→3, Start→6, Stop→6; 4.3.1 ghi 3 file; 4.3.2 đọc 30 dòng + text area; 4.3.3 đồng bộ 60 dòng (reader đọc 97 dòng) |
| 5 | 21 | 5.3.1 chữ hoa (mặc định + có dấu); 5.3.2 7+5=12, 7/2=3.5; 5.3.3 chat hai app; 5.3.4 quét 5000–5005 và khoảng 100..99; 5.3.5 cục bộ + kết nối 5001/5900; 5.3.6 login/tải 13 byte/upload 24 byte/từ chối tên thư mục sub rồi tải tiếp |
| 6 | 20 | 6.2.1 chữ hoa; 6.2.2 7*6=42, 7/2=3.5; 6.2.3 chat UDP hai app; 6.2.4 multicast chat hai app; 6.3.1 truyền file 7800 byte sha256 khớp; 6.3.2 multicast một tin + nhóm 127.0.0.1 báo lỗi |
| 7 | 12 | 7.2.1 28+(−9)=19, 3/4+1/6=11/12, mẫu 0; 7.2.2 thêm An, gửi 100→100, rút 40→60, rút 999→không đủ, lịch sử 2 giao dịch, tìm An, sai mật khẩu cả tìm & lịch sử, đúng lại |
| **Tổng** | **92** | **Tất cả đúng kỳ vọng** |

Đã đóng toàn bộ app/server thử nghiệm; không còn tiến trình Java nào của lab chạy nền.

## 8. Cập nhật sau khi sửa 4.2.1 theo giáo trình (19/12/2026)

- `Ball` (`ThucHanh4/src/thuchanh4/Ball.java`) trở lại đúng mẫu SingleThread: `Ball(JPanel p)`, `draw()`, `move()`, `bounce()`; không kế thừa `Thread`/`JPanel`, không tạo luồng. `bounce()` chạy 1000 bước, `Thread.sleep(5)` ngay trên luồng gọi nên EDT bị chiếm trong lúc banh chạy.
- `FrmSingleBall` chỉ còn canvas `JPanel` 400×250 nền `[240,240,240]` và nút **Start** (bỏ Stop/Thoát/ô trạng thái). Handler tạo `new Ball(canvas)` rồi gọi `bounce()` đồng bộ như sách.
- Sửa lỗi mẫu: `fillOval` dùng `XSIZE` thay vì `dx`; xoá banh cũ bằng tô màu nền thay vì XOR (XOR bằng `Color.CYAN` hoặc màu nền đều để lại vệt trên macOS); trả chế độ vẽ thường, vẽ banh màu đen; xoá toàn canvas khi bắt đầu `bounce()` để các cú bấm Start xếp hàng không tích banh tĩnh cũ.
- Phần đa luồng của 4.2.2 từng được tách nguyên trạng sang lớp package-private `BallChay` ở lần sửa này; xem mục 9 — `BallChay` đã bị xoá khi 4.2.2 được làm lại theo giáo trình.
- Test headless tại thời điểm mục 8: **33 pass, 0 fail** (thay cho 31 pass ghi ở mục 1); gồm 4 ca mới cho `Ball` + 5 ca chuyển tên cho `BallChay` và các ca còn lại giữ nguyên. Render `FrmSingleBall` và chạy CUA thật trên macOS: chỉ có Start; banh đen di chuyển sạch không vệt; bấm Start thêm 2 lần khi đang chạy cho kết quả tuần tự, mỗi thời điểm một banh, đến ~40 s thì xong và app phản hồi. Chi tiết ở `ThucHanh4/README.md` và `ThucHanh4/TEST_CASES.md`. Số pass hiện hành sau mục 9 là 28 (thay các ca `BallChay`/`Balls` cũ bằng 6 ca `Balls` theo mẫu sách).

## 9. Cập nhật sau khi sửa 4.2.2 theo giáo trình (19/12/2026)

- `Balls` (`ThucHanh4/src/thuchanh4/Balls.java`) trở lại đúng mẫu MultiThread (trang 46–49): `Balls extends Thread`, `Balls(JPanel p)`, `box`, `XSIZE`/`YSIZE` = 10, `x = y = 0`, `dx = dy = 2`, `draw()`/`move()`/`run()`; `run()` lặp 5000 bước `move()` với `sleep(1)`, gián đoạn hiện `JOptionPane` `"Thong bao loi"` như sách. Lớp `BallChay` và panel quản lý danh sách banh trước đây đã xoá.
- `FrmMultiBall` chỉ còn canvas `JPanel` 400×250 nền `[240,240,240]` và nút **Start** rộng hết chiều ngang (bỏ ô số banh, Stop/Thoát, ô trạng thái, `khung`). Handler tạo `Balls b1 = new Balls(canvas)` rồi gọi `b1.start()`; mỗi lần bấm thêm một luồng chạy song song trên cùng canvas, tự kết thúc sau 5000 bước, không có nút dừng như sách.
- Sửa lỗi mẫu giống mục 8: `fillOval` dùng `XSIZE, YSIZE` thay vì `dx, XSIZE`; xoá banh cũ bằng tô màu nền thay vì XOR `Color.GREEN` (để lại vệt trên macOS), vẽ banh màu đen 10×10. `draw()` không xoá toàn canvas như 4.2.1 vì nhiều luồng dùng chung canvas. Thêm chốt `getGraphics() == null` khi canvas đã đóng để đóng form lúc banh đang chạy không in `NullPointerException`. Các banh đều xuất phát `(0,0)` cùng `dx = dy = 2` như sách nên nằm trên cùng quỹ đạo, lệch theo thời điểm bấm Start; khi chồng lên nhau sẽ xoá lẫn một phần trong thoáng chốc.
- Test headless hiện hành của `ThucHanh4` tại thời điểm mục 9: **28 pass, 0 fail** (nay là 31 sau mục 10), exit 0, chạy lặp lại 2 lần; 6 ca `Balls` gồm điểm ảnh/quỹ đạo, `run()` đúng 1 `draw()` + 5000 `move()` trên chính luồng `Balls`, và 3 đối tượng `start()` song song trên 3 luồng khác nhau. Render `FrmMultiBall` ra PNG: chỉ có canvas và Start như hình mẫu. GUI driver tạm (cửa sổ thật + `Robot`, không phải CUA accessibility): bấm Start 3 lần cách 700 ms cho 1 → 2 → 3 luồng `Balls` còn sống; ảnh chụp canvas thấy banh đen đang chạy, tại thời điểm chụp banh thứ ba bị xoá chồng một phần (xem `ThucHanh4/TEST_CASES.md`). Chưa chạy lại 4.2.2 bằng DSH CUA, chưa mở `.form` trong NetBeans Design, chưa build Ant, chưa chạy Ubuntu/Windows.

## 10. Cập nhật chống spam nút Start cho 4.2.1 (19/12/2026)

- `FrmSingleBall` (`ThucHanh4/src/thuchanh4/FrmSingleBall.java`): `bounce()` vẫn chạy đồng bộ trên EDT như mẫu SingleThread, nhưng handler nay đi qua `batDau()` đặt cờ `dangChay` và tắt nút **Start** trong lúc chạy. Mọi click thêm trong lúc đó bị bỏ qua. Nút và cờ chỉ được hạ xuống ở cuối `finally` bằng `SwingUtilities.invokeLater(...)`, tức là xếp sau các click spam đã nằm trong hàng đợi EDT — nhờ vậy click nào đã gửi vào lúc đang chạy cũng bị bỏ qua khi tới lượt xử lý, thay vì bật nút lại rồi chạy tiếp thành lượt xếp hàng như trước. Chỉ khi lượt hiện tại xong, nút bật lại, người dùng bấm lại thì mới bắt đầu lượt tiếp theo. Phần lõi `Ball b1 = new Ball(canvas); b1.bounce();` giữ nguyên trong `chayMotLuot()`; không sửa `.form`.
- Test headless hiện hành của `ThucHanh4` tại thời điểm mục 10: **31 pass, 0 fail** (nay là 32 sau mục 11), exit 0; thêm 3 ca spam bằng lớp con giữ lượt chạy bằng latch (spam 5 lần không thêm lượt và nút tắt, chạy xong nút bật lại, bấm tiếp mới thêm lượt). GUI driver tạm trên cửa sổ thật: bấm Start rồi gửi 4 click `doClick()` qua `invokeLater` trong lúc chạy, nút chỉ bật lại một lần ở ~6782 ms và đứng yên trạng thái bật thêm 1,5 s, không có lượt xếp hàng chạy thêm. Chưa chạy lại 4.2.1 bằng DSH CUA sau khi sửa, chưa mở trong NetBeans Design, chưa build Ant, chưa chạy Ubuntu/Windows.

## 11. Cập nhật cách vẽ cho 4.2.2 khi spam nhiều banh (19/12/2026)

- Nguyên nhân vụn/xoá mất phần và giật: bản mục 9 để mỗi luồng `Balls` tự lấy `box.getGraphics()` từ EDT-bên-ngoài, xoá hình cũ bằng tô màu nền rồi vẽ hình mới thẳng lên cửa sổ. Khi nhiều banh chồng nhau, bước xoá của banh này tô nền lên đúng vùng banh kia (cắt thành vệt trông như khung vuông đè lên banh khác, đo bằng ảnh chụp trước khi sửa: có banh chỉ còn mảnh lõm 3–9 px đen thuần), còn mỗi `dispose()` lại đẩy một vùng vẽ lên màn hình nên spam càng nhiều luồng càng xé hình/giật.
- Cách vẽ mới (`Balls.java` + thêm `CanvasBalls.java`): giữ nguyên API/mẫu của sách (`Balls extends Thread`, `Balls(JPanel)`, `box`, `XSIZE`/`YSIZE` = 10, `x = y = 0`, `dx = dy = 2`, `draw()`/`move()`/`run()`, 5000 bước `sleep(1)`), nhưng `draw()`/`move()` chỉ cập nhật vị trí (trong `synchronized`) rồi `repaint()` hai vùng cũ/mới; `CanvasBalls extends JPanel` giữ danh sách banh đã đăng ký và vẽ lại nền + mọi banh trong `paintComponent()` trên EDT (Swing double-buffer), nên mỗi frame nguyên vẹn, banh chồng nhau chỉ còn hình hợp tự nhiên, không bị xoá mất phần. `FrmMultiBall` đổi `canvas` sang `CanvasBalls` (đồng bộ cả `.java` lẫn `.form`); handler giữ nguyên `new Balls(canvas).start()`. `run()` tự gỡ banh khỏi canvas trong `finally` khi xong 5000 bước (banh biến mất ở vị trí cuối thay vì để lại vệt đứng yên như vẽ trực tiếp của mẫu). Tốc độ `dx/dy`/`sleep(1)` giữ nguyên như sách.
- Kiểm chứng: TestSuite thêm ca hai banh chồng nhau không bị cắt khi một banh di chuyển ra xa, và ca `run()` tự gỡ khỏi canvas; tổng **32 pass, 0 fail**, exit 0. GUI driver tạm trên cửa sổ thật: spam 15 lần cách 150 ms, cả 3 ảnh `Robot` đều có đủ 15 banh nguyên hình tròn (mỗi banh 66 px đen thuần; một cụm 130 px là hai banh chồng nhau); spam 40 lần, ảnh đầu còn 37 luồng sống và 37 banh đều nguyên hình tròn. Chưa đo độ mượt theo thời gian bằng video/ping EDT, chưa chạy lại bằng DSH CUA, chưa mở `FrmMultiBall.form` (nay chứa component tuỳ biến `thuchanh4.CanvasBalls`) trong NetBeans Design, chưa build Ant, chưa chạy Ubuntu/Windows.
