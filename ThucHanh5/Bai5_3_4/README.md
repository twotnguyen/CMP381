# Bài 5.3.4 — Chương trình kiểm tra cổng hoạt động (Port Scanner)

Project NetBeans Java with Ant (logo tách trà):

- `TCPPortScanner/` (`tcpportscanner.Main`, `tcpportscanner.frmKiemTraPort`, `tcpportscanner.PortScanner`): form `JFrame` khớp hình trang 65 (`Tên miền của máy kiểm tra:`, `txtDomain`, `Danh sách port hoạt động`, nút **Kiểm tra**, vùng `txtPorts`, nút **Đóng**).
- Quét song song khoảng cổng `1024..65535` (đúng yêu cầu sách) ở luồng nền, hiển thị ngay các cổng mở tìm được; bấm lại nút **Dừng** nếu muốn hủy sớm.

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh5/Bai5_3_4/` → mở **`TCPPortScanner`**.
2. Bấm **Run Project** (`F6`) hoặc chuột phải `frmKiemTraPort.java` → **Run File** (`Shift+F6`).
3. Giữ mặc định `localhost` (hoặc nhập IP/tên miền máy cần kiểm tra) → bấm **Kiểm tra**.
4. Các cổng đang mở trong khoảng `1024..65535` sẽ lần lượt xuất hiện trong khung **Danh sách port hoạt động**. *(Thử bật thêm `TCPServer` ở bài 5.3.1 để thấy cổng `1234` xuất hiện trong danh sách.)*

## Cách biên dịch và chạy bằng Terminal (macOS / Ubuntu)

```bash
mkdir -p TCPPortScanner/build/classes
javac -encoding UTF-8 -d TCPPortScanner/build/classes TCPPortScanner/src/tcpportscanner/*.java
java -cp TCPPortScanner/build/classes tcpportscanner.Main
```
