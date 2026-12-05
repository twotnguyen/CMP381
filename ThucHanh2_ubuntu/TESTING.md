# Bài 2 — Quy trình test đầy đủ (ThucHanh2_ubuntu)

Một bài chỉ coi là xong khi **toàn bộ** quy trình dưới đây pass trên máy đang dùng, sau đó lặp lại trên máy Ubuntu của trường trước buổi lab. Không dùng kết quả "chạy thử một phần" để kết luận bài xong. Bài 2 **không dùng CSDL** — bằng chứng là file trên đĩa (nội dung, kích thước, encoding, số phần tử) và text hiển thị trên form.

## 0. Điều kiện cần

- JDK ≥ 21. Kiểm tra `javac -version` → `21.x`. Ubuntu: `sudo apt install openjdk-21-jdk`.
- `DISPLAY` trỏ tới desktop thật (`echo $DISPLAY`, thường `:0`).
- Công cụ GUI automation: `command -v xdotool wmctrl scrot`. Thiếu: `sudo apt install xdotool wmctrl scrot`.
- IBus: chuyển sang tiếng Anh trước khi tự động hoá: `ibus engine xkb:us::eng` (khôi phục `ibus engine Unikey` ở bước cuối).
- Không cần MariaDB, JDBC jar, Apache/phpMyAdmin cho Bài 2.
- Detect OS trước khi chạy lệnh: classpath `:` trên Ubuntu, `;` trên Windows.

## 1. Preflight môi trường

```bash
uname -s
javac -version
java -version
echo "DISPLAY=$DISPLAY"
command -v xdotool wmctrl scrot
ibus engine
```

Kỳ vọng: Linux, `21.x`, `DISPLAY=:0`, đủ 3 tool, IBus `xkb:us::eng`.

## 2. Luồng test từ đầu đến cuối

### 2.1 Clean build

```bash
cd /home/ubuntu/CMP381/ThucHanh2_ubuntu
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanh2/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
echo "BUILD_EXIT=$?"
```

Kỳ vọng: `BUILD_EXIT=0`, không có lỗi compile. (Lưu ý: `--release 21` không bắt buộc; project target JDK 21 qua `javac.source/target` trong NetBeans, nhưng build trực tiếp dùng JDK đang cài.)

### 2.2 Headless TestSuite (24 checks)

```bash
cd /home/ubuntu/CMP381/ThucHanh2_ubuntu
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh2.TestSuite
echo "TEST_EXIT=$?"
```

Kỳ vọng:

```
=== BAI 2 TEST SUITE ===
PASS - 2.1 liet ke ca tap tin va thu muc
PASS - 2.1 loc theo ten
PASS - 2.1 duong dan sai tra ve danh sach rong
PASS - 2.1 phan biet thu muc va tap tin
PASS - 2.2 ghi/doc nhi phan chuoi khop
PASS - 2.2 file nhi phan dung UTF-8 length
PASS - 2.2 ghi/doc van ban chuoi khop
PASS - 2.2 file van ban dung UTF-8
PASS - 2.3.1 nhan dien mau so nguyen to
PASS - 2.3.1 chi giu phan so co mau nguyen to
PASS - 2.3.1 ghi/doc phanso.dat khop
PASS - 2.3.1 tao va ghi 20 phan so ngau nhien
PASS - 2.3.2 tach thanh cac mang 100/100/50
PASS - 2.3.2 Mang.txt co dung 3 dong
PASS - 2.3.2 noi dung Mang.txt khop cac mang
PASS - 2.3.2 file rong khong tao mang
PASS - MR1 tao 10 phan so ngau nhien
PASS - MR1 loc dung cac phan so mau nguyen to
PASS - MR2 nhan dien so nguyen to
PASS - MR2 liet ke du 91 so tu 10 den 100
PASS - MR2 khoang mot so tra ve dung so do
PASS - MR2 loc du 21 so nguyen to trong 10..100
PASS - MR2 ghi/doc nguyento.txt khop
PASS - MR2 khoang sai bi tu choi
=== KET QUA: 24 pass, 0 fail ===
```

`TEST_EXIT=0`. `ant test` **không** chạy test này (không có JUnit, pattern `**/*Test.java`). Headless suite là pre-check nhanh, **không thay thế** button-level GUI E2E.

### 2.3 Button-level GUI E2E (34 checks)

Driver tạm ngoài repo, chạy trên EDT, set field thật, `doClick()` từng nút, watcher thread tự dismiss `JOptionPane` và ghi lại message, assert dialog/textarea/file trên đĩa. Xóa bản driver tạm sau khi chạy; `GuiE2EMR.java` là tài nguyên của skill, không copy vào project.

Chuẩn bị driver (lưu mã nguồn vào `/tmp/opencode/bai2-gui-e2e/GuiE2E.java` — xem `README.md` §3 hoặc skill `cmp381-bai2-gui-e2e`):

```bash
mkdir -p /tmp/opencode/bai2-gui-e2e /tmp/opencode/bai2-e2e-run
cd /home/ubuntu/CMP381/ThucHanh2_ubuntu
javac -encoding UTF-8 -cp build/classes -d /tmp/opencode/bai2-gui-e2e/classes /tmp/opencode/bai2-gui-e2e/GuiE2E.java
rm -rf /tmp/opencode/bai2-e2e-run && mkdir -p /tmp/opencode/bai2-e2e-run
cd /tmp/opencode/bai2-e2e-run
DISPLAY=:0 java -Djava.awt.headless=false \
  -cp "/home/ubuntu/CMP381/ThucHanh2_ubuntu/build/classes:/tmp/opencode/bai2-gui-e2e/classes" \
  GuiE2E /tmp/opencode/bai2-e2e-run
echo "GUI_EXIT=$?"
```

Kỳ vọng: driver gốc `=== GUI E2E: 19 pass, 0 fail ===`; driver mở rộng `=== GUI E2E MR: 15 pass, 0 fail ===`; tổng 34 pass, exit `0`.

15 check của 2 form mở rộng (`FrmPhanSoMoRong`, `FrmNguyenTo`) dùng driver `GuiE2EMR.java` đi kèm skill `cmp381-bai2-gui-e2e`: compile với cùng classpath, chạy class `GuiE2EMR`, kỳ vọng `=== GUI E2E MR: 15 pass, 0 fail ===`.

Ma trận:

| Form | Nút | Assert |
|---|---|---|
| `FrmDanhSachFile` | Liet ke (path hợp lệ) | JList 3 mục (`a.txt`, `b.dat`, `con`) |
| `FrmDanhSachFile` | Loc `txt` → Liet ke | JList chỉ `a.txt` |
| `FrmDanhSachFile` | path sai → Liet ke | dialog `Duong dan khong phai thu muc!`, danh sách không đổi |
| `FrmFileIO` | Ghi nhị phân chuỗi `1234567890` | ô nội dung hiện đúng chuỗi; file nhị phân 10 byte |
| `FrmFileIO` | Xóa ô nội dung → Đọc nhị phân | read-back khớp đã ghi |
| `FrmFileIO` | Ghi văn bản | file văn bản đúng chuỗi UTF-8; ô nội dung khớp |
| `FrmFileIO` | Xóa ô nội dung → Đọc văn bản | read-back khớp đã ghi |
| `FrmPhanSo` | Tao va ghi phanso.dat (`n=20`) | `Da ghi 20 phan so`; file tồn tại; 20 phân số |
| `FrmPhanSo` | Doc va loc mau nguyen to | `Doc duoc 20 phan so` + `Mau so nguyen to (` + chỉ phân số mẫu nguyên tố |
| `FrmMang` | Tach va ghi Mang.txt (250 số) | `So mang: 3`; `Mang.txt` 3 dòng (100/100/50) |
| `FrmPhanSoMoRong` | Action trước Hiển Thị; Hiển Thị; Action | dialog `Hay bam Hien Thi truoc!`; 10 dòng `tu/mau`; kết quả lọc khớp mẫu nguyên tố |
| `FrmNguyenTo` | List 10..100; Lưu; Đọc file khác; Reset; List khoảng sai | 91 số; `nguyento.txt` 21 dòng; đọc đúng file khác; field về mặc định; dialog lỗi khoảng |

### 2.4 Real mouse/keyboard pass (JFileChooser + menu)

Driver **không** phủ nút `Chon duong dan` (modal `JFileChooser`) và click chuột vật lý. Làm thủ công:

```bash
rm -rf /tmp/opencode/bai2-real-gui && mkdir -p /tmp/opencode/bai2-real-gui/data
printf 'x' > /tmp/opencode/bai2-real-gui/data/a.txt
printf 'y' > /tmp/opencode/bai2-real-gui/data/b.dat
mkdir -p /tmp/opencode/bai2-real-gui/data/con
ibus engine xkb:us::eng
DISPLAY=:0 java -cp /home/ubuntu/CMP381/ThucHanh2_ubuntu/build/classes thuchanh2.ThucHanh2 &
sleep 1
MAIN=$(xdotool search --name 'CMP381 - Bai 2' | tail -1)
xdotool windowactivate --sync "$MAIN"
# mở form 2.1 (nút đầu, toạ độ tham khảo cho 1920x1080):
xdotool mousemove 766 538 click 1; sleep 0.8
# bấm "Chon duong dan" (nút phải trong hàng nút):
xdotool mousemove 1230 376 click 1; sleep 1.2
# cửa sổ "Open" phải xuất hiện:
xdotool search --name '^Open$' | tail -1
# gõ đường dẫn thư mục vào ô "File name", bấm Open; lặp lại để chọn thư mục
# rồi bấm "Liet ke danh sach file" trên form 2.1 → danh sách phải hiện a.txt/b.dat/con
scrot -o /tmp/opencode/bai2-real-form21.png
```

Lặp tương tự cho form 2.2 / 2.3.1 / 2.3.2: mở từ menu, bấm từng nút, chụp ảnh. Toạ độ luôn chụp ảnh và tự hiệu chỉnh nếu cửa sổ không đúng vị trí (font Linux khác Windows).

### 2.4b NetBeans Design tab (GUI builder)

Mở project `ThucHanh2_ubuntu` trong NetBeans 32, double-click từng file có `.form` (`FrmPhanSoMoRong.java`, `FrmNguyenTo.java`, `ThucHanh2.java`), chuyển sang tab **Design**. Kỳ vọng: form render đủ label/button/text field/text area, **không** có dialog lỗi, tab Design không bị disable.

### 2.5 Kiểm tra file trên đĩa (bằng chứng)

Sau khi chạy GUI/driver, kiểm tra file sinh ra:

```bash
cd /tmp/opencode/bai2-e2e-run   # hoặc thư mục hiện hành khi chạy java
ls -l chuoi-e2e.dat chuoi-e2e.txt phanso-e2e.dat Mang.txt nguyento.txt
wc -c chuoi-e2e.dat Mang.txt nguyento.txt
# file nhị phân: 10 byte UTF-8 cho "1234567890", mở bằng editor hiển thị đúng chuỗi
od -An -tx1 -N16 chuoi-e2e.dat
# file văn bản chứa đúng 10 byte, không có newline
cat chuoi-e2e.txt
# phanso.dat là Object stream → kiểm tra bằng Java (PhanSoIO.doc)
```

Kỳ vọng: `chuoi-e2e.dat` = 10 byte UTF-8 (`1234567890`); `chuoi-e2e.txt` = đúng chuỗi 10 byte; `Mang.txt` = 3 dòng; `nguyento.txt` = 21 dòng (11..97); `phanso-e2e.dat` tồn tại và đọc được 20 phân số.

### 2.6 Cleanup

```bash
# đóng app (nếu còn chạy)
pkill -f 'thuchanh2.ThucHanh2' 2>/dev/null || true
# xoá driver + dữ liệu tạm
rm -rf /tmp/opencode/bai2-gui-e2e /tmp/opencode/mr-gui-e2e /tmp/opencode/bai2-e2e-run /tmp/opencode/bai2-real-gui
# khôi phục IBus
ibus engine Unikey
# xoá file sinh ra trong thư mục làm việc (nếu có)
rm -f so.dat so-e2e.dat chuoi-e2e.dat chuoi-e2e.txt phanso.dat phanso-e2e.dat so.txt so-e2e.txt Mang.txt nguyento.txt
```

`build/` và `nbproject/private/` đã bị `.gitignore` loại, không cần xoá nhưng `git status` sẽ không hiện.

## 3. Gotchas đã gặp

- Font Linux lớn hơn Windows → form `setSize(640,380)` cắt nút; dùng `pack()` + `setSize(Math.max(getWidth(), N), H)`.
- Driver set text trực tiếp (không qua SendKeys) để tránh IME viết lại chữ Latin.
- Window id đổi mỗi lần launch; không hardcode hex.
- `JOptionPane` watcher ghi message **trước khi** dispose; đọc `dialogHienTai()` ngay sau `bam()`.
- Chế độ nhị phân ghi raw byte UTF-8 (không dùng `writeUTF`), nên mở file bằng editor vẫn thấy đúng chuỗi; file văn bản cũng không thêm newline để đọc lại khớp chính xác.
- `MangIO` bỏ qua số không parse được, dừng khi đủ 100 phần tử/mảng.
- `phanso.dat` dùng `ObjectOutputStream`/`ObjectInputStream` → cần `serialVersionUID` trong `PhanSo`.
- `JFileChooser` ở chế độ `DIRECTORIES_ONLY`: gõ path rồi bấm Open sẽ **đi vào** thư mục; cần bấm Open lần nữa (tên trống) để chọn thư mục hiện tại.
- `ant test` không chạy `TestSuite` (không có JUnit); headless 24/24 là pre-check riêng, không thay thế button-level GUI E2E.

## 4. Checklist hoàn thành

- [ ] Preflight (JDK 21, DISPLAY, xdotool/wmctrl/scrot, IBus)
- [ ] Clean build (exit 0)
- [ ] TestSuite 24/24 (exit 0)
- [ ] Button-level GUI E2E 34/34 (exit 0)
- [ ] NetBeans Design tab: 3 form mới/menu render đúng, không dialog lỗi
- [ ] Real mouse pass: `JFileChooser` mở/đóng được, form 2.1 list đúng sau khi chọn thư mục
- [ ] File trên đĩa đúng kích thước/nội dung (10 byte nhị phân, chuỗi văn bản, 3 dòng Mang.txt, 21 dòng nguyento.txt)
- [ ] Ảnh chụp bằng chứng đã lưu
- [ ] Cleanup driver + dữ liệu tạm; IBus về `Unikey`
- [ ] Lặp lại toàn bộ trên Ubuntu lab trước buổi lab
