# Bài 6.3.2 — Gia nhập nhóm Multicast, gửi và nhận thông điệp (`MulticastMessage`)

Project NetBeans Java with Ant (logo tách trà) thực hiện yêu cầu mục 6.3.2:

- `MulticastMessage/` (`multicastmessage.Main`, `multicastmessage.MulticastHelper`, `multicastmessage.frmMulticastMessage`):
  - Nhập `Địa chỉ Multicast` (mặc định `239.0.0.36`) và `Port` (mặc định `1237`) → bấm **Gia nhập nhóm** (nút chuyển sang **Rời nhóm**).
  - Nhập `Thông điệp` → bấm **Gửi thông điệp** (hoặc `Enter`).
  - Khung **Các thông điệp nhận được** hiển thị toàn bộ thông điệp gửi tới địa chỉ Multicast kèm địa chỉ IP:cổng nguồn.

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh6/Bai6_3_2/` → mở **`MulticastMessage`**.
2. Chạy `Main.java` hoặc `frmMulticastMessage.java` (`F6` / `Shift+F6`). Có thể mở 2 cửa sổ để thấy cả hai cùng nhận được thông điệp khi một bên gửi.
3. Bấm **Gia nhập nhóm**, nhập thông điệp rồi bấm **Gửi thông điệp**.
4. Bấm **Rời nhóm** hoặc **Đóng** để rời khỏi nhóm Multicast và đóng socket sạch.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `ThucHanh6/Bai6_3_2/`:

```bash
# Biên dịch và chạy kiểm thử tự động
rm -rf MulticastMessage/build && mkdir -p MulticastMessage/build/classes MulticastMessage/build/test/classes
javac -encoding UTF-8 -d MulticastMessage/build/classes MulticastMessage/src/multicastmessage/*.java
javac -encoding UTF-8 -cp MulticastMessage/build/classes -d MulticastMessage/build/test/classes MulticastMessage/test/multicastmessage/TestBai6_3_2.java
java -Djava.awt.headless=true -cp MulticastMessage/build/test/classes:MulticastMessage/build/classes multicastmessage.TestBai6_3_2

# Chạy giao diện
java -cp MulticastMessage/build/classes multicastmessage.Main
```
