# Đề 1 — Client-Server đổi số nguyên sang nhị phân (`De1_DoiNhiPhan`)

Project NetBeans Java with Ant (logo tách trà) thực hiện bài tập TCP Client-Server tuần tự:

- `de1.BinaryConverter`: đổi chuỗi số nguyên (hỗ trợ số âm và số lớn bằng `BigInteger`) sang chuỗi nhị phân; nếu không phải số nguyên trả `"không phải là số nguyên"`.
- `de1.BinaryServer`: lắng nghe cổng mặc định `5011`, **chỉ phục vụ 1 client tại 1 thời điểm**; server luôn tiếp tục nhận kết nối mới dù tất cả client trước đã thoát.
- `de1.BinaryClient`: cho phép nhập chuỗi số nguyên từ bàn phím và gửi lên server; nếu đang có 1 client khác kết nối tới server, client thứ 2 vẫn nhập và bấm Enter nhưng chưa hiện kết quả ngay mà in thông báo `"Đang có 1 client khác kết nối đến server, bạn cần phải chờ..."`. Ngay khi client đầu tiên gõ `exit`, server nhận và xử lý luôn chuỗi client thứ 2 đã gửi trước đó rồi trả kết quả ngay lập tức.
- `de1.TestDe1`: 21 kiểm thử headless (chuyển đổi nhị phân, sai định dạng, client 2 gửi trước + hiện thông báo chờ + nhận kết quả ngay khi client 1 `exit`, server vẫn sống sau khi mọi client thoát).

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh5/Bai5_MoRong/` → mở **`De1_DoiNhiPhan`**.
2. **Bật Server:** chuột phải `Source Packages/de1/BinaryServer.java` → **Run File** (`Shift+F6`). Output hiện `BinaryServer dang lang nghe tren cong 5011...`.
3. **Bật Client 1:** chuột phải `Source Packages/de1/BinaryClient.java` → **Run File** (`Shift+F6`).
   - Thử nhập `10` → `Kết quả: 1010`; nhập `-5` → `Kết quả: -101`; nhập `abc` → `Kết quả: không phải là số nguyên`.
4. **Kiểm tra Client 2 khi Client 1 chưa thoát:** giữ nguyên Client 1, chuột phải `BinaryClient.java` → **Run File** (`Shift+F6`) thêm lần nữa.
   - Client 2 vẫn hiện dòng nhắc `Nhập chuỗi số nguyên (gõ 'exit' để thoát): `.
   - Nhập `13` rồi bấm Enter → chưa ra kết quả liền, sau ~0,3 giây hiện thông báo `Đang có 1 client khác kết nối đến server, bạn cần phải chờ...`.
5. **Client 1 thoát → Client 2 nhận kết quả ngay:** quay sang tab Output của Client 1, gõ `exit` và nhấn Enter → Client 1 thoát, ngay lập tức Server xử lý chuỗi `13` mà Client 2 đã gửi trước đó và tab Output của Client 2 hiện `Kết quả: 1101` rồi cho nhập tiếp bình thường.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `ThucHanh5/Bai5_MoRong/De1_DoiNhiPhan/`:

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
