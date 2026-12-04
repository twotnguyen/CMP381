# Bài 1 — Quy trình test đầy đủ

Một bài chỉ coi là xong khi **toàn bộ** quy trình dưới đây pass trên máy đang dùng, sau đó lặp lại trên máy Ubuntu của trường trước buổi lab. Không dùng kết quả "chạy thử một phần" để kết luận bài xong.

## 0. Điều kiện cần

- JDK ≥ 21; project target `21`, UTF-8. Kiểm tra `javac -version`.
- DB chạy ở `localhost:3306`. `README.md:50-65` chỉ tạo schema/user; **phải chèn thêm dòng mẫu** (README chỉ ghi ở `:67`), nếu không TestSuite check thứ 6 sẽ fail:
```sql
INSERT IGNORE INTO taikhoan VALUES ('nguyenvana','123456','C:/users/nguyenvana',2);
```
- Driver `lib/mariadb-java-client-3.5.2.jar` phải có mặt.
- Windows (nhà): MySQL 8.4.3 trong Laragon, plugin `mysql_native_password` phải `ACTIVE`; Apache nghe port **88** → `http://localhost:88/phpmyadmin/`.
- Ubuntu (trường): MariaDB 10.11, phpMyAdmin thường ở port **80**. README mô tả máy Ubuntu này, nên không copy path/classpath của README sang Windows.
- Detect OS trước khi chạy lệnh: Ubuntu `uname -s`, Windows PowerShell `$env:OS`. Classpath `:` trên Ubuntu, `;` trên Windows.

## 1. Server DB + đăng nhập DB

Ubuntu:
```bash
mysql -u qltk -pqltk123 -h 127.0.0.1 -e "SELECT CURRENT_USER(), VERSION(); SELECT COUNT(*) FROM quanlytaikhoan.taikhoan;"
```

Windows PowerShell:
```powershell
& 'D:\laragon\bin\mysql\mysql-8.4.3-winx64\bin\mysql.exe' -u qltk -pqltk123 -h 127.0.0.1 -e "SELECT CURRENT_USER(), VERSION(); SELECT COUNT(*) FROM quanlytaikhoan.taikhoan;"
```

Kỳ vọng: `qltk@localhost`, phiên bản server, DB `quanlytaikhoan` tồn tại và có dòng mẫu `nguyenvana`.

## 2. Compile

Từ thư mục `ThucHanh1/`.

Ubuntu:
```bash
javac --release 21 -encoding UTF-8 -cp lib/mariadb-java-client-3.5.2.jar -d build/classes src/thuchanh1/*.java
javac --release 21 -encoding UTF-8 -cp build/classes:lib/mariadb-java-client-3.5.2.jar -d build/test/classes test/TestSuite.java
```

Windows PowerShell:
```powershell
javac --release 21 -encoding UTF-8 -cp lib\mariadb-java-client-3.5.2.jar -d build\classes (Get-ChildItem src\thuchanh1\*.java)
javac --release 21 -encoding UTF-8 -cp "build\classes;lib\mariadb-java-client-3.5.2.jar" -d build\test\classes test\TestSuite.java
```

Kỳ vọng: exit code `0`, class file major version `65` (Java 21). Kiểm tra: `od -An -tu1 -j6 -N2 build/classes/thuchanh1/ThucHanh1.class` → `0 65`.

## 3. TestSuite headless

Ubuntu:
```bash
java -Djava.awt.headless=true -cp build/test/classes:build/classes:lib/mariadb-java-client-3.5.2.jar thuchanh1.TestSuite
```

Windows PowerShell:
```powershell
java -Djava.awt.headless=true -cp "build\test\classes;build\classes;lib\mariadb-java-client-3.5.2.jar" thuchanh1.TestSuite
```

Kỳ vọng: `=== KET QUA: 7 pass, 0 fail ===`, exit code `0`. `ant test` **không** chạy test này (không có JUnit, pattern `**/*Test.java`).

Lưu ý: `TestSuite.java:46` vẫn pass ngay cả khi query lỗi (`wrong == null || !wrong.next()`), nên bước 4 là bắt buộc, không được thay thế bằng bước 3.

## 4. End-to-end qua form thật

Chạy app:
```powershell
java -cp "build\classes;lib\mariadb-java-client-3.5.2.jar" thuchanh1.ThucHanh1
```
(Trên Ubuntu thay `;` bằng `:`.)

1. Cửa sổ `Quan ly tai khoan - CMP381 Bai 1` hiện, menu `He thong`.
2. Chọn `Dang ky`; điền username/password/đường dẫn, chọn quyền; bấm `Dang ky` → dialog **`Dang ky User thanh cong!`**.
3. Kiểm tra row trong DB bằng mysql CLI: đúng username, password, đường dẫn, `quyen`.
4. Đóng form đăng ký; chọn `Dang nhap`; nhập **chính** username/password vừa tạo; bấm `Dang nhap` → dialog **`Dang nhap thanh cong!`** và `Quyen` đúng (vd `Full`).
5. Thử lại với password sai → dialog **`Dang nhap that bai!`**.
6. Xóa user test: `DELETE FROM quanlytaikhoan.taikhoan WHERE username='testgui001';` (thay bằng username bạn dùng nếu khác). Ví dụ trong tài liệu dùng `testgui001 / matkhau123 / D:/test/gui001 / quyen=2`; không dùng bộ `testgui/123//tmp` của README vì README mô tả máy trường.

### Gotcha IME trên Windows

Máy nhà có IME tiếng Việt đang bật. Tự động hóa bằng `SendKeys` làm sai ký tự Latin: `e` bị đổi thành `‚` (`testgui001` từng trở thành `t‚tgui001`, đường dẫn thành `D:/t‚t/gui001`). Cách làm đúng:

- Đặt text vào clipboard rồi dán bằng `^v` vào field Swing; không gõ từng ký tự bằng `SendKeys`.
- Sau khi đăng ký, so sánh row trong DB **byte-for-byte**; nếu thấy `‚`, xóa row và làm lại bằng clipboard.
- Khi đưa cửa sổ Java lên trước, `AppActivate(pid)` hoạt động ổn; `SetForegroundWindow` đơn lẻ có thể bị chặn khi VS Code đang có focus.

### Button-level GUI E2E (15 checks)
Áp dụng định nghĩa chung trong `../AGENTS.md`: bấm từng nút với input thật, assert dialog **và** trạng thái DB. Driver Java tạm ngoài repo (không commit), chạy trên EDT, có watcher thread tự dismiss `JOptionPane`, set field trực tiếp (không `SendKeys` vì IME), xóa user test trong `finally`.

Check list / expected counts:
- DB có dòng mẫu `nguyenvana`.
- Menu `He thong`: `Dang ky` mở `FrmDangKyUser`; `Dang nhap` mở `FrmDangNhap`.
- `FrmDangKyUser` → `Dang ky` với password trống → dialog `Nhap username va password!`, không INSERT.
- Đăng ký 3 user `e2e_*` với Read/Write/Full → dialog `Dang ky User thanh cong!`, row DB đúng username/password/duongdan/quyen (`0`/`1`/`2`), field username bị xóa sau khi thành công.
- `FrmDangNhap` → `Dang nhap`: 3 user trên → dialog `Dang nhap thanh cong!` với `Quyen: Read/Write/Full`; password sai → `Dang nhap that bai!`.
- Nút `Thoat` của 2 form đóng form; menu `Thoat` không bấm (gọi `System.exit(0)`).
- Sau cleanup: DB chỉ còn dòng mẫu.

Kết quả Windows JDK 24 / MySQL 8.4.3 (2026-12-05): **15 pass / 0 fail**, exit `0`. Phải chạy cả headless `TestSuite` (7/7) lẫn ma trận này, rồi lặp lại trên Ubuntu lab.

## 5. Kết quả đã xác nhận trên Windows (2026-12-03)

- `qltk@localhost` / MySQL `8.4.3`; DB `quanlytaikhoan` OK.
- Compile `--release 21` OK; `TestSuite` **7 pass / 0 fail**, exit `0`.
- UI E2E: tạo `testgui001 / matkhau123 / D:/test/gui001 / quyen=2`, row có trong DB; đăng nhập bằng tài khoản này báo `Quyen: Full`; password sai bị từ chối.
- User test đã xóa; DB chỉ còn dòng mẫu `nguyenvana`.

## 6. Checklist hoàn thành

- [ ] DB login + schema + dòng mẫu
- [ ] Compile src và test
- [ ] TestSuite 7/7
- [ ] Đăng ký qua UI → row có trong DB, đúng giá trị
- [ ] Đăng nhập bằng tài khoản vừa tạo → dialog thành công, đúng quyền
- [ ] Password sai → bị từ chối
- [ ] Xóa user test
- [ ] Lặp lại toàn bộ trên Ubuntu trước buổi lab
