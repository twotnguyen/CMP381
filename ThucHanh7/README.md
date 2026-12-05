# ThucHanh7 — CMP381 Bài 7: Lập trình RMI

Hai bài Swing dùng chung một máy chủ Java RMI: cộng số nguyên/phân số (7.2.1) và quản lý tài khoản ATM (7.2.2). Không dùng thư viện ngoài, `rmiregistry` riêng hay `rmic`.

## 1. Cấu trúc

```text
ThucHanh7/
├── src/thuchanh7/
│   ├── ThucHanh7.java                   # menu hai bài
│   ├── FrmRmi.java                      # địa chỉ, cổng, kết quả chung
│   ├── FrmRmiCalc.java, FrmAtm.java      # hai client Swing
│   ├── ServerRmi.java                   # registry và hai dịch vụ
│   ├── InterfaceCalc.java, Calc.java    # hợp đồng và phép cộng
│   ├── Phanso.java                      # phân số bất biến, Serializable
│   ├── InterfaceAtm.java, QuanLyAtm.java # hợp đồng và quản lý ATM
│   └── TaiKhoan.java, GiaoDich.java      # dữ liệu trả về, không có mật khẩu
├── test/TestSuite.java
└── README.md
```

## 2. Biên dịch và chạy

Dùng JDK 21 trở lên, từ `ThucHanh7/`. Mở hai terminal: khởi động máy chủ ở terminal thứ nhất, sau đó mở menu ở terminal thứ hai. Ví dụ dùng cổng `2099`; nếu bỏ đối số thì mặc định là `1099`.

**Windows PowerShell:**

```powershell
javac --release 21 -encoding UTF-8 -d build\classes (Get-ChildItem src\thuchanh7\*.java).FullName
java -cp build\classes thuchanh7.ServerRmi 2099
```

```powershell
java -cp build\classes thuchanh7.ThucHanh7
```

**Ubuntu:**

```bash
javac --release 21 -encoding UTF-8 -d build/classes src/thuchanh7/*.java
java -cp build/classes thuchanh7.ServerRmi 2099
```

```bash
java -cp build/classes thuchanh7.ThucHanh7
```

Trong mỗi form, nhập địa chỉ máy chủ (`127.0.0.1` nếu cùng máy) và cổng đã chọn, ví dụ `2099`. Có thể chạy trực tiếp `thuchanh7.FrmRmiCalc` hoặc `thuchanh7.FrmAtm` thay cho menu. `Thoat` đóng form hiện tại; `Ctrl+C` tại terminal dừng máy chủ. Nếu truyền cổng `0`, máy chủ in ra cổng thực tế do hệ điều hành cấp; dùng số đó ở client.

**Thử 7.2.1:** nhập `28` và `-9`, bấm `Cong so nguyen` được `19`. Nhập tử/mẫu `3/4` và `1/6`, bấm `Cong phan so` được `11/12`.

**Thử 7.2.2:** điền tên, mật khẩu, CMND và lãi suất rồi bấm `Them nguoi dung`. Dùng tên và mật khẩu đó cho `Tim nguoi dung`, `Gui tien`, `Rut tien` và `Lich su`. Nhập số tiền nguyên dương theo VND; chỉ hai nút giao dịch dùng trường số tiền.

## 3. Test headless (22 checks)

**Windows PowerShell:**

```powershell
javac --release 21 -encoding UTF-8 -cp build\classes -d build\test\classes test\TestSuite.java
java '-Djava.awt.headless=true' -cp 'build\test\classes;build\classes' thuchanh7.TestSuite
```

**Ubuntu:**

```bash
javac --release 21 -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp 'build/test/classes:build/classes' thuchanh7.TestSuite
```

Test phép tính và ATM trực tiếp, sau đó khởi động registry thật trên cổng do hệ điều hành cấp và tra cứu cả hai dịch vụ qua `127.0.0.1`. Không cần máy chủ chạy sẵn, kết nối ngoài hoặc file dữ liệu. Test gọi mọi phương thức từ xa và kiểm tra cả việc ngắt registry, Calc và ATM khi kết thúc.

Kỳ vọng và đo được trên Windows JDK 24 (target 21): `=== KET QUA: 22 pass, 0 fail ===`, exit `0`.

## 4. Button-level GUI E2E (16 checks)

Driver `Bai7E2e.java` và các `.class` được giữ ngoài repo tại `C:/Users/Admin/AppData/Local/Temp/opencode/bai7-e2e`. Driver dùng reflection để khởi động máy chủ trên cổng tự cấp, đặt trường cổng trên từng form, rồi tìm nút theo nhãn và bấm `doClick()` trên EDT. Phép cộng đối chiếu log lời gọi RMI; ATM tra cứu số dư và lịch sử từ stub riêng. Driver dọn cửa sổ và máy chủ khi kết thúc.

Windows PowerShell (sau khi biên dịch dự án):

```powershell
$driver = 'C:/Users/Admin/AppData/Local/Temp/opencode/bai7-e2e'
javac --release 21 -encoding UTF-8 -d $driver "$driver/Bai7E2e.java"
java -cp "$driver;build\classes" Bai7E2e
```

Ubuntu (sao chép `Bai7E2e.java` vào `/tmp/bai7-e2e`; cần phiên desktop):

```bash
driver=/tmp/bai7-e2e
javac --release 21 -encoding UTF-8 -d "$driver" "$driver/Bai7E2e.java"
java -cp "$driver:build/classes" Bai7E2e
```

| # | Form / nút | Kết quả đối chiếu |
|---|---|---|
| 1–2 | Menu / `7.2.1 - Cong phan so RMI`, `7.2.2 - ATM RMI` | Mỗi nút mở đúng form |
| 3 | Calc / `Cong so nguyen` với `28`, `-9` | Hiện `19`, máy chủ nhận lời gọi cộng số nguyên |
| 4 | Calc / `Cong phan so` với `3/4`, `1/6` | Hiện `11/12`, máy chủ nhận lời gọi với `Phanso` |
| 5 | Calc / `Cong phan so` với mẫu `0` | Báo mẫu không hợp lệ, không gọi phép cộng RMI |
| 6 | ATM / `Them nguoi dung` | Báo đã thêm, tài khoản thật có CMND đúng, số dư `0` và lịch sử rỗng |
| 7 | ATM / `Tim nguoi dung` | Hiện tên, CMND, lãi suất và số dư đúng |
| 8 | ATM / `Gui tien` `150` | Hiện số dư `150 VND`, máy chủ ghi giao dịch gửi `150` |
| 9 | ATM / `Rut tien` `40` | Hiện số dư `110 VND`, máy chủ ghi giao dịch rút `40` |
| 10 | ATM / `Lich su` | Hai dòng chứa ngày, loại, số tiền đúng với dữ liệu từ xa |
| 11 | ATM / `Lich su` với mật khẩu sai | Báo lỗi, không hiện lại lịch sử cũ; dữ liệu máy chủ giữ nguyên |
| 12 | ATM / `Rut tien` `111` | Báo không đủ tiền; số dư và lịch sử giữ nguyên |
| 13 | Calc / `Cong so nguyen` với cổng `0` | Báo cổng không hợp lệ, không gọi phép cộng RMI |
| 14 | ATM / `Thoat` | Đóng form ATM; menu và số dư máy chủ giữ nguyên |
| 15 | Tắt máy chủ rồi bấm Calc / `Cong so nguyen` | Báo mất kết nối; registry không còn phục vụ |
| 16 | Calc / `Thoat` | Đóng form Calc, menu vẫn mở |

Kỳ vọng và đo được trên Windows JDK 24 (target 21): `=== GUI E2E: 16 pass, 0 fail ===`, exit `0`. Chưa chạy ma trận trên Ubuntu.

## 5. Đối chiếu giáo trình

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 7.2.1 | Interface từ xa, cộng hai số nguyên hoặc hai đối tượng phân số | `InterfaceCalc`, `Calc`, `Phanso` |
| 7.2.1 | Server đăng ký đối tượng; form kết nối, cộng, thoát | `ServerRmi` (`rmiCalc`), `FrmRmiCalc` |
| 7.2.2 | Thêm người dùng có tên, CMND, mật khẩu, số tiền, lãi suất; tìm theo tên và mật khẩu | `InterfaceAtm`, `QuanLyAtm`, `TaiKhoan`; tài khoản mới có số dư `0` |
| 7.2.2 | Gửi/rút có xác thực; lưu ngày, số tiền và loại | `QuanLyAtm`, `GiaoDich`; xác thực theo tên và mật khẩu |
| 7.2.2 | Dịch vụ gọi từ xa và thao tác trên máy ATM | `ServerRmi` (`rmiAtm`), `FrmAtm` |

## 6. Ghi chú

- Phân số được rút gọn và có mẫu dương. Phép cộng số nguyên báo lỗi khi vượt giới hạn `int`; tử và mẫu phân số dùng số nguyên độ dài tùy ý.
- Tên tài khoản và CMND không được trùng. Lãi suất là phần trăm từ 0 đến 100, dùng dấu chấm cho phần thập phân; bài chỉ lưu/hiện lãi suất, không tự tính lãi. Lịch sử theo thứ tự thực hiện; mốc thời gian hiển thị theo UTC.
- Dữ liệu chỉ lưu trong bộ nhớ máy chủ. Đây là bài thực hành, không có TLS hay lưu mật khẩu an toàn; không dùng dữ liệu hoặc mật khẩu thật.
- Mặc định chỉ lắng nghe trên `127.0.0.1`. Nếu cần thử trong mạng lab tin cậy, đặt `-Djava.rmi.server.hostname=<IPv4-cuc-bo-cua-may-chu>` trước tên lớp `ServerRmi` (đặt toàn bộ đối số trong dấu nháy ở PowerShell). Client nhập IP này và cổng đã chọn. Registry và cả hai dịch vụ dùng chung một cổng TCP.
- Lệnh RMI trong form chạy đồng bộ: nên thử với máy chủ cục bộ hoặc mạng lab ổn định.
