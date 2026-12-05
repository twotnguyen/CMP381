# ThucHanh5 — CMP381 Bài 5: TCP Socket, FTP

Project Java thuần (Swing + TCP socket, không framework) hiện thực đủ 6 bài thực hành
5.3.1–5.3.6: TCP chữ hoa đa luồng, máy tính TCP, chat hai peer, quét cổng, thông tin
socket và FTP mô phỏng có xác thực bằng CSDL Bài 1. Chạy được Windows và Ubuntu,
JDK 21 (`--release 21`), UTF-8.

## 1. Cấu trúc

```
ThucHanh5/
├── src/thuchanh5/
│   ├── ThucHanh5.java            # menu 6 nút, mỗi nút mở demo tương ứng
│   ├── MultiThreadServer.java    # server TCP đa luồng dùng chung (accept + pool)
│   ├── SocketIO.java             # đọc/ghi dòng UTF-8 trên socket
│   ├── TcpUpperServer.java       # 5.3.1: server chuyển chuỗi thành chữ hoa
│   ├── TcpUpperClient.java
│   ├── FrmUpperCase.java
│   ├── TcpCalculatorServer.java  # 5.3.2: server tính +, -, *, /
│   ├── TcpCalculatorClient.java
│   ├── FrmCalculator.java
│   ├── ChatPeer.java             # 5.3.3: peer chat, nhận tin trên luồng riêng
│   ├── FrmChat.java
│   ├── PortScanner.java          # 5.3.4: quét khoảng cổng
│   ├── FrmPortScanner.java
│   ├── SocketInfo.java           # 5.3.5: thông tin socket cục bộ/kết nối
│   ├── FrmSocketInfo.java
│   ├── FtpXacThuc.java           # 5.3.6: interface xác thực injectable
│   ├── FtpAuthDatabase.java      # xác thực thật bằng quanlytaikhoan.taikhoan
│   ├── FtpException.java
│   ├── FtpServer.java            # FTP mô phỏng, xử lý tuần tự từng client
│   ├── FtpClient.java
│   ├── FrmFtpServer.java
│   └── FrmFtpClient.java
├── test/TestSuite.java           # 41 test headless
└── README.md
```

`ThucHanh5` có đúng 6 nút. Nút 5.3.6 mở cả `FrmFtpServer` và `FrmFtpClient` để tiện
chạy demo hai phía trên cùng máy; khi chạy thật có thể đóng một form và mở form còn
lại trên máy khác.

## 2. Biên dịch và chạy demo

Từ thư mục `ThucHanh5/`. Không cần jar JDBC cho 5 bài đầu; riêng FTP cần jar
`../ThucHanh1/lib/mariadb-java-client-3.5.2.jar` khi bật server (xác thực CSDL).

Windows PowerShell:

```powershell
javac --release 21 -encoding UTF-8 -d build\classes (Get-ChildItem src\thuchanh5\*.java)

# Chạy menu đầy đủ, có FTP + CSDL:
java -cp "build\classes;..\ThucHanh1\lib\mariadb-java-client-3.5.2.jar" thuchanh5.ThucHanh5

# Hoặc chạy không cần CSDL (5.3.1–5.3.5):
java -cp build\classes thuchanh5.ThucHanh5
```

Ubuntu (dấu `:` thay cho `;`):

```bash
javac --release 21 -encoding UTF-8 -d build/classes src/thuchanh5/*.java
java -cp "build/classes:../ThucHanh1/lib/mariadb-java-client-3.5.2.jar" thuchanh5.ThucHanh5
```

Có thể chạy riêng từng form, ví dụ:

```powershell
java -cp build\classes thuchanh5.FrmUpperCase
java -cp "build\classes;..\ThucHanh1\lib\mariadb-java-client-3.5.2.jar" thuchanh5.FrmFtpServer
```

Server 5.3.1, 5.3.2 và 5.3.6 cũng chạy độc lập được (mặc định cổng 5001, 5002, 10000;
truyền cổng làm tham số đầu tiên nếu muốn):

```powershell
java -cp build\classes thuchanh5.TcpUpperServer 5001
java -cp build\classes thuchanh5.TcpCalculatorServer 5002
java -cp "build\classes;..\ThucHanh1\lib\mariadb-java-client-3.5.2.jar" thuchanh5.FtpServer 10000
```

Ubuntu dùng `:` thay `;` trong classpath.

Mặc định cổng demo: 5001 (chữ hoa), 5002 (máy tính), 5003 (chat), 10000 (FTP).
Form quét cổng mặc định quét 1024–1100 để chạy nhanh; có thể nhập khoảng bất kỳ
trong 0–65535. Form socket mặc định `localhost:80`, có thể đổi host/cổng.

## 3. Test headless (41 checks)

```powershell
javac --release 21 -encoding UTF-8 -cp build\classes -d build\test\classes test\TestSuite.java
java -Djava.awt.headless=true -cp "build\test\classes;build\classes" thuchanh5.TestSuite
```

Ubuntu:

```bash
javac --release 21 -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp "build/test/classes:build/classes" thuchanh5.TestSuite
```

Kết quả mong đợi:

```
=== KET QUA: 41 pass, 0 fail ===
```

Đã đo trên Windows JDK 24 (biên dịch `--release 21`): **41 pass / 0 fail**, exit `0`.

Phạm vi test: chuyển chữ hoa đơn/đa client, đủ 4 phép toán + chia 0 + dữ liệu sai,
chat hai chiều, quét cổng mở/đóng/khoảng sai, thông tin socket cục bộ/kết nối/lỗi,
FTP đăng nhập đúng/sai, tải file gốc/thư mục con, chặn `../`, lỗi file/thư mục/đường
dẫn rỗng, xử lý tuần tự client thứ hai, đóng server giải phóng cổng. Test chỉ dùng
`127.0.0.1`, cổng ephemeral, không DNS/Internet; mọi server/socket/executor được đóng
trong `finally`, thư mục tạm bị xoá cuối bài. Xác thực FTP trong test dùng
`FtpXacThuc` lambda cố định, không cần CSDL.

## 4. Button-level GUI E2E (43 checks)

Driver nằm ngoài repo, không commit:

```
C:\Users\Admin\AppData\Local\Temp\opencode\bai5-e2e\Bai5E2E.java
C:\Users\Admin\AppData\Local\Temp\opencode\bai5-e2e\Bai5E2E.class
```

Driver dùng `Class.forName` + reflection để tạo form, set `JTextField`/`JComboBox`,
tìm `JButton` theo nhãn và gọi `doClick()` trên EDT; đồng thời assert file trên đĩa,
cổng đang mở, nội dung chat và trạng thái CSDL. Trước khi bấm nút, driver tự dựng
server/socket cục bộ (TCP chữ hoa, máy tính, chat, `ServerSocket` cho quét cổng và
socket info, FTP server qua form).

Windows PowerShell (từ thư mục `ThucHanh5/`):

```powershell
cd C:\Users\Admin\AppData\Local\Temp\opencode\bai5-e2e
javac -encoding UTF-8 -cp "D:\Documents\CODE\LTM\TH_BAI_TAP_BUOI\CMP381\ThucHanh5\build\classes;D:\Documents\CODE\LTM\TH_BAI_TAP_BUOI\CMP381\ThucHanh1\lib\mariadb-java-client-3.5.2.jar" -d . Bai5E2E.java
java -cp ".;D:\Documents\CODE\LTM\TH_BAI_TAP_BUOI\CMP381\ThucHanh5\build\classes;D:\Documents\CODE\LTM\TH_BAI_TAP_BUOI\CMP381\ThucHanh1\lib\mariadb-java-client-3.5.2.jar" Bai5E2E
```

Kết quả mong đợi:

```
=== GUI E2E: 43 pass, 0 fail ===
```

Đã đo trên Windows JDK 24: **43 pass / 0 fail**, exit `0`.

| Form / luồng | Dữ liệu thật | Assert |
|---|---|---|
| `ThucHanh5` menu | bấm cả 6 nút | đúng 6 nhãn; mở 7 form (FTP gồm server + client) |
| `FrmUpperCase` | server ephemeral; `127.0.0.1`, cổng thật, `xin chao bai 5` → **Gui chuoi** | kết quả `XIN CHAO BAI 5`, trạng thái nhận kết quả; **Thoat** đóng form |
| `FrmCalculator` | `7`, `5`, `+` → **Tinh**; `7`, `0`, `/` → **Tinh**; `abc` → **Tinh** | `12`; `Khong the chia cho 0`; `So nguyen khong hop le`; **Thoat** đóng form |
| `FrmChat` (2 form) | An nghe cổng `0`; Binh nối cổng thật; Binh gửi `chao An`; An gửi `chao Binh` | Binh thấy tin mình gửi; An/Binh nhận đúng tin; gửi trước khi nối báo `Chua ket noi`; **Thoat** đóng form và ngắt kết nối |
| `FrmPortScanner` | `ServerSocket` ephemeral; quét đúng cổng mở; quét cổng vừa đóng; khoảng `100..99` | thấy cổng mở, `Tim thay 1 cong mo`; `Khong tim thay cong mo`; `Khoang cong khong hop le`; **Thoat** đóng form |
| `FrmSocketInfo` | **Thong tin cuc bo**; nối `ServerSocket` ephemeral; nối cổng đóng | có `May cuc bo`/`Socket cuc bo`; có `Socket may chu`, đúng cổng, `Da ket noi: true`; cổng đóng báo `Khong ket noi duoc`; **Thoat** đóng form |
| `FrmFtpServer` + `FrmFtpClient` | tạo user tạm `bai5e2e` trong `quanlytaikhoan`, `duongdan` = thư mục tạm; server cổng `0`; sai mật khẩu; đúng mật khẩu; tải file gốc và `sub/ghi-chu.txt`; **Dung**, **Thoat** | server chạy đúng cổng; sai mật khẩu bị từ chối; đăng nhập thật thành công; file thiếu báo `Khong tim thay`; nội dung hiện đúng; byte trên đĩa khớp; dừng server giải phóng cổng; hai nút **Thoat** đóng form |
| Dọn CSDL | xoá user `bai5e2e` trong `finally` | user tạm còn 0 dòng; user mẫu `nguyenvana` còn đúng 1 dòng |

Driver tự tạo và xoá user `bai5e2e` (mật khẩu `bai5pass`), không sửa user mẫu
`nguyenvana/123456`. Nếu driver bị dừng giữa chừng, chạy lại sẽ xoá/tạo lại user tạm.

## 5. Đối chiếu giáo trình

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 5.3.1 | Client gửi chuỗi, server trả chữ in hoa; server multithread | `TcpUpperServer` (accept + cached pool), `TcpUpperClient`, `FrmUpperCase` |
| 5.3.2 | Client gửi 2 số nguyên + phép toán; server tính và trả kết quả | `TcpCalculatorServer.tinh`, `TcpCalculatorClient`, `FrmCalculator`; chia 0 trả `Khong the chia cho 0` |
| 5.3.3 | Hai máy chat; gửi/nhận; nhận trên luồng riêng | `ChatPeer` (`langNghe`/`ketNoi`/`gui`, luồng `vongNhan`), `FrmChat` |
| 5.3.4 | Nhập host, quét khoảng cổng, liệt kê cổng hoạt động | `PortScanner.quet` (song song, timeout), `FrmPortScanner` |
| 5.3.5 | Đọc thông tin socket cục bộ và socket kết nối host:port | `SocketInfo.thongTinCucBo`, `SocketInfo.thongTinKetNoi`, `FrmSocketInfo` |
| 5.3.6 | FTP mô phỏng: xác thực user CSDL Bài 1, dùng `duongdan` làm gốc, nhận yêu cầu đường dẫn, trả byte hoặc chuỗi lỗi; client hiện và lưu file | `FtpXacThuc`, `FtpAuthDatabase`, `FtpServer`, `FtpClient`, `FrmFtpServer`, `FrmFtpClient` |

Giao thức FTP mô phỏng (dòng UTF-8, độ dài byte tường minh):

```
Client -> DANGNHAP / user / pass
Server -> OK / <thu muc goc>        hoặc  LOI / <thong bao>
Client -> TAI / <duong dan tuong doi>
Server -> OK / <so byte> + byte[]   hoặc  LOI / <thong bao>
Client -> THOAT
```

Server xử lý tuần tự: accept một client, phục vụ đến khi `THOAT`/EOF rồi mới accept
client kế tiếp. Đường dẫn được chuẩn hoá và phải nằm trong `duongdan` của user; mọi
`..` thoát thư mục gốc bị từ chối.

## 6. Ghi chú và sai lệch có chủ ý

- **FTP cần jar JDBC khi chạy GUI**: `FtpAuthDatabase` nạp driver bằng
  `Class.forName("org.mariadb.jdbc.Driver")`, nên runtime phải có
  `../ThucHanh1/lib/mariadb-java-client-3.5.2.jar`. Test headless không cần jar vì
  dùng `FtpXacThuc` giả lập.
- Cấu hình CSDL mặc định `jdbc:mariadb://127.0.0.1:3306/quanlytaikhoan`,
  user `qltk`/`qltk123`, có `allowPublicKeyRetrieval=true&useSSL=false` cho MySQL 8.4.
  Có thể override bằng system property: `ftp.db.url`, `ftp.db.user`, `ftp.db.password`.
- Nút menu 5.3.6 mở cả server và client (một bài nhưng hai vai trò). Đây là cách gọn
  để demo trên một máy; chạy hai máy thì đóng form không dùng.
- `FtpAuthDatabase` trả `null` khi CSDL lỗi/không kết nối được, nên GUI hiện
  `Dang nhap khong thanh cong` thay vì lộ chi tiết SQL. Đây là lựa chọn an toàn cho
  bài lab; khi debug có thể kiểm tra trực tiếp bằng `ThucHanh1`.
- Form quét cổng mặc định chỉ 1024–1100 để tránh treo GUI khi quét cả 64k cổng;
  nhập khoảng lớn hơn vẫn được, `PortScanner` chạy song song tối đa 64 luồng với
  timeout 150 ms/cổng.
- Chưa chạy lại trên máy Ubuntu lab; cần lặp full matrix (41 headless + 43 E2E) ở đó
  trước buổi lab. Trên Ubuntu nhớ đổi `;` thành `:` trong classpath và dùng
  `../ThucHanh1/lib/mariadb-java-client-3.5.2.jar`.
