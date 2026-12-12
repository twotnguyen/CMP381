---
name: cmp381-test-and-verify
description: Use when verifying a CMP381 lab — headless TestSuite (PASS/FAIL, exit code), real-GUI E2E by clicking buttons and reading dialogs or result fields, rendering forms to PNG to check layout, and writing a TEST_CASES.md with real outputs. Trigger on "test", "kiem thu", "chay thu", "kiem tra giao dien", "TEST_CASES".
---

# Kiểm thử và xác minh bài lab CMP381

Nguyên tắc: **không báo đã xong khi chưa chạy**. Kết quả trong báo cáo phải là kết quả thật; nếu một bước chưa làm được, nói rõ.

## 1. Test headless (tự động, không cần mạng)

File `test/TestSuite.java` theo mẫu:
- Mỗi kiểm tra gọi `check(tên, boolean)`, in `PASS - ...` hoặc `FAIL - ...`.
- Cuối cùng in `=== KET QUA: X pass, Y fail ===`; `System.exit(1)` nếu có fail.
- Dùng `Callable` cho `eq(...)`, `throwsUnknownHost(...)`, `argLoi(...)` để kiểm tra ngoại lệ.
- Khởi tạo mọi form trong headless (`khoiTao(FrmX::new)`) để bắt lỗi lệch `.java`/`.form`.

Quy tắc:
- Chỉ dùng IP literal và `127.0.0.1`/`localhost`. Không test tên miền thật trong `TestSuite`, vì DNS làm test không ổn định.
- Ca đặc biệt cần có: chuỗi rỗng, `null`, input sai định dạng, biên (`/0`, `/32`, octet 255), và ca không được rơi về loopback.
- Chạy lặp lại ít nhất 2–3 lần, kết quả phải giống nhau.

Lệnh:

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanhN/*.java && echo MAIN_OK
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanhN.TestSuite > run.log; echo "exit=$?"
tail -1 run.log; grep FAIL run.log || true; rm -f run.log
```

Lưu ý: khi dùng `| tail`, mã thoát là của `tail`. Ghi vào file trước rồi đọc `$?`, hoặc dùng `PIPESTATUS`.

## 2. E2E trên GUI thật (cần mạng nếu có tên miền)

Mục tiêu: bấm nút thật và đọc kết quả thật, không chỉ gọi helper.

Kỹ thuật đã dùng (trình chạy đặt trong scratchpad, không đưa vào repo):
1. Tạo `JFrame` chứa `JDesktopPane`, thêm form `JInternalFrame`, `setVisible(true)`.
2. Điền input bằng `setText` (đọc field qua reflection `getDeclaredField` + `setAccessible`).
3. Bấm nút bằng `SwingUtilities.invokeLater(button::doClick)` — **không** dùng `invokeAndWait` vì `JOptionPane` là modal và sẽ chặn luồng.
4. Một luồng nền quét `Window.getWindows()`; khi thấy `JDialog` hiển thị thì đọc `JLabel` trong đó (đó là nội dung hộp thoại), rồi `dispose()` bằng `invokeLater`.
5. Nếu không có hộp thoại, đọc ô kết quả (`JTextField.getText()` hoặc `DefaultListModel`) sau khi nó có giá trị và chờ thêm ~1.5 giây để chắc không còn hộp thoại.
6. Ghi lại từng ca: nhập, kỳ vọng, thực tế.

Chạy: `java -cp <build-classes-và-driver> Driver`. Đặt driver trong scratchpad; không commit.

## 3. Render form ra PNG để kiểm tra bố cục

Không cần quyền ghi màn hình. Cách làm:

```java
JFrame host = new JFrame(); JDesktopPane desk = new JDesktopPane(); host.setContentPane(desk);
JInternalFrame f = /* new FrmX() */; desk.add(f); f.setLocation(0,0); f.setVisible(true);
host.setSize(f.getWidth()+20, f.getHeight()+20); host.setVisible(true);
BufferedImage img = new BufferedImage(f.getWidth(), f.getHeight(), BufferedImage.TYPE_INT_RGB);
Graphics2D g = img.createGraphics(); f.printAll(g); g.dispose();
ImageIO.write(img, "png", new File(".../FrmX.png"));
```

Đọc PNG bằng công cụ Read để xem. Kiểm tra:
- Nhãn và ô nhập thẳng cột; nút bấm thẳng cột ô nhập.
- Không có chữ bị cắt; kích thước cửa sổ vừa đủ (`pack()`).
- Ô kết quả có màu nền như trong sách.
- Cửa sổ chính: thanh menu hiện (dùng `getJMenuBar() != null` để kiểm tra, vì `printAll` không vẽ menu bar của JFrame).

## 4. TEST_CASES.md

- Chạy từng input qua logic thật (trình thăm dò) trước khi ghi kỳ vọng. Không viết kỳ vọng theo suy đoán.
- Với ca phụ thuộc DNS, ghi rõ "ví dụ tại thời điểm kiểm tra" và giữ phần "loại kết quả" (cùng/khác IP, IPv4/IPv6, có lỗi).
- Với ca phụ thuộc máy (IP LAN, Localhost), ghi rõ điều kiện.
- Nhóm theo bài; mỗi bài một bảng: `# | Nhập | Kỳ vọng | Ghi chú`.

## 5. Báo cáo

- Liệt kê số test pass/fail thực tế, số ca E2E đã chạy, và những gì chưa kiểm tra (ví dụ: chưa mở trong NetBeans, chưa thử Ubuntu/Windows).
- Nếu có ca fail hoặc cảnh báo, báo nguyên văn, không tóm tắt cho đẹp.
