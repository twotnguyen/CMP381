# Bài 4 — Xử lý luồng (ThucHanh4)

Cửa sổ chính `ThucHanh4` (menu **Hệ thống** / **Chức năng**) mở 5 bài dưới dạng `JInternalFrame`:

| Bài | Form | Lớp luồng | Chức năng |
|---|---|---|---|
| 4.2.1 | `FrmSingleBall` | `Ball` | SingleThread: chỉ một banh/một luồng tại một thời điểm; **Start** lần đầu tạo banh, bấm lại khi đang chạy không tạo thêm; **Stop** dừng và gỡ banh |
| 4.2.2 | `FrmMultiBall` | `Balls` | Nhập số banh rồi **Start**: mỗi lần bấm thêm số banh đó (các banh cũ chạy tiếp), mỗi banh một luồng; **Stop** dừng tất cả |
| 4.3.1 | `FrmFileTWrite` | `FileTWrite` | 3 luồng ghi 3 file `so1.txt`–`so3.txt`, mỗi file 10 số ngẫu nhiên 0–999 |
| 4.3.2 | `FrmFileTReader` | `FileTReader` | 3 luồng đọc 3 file trên, hiển thị nội dung + tổng số dòng, báo lỗi nếu thiếu file |
| 4.3.3 | `FrmDongBo` | `FileSync` | 3 luồng ghi + 1 luồng đọc cùng `dongbo.txt`, khóa `synchronized` theo từng dòng; trạng thái báo số dòng reader thực đọc |

Logic thuần nằm trong `Ball` (`buoc()`), `Balls`, `FileTWrite`, `FileTReader`, `FileSync`; mỗi form có cặp `.form` (NetBeans Design) + `.java`. Các file `so*.txt`, `dongbo.txt` được tạo ở thư mục hiện hành khi chạy chương trình.

## Build, test, chạy (từ thư mục `ThucHanh4/`)

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanh4/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh4.TestSuite
java -cp build/classes thuchanh4.ThucHanh4        # chạy GUI
```

Kỳ vọng: `=== KET QUA: 31 pass, 0 fail ===`, exit code 0. Trên Windows dùng `;` thay `:` trong `-cp`.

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

- `Ball.move()` trong sách vẽ lại bằng `g.fillOval(x, y, dx, XSIZE)` — `dx` đáng lẽ là `XSIZE`; và `bounce()` được gọi thẳng trong handler của nút **Start** ở 4.2.1 nên giao diện đơ đến khi chạy hết 1000 bước. Bản này: `Ball` tự vẽ bằng `paintComponent`, mỗi banh chạy trên `Thread` riêng điều khiển bằng `batDau()`/`dung()` (`volatile` + `interrupt()` + khóa), phần tính chuyển động tách thành `buoc()` để test được, cập nhật Swing đẩy về EDT bằng `invokeLater()`. **4.2.1** chỉ giữ tối đa một `Ball`/một `Thread`: bấm Start lần nữa khi banh đang chạy không tạo thêm banh; **4.2.2** mới là nơi mỗi lần Start cộng thêm banh.
- `Balls` trong sách `extends Thread` (mỗi đối tượng là một banh). Bản này `Balls` là panel quản lý danh sách `Ball`, mỗi `Ball` là một luồng — mỗi lần bấm **Start** ở 4.2.2 lại thêm `soBanh` banh mới và các banh cũ chạy tiếp; có thêm nút **Stop** và ô nhập số banh.
- Mục 4.3 không có hình form mẫu. Các form file tự thiết kế nút + ô trạng thái; việc `join()` các luồng ghi/đọc được chuyển sang thread canh, kết quả cập nhật UI bằng `SwingUtilities.invokeLater()` thay vì chặn luồng giao diện.
- `FileSync` khóa `synchronized` **theo từng dòng** khi ghi (ghi + flush trong khóa, nhường CPU ngoài khóa); `doc()` giữ khóa cho cả lần đọc (an toàn, đơn giản). Khóa là `static` để các instance `FileSync` khác nhau trong cùng JVM vẫn tôn trọng nhau. `FrmDongBo` chạy luồng đọc song song, kiểm tra dòng không vỡ và báo **tổng số dòng reader thực đọc** qua các snapshot. Sau khi các writer `join()` xong, reader luôn đọc thêm một snapshot cuối trước khi thoát, nên tổng luôn >= 60 (có thể > 60 do các snapshot trước đó đọc trùng dòng).
- `FileTWrite` trong form dùng `Random` có seed theo số thứ tự file nên nội dung lặp lại sau mỗi lần ghi — có chủ đích để kiểm chứng ổn định; vẫn là dãy số ngẫu nhiên giả lập trình.

## Kiểm thử đã làm

- Headless `TestSuite`: 31 pass, 0 fail (macOS JDK 25), gồm logic `Ball`/`Balls` + luồng banh thật (bật/dừng/bật lại), 3 writer + 3 reader, đồng bộ có reader song song/khóa cross-instance, và khởi tạo 5 form.
- GUI E2E driver tạm (không commit, chạy trước khi tinh chỉnh): 15 pass — mở 5 form qua menu chính, bấm Start/Stop, kiểm tra ô trạng thái và file thực tế trên đĩa. Driver không nằm trong repo nên không tái lập được; kết quả hiện hành được kiểm lại bằng DSH CUA bên dưới.
- DSH CUA (macOS, 19/12/2026): mở app thật, mở từng form qua menu **Chức năng**, bấm nút bằng accessibility:
  - 4.2.1: Start lần 1 → `Đã khởi động 1 banh`; Start lần 2 → vẫn `Đã khởi động 1 banh`; Stop → `Đã dừng 1 banh`.
  - 4.2.2: Start mặc định 3 → `Đã khởi động 3 banh`; Start lần 2 → `Đã khởi động 6 banh`; Stop → `Đã dừng 6 banh`.
  - 4.3.1: bấm Ghi 3 file → `Đã ghi 3 file`; `so1.txt`/`so2.txt`/`so3.txt` mỗi file 10 dòng.
  - 4.3.2: bấm Đọc 3 file → `Đọc được 30 dòng`; text area hiển thị nội dung 3 file.
  - 4.3.3: bấm Chạy đồng bộ → `Đã ghi 60 dòng, đọc đồng bộ 60 dòng`; chạy lại 5 lần liên tiếp đều ra 60 dòng, một lần sau khi khôi phục quyền ghi ra `đọc đồng bộ 106 dòng` (tổng các snapshot); `dongbo.txt` luôn đủ 60 dòng duy nhất hợp lệ.
  Chi tiết ở `TEST_CASES.md` mục DSH CUA.
- Render 5 form ra PNG (trước khi chỉnh sửa) và đã xem bố cục; riêng `FrmFileTReader` thêm text area nội dung sau đó chưa render lại PNG.

Chưa kiểm chứng: build bằng Ant và chạy trên Ubuntu/Windows (máy hiện tại không có Ant); chưa render lại PNG `FrmFileTReader` sau khi thêm vùng nội dung. Cần lặp lại trước buổi lab trên Ubuntu.
