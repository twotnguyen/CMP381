# Đề 2 — Client-Server liệt kê thư mục theo lệnh `LIST` (`De2_ListThuMuc`)

Project NetBeans Java with Ant (logo tách trà) thực hiện bài tập TCP Client-Server nhận câu lệnh `LIST <tên thư mục>`:

- `de2.DirectoryLister`: xử lý câu lệnh `LIST <tên thư mục>` (hỗ trợ đường dẫn có khoảng trắng hoặc bọc dấu ngoặc kép `"..."`), trả danh sách `[DIR]` (thư mục con) trước rồi `[FILE]` (tập tin kèm kích thước); báo rõ nếu sai cú pháp, thư mục không tồn tại, không phải thư mục hoặc thư mục rỗng.
- `de2.ListServer`: lắng nghe cổng mặc định `5012`, phục vụ đa luồng và gửi số dòng kèm toàn bộ danh sách về cho client.
- `de2.ListClient`: cho người dùng nhập câu lệnh từ bàn phím, gửi tới server và in kết quả ra màn hình; gõ `exit` để thoát.
- `de2.TestDe2`: 15 kiểm thử headless (thư mục có khoảng trắng, ngoặc kép, thư mục rỗng, không tồn tại, tập tin, sai cú pháp, phiên TCP).

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh5/Bai5_MoRong/` → mở **`De2_ListThuMuc`**.
2. **Bật Server:** chuột phải `Source Packages/de2/ListServer.java` → **Run File** (`Shift+F6`). Output hiện `ListServer dang lang nghe tren cong 5012...`.
3. **Bật Client:** chuột phải `Source Packages/de2/ListClient.java` → **Run File** (`Shift+F6`).
4. Nhập các câu lệnh thử nghiệm trong khung Output của Client:
   - `LIST .` — liệt kê thư mục hiện tại của project.
   - `LIST /Users/twot/Desktop` *(macOS)* hoặc `LIST /tmp` *(macOS/Ubuntu)* hoặc `LIST C:\Windows` *(Windows)*.
   - `LIST /duong-dan-khong-ton-tai` → báo `"Thư mục không tồn tại: ..."`.
   - `DIR /tmp` → báo `"Cú pháp không hợp lệ. Dùng: LIST <tên thư mục>"`.
   - `exit` → thoát chương trình client.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `ThucHanh5/Bai5_MoRong/De2_ListThuMuc/`:

```bash
# Biên dịch và chạy bộ test tự động (15 pass, 0 fail)
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/de2/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/de2/TestDe2.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes de2.TestDe2
```

```bash
# Terminal 1 — chạy Server (mặc định cổng 5012)
java -cp build/classes de2.ListServer

# Terminal 2 — chạy Client
java -cp build/classes de2.ListClient
# Hoặc chỉ định host/cổng: java -cp build/classes de2.ListClient 127.0.0.1 5012
```
