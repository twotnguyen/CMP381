# Bài 5.3.6 — Mô phỏng giao thức FTP (FTPServer & FTPClient)

Gồm 2 project NetBeans Java with Ant độc lập (logo tách trà):

- `FTPServer/` (`ftpservervd.Main`): lắng nghe cổng `10000`, xử lý tuần tự từng client theo sách; tài khoản mặc định `tu` / `tu`; tự tạo thư mục gốc `~/cmp381-ftp` kèm tập tin mẫu `hello.txt` nếu chưa có.
- `FTPClient/` (`ftpclient.Main`, `ftpclient.frmFTPClient`): form `JFrame` khớp hình trang 69 (`Domain:`, `up`, `download`, `user`, `Pass`, `Login`, `Browse`, `JSplitPane` gồm `Client's Folder` và `Server Folder`).

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh5/Bai5_3_6/` → mở cả **`FTPServer`** và **`FTPClient`**.
2. **Chạy FTPServer trước:** chuột phải `FTPServer/Source Packages/ftpservervd/Main.java` → **Run File** (`Shift+F6`). Output in cổng `10000` và đường dẫn thư mục gốc (mặc định `~/cmp381-ftp`).
3. **Chạy FTPClient:** chuột phải `FTPClient/Source Packages/ftpclient/frmFTPClient.java` → **Run File** (`Shift+F6`).
4. Thao tác trên `FTPClient`:
   - **Đăng nhập:** giữ `Domain:` là `Localhost`, nhập `user` = `tu`, `Pass` = `tu` → bấm **Login** → hiện `"Đăng nhập thành công"` và khung **Server Folder** hiển thị `hello.txt`.
   - **Chọn thư mục máy client:** bấm **Browse** → chọn một thư mục bất kỳ trên máy → khung **Client's Folder** hiển thị danh sách tập tin trong thư mục đó.
   - **Tải xuống (`download`):** chọn `hello.txt` trong **Server Folder** → bấm **download** → tập tin được lưu vào thư mục client, khung **Client's Folder** tự cập nhật và hiện hộp thoại nội dung tập tin.
   - **Tải lên (`up`):** chọn một tập tin trong **Client's Folder** → bấm **up** → tập tin được gửi lên `~/cmp381-ftp`, hiện `"Đã gửi tập tin thành công"` và khung **Server Folder** tự cập nhật.

## Cách biên dịch và chạy bằng Terminal (macOS / Ubuntu)

```bash
# Terminal 1 — chạy FTPServer (cổng 10000, có thể truyền [thư_mục_gốc] [cổng])
mkdir -p FTPServer/build/classes
javac -encoding UTF-8 -d FTPServer/build/classes FTPServer/src/ftpservervd/*.java
java -cp FTPServer/build/classes ftpservervd.Main
```

```bash
# Terminal 2 — chạy FTPClient
mkdir -p FTPClient/build/classes
javac -encoding UTF-8 -d FTPClient/build/classes FTPClient/src/ftpclient/*.java
java -cp FTPClient/build/classes ftpclient.Main
```
