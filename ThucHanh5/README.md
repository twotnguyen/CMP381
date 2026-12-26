# Bài 5 — TCP Socket, FTP (ThucHanh5)

Cửa sổ chính `ThucHanh5` (menu **Hệ thống** / **Chức năng**) mở 6 bài thực hành dưới dạng `JInternalFrame`. Tất cả 8 form (`ThucHanh5` và 7 form bài tập) có cặp `.form`/`.java` chuẩn NetBeans GUI Builder, đã kiểm tra mở tab **Design** trực tiếp trong Apache NetBeans không lỗi và thiết kế khớp hình mẫu trong sách (`CMP381.md` / `CMP381.pdf`).

## Ánh xạ bài tập — form — hình mẫu

| Bài | Form (`FrmXxx`) | Hình mẫu sách | Lớp logic | Chức năng |
|---|---|---|---|---|
| 5.3.1 | `FrmUpperCase` | `hinh-anh/trang55_hinh-1.png` | `TcpUpperServer`, `TcpUpperClient` | Nhập chuỗi → truyền qua TCP server đa luồng → nhận kết quả chữ in hoa vào ô nền xám `txtketqua` |
| 5.3.2 | `FrmCalculator` | `hinh-anh/trang59_hinh-1.png` | `TcpCalculatorServer`, `TcpCalculatorClient` | Nhập 2 số nguyên + chọn phép toán (`+`, `-`, `*`, `/`) → gửi `so1@pheptoan@so2` lên server đa luồng → nhận kết quả (phép chia trả số thực như sách) |
| 5.3.3 | `FrmChat` | `hinh-anh/trang63_hinh-1.png` | `TcpChatService`, `ChatPeer` | Nhập IP máy chủ, Nick, khung lịch sử `txtchat`, khung soạn `txtsend` + nút **Send** / **Thoát**; tự mở cổng lắng nghe |
| 5.3.4 | `FrmPortScanner` | `hinh-anh/trang65_hinh-1.png` | `PortScanner` | Nhập tên miền/IP (`txtDomain`), bấm **Kiểm tra** quét cổng `1024..65535` song song (có thể bấm **Dừng**), hiển thị cổng mở trong `txtPorts` |
| 5.3.5 | `FrmSocketInfo` | *(tự thiết kế theo đề)* | `SocketInfo` | Đọc thông tin socket máy cục bộ và thông tin socket kết nối tới máy chủ cổng 80 |
| 5.3.6 | `FrmFtpClient`, `FrmFtpServer` | `hinh-anh/trang69_hinh-1.png` | `FtpServer`, `FtpClient`, `FtpXacThuc`, `FtpAuthDemo`, `FtpAuthDatabase` | FTP mô phỏng: `Domain`, `up`, `download`, `user`, `Pass`, `Login`, `Browse`, `JSplitPane` gồm `Client's Folder` (`lstClientPath`) và `Server Folder` (`lstPath`) |

## Cổng mặc định và cách chạy server

- **5.3.1**: cổng mặc định `1234` (`TcpUpperServer.PORT`), giống sách. Nếu chưa bật server độc lập, `FrmUpperCase` tự bật `TcpUpperServer` nội bộ trên cổng `1234` khi bấm **Truyền chuỗi** và đóng sạch khi thoát form. Cũng có thể chạy riêng `TcpUpperServer` (`Shift+F6` trong NetBeans hoặc `java -cp build/classes thuchanh5.TcpUpperServer [cổng]`).
- **5.3.2**: cổng mặc định `1235` (`TcpCalculatorServer.PORT`, tách khỏi `1234` để mở cùng lúc với 5.3.1 trong `ThucHanh5`). `FrmCalculator` tự bật `TcpCalculatorServer` nội bộ khi cần và đóng khi thoát, hoặc chạy riêng `TcpCalculatorServer`.
- **5.3.3**: cổng mặc định `1236` (`TcpChatService.DEFAULT_PORT`). Khi mở nhiều cửa sổ `FrmChat` trên cùng máy để thử nghiệm, cửa sổ sau tự chọn cổng kế tiếp (`1237`, ...) và hiện cổng trên thanh tiêu đề; ô **Nhập IP máy chủ** chấp nhận cả `IP` (mặc định cổng `1236`) và `IP:cổng` (ví dụ `127.0.0.1:1237`).
- **5.3.6**: cổng mặc định `10000` (`FtpServer.PORT`), giống sách. Mở menu **5.3.6 - FTP mô phỏng** sẽ mở cả `FrmFtpServer` và `FrmFtpClient`; bấm **Bắt đầu** ở `FrmFtpServer`, sau đó đăng nhập `tu`/`tu` ở `FrmFtpClient`.

## Build, test, chạy (từ thư mục `ThucHanh5/`)

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanh5/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh5.TestSuite
java -cp build/classes thuchanh5.ThucHanh5        # chạy GUI
```

Kỳ vọng: `=== KET QUA: 68 pass, 0 fail ===`, exit code `0`. Trên Windows dùng `;` thay `:` trong `-cp`.

## Giao thức FTP mô phỏng (5.3.6)

```
Client -> DANGNHAP / user / pass
Server -> OK / <thu muc goc> / <so muc> / <ten muc...>   hoặc  LOI / <thong bao>
Client -> DOWNLOAD / <duong dan tuong doi>
Server -> OK / <so byte> + byte[]                        hoặc  LOI / <thong bao>
Client -> UPLOAD / <ten tap tin> / <so byte> + byte[]
Server -> DANHAN / <so muc> / <ten muc...>               hoặc  LOI / <thong bao>
Client -> THOAT
```

## Sai khác có chủ ý so với code mẫu trong sách

- **Nhãn 5.3.2**: hình sách `trang59_hinh-1.png` ghi nhầm nhãn `"Nhập chuỗi"` (chép từ 5.3.1); form sửa lại thành `"Nhập số"` cho đúng chức năng nhập hai số nguyên và giữ nguyên bố cục `[txtso1] [cbopheptoan] [txtso2]`.
- **Nút Thoát**: các form con là `JInternalFrame` nên nút **Thoát**/**Đóng** gọi `dispose()` thay vì `System.exit(0)` để không tắt toàn bộ cửa sổ chính `ThucHanh5`.
- **Cổng 5.3.2 & 5.3.3**: tách thành `1235` và `1236` (sách dùng `1234` cho cả 3 bài vì tách project riêng) để mở song song trong cùng `ThucHanh5` không đụng cổng.
- **Chặn chuỗi host rỗng**: mọi client/scanner chặn chuỗi host rỗng trước khi tạo `InetAddress`/`Socket` (tránh bẫy `InetAddress.getByName("")` trả về loopback).
- **FTP I/O**: không dùng `available()` + `read()` một lần như sách (dễ thiếu byte) và không tạo lại `Scanner`/`PrintWriter` trên cùng socket; mọi lần truyền đều gửi độ dài tường minh (`SocketIO` + `readNBytes`), upload ghi file tạm rồi `move` thay thế và luôn đọc hết payload trước khi từ chối tên xấu để không lệch phiên.
- **FTP xác thực CSDL**: mặc định bật chế độ demo `tu`/`tu` (`FtpAuthDemo`) để chạy offline không cần MariaDB. Bỏ chọn ô demo ở `FrmFtpServer` để dùng `FtpAuthDatabase` (CSDL Bài 1 — cần tự thêm jar MariaDB JDBC vào classpath và bật MariaDB; chế độ CSDL chưa kiểm chứng trên máy này).

## Kiểm thử đã thực hiện

- **Headless `TestSuite`**: 68 pass, 0 fail (chạy lặp lại 2 lần, macOS Temurin JDK 25, `javac.source/target=21`).
- **Apache NetBeans Design tab**: mở trực tiếp tất cả 8 file form (`ThucHanh5`, `FrmUpperCase`, `FrmCalculator`, `FrmChat`, `FrmPortScanner`, `FrmSocketInfo`, `FrmFtpClient`, `FrmFtpServer`) trong Apache NetBeans (hồ sơ tạm độc lập) — xác nhận 8 `FormDesignerTC` / `FormDesigner` / `FormModel` nạp đủ với 0 `InvalidComponent`, 0 hộp thoại lỗi và 0 lỗi trong `messages.log`.
- **Render PNG**: render toàn bộ 7 form bài tập ra PNG và kiểm tra bố cục so với hình trong sách (đã chỉnh `cbopheptoan` trong `FrmCalculator` không bị cắt `...`).
- **GUI E2E thật** (driver tạm ngoài repo): 24 pass, 0 fail — bấm nút thật `doClick()`, đọc hộp thoại `JOptionPane`, kiểm tra giao tiếp TCP/chat/quét cổng/socket info/FTP tải lên & tải xuống file trên đĩa.

Chưa kiểm chứng: xác thực FTP với MariaDB thật (máy không chạy MariaDB và repo không kèm jar JDBC), build bằng Ant, chạy trực tiếp trên Ubuntu/Windows và chat giữa hai máy LAN vật lý khác nhau.
