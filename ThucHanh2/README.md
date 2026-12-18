# Bài 2 — Luồng nhập xuất (ThucHanh2)

Cửa sổ chính `ThucHanh2` (menu **Hệ thống** / **Chức năng**) mở 4 bài dưới dạng `JInternalFrame`:

| Bài | Form | Lớp logic | Chức năng |
|---|---|---|---|
| 2.1 | `FrmDanhSachFile` | `FileList` | Nhập đường dẫn, liệt kê file/thư mục bằng `File.listFiles(FileFilter)`; ô lọc theo tên; nút **Chọn đường dẫn** mở `JFileChooser` (chỉ chọn thư mục) |
| 2.2 | `FrmFileIO` | `SoNgauNhienIO` | Nhập tên file + số lượng `n`; ghi/đọc dãy số ngẫu nhiên ở chế độ nhị phân (`DataOutputStream`/`DataInputStream` + luồng đệm) và văn bản (`BufferedWriter`/`BufferedReader`) |
| 2.3.1 | `FrmPhanSo` | `PhanSo`, `PhanSoIO` | Tạo phân số ngẫu nhiên, ghi bằng `ObjectOutputStream` vào `phanso.dat`; đọc lại và chỉ hiển thị phân số có mẫu là số nguyên tố |
| 2.3.2 | `FrmMang` | `MangIO` | Tách file số nguyên thành các mảng tối đa 100 phần tử, ghi nội dung các mảng ra `Mang.txt` |

Logic thuần nằm trong `FileList`, `SoNgauNhienIO`, `PhanSo`, `PhanSoIO`, `MangIO`; mỗi form có cặp `.form` (NetBeans Design) + `.java` (`fcPath` là trường `JFileChooser` khai báo trong code). Các file tạo ra (`so.dat`, `phanso.dat`, `Mang.txt`...) nằm ở thư mục hiện hành khi chạy chương trình.

## Build, test, chạy (từ thư mục `ThucHanh2/`)

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanh2/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh2.TestSuite
java -cp build/classes thuchanh2.ThucHanh2        # chạy GUI
```

Kỳ vọng: `=== KET QUA: 21 pass, 0 fail ===`, exit code 0. Trên Windows dùng `;` thay `:` trong `-cp`.

Test headless dùng thư mục tạm và dọn dẹp trong `finally`, không phụ thuộc GUI hay dữ liệu của bài khác.

## Đối chiếu giáo trình và sai khác với code mẫu trong sách

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 2.1 | Liệt kê tên file/thư mục bằng `File.list` và `FileFilter`; thêm ô lọc ký tự; thêm `JFileChooser` | `FileList.lietKe`, `FrmDanhSachFile` |
| 2.2 | Ghi dãy `n` số ngẫu nhiên rồi đọc hiển thị; hai chế độ nhị phân/văn bản; luồng định kiểu và luồng đệm | `SoNgauNhienIO`, `FrmFileIO` |
| 2.3.1 | Phân số ngẫu nhiên → `phanso.dat`; đọc và chỉ hiện phân số có mẫu nguyên tố | `PhanSo`, `PhanSoIO`, `FrmPhanSo` |
| 2.3.2 | Tách file thành mảng ≤ 100 số nguyên; ghi nội dung các mảng vào `Mang.txt` | `MangIO`, `FrmMang` |

Code mẫu trong sách có các lỗi/thiếu sót sau, bản này đã sửa (theo quy định trong skill `cmp381-lab-setup`):

- Mục 2.1: hình chụp code "thêm chức năng lọc" trong sách vẫn là code cũ không lọc, và danh sách kết quả trong ảnh không khớp điều kiện lọc. Bản này lọc thật: chỉ giữ tên chứa chuỗi trong ô lọc (đúng nhãn "Lọc bỏ các file không chứa ký tự"), đồng thời sắp xếp kết quả không phân biệt hoa/thường để hiển thị ổn định (thứ tự `listFiles` không được đảm bảo).
- Mục 2.2: code mẫu ghi chuỗi người dùng nhập vào mảng `byte[20]` cố định (dài hơn 20 ký tự sẽ tràn) và đọc bằng `available()`; form mẫu cũng không có ô nhập `n`. Bản này theo đúng yêu cầu chữ trong mục 2.2.1: ghi `n` số nguyên ngẫu nhiên (đầu file nhị phân lưu số lượng `n` dạng int), dùng try-with-resources; `FrmFileIO` dùng chung một ô tên file cho cả hai chế độ nên ghi văn bản sẽ ghi đè file nhị phân cùng tên — muốn giữ cả hai hãy đổi tên file giữa các lần ghi.
- `PhanSo.laNguyenTo`: đổi điều kiện vòng lặp thành `i <= n / i` để không tràn số `i * i` khi mẫu lớn.
- `SoNgauNhienIO.docVanBan` và `MangIO.tach`: bọc `NumberFormatException` thành `IOException` kèm dòng/token lỗi để hộp thoại báo rõ nguyên nhân.
- `MangIO.tach`: bỏ qua dấu phân cách thừa ở đầu/cuối (`,1;2,` vẫn đọc được 1,2); tập tin đầu vào được giả định là văn bản gồm các số nguyên cách nhau bởi khoảng trắng/dấu phẩy/dấu chấm phẩy (đề không nói rõ định dạng nhị phân; nếu đề yêu cầu tách file nhị phân tùy ý thì cần bàn lại với giảng viên).

## Kiểm thử đã làm

- Headless `TestSuite`: 21 pass (logic + khởi tạo 4 form), macOS JDK 25, chạy lặp lại ổn định.
- GUI E2E driver tạm (không commit): 16 pass — mở 4 form qua menu chính, bấm nút thật, kiểm tra danh sách/hộp thoại/file trên đĩa (`so.dat` nhị phân 84 byte với n=20, đọc/ghi văn bản khớp, `phanso.dat` lọc đúng mẫu nguyên tố, `Mang.txt` 3 dòng với 250 số). Chi tiết ở `TEST_CASES.md`.
- Render 4 form ra PNG và đã xem bố cục.

- DSH CUA (desktop, macOS 19/12/2026): mở app thật, dùng menu **Chức năng** mở 4 form; nhập liệu bằng bàn phím và bấm nút bằng accessibility. Đã kiểm chứng: 2.1 liệt kê + lọc `README`; nút **Chọn đường dẫn** mở được hộp thoại Open (chọn thư mục thành công chưa thử, mới Cancel); 2.2 ghi/đọc nhị phân (`so.dat` 84 byte) + ghi/đọc văn bản (20 dòng); 2.3.1 tạo 20 phân số rồi lọc được 3 phân số mẫu nguyên tố; 2.3.2 tách 250 số thành 3 mảng và `Mang.txt` 100/100/50. Chi tiết ở `TEST_CASES.md` mục DSH CUA.
- Chưa kiểm chứng: chọn thư mục qua **Chọn đường dẫn** đến cùng, build bằng Ant, và chạy trên Ubuntu/Windows (máy hiện tại không có Ant). Cần lặp lại trước buổi lab trên Ubuntu.
