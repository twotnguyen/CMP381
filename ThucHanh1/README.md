# ThucHanh1 — CMP381 Bài 1: Lập trình kết nối Cơ sở dữ liệu

Project Java (NetBeans, JDK 21) hoàn thiện **Bài 1** của giáo trình *CMP381 – Thực hành lập trình mạng máy tính*: viết chương trình quản lý danh sách người dùng với hai chức năng **Đăng ký** và **Đăng nhập**, kết nối tới CSDL qua môi trường mạng.

---

## 1. Cấu trúc project

```
ThucHanh1/
├── build.xml                          # script build của NetBeans (Ant)
├── manifest.mf
├── nbproject/                         # cấu hình NetBeans
│   ├── project.properties             # đã khai báo javac.classpath + run.classpath tới lib/
│   └── ...
├── lib/
│   └── mariadb-java-client-3.5.2.jar  # JDBC driver (copy từ DBeaver, đã add vào project)
├── src/thuchanh1/
│   ├── ThucHanh1.java                 # main() → mở FrmMain
│   ├── FrmMain.java                   # form chính, menu "He thong" (Đăng ký / Đăng nhập / Thoát)
│   ├── FrmDangKyUser.java             # form đăng ký (username, password, đường dẫn, quyền)
│   ├── FrmDangNhap.java               # form đăng nhập + hiển thị quyền
│   ├── MyConnection.java              # kết nối MariaDB/MySQL (dùng cho chạy thử)
│   ├── MyConnectionSQLServer.java     # kết nối SQL Server (theo tài liệu trang 25)
│   └── DBAccess.java                  # lớp truy xuất dùng chung: Update() / Query()
├── test/
│   └── TestSuite.java                 # 7 test tự động (headless, không cần GUI)
└── README.md
```

---

## 2. CSDL đang dùng (đã setup trên máy này)

- Server: **MariaDB 10.11** (`localhost:3306`), đang chạy.
- CSDL: `quanlytaikhoan`, bảng `taikhoan` với 4 cột:

| Cột | Kiểu | Ghi chú |
|---|---|---|
| `username` | `varchar(100)` | Primary Key |
| `password` | `varchar(100)` | NOT NULL |
| `duongdan` | `varchar(255)` | đường dẫn thư mục |
| `quyen` | `int` | `0` = Read, `1` = Write, `2` = Full |

- User JDBC: `qltk` / `qltk123` (plugin `mysql_native_password`, được cấp toàn quyền trên `quanlytaikhoan`).
- phpMyAdmin 5.2.3: **http://localhost/phpmyadmin/** (đăng nhập bằng `qltk`/`qltk123` hoặc `root` để trống password).

SQL tạo lại CSDL (nếu cần):

```sql
CREATE DATABASE IF NOT EXISTS quanlytaikhoan
  DEFAULT CHARACTER SET utf8 COLLATE utf8_unicode_ci;
USE quanlytaikhoan;

CREATE TABLE IF NOT EXISTS taikhoan (
  username VARCHAR(100) PRIMARY KEY,
  password VARCHAR(100) NOT NULL,
  duongdan VARCHAR(255),
  quyen    INT DEFAULT 0
);

CREATE USER IF NOT EXISTS 'qltk'@'localhost' IDENTIFIED BY 'qltk123';
GRANT ALL PRIVILEGES ON quanlytaikhoan.* TO 'qltk'@'localhost';
FLUSH PRIVILEGES;
```

Dữ liệu mẫu hiện có: `nguyenvana | 123456 | C:/users/nguyenvana | 2` (Full).

---

## 3. Kết nối CSDL trong code

`MyConnection.java` dùng MariaDB JDBC Driver (tương thích giao thức MySQL):

```java
private static final String DRIVER = "org.mariadb.jdbc.Driver";
private static final String URL =
    "jdbc:mariadb://localhost:3306/quanlytaikhoan?user=qltk&password=qltk123";

Class.forName(DRIVER);
Connection con = DriverManager.getConnection(URL);
```

> Giáo trình dùng `com.mysql.jdbc.Driver` + `jdbc:mysql://...` với `mysql-connector-java-5.1.10-bin.jar`. Nếu bạn có jar đó, chỉ cần đổi 2 hằng trên thành:
> ```java
> private static final String DRIVER = "com.mysql.jdbc.Driver";
> private static final String URL =
>     "jdbc:mysql://localhost/quanlytaikhoan?user=qltk&password=qltk123";
> ```
> và thay jar trong `lib/` trong `nbproject/project.properties`.

### Đổi sang SQL Server

`MyConnectionSQLServer.java` là bản theo đúng trang 25 của PDF:

```java
Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
String url = "jdbc:sqlserver://localhost\\SQLEXPRESS:1433;"
           + "databaseName=quanlytaikhoan;user=<user>;password=<pass>";
```

Để dùng: add `sqljdbc.jar` vào Library, rồi trong `FrmDangKyUser`/`FrmDangNhap` đổi `new MyConnection()` thành `new MyConnectionSQLServer()`.

---

## 4. Biên dịch và chạy

### Dùng NetBeans (khuyến nghị)

1. Mở project `ThucHanh1` trong NetBeans (đang mở sẵn trên máy).
2. Chuột phải project → **Run** (F6). Cửa sổ *"Quan ly tai khoan - CMP381 Bai 1"* hiện ra.
3. JAR trong `lib/` đã được khai báo trong `nbproject/project.properties` (`javac.classpath` và `run.classpath`), không cần add lại.

### Dùng dòng lệnh

```bash
cd /home/ubuntu/CMP381/ThucHanh1

# Biên dịch
javac -encoding UTF-8 -cp lib/mariadb-java-client-3.5.2.jar -d build/classes src/thuchanh1/*.java

# Chạy GUI
java -cp build/classes:lib/mariadb-java-client-3.5.2.jar thuchanh1.ThucHanh1
```

> **Lưu ý quan trọng (đã kiểm tra thực tế):** máy đang bật IBus engine **Unikey** (gõ tiếng Việt).
> Khi gõ chữ Latinh, Unikey giữ các phím ở trạng thái "compose"; khi chuyển focus sang ô khác
> (Tab/click) có thể làm mất nội dung đang compose → trông như **username bị xóa mất**.
> Cách khắc phục (chọn 1):
> - Đổi IBus sang tiếng Anh trước khi chạy app:
>   ```bash
>   ibus engine xkb:us::eng
>   ```
>   (đổi lại Unikey: `ibus engine Unikey`)
> - Hoặc chạy Java với IBus tắt riêng cho app:
>   ```bash
>   GTK_IM_MODULE= QT_IM_MODULE= XMODIFIERS= java \
>     -cp build/classes:lib/mariadb-java-client-3.5.2.jar thuchanh1.ThucHanh1
>   ```
> Nếu chạy từ NetBeans, gõ lệnh `ibus engine xkb:us::eng` trong terminal trước khi bấm Run.

---

## 5. Cách test

### A. Test tự động (7/7 PASS)

```bash
javac -encoding UTF-8 -cp build/classes:lib/mariadb-java-client-3.5.2.jar \
      -d build/test/classes test/TestSuite.java

java -Djava.awt.headless=true \
     -cp build/test/classes:build/classes:lib/mariadb-java-client-3.5.2.jar \
     thuchanh1.TestSuite
```

Kết quả mong đợi:

```
=== BAI 1 TEST SUITE ===
PASS - MyConnection.getConnection() khong null
PASS - Catalog = quanlytaikhoan
PASS - Dang ky (INSERT) thanh cong
PASS - Dang nhap dung -> co row
PASS - Dang nhap sai password -> khong co row
PASS - Du lieu mau nguyenvana van ton tai
PASS - Cleanup user test
=== KET QUA: 7 pass, 0 fail ===
```

Test kiểm tra: kết nối → INSERT đăng ký → SELECT đăng nhập đúng/sai → dữ liệu mẫu → dọn dẹp (xóa user test).

### B. Test bằng GUI

1. Menu **He thong → Dang ky**: nhập `testgui` / `123` / `/tmp`, chọn **Full** → bấm **Dang ky** → hiện *"Dang ky User thanh cong!"*.
2. Menu **He thong → Dang nhap**: `testgui` / `123` → hiện *"Dang nhap thanh cong! Quyen: Full"*.
3. Nhập sai password → hiện *"Dang nhap that bai!"*.
4. Kiểm tra trong phpMyAdmin: bảng `taikhoan` có dòng `testgui`.

### C. Kiểm tra DB trực tiếp

```bash
mysql -u qltk -pqltk123 -h 127.0.0.1 quanlytaikhoan -e 'SELECT * FROM taikhoan;'
```

---

## 6. Đối chiếu với giáo trình (PDF trang 10–25)

| Trang PDF | Nội dung | Trạng thái |
|---|---|---|
| 10 | Đề bài: đăng ký / đăng nhập, 4 thuộc tính user | ✅ |
| 10–11 | Cài WampServer, phpMyAdmin, tạo DB `quanlytaikhoan`, bảng `taikhoan` | ✅ Dùng MariaDB + phpMyAdmin có sẵn |
| 12–13 | Tạo project `ThucHanh1`, add thư viện JDBC | ✅ `lib/` + `project.properties` |
| 14 | `MyConnection.java` (MySQL) | ✅ `MyConnection.java` |
| 14 | Lớp truy xuất CSDL | ✅ `DBAccess.java` |
| 15–16 | Form đăng ký + sự kiện nút Đăng ký / Thoát | ✅ `FrmDangKyUser.java` |
| 17–18 | Form đăng nhập + sự kiện nút Đăng nhập / Thoát | ✅ `FrmDangNhap.java` |
| 18 | Form chính `frmMain` | ✅ `FrmMain.java` |
| 19 | 3 sự kiện itemmenu Đăng ký / Đăng nhập / Thoát | ✅ `FrmMain.java` |
| 20–24 | SQL Server: port SQLEXPRESS, tạo user, DB, table, đổi `sqljdbc.jar` | ✅ `MyConnectionSQLServer.java` + hướng dẫn |
| 25 | `MyConnection.java` bản SQL Server + bước kiểm tra đăng ký/đăng nhập | ✅ Đã hiện thực + test |

---

## 7. Ghi chú

- Máy này **không có WampServer**; thay bằng MariaDB 10.11 + Apache/PHP 8.3 + phpMyAdmin 5.2.3 (đã cài đặt và cấu hình).
- `root` trong MariaDB dùng `unix_socket auth` nên Java không đăng nhập được — vì vậy tạo riêng user `qltk` (xem mục 2).
- Code nối chuỗi SQL như giáo trình, đã thêm hàm `escape()` chống nháy đơn cơ bản. Để chống SQL Injection triệt để, nên chuyển sang `PreparedStatement`.
- `.gitignore` ở thư mục cha (`/home/ubuntu/CMP381`) đã loại `nbproject/private/`, `build/`, `dist/`; file jar trong `lib/` được giữ lại để project build ngay sau khi clone.

---

*Tác giả: ubuntu · CMP381 – HUTEch 2021 · Hoàn thiện Bài 1 ngày 28/11/2026.*
