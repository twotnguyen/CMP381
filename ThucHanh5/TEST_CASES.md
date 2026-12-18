# Bộ test case — Bài 5 (TCP Socket, FTP)

Các kết quả dưới đây là kết quả thật đã chạy trên macOS (Temurin JDK 25.0.5.1, ngày 18/12/2026):

- **Headless** `test/TestSuite.java`: 52 pass, 0 fail (logic socket/FTP trên `127.0.0.1` cổng ephemeral + khởi tạo 7 form).
- **GUI E2E**: driver tạm ngoài repo (không commit) mở 7 form qua menu chính của `ThucHanh5`, bấm nút thật bằng `doClick()`, dựng server ghép nối ephemeral và kiểm tra trạng thái/file trên đĩa: 31 pass, 0 fail.
- **Render PNG** 7 form đã xem bằng mắt: nhãn/nút thẳng hàng, không bị cắt chữ.
- **Orca CUA** trên cửa sổ app thật: xem mục cuối file này.

## Bài 5.3.1 — TCP chữ hoa đa luồng (`FrmUpperCase`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Gửi `hello` tới server ephemeral | Nhận `HELLO` | Pass (TestSuite) |
| 2 | 8 client gửi đồng thời | Server trả đúng 8 kết quả `CLIENT0`…`CLIENT7` | Pass (TestSuite) |
| 3 | Đóng server | Kết nối tới cổng cũ bị từ chối | Pass (TestSuite) |
| 4 | Gửi `xin chao bai 5` bằng nút **Gửi chuỗi** | Ô kết quả `XIN CHAO BAI 5`, trạng thái đã nhận kết quả | Pass (E2E) |

## Bài 5.3.2 — Máy tính TCP (`FrmCalculator`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | `7 +`, `7 -`, `7 *`, `7 /` (tĩnh + qua socket) | `12`, `2`, `35`, `1` | Pass (TestSuite) |
| 2 | `7 / 0` | `Không thể chia cho 0` | Pass (TestSuite + E2E) |
| 3 | Phép toán `%`, số `abc` gửi thẳng socket | `Phép toán không hợp lệ`, `Số nguyên không hợp lệ` | Pass (TestSuite + E2E) |
| 4 | 6 client tính đồng thời | Mọi kết quả đúng | Pass (TestSuite) |

## Bài 5.3.3 — Chat hai peer (`FrmChat`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Peer A lắng nghe cổng 0, peer B kết nối | A có cổng thật, cả hai `daKetNoi` | Pass (TestSuite + E2E) |
| 2 | B gửi `chao An`, A gửi `chao Binh` | Hai bên nhận đúng tin có tiền tố nick | Pass (TestSuite + E2E) |
| 3 | Gửi khi chưa kết nối | Báo lỗi `Chưa kết nối` | Pass (TestSuite + E2E) |
| 4 | Đóng một peer | Kết nối bị ngắt | Pass (TestSuite) |

## Bài 5.3.4 — Quét cổng (`FrmPortScanner`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Quét đúng cổng đang mở (ephemeral) | Tìm thấy cổng đó | Pass (TestSuite + E2E) |
| 2 | Quét cổng đã đóng | Danh sách rỗng / "Không tìm thấy cổng mở" | Pass (TestSuite + E2E) |
| 3 | Khoảng ngược (`100..99`), vượt 65535 | Báo lỗi khoảng cổng không hợp lệ | Pass (TestSuite + E2E) |

## Bài 5.3.5 — Thông tin socket (`FrmSocketInfo`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Bấm **Thông tin cục bộ** | Có tên máy, IP, socket cục bộ đang chờ kết nối | Pass (TestSuite + E2E) |
| 2 | Kết nối tới `ServerSocket` ephemeral | Có "Socket máy chủ" đúng host:cổng, `Đã kết nối: true` | Pass (TestSuite + E2E) |
| 3 | Kết nối cổng đóng | `IOException` / trạng thái "Không kết nối được" | Pass (TestSuite + E2E) |

## Bài 5.3.6 — FTP mô phỏng (`FrmFtpServer` + `FrmFtpClient`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Đăng nhập đúng (`demo`/`123` ở test headless; `tu`/`tu` ở form) | Trả thư mục gốc và danh sách mục trong thư mục gốc | Pass (TestSuite + E2E) |
| 2 | Tải `hello.txt` và `sub/note.txt` | Nội dung khớp byte từng file | Pass (TestSuite + E2E) |
| 3 | Tải file không tồn tại / thư mục / đường dẫn rỗng / tuyệt đối / `../` thoát gốc | Báo lỗi đúng loại, không lộ file ngoài gốc | Pass (TestSuite + E2E một phần) |
| 4 | Sai mật khẩu; chưa đăng nhập đã tải | Bị từ chối đăng nhập; tải bị chặn | Pass (TestSuite + E2E) |
| 5 | Upload `tai-len.txt` (headless) / file local qua form (E2E) | Server lưu file trong thư mục gốc, danh sách cập nhật, tải lại khớp byte | Pass (TestSuite + E2E) |
| 6 | Upload tên có `../` | Bị chặn ngay phía client | Pass (TestSuite) |
| 7 | Hai client: client 2 phải chờ client 1 đóng (server tuần tự) | Client 2 đăng nhập sau khi client 1 `dong()` | Pass (TestSuite) |
| 8 | Đóng server | Cổng được giải phóng | Pass (TestSuite + E2E) |

Chưa kiểm chứng: đăng nhập FTP bằng MariaDB thật (form có chế độ đó khi bỏ chọn ô demo; máy kiểm thử không chạy MariaDB và không có jar JDBC của Bài 1).

## Kiểm thử bằng Orca CUA trên cửa sổ thật

Harness không có CUA cho desktop native ngoài Orca Computer Use (điều khiển qua accessibility tree, chạy nền). Luồng đã thử với app Bài 5 mở thật và `TcpUpperServer` chạy thật ở cổng 5001:

| # | Thao tác CUA | Kết quả quan sát |
|---|---|---|
| 1 | `get-app-state` cửa sổ `ThucHanh5` | Thấy menu bar Hệ thống/Chức năng (các điều khiển Swing bên trong chỉ lộ sau khi mở form) |
| 2 | Click tọa độ vào **Chức năng** rồi bấm mục đầu bằng phím Down + Return | Form `Bài 5.3.1 - TCP chữ hoa` mở, cây AX liệt kê đủ ô nhập/nút của form |
| 3 | `set-value` / `type-text --element-index` vào ô chuỗi | **Không settable** với text field Java (lỗi `value_not_settable`) |
| 4 | Click ô chuỗi → CmdOrCtrl+A → `type-text` không index | Ô chuỗi thành `xin chao tu orca cua` (đọc lại từ cây AX) |
| 5 | Click **Gửi chuỗi**, `wait --text "XIN CHAO TU ORCA CUA"` | Đạt: ô kết quả chứa `XIN CHAO TU ORCA CUA` |
| 6 | Click **Thoát** rồi nút đóng cửa sổ | Form đóng, app thoát sạch (exit 0), server thử nghiệm tắt sau đó |

Lưu ý: bấm tọa độ vào menu popup không đáng tin vì popup đóng giữa các lần gọi Orca; điều hướng bằng phím Down/Return sau khi chọn tiêu đề menu hoạt động ổn định.

## Lưu ý khi chạy lại bằng tay

- Form FTP phía client lưu file tải xuống theo đường dẫn nhập ở ô **Lưu tại:**; tên trên server khi tải lên để trống sẽ lấy tên file local.
- Quét cổng mặc định 1024–1100 cho nhanh; nhập khoảng rộng hơn sẽ lâu hơn dù đã quét song song.
- Chat: một form chỉ làm một vai trò — **Lắng nghe** chờ peer kết nối tới cổng của mình, hoặc **Kết nối** tới host:cổng của peer kia.
