# Bài 5.3.2 — TCP Client-Server máy tính 2 số nguyên

Gồm 2 project NetBeans Java with Ant độc lập (logo tách trà):

- `TCPServer/` (`tcpserver.Main`, `tcpserver.TCPServer`, `tcpserver.ServerThread`): lắng nghe cổng `1234`, đa luồng, tách chuỗi dạng `so1@pheptoan@so2`, tính `+`, `-`, `*`, `/` (phép chia trả số thực `float`, chặn chia cho `0`).
- `TCPClient/` (`tcpclient.Main`, `tcpclient.frmClient`): form `JFrame` khớp hình trang 59 (`txtso1`, `cbopheptoan`, `txtso2`, `txtketqua`, nút **Tính**, **Thoát**).

## Lưu ý cổng `1234`

Cả `ThucHanh5/Bai5_3_1/TCPServer` và `ThucHanh5/Bai5_3_2/TCPServer` đều dùng cổng `1234` theo sách. Hãy **dừng `TCPServer` của bài 5.3.1** (nút Stop màu đỏ trong khung Output của NetBeans) trước khi chạy `ThucHanh5/Bai5_3_2/TCPServer`, tránh lỗi `java.net.BindException: Address already in use`.

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh5/Bai5_3_2/` → mở cả **`TCPServer`** và **`TCPClient`**.
2. **Chạy Server trước:** chuột phải `TCPServer/Source Packages/tcpserver/TCPServer.java` → **Run File** (`Shift+F6`). Output hiện `Server listening...`.
3. **Chạy Client:** chuột phải `TCPClient/Source Packages/tcpclient/frmClient.java` → **Run File** (`Shift+F6`).
4. Thử các trường hợp:
   - `7`, `+`, `5` → `12`
   - `7`, `-`, `5` → `2`
   - `7`, `*`, `5` → `35`
   - `7`, `/`, `2` → `3.5`
   - `7`, `/`, `0` → hiện hộp thoại `"Không thể chia cho 0"`
   - `abc`, `+`, `5` → hiện hộp thoại `"Vui lòng nhập hai số nguyên hợp lệ!"`
5. Tắt `TCPServer` khi hoàn tất để giải phóng cổng `1234`.

## Cách biên dịch và chạy bằng Terminal (macOS / Ubuntu)

```bash
# Terminal 1 — chạy TCPServer (cổng 1234)
mkdir -p TCPServer/build/classes
javac -encoding UTF-8 -d TCPServer/build/classes TCPServer/src/tcpserver/*.java
java -cp TCPServer/build/classes tcpserver.TCPServer
```

```bash
# Terminal 2 — chạy TCPClient
mkdir -p TCPClient/build/classes
javac -encoding UTF-8 -d TCPClient/build/classes TCPClient/src/tcpclient/*.java
java -cp TCPClient/build/classes tcpclient.Main
```
