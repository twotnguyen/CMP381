# Bài 6.2.3 — Chương trình Chat hai máy bằng UDP (`UDPChat`)

Project NetBeans Java with Ant (logo tách trà) theo hướng dẫn trang 90–92:

- `UDPChat/` (`udpchat.Main`, `udpchat.Chat`): form `JFrame` khớp hình trang 90 (`Domain` `txtDomain`, khung lịch sử `txtChatContent`, ô nhập `txtChat`, nút **Send**).
- Mỗi cửa sổ tự mở cổng lắng nghe mặc định `1234`; nếu chạy 2 cửa sổ trên cùng 1 máy thì cửa sổ thứ 2 tự chọn cổng kế tiếp (`1235`, `1236`, ...) và hiển thị trên thanh tiêu đề cửa sổ (`Send (cổng 1235)`).

## Cách test trên 1 máy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh6/Bai6_2_3/` → mở **`UDPChat`**.
2. **Mở cửa sổ 1:** chuột phải `Main.java` (hoặc `Chat.java`) → **Run File** (`Shift+F6`). Thanh tiêu đề hiện `Send (cổng 1234)`.
3. **Mở cửa sổ 2 (không tắt cửa sổ 1):** bấm **Run File** (`Shift+F6`) thêm lần nữa. Thanh tiêu đề hiện `Send (cổng 1235)`.
4. Nhập chéo địa chỉ của nhau ở ô **Domain**:
   - **Cửa sổ 1 (cổng 1234):** `Domain` = `127.0.0.1:1235`.
   - **Cửa sổ 2 (cổng 1235):** `Domain` = `127.0.0.1:1234` *(hoặc `localhost`)*.
5. Nhập tin nhắn vào ô bên dưới rồi bấm **Send** (hoặc nhấn `Enter`) ở cả 2 cửa sổ để chat 2 chiều. Gửi `end.` sẽ dừng luồng lắng nghe bên nhận theo đúng điều kiện kết thúc trong sách.

## Cách chạy trên 2 máy trong cùng mạng LAN

- Chạy `UDPChat` trên cả 2 máy (đảm bảo cổng UDP `1234` không bị bài khác chiếm).
- Mỗi máy nhập trực tiếp IP LAN của máy kia vào ô **Domain** (ví dụ `192.168.1.15`, mặc định cổng `1234`) rồi gõ tin và bấm **Send**.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `ThucHanh6/Bai6_2_3/`:

```bash
# Biên dịch và chạy kiểm thử tự động
rm -rf UDPChat/build && mkdir -p UDPChat/build/classes UDPChat/build/test/classes
javac -encoding UTF-8 -d UDPChat/build/classes UDPChat/src/udpchat/*.java
javac -encoding UTF-8 -cp UDPChat/build/classes -d UDPChat/build/test/classes UDPChat/test/udpchat/TestBai6_2_3.java
java -Djava.awt.headless=true -cp UDPChat/build/test/classes:UDPChat/build/classes udpchat.TestBai6_2_3

# Chạy 2 cửa sổ từ 2 Terminal riêng
java -cp UDPChat/build/classes udpchat.Main
```

*(Sai khác sửa lỗi so với code mẫu sách: sửa lỗi chính tả biến `sendPaket` → `sendPacket`, cập nhật tin vừa gửi lên `txtChatContent` và xóa ô `txtChat`, dùng `SwingUtilities.invokeLater` khi cập nhật UI từ luồng nhận, hỗ trợ thêm `host:port` để test được trên 1 máy.)*
