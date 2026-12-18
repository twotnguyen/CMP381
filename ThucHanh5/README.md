# Bài 5 — TCP Socket, FTP (ThucHanh5)

Cửa sổ chính `ThucHanh5` (menu **Hệ thống** / **Chức năng**) mở 6 bài thực hành dưới dạng `JInternalFrame`:

| Bài | Form | Lớp logic | Chức năng |
|---|---|---|---|
| 5.3.1 | `FrmUpperCase` | `TcpUpperServer`, `TcpUpperClient` | Client gửi chuỗi, server đa luồng trả chữ in hoa |
| 5.3.2 | `FrmCalculator` | `TcpCalculatorServer`, `TcpCalculatorClient` | Client gửi 2 số nguyên + phép toán, server tính và trả kết quả |
| 5.3.3 | `FrmChat` | `ChatPeer` | Hai peer chat TCP, nhận tin trên luồng riêng |
| 5.3.4 | `FrmPortScanner` | `PortScanner` | Quét khoảng cổng của một host (song song, timeout từng cổng) |
| 5.3.5 | `FrmSocketInfo` | `SocketInfo` | Thông tin socket cục bộ và socket kết nối tới host:port |
| 5.3.6 | `FrmFtpServer`, `FrmFtpClient` | `FtpServer`, `FtpClient`, `FtpXacThuc` | FTP mô phỏng: đăng nhập, tải xuống (DOWNLOAD), tải lên (UPLOAD) |

Server dùng chung `MultiThreadServer` (accept + cached pool, mỗi client một luồng) cho 5.3.1/5.3.2; FTP server xử lý **tuần tự từng client** đúng hướng dẫn sách. Mỗi form có cặp `.form` (NetBeans Design) + `.java`. Các thao tác mạng chạy ở luồng nền, UI chỉ được cập nhật qua `SwingUtilities.invokeLater()`.

Mặc định cổng demo: 5001 (chữ hoa), 5002 (máy tính), 5003 (chat), 10000 (FTP). Server còn chạy độc lập được, ví dụ `java -cp build/classes thuchanh5.TcpUpperServer 5001`.

## Build, test, chạy (từ thư mục `ThucHanh5/`)

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanh5/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh5.TestSuite
java -cp build/classes thuchanh5.ThucHanh5        # chạy GUI
```

Kỳ vọng: `=== KET QUA: 52 pass, 0 fail ===`, exit code 0. Trên Windows dùng `;` thay `:` trong `-cp`.

Test headless chỉ dùng `127.0.0.1` và cổng ephemeral, đóng mọi server/socket trong `finally`, không cần DNS/Internet/CSDL. Riêng form FTP server cần jar JDBC của Bài 1 (`../ThucHanh1/lib/mariadb-java-client-3.5.2.jar`) **chỉ khi bỏ chọn ô demo** để xác thực bằng CSDL `quanlytaikhoan.taikhoan`; mặc định form dùng tài khoản demo `tu`/`tu` (`FtpAuthDemo`) với thư mục gốc nhập trên form.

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
- FTP server có thêm chế độ demo `tu/tu` (bỏ chọn ô demo trên form để dùng CSDL Bài 1 như sách) giúp chạy/kiểm thử không cần MariaDB và jar JDBC.
- Mục lục của đề liệt kê 5.3.7–5.3.10 nhưng thân bài không có nội dung cho bốn mục này (chương kết thúc ở bước server trả lời DOWNLOAD), nên không có gì để hiện thực thêm.

## Kiểm thử đã làm

- Headless `TestSuite`: 52 pass (logic socket/FTP + khởi tạo 7 form), macOS JDK 25.
- GUI E2E driver tạm (không commit): 31 pass — mở 7 form qua menu, gọi mạng thật tới server ephemeral, kiểm tra chat hai chiều, quét cổng, thông tin socket, FTP đăng nhập sai/đúng, tải xuống và tải lên file qua form. Chi tiết ở `TEST_CASES.md`.
- Render PNG 7 form và đã xem bố cục.
- Thử bằng Orca CUA trên cửa sổ app thật: mở menu bằng phím (click tọa độ vào popup menu không ổn định vì popup đóng giữa các lần gọi), dùng `type-text` sau khi focus ô chuỗi (các text field Java không `set-value` được), gửi chuỗi tới server thật cổng 5001 và nhận lại đúng `XIN CHAO TU ORCA CUA` trong ô kết quả.

Chưa kiểm chứng: xác thực FTP bằng MariaDB thật (máy này không chạy MariaDB và không có jar Bài 1 trong working tree), build Ant, chạy trên Ubuntu/Windows và chat giữa hai máy thật (đã thử loopback).
