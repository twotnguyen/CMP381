# Đề 1 — Client-Server đổi số nguyên sang nhị phân (`De1_DoiNhiPhan`)

Project NetBeans Java with Ant (logo tách trà) thực hiện bài tập TCP Client-Server tuần tự:

- `de1.BinaryConverter`: đổi chuỗi số nguyên (hỗ trợ số âm và số lớn bằng `BigInteger`) sang chuỗi nhị phân; nếu không phải số nguyên trả `"không phải là số nguyên"`.
- `de1.BinaryServer`: lắng nghe cổng mặc định `5011`, **chỉ phục vụ 1 client tại 1 thời điểm**; client thứ 2 kết nối sẽ ở **trạng thái đợi** cho tới khi client đầu gõ `exit` hoặc ngắt kết nối; server luôn tiếp tục nhận kết nối mới dù tất cả client đã thoát.
- `de1.BinaryClient`: nhập chuỗi số nguyên từ bàn phím, gửi sang server, in kết quả; gõ `exit` để thoát client.
- `de1.TestDe1`: 21 kiểm thử headless (chuyển đổi nhị phân, sai định dạng, hàng đợi 2 client tuần tự, server vẫn sống sau khi client thoát).

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `Bai5_MoRong/` → mở **`De1_DoiNhiPhan`**.
2. **Bật Server:** chuột phải `Source Packages/de1/BinaryServer.java` → **Run File** (`Shift+F6`). Output hiện `BinaryServer dang lang nghe tren cong 5011...`.
3. **Bật Client 1:** chuột phải `Source Packages/de1/BinaryClient.java` → **Run File** (`Shift+F6`).
   - Output hiện `Đã kết nối tới Server!`.
   - Thử nhập `10` → `Kết quả: 1010`; nhập `-5` → `Kết quả: -101`; nhập `abc` → `Kết quả: không phải là số nguyên`.
4. **Kiểm tra trạng thái đợi của Client 2:** giữ nguyên Client 1 (chưa gõ `exit`), chuột phải `BinaryClient.java` → **Run File** (`Shift+F6`) thêm lần nữa.
   - Tab Output của Client 2 sẽ dừng ở dòng `Đang kết nối tới Server ... (nếu có client khác đang kết nối, vui lòng chờ)...`.
5. **Chuyển lượt cho Client 2:** quay sang tab Output của Client 1, gõ `exit` và nhấn Enter → Client 1 thoát, ngay lập tức tab Output của Client 2 hiện `Đã kết nối tới Server!` và cho nhập số bình thường.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `Bai5_MoRong/De1_DoiNhiPhan/`:

```bash
# Biên dịch và chạy bộ test tự động (21 pass, 0 fail)
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/de1/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/de1/TestDe1.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes de1.TestDe1
```

```bash
# Terminal 1 — chạy Server (mặc định cổng 5011, có thể truyền cổng khác)
java -cp build/classes de1.BinaryServer

# Terminal 2 (và Terminal 3 để test hàng đợi) — chạy Client
java -cp build/classes de1.BinaryClient
# Hoặc chỉ định host/cổng: java -cp build/classes de1.BinaryClient 127.0.0.1 5011
```
