# Bài 7 — Lập trình RMI (`ThucHanh7`)

Thư mục `ThucHanh7/` là thư mục gom nhóm chứa toàn bộ các project NetBeans Java with Ant độc lập (logo tách trà) cho Bài 7 theo đúng từng bước hướng dẫn và giao diện trong sách (`CMP381.md` / `CMP381.pdf`, trang 99–106).

> **Lưu ý khi mở trong Apache NetBeans:** `ThucHanh7/` là thư mục thường (không phải một project NetBeans). Vào **File → Open Project...**, duyệt vào `ThucHanh7/Bai7_2_1/` hoặc `ThucHanh7/Bai7_2_2/` để mở từng project con (icon tách trà).

## Danh sách bài tập

| Thư mục | Project NetBeans | Cổng RMI / Tên dịch vụ | Hình mẫu sách | Nội dung & hướng dẫn chạy |
|---|---|---|---|---|
| `Bai7_2_1/` | `rmiserver`, `rmiclient` | `3456` / `"rmiCalc"` | `hinh-anh/trang102_hinh-1.png`, `trang104_hinh-2.png` | [Bai7_2_1/README.md](Bai7_2_1/README.md) — Cộng hai số nguyên và cộng hai phân số qua RMI |
| `Bai7_2_2/` | `ATMServer`, `ATMClient` | `3457` / `"rmiATM"` | *(tự thiết kế theo đề trang 106)* | [Bai7_2_2/README.md](Bai7_2_2/README.md) — Server quản lý tài khoản ATM (thêm, tìm theo tên + mật khẩu, gửi/rút tiền theo tên + mật khẩu hoặc CMND, xem lịch sử giao dịch) |

## Lưu ý chung

- **Không cần chạy `rmiregistry` hay `rmic` riêng:** Từ Java 5+, stub được sinh động; cả `Serverrmi` và `ServerATM` đều tự tạo `LocateRegistry.createRegistry(...)` ngay trong tiến trình Server.
- **Chạy trên mạng LAN:** Mặc định Server lắng nghe trên `127.0.0.1`. Nếu thử giữa 2 máy trong LAN, truyền `-Djava.rmi.server.hostname=<IP-LAN-máy-server>` khi chạy Server, rồi nhập IP đó ở ô `Địa chỉ Server` phía Client.
- **Phiên bản Java:** Cả 4 project đều cấu hình `javac.source=21` và `javac.target=21` (tương thích JDK 21+ trên macOS và Ubuntu).
