# Bộ test case — Bài 5 (TCP Socket, FTP)

Kết quả dưới đây là kết quả chạy thật trên macOS (Temurin JDK 25.0.5.1, `javac.source/target=21`, ngày 26/12/2026) sau khi thiết kế lại toàn bộ 8 form theo hình mẫu sách và chuẩn NetBeans Design:

- **Headless** `test/TestSuite.java`: **68 pass, 0 fail** (chạy lặp lại 2 lần liên tiếp, exit code `0`).
- **GUI E2E** (driver tạm ngoài repo, bấm nút thật `doClick()` + bắt `JOptionPane` + kiểm tra file trên đĩa): **24 pass, 0 fail**.
- **Apache NetBeans Design tab**: mở trực tiếp 8 form trong Apache NetBeans (hồ sơ tạm) — 8/8 `FormDesignerTC` / `FormModel` nạp thành công, 0 `InvalidComponent`, 0 lỗi trong `messages.log`.
- **Render PNG**: render cả 7 form bài tập và đối chiếu trực quan với hình `trang55_hinh-1.png`, `trang59_hinh-1.png`, `trang63_hinh-1.png`, `trang65_hinh-1.png`, `trang69_hinh-1.png`.

## Cửa sổ chính (`ThucHanh5`)

| # | Thao tác | Kỳ vọng | Kết quả |
|---|---|---|---|
| 1 | Mở `ThucHanh5` | Thanh menu hiển thị 2 mục **Hệ thống** và **Chức năng** | Pass (E2E) |
| 2 | Chọn các mục 5.3.1, 5.3.2, 5.3.4, 5.3.5, 5.3.6 trong menu **Chức năng** | Mở đủ các cửa sổ con `JInternalFrame` (5.3.6 mở cả Server và Client) | Pass (E2E) |

## Bài 5.3.1 — TCP chữ hoa (`FrmUpperCase`)

| # | Nhập / Thao tác | Kỳ vọng | Kết quả |
|---|---|---|---|
| 1 | `TcpUpperServer.xuLy("xin chao")` và gửi `"hello"` qua socket | `"XIN CHAO"`, `"HELLO"` | Pass (TestSuite) |
| 2 | 8 client gửi đồng thời `client0`..`client7` | Trả đủ `CLIENT0`..`CLIENT7` (server đa luồng) | Pass (TestSuite) |
| 3 | Đóng server | Cổng được giải phóng | Pass (TestSuite) |
| 4 | Nhập `xin chào bài 5` vào `txtchuoi`, bấm **Truyền chuỗi** (auto-server) | `txtketqua` hiển thị `XIN CHÀO BÀI 5` | Pass (E2E) |
| 5 | Kết nối cổng đóng (tắt auto-server), bấm **Truyền chuỗi** | Hiện `JOptionPane` báo `"Không thể kết nối server TCP..."` | Pass (E2E) |

## Bài 5.3.2 — Máy tính TCP (`FrmCalculator`)

| # | Nhập / Thao tác | Kỳ vọng | Kết quả |
|---|---|---|---|
| 1 | `7 + 5`, `7 - 5`, `7 * 5`, `7 / 5` (tĩnh + qua socket giao thức `so1@op@so2`) | `12`, `2`, `35`, `1.4` | Pass (TestSuite) |
| 2 | 6 client tính đồng thời | Mọi client nhận đúng kết quả | Pass (TestSuite) |
| 3 | Gửi sai định dạng (cả 3 dòng và `abc@+@5`), phép toán `%` | `"Số nguyên không hợp lệ"`, `"Phép toán không hợp lệ"` | Pass (TestSuite) |
| 4 | Trên form nhập `7 + 5`, `7 - 5`, `7 * 5`, `7 / 2`, bấm **Tính** | `txtketqua` lần lượt `12`, `2`, `35`, `3.5` | Pass (E2E) |
| 5 | Trên form nhập `7 / 0`, bấm **Tính** | Hiện `JOptionPane` `"Không thể chia cho 0"` | Pass (E2E) |
| 6 | Trên form nhập `abc + 5`, bấm **Tính** | Hiện `JOptionPane` `"Vui lòng nhập hai số nguyên hợp lệ!"` | Pass (E2E) |

## Bài 5.3.3 — Chat TCP (`FrmChat`)

| # | Nhập / Thao tác | Kỳ vọng | Kết quả |
|---|---|---|---|
| 1 | `ChatPeer` hai chiều + `TcpChatService` hai chiều (cả `host:port` lẫn cổng mặc định) | Hai bên nhận đúng tin dạng `nick: nội dung` | Pass (TestSuite) |
| 2 | `TcpChatService.moCongTuDong` khi cổng đầu đang bận | Tự chuyển sang cổng kế tiếp không trùng | Pass (TestSuite) |
| 3 | `TcpChatService.gui` với host rỗng | Ném `UnknownHostException` | Pass (TestSuite) |
| 4 | Hai form `FrmChat` (An & Bình) gửi `Chào Bình` và `Chào An` | Cả hai khung `txtchat` hiển thị đủ 2 tin, `txtsend` tự xóa sau khi gửi | Pass (E2E) |
| 5 | Để trống `txtHost`, bấm **Send** | Hiện `JOptionPane` `"Vui lòng nhập IP máy chủ!"` | Pass (E2E) |

## Bài 5.3.4 — Quét cổng (`FrmPortScanner`)

| # | Nhập / Thao tác | Kỳ vọng | Kết quả |
|---|---|---|---|
| 1 | Quét cổng đang mở / cổng đã đóng trên `127.0.0.1` | Tìm đúng cổng mở; cổng đóng trả rỗng | Pass (TestSuite) |
| 2 | Khoảng ngược `100..99`, vượt `65535`, domain rỗng | Ném `IllegalArgumentException` / `UnknownHostException` | Pass (TestSuite) |
| 3 | Benchmark quét toàn bộ `1024..65535` trên `127.0.0.1` (timeout 50ms) | Hoàn tất trong ~0,67 giây, liệt kê các cổng đang mở | Pass (đo thực tế) |
| 4 | Nhập `127.0.0.1`, bấm **Kiểm tra** (cổng ephemeral đang mở) | `txtPorts` hiện đúng số cổng mở | Pass (E2E) |
| 5 | Để trống `txtDomain`, bấm **Kiểm tra** | Hiện `JOptionPane` `"Vui lòng nhập tên miền hoặc địa chỉ IP!"` | Pass (E2E) |

## Bài 5.3.5 — Thông tin socket (`FrmSocketInfo`)

| # | Nhập / Thao tác | Kỳ vọng | Kết quả |
|---|---|---|---|
| 1 | Bấm **Thông tin cục bộ** | Hiện tên máy cục bộ, IP, socket cục bộ và ghi rõ socket tạm đã đóng | Pass (TestSuite + E2E) |
| 2 | Kết nối tới `ServerSocket` ephemeral trên `127.0.0.1` | Hiện socket cục bộ, socket máy chủ đúng cổng, `Đã kết nối: true` | Pass (TestSuite + E2E) |
| 3 | Kết nối cổng đóng / host rỗng | Báo lỗi `IOException` / `UnknownHostException`; form hiện `JOptionPane` | Pass (TestSuite + E2E) |
| 4 | *(Ca cần Internet — chạy thủ công)* Nhập `example.com`, cổng `80`, bấm **Kết nối cổng 80** | Hiện IP máy chủ `:80`, `Đã kết nối: true` (phụ thuộc mạng) | Thủ công |

## Bài 5.3.6 — FTP mô phỏng (`FrmFtpServer` + `FrmFtpClient`)

| # | Nhập / Thao tác | Kỳ vọng | Kết quả |
|---|---|---|---|
| 1 | Đăng nhập đúng (`demo`/`123`), tải `hello.txt` và `sub/note.txt`, upload `tai-len.txt` | Dữ liệu khớp từng byte, danh sách server cập nhật | Pass (TestSuite) |
| 2 | Chặn `../`, đường dẫn tuyệt đối, đường dẫn rỗng, tên thư mục khi download/upload | Báo lỗi đúng loại và không làm lệch phiên FTP | Pass (TestSuite) |
| 3 | Hai client cùng lúc (server xử lý tuần tự từng client như sách) | Client 2 chờ client 1 đóng rồi mới đăng nhập thành công | Pass (TestSuite) |
| 4 | Mở `FrmFtpServer`, chọn thư mục gốc, bấm **Bắt đầu** | Server chạy và mở cổng thành công | Pass (E2E) |
| 5 | `FrmFtpClient`: đăng nhập sai (`tu`/`sai`) | Hiện `JOptionPane` `"Đăng nhập không thành công"` | Pass (E2E) |
| 6 | `FrmFtpClient`: đăng nhập đúng (`tu`/`tu`) | Hiện `"Đăng nhập thành công"`, `Server Folder` (`lstPath`) hiển thị `hello.txt` | Pass (E2E) |
| 7 | Chọn `hello.txt` trong `Server Folder`, bấm **download** | Lưu `hello.txt` vào thư mục client, cập nhật `Client's Folder`, hiện hộp thoại nội dung `"Xin chào FTP!"` | Pass (E2E) |
| 8 | Chọn `upload.txt` trong `Client's Folder`, bấm **up** | Lưu `upload.txt` trên server, hiện `"Đã gửi tập tin thành công"`, `Server Folder` cập nhật có `upload.txt` | Pass (E2E) |

## Giới hạn chưa kiểm chứng

- Xác thực FTP bằng MariaDB thật (`FtpAuthDatabase`): máy kiểm thử không chạy MariaDB và repo không kèm driver JDBC MariaDB.
- Build bằng Ant (`ant`), chạy thực tế trên Ubuntu/Windows, và chat TCP giữa hai máy vật lý khác nhau trong LAN (mới kiểm thử giữa hai cửa sổ trên loopback `127.0.0.1`).
