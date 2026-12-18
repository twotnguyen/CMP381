# Bài 4 — Xử lý luồng (ThucHanh4)

Cửa sổ chính `ThucHanh4` (menu **Hệ thống** / **Chức năng**) mở 5 bài dưới dạng `JInternalFrame`:

| Bài | Form | Lớp luồng | Chức năng |
|---|---|---|---|
| 4.2.1 | `FrmSingleBall` | `Ball` | Mỗi lần bấm **Start** tạo thêm một banh chạy trên luồng riêng; **Stop** dừng hết |
| 4.2.2 | `FrmMultiBall` | `Balls` | Nhập số banh rồi **Start**: nhiều banh chạy song song, mỗi banh một luồng |
| 4.3.1 | `FrmFileTWrite` | `FileTWrite` | 3 luồng ghi 3 file `so1.txt`–`so3.txt`, mỗi file 10 số ngẫu nhiên 0–999 |
| 4.3.2 | `FrmFileTReader` | `FileTReader` | 3 luồng đọc 3 file trên, báo tổng số dòng đọc được |
| 4.3.3 | `FrmDongBo` | `FileSync` | 3 luồng ghi + 1 luồng đọc cùng `dongbo.txt`, khóa `synchronized` theo từng dòng |

Logic thuần nằm trong `Ball` (`buoc()`), `Balls`, `FileTWrite`, `FileTReader`, `FileSync`; mỗi form có cặp `.form` (NetBeans Design) + `.java`. Các file `so*.txt`, `dongbo.txt` được tạo ở thư mục hiện hành khi chạy chương trình.

## Build, test, chạy (từ thư mục `ThucHanh4/`)

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanh4/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh4.TestSuite
java -cp build/classes thuchanh4.ThucHanh4        # chạy GUI
```

Kỳ vọng: `=== KET QUA: 18 pass, 0 fail ===`, exit code 0. Trên Windows dùng `;` thay `:` trong `-cp`.

Test headless dùng thư mục tạm và `join()` mọi thread, không phụ thuộc thời gian: chuyển động của banh kiểm tra qua `buoc()` thuần, các luồng file chạy xong mới đọc kết quả.

## Đối chiếu giáo trình và sai khác với code mẫu trong sách

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 4.2.1 | SingleThread, một banh chạy trên màn hình, bấm Start nhiều lần | `Ball`, `FrmSingleBall` |
| 4.2.2 | MultiThread, nhiều banh chạy trên màn hình, bấm Start nhiều lần | `Balls`, `FrmMultiBall` |
| 4.3.1 | `FileTWrite` (Thread/Runnable) ghi dãy số ngẫu nhiên, 3 luồng 3 file | `FileTWrite`, `FrmFileTWrite` |
| 4.3.2 | `FileTReader` đọc file hiển thị, 3 luồng | `FileTReader`, `FrmFileTReader` |
| 4.3.3 | Đọc/ghi cùng file ở các luồng riêng, có đồng bộ hóa | `FileSync`, `FrmDongBo` |

Code mẫu trong sách có các lỗi sau, bản này đã sửa (theo quy định trong skill `cmp381-lab-setup`):

- `Ball.move()` trong sách vẽ lại bằng `g.fillOval(x, y, dx, XSIZE)` — `dx` đáng lẽ là `XSIZE`; và `bounce()` được gọi thẳng trong handler của nút **Start** ở 4.2.1 nên giao diện đơ đến khi chạy hết 1000 bước. Bản này: `Ball` tự vẽ bằng `paintComponent`, mỗi banh chạy trên `Thread` riêng điều khiển bằng `batDau()`/`dung()` (`volatile` + `interrupt()`), và phần tính chuyển động tách thành `buoc()` để test được.
- `Balls` trong sách `extends Thread` (mỗi đối tượng là một banh). Bản này `Balls` là panel quản lý danh sách `Ball`, mỗi `Ball` là một luồng — hành vi tương đương (nhiều banh chạy song song, mỗi Start thêm luồng) nhưng thêm được nút **Stop** và nhập số banh một lần.
- Mục 4.3 không có hình form mẫu. Các form file tự thiết kế nút + ô trạng thái; việc `join()` các luồng ghi/đọc được chuyển sang thread canh, kết quả cập nhật UI bằng `SwingUtilities.invokeLater()` thay vì chặn luồng giao diện.
- `FileSync` khóa `synchronized` **theo từng dòng** (ghi + flush trong khóa, nhường CPU ngoài khóa) để luồng đọc chạy xen giữa các dòng mà không bao giờ đọc phải nửa dòng. `FrmDongBo` thật sự chạy một luồng đọc song song trong lúc ghi và kiểm tra mọi snapshot không có dòng lỗi.
- `FileTWrite` trong form dùng `Random` có seed theo số thứ tự file nên nội dung lặp lại sau mỗi lần ghi — có chủ đích để kiểm chứng ổn định; vẫn là dãy số ngẫu nhiên giả lập trình.

## Kiểm thử đã làm

- Headless `TestSuite`: 18 pass (logic + khởi tạo 5 form), macOS JDK 25.
- GUI E2E driver tạm (không commit): 15 pass — mở 5 form qua menu chính, bấm Start/Stop, kiểm tra ô trạng thái, số banh và file thực tế trên đĩa (`so1.txt`–`so3.txt` mỗi 10 dòng, `dongbo.txt` 60 dòng nguyên vẹn). Chi tiết ở `TEST_CASES.md`.
- Render 5 form ra PNG và đã xem bố cục.
- Thử bằng CUA trên cửa sổ app thật (macOS): bấm menu **Chức năng** → 4.2.1 → **Start**, banh chạy và trạng thái cập nhật đúng; đóng app sạch. Chi tiết ở `TEST_CASES.md`.

Chưa kiểm chứng: build bằng Ant và chạy trên Ubuntu/Windows (máy hiện tại không có Ant). Cần lặp lại trước buổi lab trên Ubuntu.
