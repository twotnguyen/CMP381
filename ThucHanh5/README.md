# Bài 5 — TCP Socket, FTP (`ThucHanh5`)

Thư mục `ThucHanh5/` là thư mục gom nhóm chứa toàn bộ các project NetBeans Java with Ant độc lập (logo tách trà) cho Bài 5 theo đúng cấu trúc từng bài trong sách (`CMP381.md` / `CMP381.pdf`) cùng 2 bài tập mở rộng.

> **Lưu ý khi mở trong Apache NetBeans:** `ThucHanh5/` là thư mục thường (không phải một project NetBeans). Vào **File → Open Project...**, duyệt vào `ThucHanh5/Bai5_3_x/` hoặc `ThucHanh5/Bai5_MoRong/` để mở từng project con (icon tách trà).

## Danh sách bài tập

| Thư mục | Project NetBeans | Cổng mặc định | Nội dung & hướng dẫn chạy |
|---|---|---|---|
| `Bai5_3_1/` | `TCPServer`, `TCPClient` | `1234` | [Bai5_3_1/README.md](Bai5_3_1/README.md) — TCP Client-Server đa luồng chuyển chuỗi sang chữ in hoa |
| `Bai5_3_2/` | `TCPServer`, `TCPClient` | `1234` | [Bai5_3_2/README.md](Bai5_3_2/README.md) — TCP Client-Server máy tính `+`, `-`, `*`, `/` (`so1@pheptoan@so2`) |
| `Bai5_3_3/` | `TCPChat` | `1234` *(tự tăng khi mở nhiều cửa sổ)* | [Bai5_3_3/README.md](Bai5_3_3/README.md) — Chương trình chat TCP 2 chiều (test được trên 1 máy hoặc 2 máy LAN) |
| `Bai5_3_4/` | `TCPPortScanner` | Quét `1024..65535` | [Bai5_3_4/README.md](Bai5_3_4/README.md) — Kiểm tra danh sách cổng đang hoạt động |
| `Bai5_3_5/` | `TCPSocketInfo` | `80` *(hoặc cổng tùy chọn)* | [Bai5_3_5/README.md](Bai5_3_5/README.md) — Đọc thông tin Socket cục bộ và kết nối cổng 80 |
| `Bai5_3_6/` | `FTPServer`, `FTPClient` | `10000` | [Bai5_3_6/README.md](Bai5_3_6/README.md) — Mô phỏng giao thức FTP (đăng nhập `tu`/`tu`, tải lên/tải xuống tập tin) |
| `Bai5_MoRong/` | `De1_DoiNhiPhan`, `De2_ListThuMuc` | `5011`, `5012` | [Bai5_MoRong/README.md](Bai5_MoRong/README.md) — Đề 1 (đổi số nguyên sang nhị phân tuần tự 1 client) & Đề 2 (lệnh `LIST <thư mục>`) |

## Lưu ý chung

- **Trùng cổng `1234`:** `Bai5_3_1/TCPServer` và `Bai5_3_2/TCPServer` cùng dùng cổng `1234` theo sách; nhớ bấm nút **Stop** tắt server bài trước rồi mới chạy bài sau để tránh lỗi `java.net.BindException: Address already in use`.
- **Phiên bản Java:** Tất cả 11 project đều cấu hình `javac.source=21` và `javac.target=21` (tương thích JDK 21+ trên macOS và Ubuntu).
- **Test tự động:** Hai bài mở rộng có bộ test headless trong `Bai5_MoRong/De1_DoiNhiPhan/test/de1/TestDe1.java` (21 test) và `Bai5_MoRong/De2_ListThuMuc/test/de2/TestDe2.java` (15 test).
