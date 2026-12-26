# Bài 6 — UDP Socket (`ThucHanh6`)

Thư mục `ThucHanh6/` là thư mục gom nhóm chứa toàn bộ các project NetBeans Java with Ant độc lập (logo tách trà) cho Bài 6 theo đúng từng bước hướng dẫn và giao diện trong sách (`CMP381.md` / `CMP381.pdf`, trang 84–97).

> **Lưu ý khi mở trong Apache NetBeans:** `ThucHanh6/` là thư mục thường (không phải một project NetBeans). Vào **File → Open Project...**, duyệt vào `ThucHanh6/Bai6_2_x/` hoặc `ThucHanh6/Bai6_3_x/` để mở từng project con (icon tách trà).

## Danh sách bài tập

| Thư mục | Project NetBeans | Cổng mặc định | Hình mẫu sách | Nội dung & hướng dẫn chạy |
|---|---|---|---|---|
| `Bai6_2_1/` | `UDPServer`, `UDPClient` | `1234` | `hinh-anh/trang84_hinh-1.png`, `trang85_hinh-1.png` | [Bai6_2_1/README.md](Bai6_2_1/README.md) — UDP Client-Server đa luồng chuyển chuỗi thành chữ in hoa |
| `Bai6_2_2/` | `UDPServer`, `UDPClient` | `1234` | `hinh-anh/trang87_hinh-1.png`, `trang88_hinh-1.png` | [Bai6_2_2/README.md](Bai6_2_2/README.md) — UDP Client-Server đa luồng máy tính `+`, `-`, `*`, `/` (`so1@pheptoan@so2`) |
| `Bai6_2_3/` | `UDPChat` | `1234` *(tự tăng khi mở nhiều cửa sổ)* | `hinh-anh/trang90_hinh-1.png` | [Bai6_2_3/README.md](Bai6_2_3/README.md) — Chương trình chat UDP giữa hai máy (test được trên 1 máy hoặc 2 máy LAN) |
| `Bai6_2_4/` | `Multicast_Chat` | `1234` (`239.0.0.36`) | `hinh-anh/trang92_hinh-1.png`, `trang92_hinh-2.png` | [Bai6_2_4/README.md](Bai6_2_4/README.md) — Chương trình chat nhóm dùng Multicast (`Kết nối` / `Ngắt kết nối`) |
| `Bai6_3_1/` | `UDPFTPServer`, `UDPFTPClient` | `10001` | *(bài làm thêm)* | [Bai6_3_1/README.md](Bai6_3_1/README.md) — Minh họa giao thức FTP truyền tập tin hai chiều qua UDP Socket (stop-and-wait ACK) |
| `Bai6_3_2/` | `MulticastMessage` | `1237` (`239.0.0.36`) | *(bài làm thêm)* | [Bai6_3_2/README.md](Bai6_3_2/README.md) — Gia nhập địa chỉ Multicast, gửi và nhận các thông điệp trong nhóm |

## Lưu ý chung

- **Trùng cổng `1234`:** `Bai6_2_1/UDPServer`, `Bai6_2_2/UDPServer`, `Bai6_2_3/UDPChat` và `Bai6_2_4/Multicast_Chat` cùng dùng cổng `1234` theo sách; nhớ bấm nút **Stop** tắt server bài trước rồi mới chạy bài sau để tránh lỗi `java.net.BindException: Address already in use`.
- **Phiên bản Java:** Tất cả 9 project đều cấu hình `javac.source=21` và `javac.target=21` (tương thích JDK 21+ trên macOS và Ubuntu).
- **Multicast trên macOS / JDK 21:** Các project Multicast (`6.2.4` và `6.3.2`) dùng `joinGroup(InetSocketAddress, null)` / `leaveGroup(InetSocketAddress, null)` thay cho hàm 1 tham số đã lỗi thời và đặt `setTimeToLive(1)` để truyền ổn định trong LAN và giữa nhiều cửa sổ trên cùng máy.
