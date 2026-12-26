# Bài 5.3.3 — Chương trình TCPChat (hai máy chat với nhau)

Project NetBeans Java with Ant (logo tách trà):

- `TCPChat/` (`tcpclient.Main`, `tcpclient.frmClient`, `tcpclient.ThreadChat`): form `JFrame` khớp hình trang 63 (`Nhập IP máy chủ`, `Nhập Nick`, `txtchat`, `txtsend`, nút **Send**, **Thoát**).
- Mỗi cửa sổ tự mở cổng lắng nghe mặc định `1234`; nếu cổng `1234` đang bận (khi chạy 2 cửa sổ trên cùng 1 máy), tự động chọn cổng kế tiếp (`1235`, `1236`, ...) và hiển thị trên thanh tiêu đề cửa sổ.

## Cách test trên 1 máy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh5/Bai5_3_3/` → mở **`TCPChat`**.
2. **Mở cửa sổ 1:** chuột phải `frmClient.java` → **Run File** (`Shift+F6`). Xem cổng ở thanh tiêu đề, ví dụ `TCP Chat (cổng 1234)`.
3. **Mở cửa sổ 2 (không tắt cửa sổ 1):** chuột phải `frmClient.java` → **Run File** (`Shift+F6`) thêm lần nữa. Thanh tiêu đề hiện cổng tiếp theo, ví dụ `TCP Chat (cổng 1235)`.
4. Nhập chéo địa chỉ của nhau:
   - **Cửa sổ 1 (cổng 1234):** `Nhập IP máy chủ` = `127.0.0.1:1235`, `Nhập Nick` = `An`.
   - **Cửa sổ 2 (cổng 1235):** `Nhập IP máy chủ` = `127.0.0.1:1234` *(hoặc `127.0.0.1`)*, `Nhập Nick` = `Bình`.
5. Gõ tin nhắn ở ô phía dưới và bấm **Send** ở cả 2 cửa sổ để kiểm tra chat 2 chiều.

## Cách chạy trên 2 máy trong cùng mạng LAN

- Mở `TCPChat` trên cả 2 máy (đảm bảo cổng `1234` không bị bài khác chiếm và tường lửa cho phép cổng `1234`).
- Mỗi máy nhập thẳng địa chỉ IP LAN của máy kia vào ô **Nhập IP máy chủ** (ví dụ `192.168.1.15`, không cần `:1234`), nhập **Nick** và bấm **Send**.

## Cách biên dịch và chạy bằng Terminal (macOS / Ubuntu)

```bash
mkdir -p TCPChat/build/classes
javac -encoding UTF-8 -d TCPChat/build/classes TCPChat/src/tcpclient/*.java

# Mở 2 cửa sổ từ 2 Terminal riêng
java -cp TCPChat/build/classes tcpclient.Main
```
