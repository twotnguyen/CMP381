# Bài 6.2.1 — UDP Client-Server chuyển chuỗi thành chữ hoa

Gồm 2 project NetBeans Java with Ant độc lập (logo tách trà) đúng cấu trúc `hinh-anh/trang84_hinh-1.png`:

- `UDPServer/` (`udpserver.Main`, `udpserver.UDPServer`): lắng nghe cổng UDP `1234`, xử lý **đa luồng** mỗi gói tin đến, chuyển chuỗi nhận được thành chữ in hoa và gửi trả lại client.
- `UDPClient/` (`udpclient.Main`, `udpclient.frmClient`): form `JFrame` khớp hình trang 85 (`Nhập địa chỉ` `txtDomain`, `Nhập chuỗi` `txtChuoi`, `Kết quả` `txtKetQua` nền xám, nút **Truyền chuỗi**, **Thoát**).

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh6/Bai6_2_1/` → chọn cả 2 project **`UDPServer`** và **`UDPClient`** → bấm **Open Project**.
2. **Chạy Server trước:** chuột phải `UDPServer/Source Packages/udpserver/UDPServer.java` (hoặc `Main.java`) → **Run File** (`Shift+F6`). Output hiện `Server is listening`.
3. **Chạy Client:** chuột phải `UDPClient/Source Packages/udpclient/frmClient.java` (hoặc `Main.java`) → **Run File** (`Shift+F6`).
4. Giữ `Nhập địa chỉ` là `127.0.0.1` (hoặc nhập IP máy chạy server), nhập chuỗi (ví dụ `xin chào udp`) → bấm **Truyền chuỗi** → ô **Kết quả** hiện `XIN CHÀO UDP`.
5. Khi xong, bấm nút **Stop** (ô vuông đỏ trong Output) để tắt `UDPServer` và giải phóng cổng `1234`.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `ThucHanh6/Bai6_2_1/`:

```bash
# Biên dịch và chạy kiểm thử tự động cho UDPServer
rm -rf UDPServer/build && mkdir -p UDPServer/build/classes UDPServer/build/test/classes
javac -encoding UTF-8 -d UDPServer/build/classes UDPServer/src/udpserver/*.java
javac -encoding UTF-8 -cp UDPServer/build/classes -d UDPServer/build/test/classes UDPServer/test/udpserver/TestBai6_2_1.java
java -Djava.awt.headless=true -cp UDPServer/build/test/classes:UDPServer/build/classes udpserver.TestBai6_2_1

# Terminal 1 — chạy UDPServer (cổng 1234)
java -cp UDPServer/build/classes udpserver.UDPServer
```

```bash
# Terminal 2 — biên dịch và chạy UDPClient (cần màn hình GUI)
mkdir -p UDPClient/build/classes
javac -encoding UTF-8 -d UDPClient/build/classes UDPClient/src/udpclient/*.java
java -cp UDPClient/build/classes udpclient.Main
```

*(Sai khác cải thiện so với code mẫu sách: bổ sung xử lý đa luồng bằng thread pool đúng yêu cầu đề, đọc đúng độ dài `packet.getLength()` với UTF-8, chặn chuỗi host/dữ liệu rỗng và đặt timeout 3 giây tránh treo client khi server chưa bật.)*
