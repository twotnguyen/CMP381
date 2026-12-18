---
name: cmp381-lab-setup
description: Use when starting a new CMP381 lab (ThucHanhN, e.g. Bai 4 or later) from CMP381.md — read the book section, map each exercise to a form and helper, scaffold the NetBeans project and tests. Trigger on "lam bai 4", "tao ThucHanh4", "bai thuc hanh moi", or any new CMP381 lab.
---

# CMP381 — Khởi tạo một buổi lab mới

Mục tiêu: từ đề trong `CMP381.md` ra một project `ThucHanhN/` build được, có test headless, và có form NetBeans đúng như sách. Làm theo đúng thứ tự dưới đây; đừng nhảy sang viết code trước khi đọc đề.

## Bước 1 — Đọc đề

1. `grep -n "BÀI N\|^# BÀI" CMP381.md` để tìm đúng đoạn bài. Đọc từ tiêu đề bài đến tiêu đề bài kế tiếp.
2. Với mỗi bài tập, ghi lại: tên bài, yêu cầu, và **hình mẫu** (dòng `![trangX_hinh-Y](hinh-anh/trangX_hinh-Y.png)`).
3. Đọc các hình mẫu bằng công cụ Read (ảnh PNG). Ghi lại: tên từng control, nhãn tiếng Việt, tiêu đề cửa sổ, vị trí tương đối (hàng nào, cột nào), màu nền các ô kết quả, menu.
4. Đoạn code mẫu trong sách (`Bước 2: Xử lý sự kiện...`) cho biết tên biến và logic. **Kiểm tra lại logic đó**: code mẫu sách có lỗi (ví dụ dùng `Inet4Address` cho IPv6, `Arrays.equals` theo thứ tự). Nếu sửa, ghi lý do vào README của project.

## Bước 2 — Lập bảng ánh xạ trước khi viết code

Viết một bảng ngắn (có thể trong README của project):

| Bài | Form (`FrmXxx`) | Control (tên biến) | Logic (hàm helper) | Test |

Quy tắc đặt tên:
- Form: `Frm` + chức năng không dấu (`FrmTimIPCuaTenMien`).
- Control: `txt…`, `btn…`, `jLabelN`, `list_…`, `menu…`/`mnu…`.
- Logic đặt trong một lớp helper thuần (ví dụ `XxxHelper`), không trong form.

## Bước 3 — Scaffold project

Tạo `ThucHanhN/` với:
- `nbproject/` (copy từ `ThucHanh3/nbproject/`, đổi tên project và `main.class`), `build.xml`, `manifest.mf`.
- `nbproject/project.properties`: `javac.source=21`, `javac.target=21`, `source.encoding=UTF-8`, `main.class=thuchanhN.ThucHanhN`. **Không** để giá trị 27.
- `.gitignore` trong project: `build/`, `dist/`, `nbproject/private/`, `.DS_Store` (và `.gitignore` gốc của repo dùng pattern toàn cục `**/nbproject/private/`, `**/build/`, `**/dist/`, `.DS_Store`).
- `src/thuchanhN/`, `test/TestSuite.java`, `README.md`.

Không copy `nbproject/private/` — đây là file cá nhân NetBeans và đã bị ignore.

## Bước 4 — Viết logic trước, form sau

1. Viết helper + test headless trước (xem skill `cmp381-test-and-verify`). Chỉ dùng IP literal và `127.0.0.1` trong test.
2. Viết form. Dùng skill `cmp381-netbeans-swing-forms` để ghi `.form` và `.java` đúng định dạng NetBeans.
3. Thêm menu chính `ThucHanhN` (JFrame + JDesktopPane) mở các form dưới dạng `JInternalFrame`, giống sách.

## Bước 5 — Kiểm tra

- Biên dịch sạch, `TestSuite` pass hết (exit 0).
- Render từng form ra PNG và xem bố cục (skill `cmp381-test-and-verify`).
- E2E GUI với đề (bấm nút thật), ít nhất cho các ca trong đề.
- Viết `TEST_CASES.md` với kết quả thật, không suy đoán.

## Bước 6 — Giao

Dùng skill `cmp381-git-delivery`. Chỉ commit khi người dùng yêu cầu.

## Những điều không được làm

- Không thêm tính năng ngoài đề, không thêm thư viện khi JDK đã đủ.
- Không để NetBeans sinh `javac.source=27`.
- Không đưa `build/` hoặc file cá nhân lên repo.
