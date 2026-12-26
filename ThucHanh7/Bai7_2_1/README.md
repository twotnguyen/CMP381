# Bài 7.2.1 — RMI Cộng hai số nguyên và Cộng hai phân số

Gồm 2 project NetBeans Java with Ant độc lập (logo tách trà) đúng cấu trúc hình trang 102 (`hinh-anh/trang102_hinh-1.png`):

- `rmiserver/`:
  - `remoteapp/InterfaceCalc.java`, `remoteapp/PhanSo.java`
  - `rmiserver/Calc.java`: hiện thực `UnicastRemoteObject` + `InterfaceCalc`
  - `rmiserver/Serverrmi.java`: khởi tạo RMI Registry cổng `3456` và đăng ký `"rmiCalc"` (chạy console)
  - `rmiserver/FormRMIServer.java` + `.form`: giao diện bật/tắt RMI Server (chạy GUI nếu thích)
- `rmiclient/`:
  - `remoteapp/InterfaceCalc.java`, `remoteapp/PhanSo.java` *(đồng bộ `serialVersionUID = 1L` với `rmiserver`)*
  - `rmiclient/FormRMIClient.java` + `.form`: form `JFrame` khớp hình trang 105 (`Địa chỉ Server` `txtDiaChi`, `Số 1` `txtSo1`, `Số 2` `txtSo2`, nút `+` `btnCong`, `Kết quả:` `txtKetQua` nền xanh lá nhạt, `Tử số a` `txtTuA`, `Mẫu số a` `txtMauA`, `Tử số b` `txtTuB`, `Mẫu số b` `txtMauB`, nút `+` phân số `jButton1`, nút `Thoát` `bntThoat`).

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh7/Bai7_2_1/` → chọn cả 2 project **`rmiserver`** và **`rmiclient`** → bấm **Open Project**.
2. **Chạy Server trước:** chuột phải `rmiserver/Source Packages/rmiserver/Serverrmi.java` → **Run File** (`Shift+F6`) *(hoặc chạy `FormRMIServer.java` rồi bấm **Khởi động Server**)*. Output hiện `RMI Server dang lang nghe tai 127.0.0.1:3456 (ten dich vu: rmiCalc)`.
3. **Chạy Client:** chuột phải `rmiclient/Source Packages/rmiclient/FormRMIClient.java` → **Run File** (`Shift+F6`).
4. Thử các trường hợp:
   - Giữ `Địa chỉ Server` là `127.0.0.1` *(có thể nhập `127.0.0.1:3456` nếu đổi cổng)*.
   - **Cộng số nguyên:** `Số 1` = `28`, `Số 2` = `-9` → bấm nút **`+`** bên phải → `Kết quả:` hiện `19`.
   - **Cộng phân số:** `Tử số a` = `3`, `Mẫu số a` = `4`, `Tử số b` = `1`, `Mẫu số b` = `6` → bấm nút **`+`** bên dưới → `Kết quả:` hiện `11/12`.
   - Thử `Mẫu số a` = `0` → hiện hộp thoại `"Mẫu số phải khác 0!"`.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `ThucHanh7/Bai7_2_1/`:

```bash
# Biên dịch và chạy kiểm thử tự động (12 pass, 0 fail)
rm -rf rmiserver/build && mkdir -p rmiserver/build/classes rmiserver/build/test/classes
javac -encoding UTF-8 -d rmiserver/build/classes rmiserver/src/remoteapp/*.java rmiserver/src/rmiserver/*.java
javac -encoding UTF-8 -cp rmiserver/build/classes -d rmiserver/build/test/classes rmiserver/test/rmiserver/TestBai7_2_1.java
java -Djava.awt.headless=true -cp rmiserver/build/test/classes:rmiserver/build/classes rmiserver.TestBai7_2_1

# Terminal 1 — chạy rmiserver (cổng 3456)
java -cp rmiserver/build/classes rmiserver.Serverrmi
```

```bash
# Terminal 2 — biên dịch và chạy rmiclient
mkdir -p rmiclient/build/classes
javac -encoding UTF-8 -d rmiclient/build/classes rmiclient/src/remoteapp/*.java rmiclient/src/rmiclient/*.java
java -cp rmiclient/build/classes rmiclient.FormRMIClient
```

*(Sai khác cải thiện so với code mẫu sách: `PhanSo` chặn mẫu bằng `0`, chuẩn hóa mẫu dương và rút gọn bằng `BigInteger.gcd`; `Calc.sum(int, int)` chặn tràn số; form client hiện `JOptionPane` khi lỗi dữ liệu hoặc mất kết nối thay vì chỉ in ra console.)*
