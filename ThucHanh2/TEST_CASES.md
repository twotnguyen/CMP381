# Bộ test case — Bài 2 (Luồng nhập xuất)

Các kết quả dưới đây là kết quả thật đã chạy trên macOS (Temurin JDK 25.0.5.1, ngày 18/12/2026):

- **Headless** `test/TestSuite.java`: 21 pass, 0 fail (logic + khởi tạo 4 form + ca dấu phân cách thừa ở `MangIO`), chạy lặp lại ổn định (19/12/2026).
- **GUI E2E**: driver tạm ngoài repo (không commit) mở 4 form qua menu chính của `ThucHanh2`, bấm nút thật bằng `doClick()`, tự đóng `JOptionPane` bằng luồng canh, kiểm tra danh sách/file trên đĩa: 16 pass, 0 fail. Chạy lại bằng tay: mở chương trình, chọn từng bài trong menu **Chức năng**, làm theo các bảng dưới đây.
- **Render PNG** 4 form đã xem bằng mắt: nhãn và ô nhập thẳng cột, nút thẳng hàng, không bị cắt chữ.

Ký hiệu: **Pass** = đúng kỳ vọng.

## Bài 2.1 — Liệt kê danh sách file (`FrmDanhSachFile`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Nhập đường dẫn thư mục mẫu (gồm `a.txt`, `b.dat`, thư mục con `con`), ô lọc trống, bấm **Liệt kê danh sách file** | Danh sách 3 mục theo thứ tự `a.txt`, `b.dat`, `con` | Pass (E2E) |
| 2 | Nhập `txt` vào ô lọc, bấm lại | Chỉ còn `a.txt` | Pass (E2E) |
| 3 | Nhập đường dẫn không tồn tại, bấm **Liệt kê danh sách file** | Hộp thoại "Đường dẫn không phải thư mục!" và danh sách giữ nguyên | Pass (E2E) |
| 4 | Kiểm tra `laThuMuc`/liệt kê đường dẫn sai (headless) | Thư mục → true, file → false, đường dẫn sai → danh sách rỗng | Pass (TestSuite) |

Chưa kiểm chứng bằng driver: nút **Chọn đường dẫn** vì `JFileChooser` là hộp thoại native; xử lý đã theo hình mẫu sách (chỉ chọn thư mục, điền đường dẫn chính tắc vào ô nhập).

## Bài 2.2 — Đọc/ghi file nhị phân và văn bản (`FrmFileIO`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Để tên file `so.dat`, `n = 20`, bấm **Ghi File nhị phân** | Ô kết quả hiện 20 số; file `so.dat` đúng 84 byte (4 + 4×20) | Pass (E2E) |
| 2 | Bấm **Đọc File nhị phân** | Nội dung khớp hệt sau khi ghi | Pass (E2E) |
| 3 | Bấm **Ghi File văn bản** | Ô kết quả hiện 20 số; file (cùng tên) đúng 20 dòng | Pass (E2E) |
| 4 | Bấm **Đọc File văn bản** | Nội dung khớp hệt sau khi ghi | Pass (TestSuite + E2E) |
| 5 | `n <= 0` (headless) | Bị từ chối | Pass (TestSuite) |

## Bài 2.3.1 — Phân số và mẫu số nguyên tố (`FrmPhanSo`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Bấm **Tạo và ghi phanso.dat** (`n = 20`) | Ô kết quả báo "Đã ghi 20 phân số:", file `phanso.dat` tồn tại | Pass (E2E) |
| 2 | Bấm **Đọc và lọc mẫu nguyên tố** | Báo "Đọc được 20 phân số. Mẫu số nguyên tố (k):" và mọi phân số liệt kê đều có mẫu là số nguyên tố | Pass (E2E) |
| 3 | Nhận diện số nguyên tố 2, 97; loại 1, 4, 100 (headless) | Đúng từng trường hợp | Pass (TestSuite) |
| 4 | Ghi/đọc `phanso.dat` với danh sách cố định (headless) | Đọc lại khớp danh sách gốc | Pass (TestSuite) |

## Bài 2.3.2 — Tách file thành mảng (`FrmMang`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Tạo `so.txt` gồm 250 số nguyên, bấm **Tách và ghi Mang.txt** | Ô kết quả báo "Số mảng: 3"; `Mang.txt` đúng 3 dòng (100/100/50 số) | Pass (E2E) |
| 2 | Kiểm tra nội dung từng mảng (headless) | Mảng 1 bắt đầu bằng 1, mảng 3 gồm 201–250 | Pass (TestSuite) |
| 3 | File đầu vào rỗng (headless) | Không tạo mảng nào | Pass (TestSuite) |

## Lưu ý khi chạy lại bằng tay

- Các file	output (`so.dat`, `phanso.dat`, `Mang.txt`) được tạo ở **thư mục hiện hành** của lệnh `java`.
- `FrmFileIO` dùng chung một tên file cho cả nhị phân và văn bản: ghi văn bản sẽ ghi đè file nhị phân cùng tên.
- `FrmMang` ghi đè `Mang.txt` mỗi lần bấm **Tách và ghi Mang.txt**; file đầu vào chấp nhận các số cách nhau bởi khoảng trắng, dấu phẩy hoặc dấu chấm phẩy.


## Kiểm thử bằng DSH computer use (macOS, 19/12/2026)

App `ThucHanh2` thật (JDK 25, cwd `/private/tmp/cmp381-cua/ThucHanh2`); thao tác qua cây accessibility + bàn phím của DSH CUA, không dùng driver doClick.

| Bài | Thao tác CUA | Kết quả quan sát |
|---|---|---|
| 2.1 | Nhập đường dẫn `.../CMP381/ThucHanh2`, bấm **Liệt kê danh sách file** | 9 mục: `.gitignore`, `build`, `build.xml`, `manifest.mf`, `nbproject`, `README.md`, `src`, `test`, `TEST_CASES.md` |
| 2.1 | Nhập bộ lọc `README`, bấm lại | Còn `README.md` |
| 2.1 | Bấm **Chọn đường dẫn** | Mở hộp thoại `Open`; đã Cancel (chưa chọn thư mục thành công) |
| 2.2 | Bấm **Ghi File nhị phân** (mặc định `so.dat`, n=20) | Ô nội dung có 20 số; `so.dat` đúng 84 byte |
| 2.2 | Bấm **Đọc File nhị phân** | Cùng 20 số |
| 2.2 | Bấm **Ghi File văn bản** rồi **Đọc File văn bản** | 20 số khớp nhau; `so.dat` bị ghi đè thành văn bản 20 dòng/77 byte |
| 2.3.1 | Bấm **Tạo và ghi phanso.dat** (n=20) | Báo `Đã ghi 20 phân số`, `phanso.dat` 322 byte |
| 2.3.1 | Bấm **Đọc và lọc mẫu nguyên tố** | `Đọc được 20 phân số. Mẫu số nguyên tố (3): 50/89 21/3 95/97` |
| 2.3.2 | Tạo `so.txt` = 1..250, bấm **Tách và ghi Mang.txt** | `Số mảng: 3`; `Mang.txt` 3 dòng (100/100/50 số) |
