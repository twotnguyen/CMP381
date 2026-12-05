---
name: cmp381-bai1-gui-e2e
description: "Run CMP381 Bài 1 button-level GUI E2E on the real Swing form using mouse and keyboard (xdotool), verify the created accounts in MariaDB/phpMyAdmin during the test, and report evidence. Use when asked to test or re-test Bài 1, verify register/login flows, show that a created account exists in the database, or exercise every button of FrmMain/FrmDangKyUser/FrmDangNhap."
---

# Bài 1 GUI E2E — chuột/bàn phím thật + bằng chứng DB

Chạy `thuchanh1.ThucHanh1` thật. Dựng/Pack form rồi nhìn cho nó hiện ra **không phải** test; mọi dòng trong matrix dưới phải là click/phím thật trên X display, và DB phải có row tương ứng **ngay lúc dialog còn hiện**. Định nghĩa "button-level GUI E2E" và nguyên tắc full-pass: `AGENTS.md` của repo; check list gốc: `ThucHanh1/TESTING.md:88-99`.

## Preflight

**Xong khi** mọi mục dưới đúng, nếu thiếu thì cài rồi làm lại từ đầu:

1. Chạy Environment preflight trong `AGENTS.md` (JDK 21, MariaDB, DB `quanlytaikhoan` + user `qltk/qltk123` + dòng mẫu `nguyenvana`, jar JDBC).
2. `command -v xdotool xclip wmctrl scrot` — thiếu thì `sudo apt install xdotool xclip wmctrl scrot`. (`DISPLAY` phải trỏ tới desktop thật.)
3. Chọn username test unique, ví dụ `gui_e2e_$(date +%d%H%M)`; kiểm tra **username đó** chưa tồn tại (phải trả `0`):
   ```bash
   USERNAME=gui_e2e_$(date +%d%H%M)
   MYSQL_PWD=qltk123 mysql -u qltk -h 127.0.0.1 -N \
     -e "SELECT COUNT(*) FROM quanlytaikhoan.taikhoan WHERE username='$USERNAME';"
   ```
4. Chuyển IBus sang tiếng Anh: `ibus engine xkb:us::eng`. Sẽ khôi phục `ibus engine Unikey` ở bước cuối.

## Ma trận bắt buộc (mọi dòng PASS)

| # | Thao tác bằng chuột/bàn phím | Assert UI | Assert DB |
|---|---|---|---|
| 1 | Menu `He thong` → `Dang ky` | `FrmDangKyUser` hiện | — |
| 2 | Bấm `Dang ky` khi field trống | Dialog `Loi: Nhap username va password!` | Không có INSERT |
| 3 | Điền `gui_e2e_<ngay>` / `MatKhau@123` / `D:/test/gui_e2e_<ngay>`, chọn **Write**, bấm `Dang ky` | `Dang ky User thanh cong!`, field username bị xóa | Row xuất hiện, `quyen=1`, đúng password/duongdan |
| 4 | Refresh phpMyAdmin → `Browse` | Thấy dòng vừa tạo | `SELECT ... WHERE username=...` trả đúng 1 row |
| 5 | `Thoat` form đăng ký; menu → `Dang nhap` | `FrmDangNhap` hiện | Row vẫn còn |
| 6 | Điền đúng user/password, bấm `Dang nhap` | `Dang nhap thanh cong! Quyen: Write` | `quyen=1` khớp |
| 7 | Thay password bằng `SaiMatKhau`, bấm lại | `Dang nhap that bai!` | — |
| 8 | Đăng ký `gui_e2e_read_<ngay>` chọn **Read** | Thành công | `quyen=0` |
| 9 | Đăng ký `gui_e2e_full_<ngay>` chọn **Full** | Thành công | `quyen=2` |
| 10 | Đăng nhập user Read | `Quyen: Read` | `quyen=0` khớp |
| 11 | Đăng nhập user Full | `Quyen: Full` | `quyen=2` khớp |
| 12 | `Thoat` form đăng nhập; menu `He thong` → `Thoat` | App đóng, exit 0 | — |

## Cách thao tác (đã chạy thực tế)

Khởi động app (background), rồi tìm window id **mỗi lần chạy** — id thay đổi sau mỗi launch:

```bash
cd /home/ubuntu/CMP381/ThucHanh1
BUILD=/tmp/opencode/bai1-gui-build
rm -rf "$BUILD" && mkdir -p "$BUILD"
javac -encoding UTF-8 -cp "lib/mariadb-java-client-3.5.2.jar" \
      -d "$BUILD" src/thuchanh1/*.java
java -cp "$BUILD:lib/mariadb-java-client-3.5.2.jar" thuchanh1.ThucHanh1 &
# tìm window:
wmctrl -l | grep -E 'Quan ly tai khoan|Dang ky|Dang nhap|Message|Loi'
xdotool search --name 'Dang ky tai khoan' | tail -1
xdotool windowactivate --sync <ID>
```

Điền field bằng clipboard + `Ctrl+V`, **không gõ từng ký tự** (IME). Bắt buộc `sleep` sau `xclip` và chụp màn hình kiểm tra **trước khi** bấm nút:

```bash
printf '%s' 'gui_e2e_120521' | xclip -selection clipboard
sleep 0.3
xdotool mousemove 1150 580 click 1 key ctrl+a key ctrl+v
sleep 0.3
scrot -o /tmp/opencode/bai1-filled.png
```

Toạ độ tham khảo cho màn hình 1920×1080, form được center: menu `He thong` (784,464); item `Dang ky` (790,488), `Dang nhap` (790,510), `Thoat` (777,532); field username/password/duongdan y=580/612/645, x≈1150; radio Read/Write/Full (1069/1128/1189, 685); nút `Dang ky` (1102,733), `Thoat` (1184,733); nút `Dang nhap` (1102,654), `Thoat` (1195,654). **Luôn chụp ảnh và tự hiệu chỉnh** nếu cửa sổ không đúng vị trí này.

Kiểm tra DB ngay sau mỗi bước tạo/đăng nhập, và chụp phpMyAdmin để có bằng chứng trực quan:

```bash
MYSQL_PWD=qltk123 mysql -u qltk -h 127.0.0.1 \
  -e "SELECT username, password, duongdan, quyen FROM quanlytaikhoan.taikhoan ORDER BY username;"
wmctrl -ia <ID Chrome phpMyAdmin>; xdotool key ctrl+r; sleep 2
scrot -o /tmp/opencode/bai1-phpmyadmin.png
```

Dialog `JOptionPane` có title `Message` (thành công/thất bại đăng nhập) hoặc `Loi` (validation). Đóng bằng `xdotool key Return` sau khi activate đúng dialog.

## Completion criteria

**Xong khi**: 12 dòng matrix đều PASS; mỗi lần đăng ký có `SELECT` trả row đúng giá trị **trước khi** đóng dialog; quyền hiển thị khớp `quyen`; có ảnh chụp cho dialog thành công, dialog sai, và bảng phpMyAdmin; app đã thoát qua menu; IBus đã về `Unikey`; trạng thái cuối của DB được nêu rõ trong báo cáo (xóa hay giữ test row).

Báo cáo: bảng `Luồng | Kết quả UI | DB`, đường dẫn ảnh, exit code, và danh sách username test. Không tự xóa account test khi người dùng đang muốn tự kiểm tra trong phpMyAdmin; nếu không có yêu cầu giữ lại, xóa `gui_e2e_%` để DB chỉ còn `nguyenvana` theo convention của repo.

## Gotchas đã gặp

- `xclip` cần ~0.3s để chiếm selection; paste ngay có thể đi nhầm field (đã từng dán password vào username) → sleep + screenshot trước khi click.
- Window id đổi mỗi lần launch; không hardcode hex từ lần trước.
- Chrome có thể hiện popup "Save password?" che trang — bấm `No thanks` rồi mới bấm tab `Browse`.
- phpMyAdmin: login `qltk/qltk123`; root không login TCP (`ERROR 1698`); config phải có `$i = 0; $i++;` → server index 1.
- Lỗi DB (mất kết nối) cũng hiện `Dang nhap that bai!` — luôn đối chiếu CLI, đừng kết luận chỉ từ UI.
- `ant test` không chạy `TestSuite` (không có JUnit); headless 7/7 ở `ThucHanh1/TESTING.md` là pre-check riêng, không thay thế matrix này.
