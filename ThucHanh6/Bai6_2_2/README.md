# Bài 6.2.2 — UDP Client-Server máy tính 2 số nguyên

Gồm 2 project NetBeans Java with Ant độc lập (logo tách trà) đúng cấu trúc `hinh-anh/trang87_hinh-1.png`:

- `UDPServer/` (`udpserver.Main`, `udpserver.UDPServer`): lắng nghe cổng UDP `1234`, xử lý **đa luồng**, tách chuỗi `so1@pheptoan@so2`, tính `+`, `-`, `*`, `/` (phép chia trả số thực `float`, chặn chia cho `0`).
- `UDPClient/` (`udpclient.Main`, `udpclient.frmClient`): form `JFrame` khớp hình trang 88 (`Nhập địa chỉ` `txtDomain`, `txtSo1`, `cboPhepToan`, `txtSo2`, `Kết quả` `txtKetQua` nền xám, nút **Tính**, **Thoát**).

## Lưu ý cổng `1234`

Cả `ThucHanh6/Bai6_2_1/UDPServer` và `ThucHanh6/Bai6_2_2/UDPServer` cùng dùng cổng `1234` theo sách. Hãy **dừng `UDPServer` bài 6.2.1** trước khi chạy `UDPServer` bài 6.2.2 để tránh lỗi `java.net.BindException: Address already in use`.

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh6/Bai6_2_2/` → mở cả **`UDPServer`** và **`UDPClient`**.
2. **Chạy Server trước:** chuột phải `UDPServer/Source Packages/udpserver/UDPServer.java` → **Run File** (`Shift+F6`). Output hiện `Server is listening`.
3. **Chạy Client:** chuột phải `UDPClient/Source Packages/udpclient/frmClient.java` → **Run File** (`Shift+F6`).
4. Thử các trường hợp:
   - `1`, `+`, `2` → `3`
   - `7`, `-`, `5` → `2`
   - `6`, `*`, `7` → `42`
   - `7`, `/`, `2` → `3.5`
   - `5`, `/`, `0` → hiện hộp thoại `"Không thể chia cho 0"`
   - `abc`, `+`, `2` → hiện hộp thoại `"Vui lòng nhập hai số nguyên hợp lệ!"`
5. Tắt `UDPServer` khi xong để giải phóng cổng `1234`.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `ThucHanh6/Bai6_2_2/`:

```bash
# Biên dịch và chạy kiểm thử tự động cho UDPServer
rm -rf UDPServer/build && mkdir -p UDPServer/build/classes UDPServer/build/test/classes
javac -encoding UTF-8 -d UDPServer/build/classes UDPServer/src/udpserver/*.java
javac -encoding UTF-8 -cp UDPServer/build/classes -d UDPServer/build/test/classes UDPServer/test/udpserver/TestBai6_2_2.java
java -Djava.awt.headless=true -cp UDPServer/build/test/classes:UDPServer/build/classes udpserver.TestBai6_2_2

# Terminal 1 — chạy UDPServer (cổng 1234)
java -cp UDPServer/build/classes udpserver.UDPServer
```

```bash
# Terminal 2 — biên dịch và chạy UDPClient
mkdir -p UDPClient/build/classes
javac -encoding UTF-8 -d UDPClient/build/classes UDPClient/src/udpclient/*.java
java -cp UDPClient/build/classes udpclient.Main
```

*(Ghi chú: hình sách trang 88 chép nhầm nhãn `"Nhập chuỗi"` từ bài 6.2.1; form sửa lại thành `"Nhập số"` cho khớp 2 ô số nguyên `txtSo1`, `txtSo2`, bổ sung xử lý đa luồng, chặn chia 0 và timeout 3 giây.)*
