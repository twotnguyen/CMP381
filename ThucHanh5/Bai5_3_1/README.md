# Bài 5.3.1 — TCP Client-Server chuyển chuỗi thành chữ hoa

Gồm 2 project NetBeans Java with Ant độc lập (logo tách trà):

- `TCPServer/` (`tcpserver.Main`, `tcpserver.TCPServer`, `tcpserver.ServerThread`): lắng nghe cổng `1234`, dùng đa luồng phục vụ nhiều client cùng lúc, chuyển chuỗi nhận được thành chữ in hoa và gửi trả lại.
- `TCPClient/` (`tcpclient.Main`, `tcpclient.frmClient`): form `JFrame` khớp hình trang 55 (`Nhập chuỗi`, `Kết quả`, **Truyền chuỗi**, **Thoát**).

## Cách chạy trong Apache NetBeans

1. Vào **File → Open Project...** → chọn thư mục `ThucHanh5/Bai5_3_1/` → chọn cả 2 project **`TCPServer`** và **`TCPClient`** → bấm **Open Project**.
2. **Chạy Server trước:** chuột phải `TCPServer/Source Packages/tcpserver/TCPServer.java` (hoặc `Main.java`) → **Run File** (`Shift+F6`). Khung Output hiện `Server listening...`.
3. **Chạy Client:** chuột phải `TCPClient/Source Packages/tcpclient/frmClient.java` (hoặc `Main.java`) → **Run File** (`Shift+F6`).
4. Nhập chuỗi (ví dụ `xin chào bài 5`) vào ô **Nhập chuỗi** → bấm **Truyền chuỗi** → ô **Kết quả** hiện `XIN CHÀO BÀI 5`.
5. Có thể mở thêm nhiều cửa sổ `frmClient` (`Shift+F6` thêm lần nữa) để thử server đa luồng. Khi xong, nhớ bấm nút **Stop** (ô vuông đỏ trong khung Output) để tắt `TCPServer` và giải phóng cổng `1234`.

## Cách biên dịch và chạy bằng Terminal (macOS / Ubuntu)

Mở 2 cửa sổ Terminal tại thư mục `ThucHanh5/Bai5_3_1/`:

```bash
# Terminal 1 — biên dịch và chạy TCPServer (cổng 1234)
mkdir -p TCPServer/build/classes
javac -encoding UTF-8 -d TCPServer/build/classes TCPServer/src/tcpserver/*.java
java -cp TCPServer/build/classes tcpserver.TCPServer
```

```bash
# Terminal 2 — biên dịch và chạy TCPClient (cần màn hình GUI)
mkdir -p TCPClient/build/classes
javac -encoding UTF-8 -d TCPClient/build/classes TCPClient/src/tcpclient/*.java
java -cp TCPClient/build/classes tcpclient.Main
```

*(Trên Windows dùng `;` thay cho `:` nếu có nhiều đường dẫn trong `-cp`.)*
