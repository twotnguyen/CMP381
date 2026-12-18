# Bài 5 — TCP Socket, FTP (ThucHanh5)

Cửa sổ chính `ThucHanh5` (menu **Hệ thống** / **Chức năng**) mở 6 bài thực hành dưới dạng `JInternalFrame`:

| Bài | Form | Lớp logic | Chức năng |
|---|---|---|---|
| 5.3.1 | `FrmUpperCase` | `TcpUpperServer`, `TcpUpperClient` | Client gửi chuỗi, server đa luồng trả chữ in hoa |
| 5.3.2 | `FrmCalculator` | `TcpCalculatorServer`, `TcpCalculatorClient` | Client gửi 2 số nguyên + phép toán, server tính và trả kết quả (phép chia trả số thực như code mẫu sách) |
| 5.3.3 | `FrmChat` | `ChatPeer` | Hai peer chat TCP, nhận tin trên luồng riêng |
| 5.3.4 | `FrmPortScanner` | `PortScanner` | Quét khoảng cổng của một host (song song, timeout từng cổng) |
| 5.3.5 | `FrmSocketInfo` | `SocketInfo` | Thông tin socket cục bộ (socket tạm mở để đọc rồi đóng — trạng thái ghi rõ) và socket kết nối tới host:port |
| 5.3.6 | `FrmFtpServer`, `FrmFtpClient` | `FtpServer`, `FtpClient`, `FtpXacThuc` | FTP mô phỏng: đăng nhập, tải xuống (DOWNLOAD), tải lên (UPLOAD); từ chối tên xấu/trùng thư mục nhưng giữ phiên |

Server dùng chung `MultiThreadServer` (accept + cached pool, mỗi client một luồng) cho 5.3.1/5.3.2; FTP server xử lý **tuần tự từng client** đúng hướng dẫn sách. Mỗi form có cặp `.form` (NetBeans Design) + `.java`. Phần lớn thao tác mạng chạy ở luồng nền, UI cập nhật qua `SwingUtilities.invokeLater()`; một số thao tác nhẹ như bind listener/tra cứu cục bộ vẫn chạy trên EDT (chấp nhận cho lab, xem giới hạn trong `REVIEW_REPORT.md`).

Cửa sổ chính được đặt sẵn 1000×680 trong constructor `ThucHanh5` để form FTP client rộng khoảng 950 px không bị cắt; đã kiểm tra bằng CUA rằng toàn bộ ô nhập/nút (kể cả **Đăng nhập**, **Tải lên**) nằm trọn trong cửa sổ, không cần zoom.

Mặc định cổng demo: 5001 (chữ hoa), 5002 (máy tính), 5003 (chat), 10000 (FTP). Server còn chạy độc lập được, ví dụ `java -cp build/classes thuchanh5.TcpUpperServer 5001`.

## Build, test, chạy (từ thư mục `ThucHanh5/`)

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanh5/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh5.TestSuite
java -cp build/classes thuchanh5.ThucHanh5        # chạy GUI
```

Kỳ vọng: `=== KET QUA: 59 pass, 0 fail ===`, exit code 0. Trên Windows dùng `;` thay `:` trong `-cp`.

Test headless chỉ dùng `127.0.0.1` và cổng ephemeral, đóng mọi server/socket trong `finally`, không cần DNS/Internet/CSDL. Mặc định form FTP server dùng tài khoản demo `tu`/`tu` (`FtpAuthDemo`) với thư mục gốc nhập trên form. Chế độ xác thực bằng CSDL (`FtpAuthDatabase`, bỏ chọn ô demo) cần driver MariaDB JDBC và bảng `taikhoan`; repo hiện **không kèm driver** (ThucHanh1 đã bị xoá) và không có MariaDB chạy sẵn, nên chế độ này chưa được kiểm chứng. Muốn thử: thêm jar MariaDB vào classpath khi chạy và tạo bảng `taikhoan(username, password, duongdan)` (hoặc sửa câu SQL cho khớp schema lớp).

## Giao thức FTP mô phỏng

```
Client -> DANGNHAP / user / pass
Server -> OK / <thu muc goc> / <so muc> / <ten muc...>   hoặc  LOI / <thong bao>
Client -> DOWNLOAD / <duong dan tuong doi>
Server -> OK / <so byte> + byte[]                        hoặc  LOI / <thong bao>
Client -> UPLOAD / <ten tap tin> / <so byte> + byte[]
Server -> DANHAN / <so muc> / <ten muc...>               hoặc  LOI / <thong bao>
Client -> THOAT
```

Lệnh `TAI` được chấp nhận như tên gọi cũ của `DOWNLOAD`. Đường dẫn tải xuống phải nằm trong thư mục gốc của user (chặn `..` và đường dẫn tuyệt đối); tên file tải lên phải là tên đơn giản (không chứa `/`, `\`).

## Đối chiếu giáo trình và sai khác với code mẫu trong sách

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 5.3.1 | TCP client/server chuyển chuỗi thành chữ hoa; server multithread | `TcpUpperServer`, `TcpUpperClient`, `FrmUpperCase` |
| 5.3.2 | Gửi 2 số nguyên + phép toán; server tính, trả kết quả; multithread | `TcpCalculatorServer.tinh`, `TcpCalculatorClient`, `FrmCalculator` |
| 5.3.3 | Hai máy chat với nhau | `ChatPeer`, `FrmChat` |
| 5.3.4 | Kiểm tra các cổng của server xem có cổng nào hoạt động | `PortScanner.quet`, `FrmPortScanner` (mặc định 1024–1100 cho nhanh) |
| 5.3.5 | Đọc thông tin socket tại máy cục bộ và socket kết nối cổng 80 | `SocketInfo`, `FrmSocketInfo` |
| 5.3.6 | FTP mô phỏng: đăng nhập bằng user CSDL Bài 1, server tìm/file theo yêu cầu và gửi dữ liệu; client hiện và lưu file; có cả nút Upload và Download | `FtpServer`, `FtpClient`, `FtpAuthDatabase` (CSDL), `FtpAuthDemo` (offline), `FrmFtpServer`, `FrmFtpClient` |

Sai khác có chủ ý so với code mẫu trong sách:

- Sách dùng `available()` để định kích thước buffer và một lần `read()` duy nhất cho cả upload/download — dữ liệu có thể bị thiếu. Bản này mọi lần truyền đều đi kèm độ dài tường minh và đọc **đúng** số byte đó.
- Sách tạo lại `Scanner`/`PrintWriter` nhiều lần trên cùng socket (mất dữ liệu do đệm). Bản này giữ một cặp luồng trên mỗi kết nối (`SocketIO.docDong/ghiDong`), không đọc lấn sang dữ liệu nhị phân.
- FTP server có thêm chế độ demo `tu/tu` (bỏ chọn ô demo trên form để dùng CSDL Bài 1 như sách) giúp chạy/kiểm thử không cần MariaDB và jar JDBC. Chế độ CSDL chưa được kiểm chứng trong repo này (thiếu driver/MariaDB).
- Phép chia của 5.3.2 trả về `float` giống code mẫu trong sách (`7 / 2` → `3.5`, `7 / 5` → `1.4`), không cắt thành số nguyên.
- Upload FTP: server luôn đọc hết độ dài + payload trước khi kiểm tra tên, nên khi từ chối tên xấu (`../evil.txt` gửi thô) hoặc tên trùng thư mục (`sub`) thì trả `LOI ...` mà phiên vẫn đồng bộ cho lệnh kế tiếp; dữ liệu được ghi ra file tạm rồi `move` thay thế nên lỗi giữa chừng không để lại file dở.
- Mục lục của đề liệt kê 5.3.7–5.3.10 nhưng thân bài không có nội dung cho bốn mục này (chương kết thúc ở bước server trả lời DOWNLOAD), nên không có gì để hiện thực thêm.

## Kiểm thử đã làm

- Headless `TestSuite`: 59 pass, 0 fail (macOS JDK 25), gồm logic socket/chat/quét cổng/socket info/FTP + khởi tạo 7 form; bổ sung test upload bị server từ chối (`../`, trùng thư mục) rồi tải tiếp trên cùng phiên, test cả 4 phép tính qua socket, và test trạng thái socket cục bộ không còn nói "đang mở".
- GUI E2E driver tạm (không commit, trước tinh chỉnh): 31 pass — mở 7 form qua menu, gọi mạng thật tới server ephemeral, kiểm tra chat hai chiều, quét cổng, thông tin socket, FTP đăng nhập sai/đúng, tải xuống và tải lên file qua form. Driver không nằm trong repo nên không tái lập được từ repo.
- Render PNG 7 form (trước tinh chỉnh) và đã xem bố cục.
- DSH CUA (macOS, 19/12/2026) trên app thật, bấm nút/nhập liệu qua accessibility tree:
  - 5.3.1: gửi `Xin chào Bài 5` → `XIN CHÀO BÀI 5`; port đóng 5999 → `Lỗi: Connection refused (connect failed)`.
  - 5.3.2: 7+5→12, 7−5→2, 7×5→35, 7/2→3.5 (sau khi sửa chia thực); 7/0→`Không thể chia cho 0`; `abc`→`Số nguyên không hợp lệ`.
  - 5.3.3: hai app thật (An nghe 1234 → nhận 1235; Binh nghe 1235 → nhận 1234), gửi/nhận hai chiều `chao An`/`chao Binh`; Ngắt kết nối → `Đã ngắt kết nối`.
  - 5.3.4: quét 5000–5005 → thấy 5000 (ControlCenter của macOS), 5001, 5002; quét 5900–5902 → `Không tìm thấy cổng mở`; khoảng ngược 100..99 → `Khoảng cổng không hợp lệ`.
  - 5.3.5: kết nối 5001 → `Socket máy chủ: 127.0.0.1:5001, Đã kết nối: true`; cổng 5900 → `Không kết nối được: Connection refused...`; thông tin cục bộ ghi rõ socket tạm đã đóng.
  - 5.3.6: đặt thư mục gốc, Bắt đầu server; đăng nhập tu/tu; tải `hello.txt` (13 byte) và `sub/note.txt` (26 byte); upload `upload.txt` (18 byte) → server có 3 mục; upload tên `sub` → `Lỗi: Không phải tập tin: sub`, ngay sau đó **Tải file** vẫn thành công (phiên không lệch); sai mật khẩu → `Lỗi: Đăng nhập không thành công`; `../upload.txt` → `Lỗi: Đường dẫn không hợp lệ`.
  Chi tiết bảng ở `TEST_CASES.md`.
- Thử bằng Orca CUA (trước đây): mở menu bằng phím, gửi chuỗi tới server thật cổng 5001 và nhận lại `XIN CHAO TU ORCA CUA` — lịch sử, không thay cho lần chạy DSH CUA ở trên.

Chưa kiểm chứng: xác thực FTP bằng MariaDB thật (máy này không chạy MariaDB và không có driver trong repo), build Ant, chạy trên Ubuntu/Windows và chat giữa hai máy thật (đã thử loopback).
