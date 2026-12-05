# ThucHanh2_ubuntu — CMP381 Bài 2: Luồng nhập xuất (Ubuntu)

Project Java thuần (Swing + `java.io`, không dependency) hiện thực **toàn bộ Bài 2** của giáo trình *CMP381 – Thực hành lập trình mạng máy tính*: thao tác thư mục, đọc/ghi file nhị phân và văn bản, cộng 2 bài tập thêm. Bản này chạy native trên Linux Ubuntu (JDK 21, NetBeans snap). Code gốc tham khảo từ `../ThucHanh2`, đã adapt đường dẫn/kiểu chữ và sửa kích thước cửa sổ để vừa font Linux.

## 1. Cấu trúc

```
ThucHanh2_ubuntu/
├── src/thuchanh2/              # package thuchanh2
│   ├── ThucHanh2.java          # menu chạy 4 demo
│   ├── FileList.java           # 2.1: File.listFiles(FileFilter)
│   ├── FrmDanhSachFile.java    # 2.1: text field + filter + JFileChooser
│   ├── SoNgauNhienIO.java      # 2.2: Data*/Buffered* (nhị phân), BufferedReader/Writer (văn bản)
│   ├── FrmFileIO.java          # 2.2: 4 nút Ghi/Đọc nhị phân và văn bản
│   ├── PhanSo.java             # 2.3.1: phân số + kiểm tra mẫu số nguyên tố
│   ├── PhanSoIO.java           # 2.3.1: Object*/Buffered* → phanso.dat
│   ├── FrmPhanSo.java          # 2.3.1: tạo/ghi, đọc/lọc
│   ├── MangIO.java             # 2.3.2: tách thành mảng ≤ 100 int → Mang.txt
│   └── FrmMang.java            # 2.3.2: demo tách file
├── test/TestSuite.java         # 16 test headless, không cần GUI/CSDL
├── build.xml, nbproject/       # NetBeans Ant metadata (main.class = thuchanh2.ThucHanh2)
└── README.md
```

## 2. Biên dịch và chạy demo

Không cần CSDL, không cần jar ngoài. JDK ≥ 21.

```bash
cd /home/ubuntu/CMP381/ThucHanh2_ubuntu
javac -encoding UTF-8 -d build/classes src/thuchanh2/*.java
java -cp build/classes thuchanh2.ThucHanh2
```

Menu có 4 nút; có thể chạy trực tiếp từng demo:

| Nút / lớp | Lệnh chạy trực tiếp | Việc cần làm trong GUI |
|---|---|---|
| 2.1 `FrmDanhSachFile` | `java -cp build/classes thuchanh2.FrmDanhSachFile` | Nhập `/home` (hoặc `/tmp/...`), bấm **Liet ke danh sach file**; nhập `txt` vào ô **Loc** rồi bấm lại; bấm **Chon duong dan** để chọn thư mục bằng `JFileChooser` |
| 2.2 `FrmFileIO` | `java -cp build/classes thuchanh2.FrmFileIO` | Để tên `so.dat`, `n = 20`; bấm lần lượt **Ghi file nhi phan → Doc file nhi phan → Ghi file van ban → Doc file van ban**, dãy số hiện ở ô kết quả |
| 2.3.1 `FrmPhanSo` | `java -cp build/classes thuchanh2.FrmPhanSo` | Bấm **Tao va ghi phanso.dat**, sau đó **Doc va loc mau nguyen to**; chỉ các phân số có mẫu nguyên tố được liệt kê |
| 2.3.2 `FrmMang` | `java -cp build/classes thuchanh2.FrmMang` | Tạo file `so.txt` gồm các số nguyên (có thể nhiều hơn 100 số), bấm **Tach va ghi Mang.txt**; nội dung 3+ dòng (mỗi dòng ≤ 100 số) hiện ra |

Các file tạo ra (`so.dat`, `phanso.dat`, `Mang.txt`, ...) nằm ở thư mục hiện hành khi chạy `java`.

## 3. Test tự động

Quy trình test đầy đủ (preflight → build → headless → driver → real mouse → cleanup) xem `TESTING.md`. Tóm tắt nhanh:","oldString">
## 3. Test tự động

```bash
cd /home/ubuntu/CMP381/ThucHanh2_ubuntu","path":"/home/ubuntu/CMP381/ThucHanh2_ubuntu/README.md")
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh2.TestSuite
echo $?
```

Kết quả mong đợi (16 PASS, 0 FAIL, exit code 0):

```
=== BAI 2 TEST SUITE ===
PASS - 2.1 liet ke ca tap tin va thu muc
...
=== KET QUA: 16 pass, 0 fail ===
```

Test chạy headless, dùng thư mục tạm và dọn dẹp trong `finally`; không đụng vào dữ liệu của Bài 1.

### Button-level GUI E2E (19 checks)
Áp dụng định nghĩa chung trong `/home/ubuntu/CMP381/AGENTS.md`: set field thật, `doClick()` từng nút trên EDT, watcher ghi lại message rồi tự đóng `JOptionPane`, assert dialog/textarea/file. Driver tạm ngoài repo, xóa sau khi chạy; không commit.

| Form | Nút | Assert |
|---|---|---|
| `FrmDanhSachFile` | Liet ke (3 mục) → Loc `txt` → Liet ke với path sai | 3 mục → chỉ `a.txt`; dialog `Duong dan khong phai thu muc!`, danh sách không đổi |
| `FrmFileIO` | Ghi/Doc nhi phan → Ghi/Doc van ban (`n=20`) | textarea 20 số, read-back khớp, file nhị phân 84 byte, file văn bản 20 dòng |
| `FrmPhanSo` | Tao va ghi → Doc va loc | `Da ghi 20 phan so`, file tồn tại, `Doc duoc 20 phan so` + `Mau so nguyen to (` |
| `FrmMang` | Tach va ghi Mang.txt (250 số) | `So mang: 3`, `Mang.txt` 3 dòng |

Kết quả Ubuntu JDK 21: **19 pass / 0 fail**, exit `0`. Bài chỉ xong khi cả 16 headless + 19 E2E pass trên máy hiện tại, rồi lặp lại trên Ubuntu lab. Chưa phủ: nút `Chon duong dan` (`JFileChooser`) và click chuột vật lý — đã mở thử modal `JFileChooser` bằng chuột thật (cửa sổ "Open" xuất hiện và đóng lại được).

## 4. Đối chiếu giáo trình

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 2.1.1 / 2.1.2 | Liệt kê tên file trong thư mục, dùng phương thức `list` của `File` và `FileFilter`; thêm ô lọc; thêm `JFileChooser` | `FileList.lietKe`, `FrmDanhSachFile` |
| 2.2.1 / 2.2.2 | Ghi dãy `n` số ngẫu nhiên rồi đọc hiển thị; 2 chế độ nhị phân/văn bản; luồng định kiểu và luồng đệm | `SoNgauNhienIO`, `FrmFileIO` |
| 2.3.1 | Phân số ngẫu nhiên → `phanso.dat`; đọc và chỉ hiện phân số có mẫu nguyên tố | `PhanSo`, `PhanSoIO`, `FrmPhanSo` |
| 2.3.2 | Tách file thành các mảng ≤ 100 số nguyên; ghi nội dung các mảng vào `Mang.txt` | `MangIO`, `FrmMang` |

## 5. Ghi chú

- Code dùng tên không dấu theo convention của Bài 1; giao diện dùng NetBeans GUI builder (có file `.form` đi kèm) để mở tab **Design**; vẫn build được bằng `javac` trực tiếp.
- `build/`, `dist/`, `nbproject/private/` bị loại bởi `.gitignore` ở gốc repo.
- JDK 21 target; font Linux lớn hơn Windows nên cửa sổ dùng `pack()` + `setSize(Math.max(getWidth(), ...), ...)` để không bị cắt nút.
path: /home/ubuntu/CMP381/ThucHanh2_ubuntu/README.md