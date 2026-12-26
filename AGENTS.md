# AGENTS.md — Repo CMP381 (Thực hành lập trình mạng)

Hướng dẫn cho agent (và người) làm bài lab CMP381. Đọc file này trước khi sửa bất kỳ thứ gì.

## 1. Tổng quan

- Repo chứa bài thực hành CMP381 (Java Swing + mạng). Mỗi buổi lab là một thư mục `ThucHanhN/` là một NetBeans project độc lập (riêng `ThucHanh5/`, `ThucHanh6/` và `ThucHanh7/` là thư mục gom nhóm chứa các project NetBeans tách lẻ theo từng bài trong sách).
- Đề bài gốc: `CMP381.md` (bản text, có marker `<!-- trang N -->`) và `CMP381.pdf`. Hình minh họa: `hinh-anh/trangN_hinh-M.png`.
- Trạng thái hiện tại: `ThucHanh2/` .. `ThucHanh7/` đều có trong working tree (nhánh `bai7-rmi`) và đã có build + TestSuite headless pass; kết quả kiểm thử CUA được ghi trong `TEST_CASES.md` từng bài. `ThucHanh1/` không có trong working tree (có thể khôi phục từ git history nếu cần tham chiếu).

## 2. Cấu trúc

```
CMP381/
├── AGENTS.md                 # file này
├── CMP381.md, CMP381.pdf     # đề lab (không sửa)
├── hinh-anh/                 # hình trích từ đề
├── .claude/skills/           # skill đóng gói quy trình lab (xem mục 6)
└── ThucHanhN/                # một NetBeans project cho mỗi buổi
    ├── nbproject/            # metadata Ant của NetBeans (private/ bị ignore)
    ├── build.xml, manifest.mf
    ├── src/thuchanhN/        # mã nguồn, package thuchanhN
    ├── test/TestSuite.java   # test headless, không dùng JUnit
    ├── README.md             # lệnh build/test/chạy
    └── TEST_CASES.md         # bộ test case thủ công (nếu có)
```

Ignore: `build/`, `dist/`, `nbproject/private/` (xem `.gitignore` gốc và trong từng project).

## 3. Môi trường và lệnh

- JDK 21+ (project đặt `javac.source/target=21`). Không để NetBeans ghi giá trị khác (ví dụ 27) — sẽ lỗi khi build bằng JDK 21/25.
- Mục tiêu chạy được trên cả macOS (máy cá nhân) và Ubuntu (phòng lab). Không dùng lệnh chỉ có ở một hệ điều hành (`timeout` không có trên macOS mặc định; dùng `pgrep`/`kill` cụ thể).
- Biên dịch và test (từ `ThucHanhN/`):

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanhN/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanhN.TestSuite
```

- Classpath: `:` trên Ubuntu/macOS, `;` trên Windows.
- Chạy GUI: `java -cp build/classes thuchanhN.ThucHanhN` (cần màn hình).

## 4. Quy ước code

- Thụt lề 4 space, ngoặc K&R, UTF-8, tên lớp PascalCase, phương thức camelCase.
- Form: `Frm` + tên chức năng (`FrmTinhSubnet`); widget: `txt`, `btn`, `lbl`/`jLabel`, `list_`, `mnu`, `menu`.
- **Chữ hiển thị trên UI có dấu tiếng Việt** (khớp với sách). Identifier và comment dùng ASCII không dấu.
- Logic mạng/tính toán tách vào một lớp helper thuần (ví dụ `InetAddressHelper`), không viết trong form. Form chỉ đọc input, gọi helper và hiển thị kết quả.
- Helper ném `UnknownHostException` (hoặc `IllegalArgumentException` cho dữ liệu số); form bắt và hiện `JOptionPane`.
- Không thêm tính năng ngoài đề. Không thêm thư viện ngoài khi JDK có sẵn.

## 5. Quy tắc làm việc với NetBeans GUI

- Form là `.form` + `.java` cặp đôi. `initComponents()` nằm trong khối `//GEN-BEGIN:initComponents`; NetBeans tự sinh lại khối này khi lưu form.
- **Không tự sinh lại `.form`/`.java` bằng script** sau khi NetBeans đã lưu chúng. Script sẽ ghi đè chỉnh sửa trong Design.
- Logic gắn sự kiện và các lệnh không do NetBeans sinh (ví dụ `setJMenuBar(menuBar)`, `addActionListener`) đặt trong **constructor**, ngoài khối sinh tự động.
- Màu nền trong `.form` dùng dạng `<Color ... type="rgb"/>` bên trong `<Property ... editor="...ColorEditor">`, không dùng thuộc tính `red=/green=`.
- Menu trong `.form` dùng thẻ `<Menu>` và `<MenuItem>` trong `<NonVisualComponents>`.
- Cửa sổ con mở trong `JDesktopPane` là `JInternalFrame` (`JInternalFrameFormInfo`), cửa sổ chính là `JFrame`.
- Bố cục: nhãn và ô nhập căn theo cột chung; nút bấm nằm cùng cột ô nhập; ô octet/ô nhỏ có kích thước cố định. Khi đổi bố cục, render form ra PNG để kiểm tra (xem skill `cmp381-test-and-verify`).

## 6. Skills trong repo (`.claude/skills/`)

- `cmp381-lab-setup` — tạo project `ThucHanhN` mới từ đề: đọc đề, tạo cấu trúc, form, helper, test.
- `cmp381-netbeans-swing-forms` — viết và sửa form NetBeans (`.form`/`.java`) đúng định dạng, lỗi thường gặp.
- `cmp381-test-and-verify` — test headless, E2E GUI bằng `doClick()`, render PNG, kiểm tra bố cục, ghi TEST_CASES.md.
- `cmp381-git-delivery` — tạo nhánh, commit, push, tạo PR; quy tắc ghi công.

## 7. Git và ghi công (bắt buộc)

- Không commit trực tiếp lên `main`. Tạo nhánh mới (`bai<N>-<ten>`), commit, `git push -u origin <nhánh>`.
- Chỉ commit/push khi người dùng yêu cầu.
- **Không** thêm `Co-Authored-By`, không ghi "Generated with ...", không đổi author sang AI. Tác giả là cấu hình `git config user.name/email` của người dùng.
- Không commit file bí mật, `build/`, `nbproject/private/`, `.DS_Store`.
- Trước khi commit, đọc lại thông điệp và kiểm tra không có dòng ghi công AI.

## 8. Kiểm thử và báo cáo

- Một bài chỉ coi là xong khi: build sạch (không lỗi), `TestSuite` pass hết (exit 0), và form đã được kiểm tra trên GUI thật (ít nhất bấm nút chính với input trong đề).
- Test tự động không được phụ thuộc DNS hay mạng: chỉ dùng IP literal và `127.0.0.1`/`localhost`. Ca cần Internet đưa vào `TEST_CASES.md`.
- Báo cáo trung thực: nếu chưa chạy được (ví dụ chưa mở trong NetBeans, chưa thử Ubuntu/Windows) phải nói rõ.

## 9. Bẫy đã gặp (đừng lặp lại)

- `InetAddress.getByName("")` và `getByName(null)` trả về loopback — luôn chặn chuỗi rỗng trước.
- `Inet4Address.getByName(ip)` không hỗ trợ IPv6; dùng `instanceof Inet4Address`.
- `Arrays.equals` trên mảng `InetAddress` phụ thuộc thứ tự — so sánh tập hợp.
- `-1 << (32 - prefix)` với prefix = 0 bị Java lấy mod 32 — xử lý riêng.
- `pkill -f <từ khóa chung>` có thể khớp tiến trình của app khác (ví dụ Google Drive); dùng pattern cụ thể.
- Đọc `echo $?` sau pipeline `| tail` cho mã thoát của `tail`, không phải của lệnh chính; dùng `PIPESTATUS` hoặc chạy không pipe.
- `ThucHanh3/src` từng bị `javac.source=27` từ NetBeans — luôn kiểm tra `nbproject/project.properties`.
- `git checkout <nhanh>` khi file của bài chỉ được theo dõi ở nhánh khác sẽ **xóa** file đó khỏi working tree (đã xảy ra với ThucHanh3). Trước khi đổi nhánh, commit hoặc `git stash`; kiểm tra bằng `git ls-tree -r --name-only <nhanh> ThucHanhN`, không chỉ `ls`. Phục hồi: `git restore --source=<nhanh> --worktree -- ThucHanhN`.
