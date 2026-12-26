# Bài 5.3.5 — Chương trình đọc thông tin Socket

Project NetBeans Java with Ant (logo tách trà):

- `TCPSocketInfo/` (`tcpsocketinfo.Main`, `tcpsocketinfo.frmSocketInfo`, `tcpsocketinfo.SocketInfoHelper`): đọc thông tin socket tại máy cục bộ và thông tin socket kết nối tới máy chủ trên cổng `80` (hoặc cổng bất kỳ nhập trên form).

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh5/Bai5_3_5/` → mở **`TCPSocketInfo`**.
2. Bấm **Run Project** (`F6`) hoặc chuột phải `frmSocketInfo.java` → **Run File** (`Shift+F6`).
3. Thử 2 chức năng:
   - Bấm **Thông tin cục bộ**: hiển thị tên máy, địa chỉ IP, socket tạm cục bộ và trạng thái đã đóng sau khi đọc.
   - Nhập máy chủ có mở cổng 80 (ví dụ `example.com` khi có Internet, cổng `80`, hoặc `127.0.0.1` với cổng `1234` khi đang bật `TCPServer`) → bấm **Kết nối cổng 80** → hiển thị socket cục bộ, socket máy chủ và `Đã kết nối: true`.

## Cách biên dịch và chạy bằng Terminal (macOS / Ubuntu)

```bash
mkdir -p TCPSocketInfo/build/classes
javac -encoding UTF-8 -d TCPSocketInfo/build/classes TCPSocketInfo/src/tcpsocketinfo/*.java
java -cp TCPSocketInfo/build/classes tcpsocketinfo.Main
```
