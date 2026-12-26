# Bài 6.3.1 — Minh họa giao thức FTP gửi tập tin qua UDP Socket

Gồm 2 project NetBeans Java with Ant độc lập (logo tách trà) thực hiện truyền tập tin hai chiều (Upload & Download) đáng tin cậy qua UDP bằng cơ chế **stop-and-wait ACK** (chia gói 4096 byte, gửi lại tối đa 3 lần khi mất gói, ghi file tạm `.part` rồi chuyển nguyên tử sang file đích):

- `UDPFTPServer/` (`udpftpserver.Main`, `udpftpserver.UDPFTPServer`): lắng nghe cổng mặc định `10001`, tự tạo thư mục gốc `~/cmp381-udp-ftp` cùng tập tin mẫu `hello.txt`, hỗ trợ `LIST`, `UPLOAD` và `DOWNLOAD` đa luồng trên cổng dữ liệu tạm riêng cho từng phiên.
- `UDPFTPClient/` (`udpftpclient.Main`, `udpftpclient.UdpFtpClient`, `udpftpclient.frmUDPFTPClient`): giao diện `JFrame` gồm `Domain`, `Port`, nút **Kết nối**, **Upload**, **Download**, **Browse** và 2 khung danh sách `Client's Folder` / `Server Folder`.

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh6/Bai6_3_1/` → mở cả **`UDPFTPServer`** và **`UDPFTPClient`**.
2. **Chạy Server trước:** chuột phải `UDPFTPServer/Source Packages/udpftpserver/Main.java` → **Run File** (`Shift+F6`). Output hiển thị cổng `10001` và đường dẫn thư mục gốc (`~/cmp381-udp-ftp`).
3. **Chạy Client:** chuột phải `UDPFTPClient/Source Packages/udpftpclient/frmUDPFTPClient.java` (hoặc `Main.java`) → **Run File** (`Shift+F6`).
4. Thao tác trên `UDPFTPClient`:
   - Bấm **Kết nối** → khung **Server Folder** hiển thị `hello.txt`.
   - Bấm **Browse** → chọn thư mục bất kỳ trên máy client → khung **Client's Folder** hiển thị danh sách tập tin.
   - **Download:** chọn `hello.txt` bên **Server Folder** → bấm **Download** → file được tải về thư mục client.
   - **Upload:** chọn một tập tin bên **Client's Folder** → bấm **Upload** → file được gửi lên `~/cmp381-udp-ftp` và hiện ngay trong **Server Folder**.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `ThucHanh6/Bai6_3_1/`:

```bash
# Biên dịch và chạy kiểm thử tự động cho UDPFTPServer (LIST, UPLOAD/DOWNLOAD 10KB, chống path traversal)
rm -rf UDPFTPServer/build && mkdir -p UDPFTPServer/build/classes UDPFTPServer/build/test/classes
javac -encoding UTF-8 -d UDPFTPServer/build/classes UDPFTPServer/src/udpftpserver/*.java
javac -encoding UTF-8 -cp UDPFTPServer/build/classes -d UDPFTPServer/build/test/classes UDPFTPServer/test/udpftpserver/TestUDPFTPServer.java
java -Djava.awt.headless=true -cp UDPFTPServer/build/test/classes:UDPFTPServer/build/classes udpftpserver.TestUDPFTPServer

# Terminal 1 — chạy UDPFTPServer (tùy chọn truyền [thư_mục_gốc] [cổng])
java -cp UDPFTPServer/build/classes udpftpserver.Main
```

```bash
# Terminal 2 — biên dịch và chạy UDPFTPClient
mkdir -p UDPFTPClient/build/classes
javac -encoding UTF-8 -d UDPFTPClient/build/classes UDPFTPClient/src/udpftpclient/*.java
java -cp UDPFTPClient/build/classes udpftpclient.Main
```
