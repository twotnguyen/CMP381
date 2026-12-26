# Bài 7.2.2 — RMI Server quản lý tài khoản ATM (`ATMServer` & `ATMClient`)

Gồm 2 project NetBeans Java with Ant độc lập (logo tách trà) thực hiện đầy đủ yêu cầu mục 7.2.2 (trang 106):

- `ATMServer/`:
  - `remoteatm/GiaoDich.java`: thông tin giao dịch gồm `ngayGiaoDich`, `soTien`, `kieuGiaoDich` (`"Gửi tiền"` / `"Rút tiền"`).
  - `remoteatm/TaiKhoan.java`: thông tin tài khoản gồm `ten`, `cmnd`, `soTien`, `laiSuat`, danh sách `GiaoDich` *(mật khẩu chỉ lưu ở server, không gửi ngược về client)*.
  - `remoteatm/InterfaceATM.java`: Remote Interface hỗ trợ thêm người dùng, tìm theo tên + mật khẩu, gửi/rút tiền bằng **Tên + Mật khẩu** hoặc **CMND**, xem lịch sử giao dịch.
  - `atmserver/QuanLyATM.java`, `atmserver/ServerATM.java` *(cổng mặc định `3457`, dịch vụ `"rmiATM"`)*, `atmserver/FormATMServer.java` + `.form`.
- `ATMClient/`:
  - `remoteatm/GiaoDich.java`, `remoteatm/TaiKhoan.java`, `remoteatm/InterfaceATM.java`
  - `atmclient/FormATMClient.java` + `.form`: giao diện máy ATM cho phép thêm tài khoản, tìm theo tên + mật khẩu, gửi/rút tiền (theo Tên + Mật khẩu hoặc chỉ cần nhập CMND), và xem lịch sử giao dịch.

## Cách chạy trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh7/Bai7_2_2/` → chọn cả 2 project **`ATMServer`** và **`ATMClient`** → bấm **Open Project**.
2. **Chạy Server trước:** chuột phải `ATMServer/Source Packages/atmserver/ServerATM.java` → **Run File** (`Shift+F6`) *(hoặc chạy `FormATMServer.java` rồi bấm **Khởi động Server**)*. Output hiện `ATM RMI Server dang lang nghe tai 127.0.0.1:3457 (ten dich vu: rmiATM)`.
3. **Chạy Client:** chuột phải `ATMClient/Source Packages/atmclient/FormATMClient.java` → **Run File** (`Shift+F6`). Có thể chạy thêm nhiều cửa sổ `FormATMClient` mô phỏng nhiều máy ATM cùng truy cập 1 Server.
4. Thử luồng chức năng:
   - **Thêm người dùng:** nhập `Tên` = `An`, `CMND` = `079200001111`, `Mật khẩu` = `123`, `Lãi suất` = `5.0`, `Số tiền` = `100000` → bấm **Thêm người dùng**.
   - **Tìm người dùng:** nhập `Tên` = `An`, `Mật khẩu` = `123` → bấm **Tìm (Tên + MK)**.
   - **Gửi/Rút bằng Tên + Mật khẩu:** nhập `Số tiền` = `50000` → bấm **Gửi tiền** (`150000 VND`), nhập `30000` → bấm **Rút tiền** (`120000 VND`).
   - **Gửi/Rút bằng CMND:** xóa `Tên` & `Mật khẩu`, chỉ giữ `CMND` = `079200001111`, nhập `Số tiền` = `80000` → bấm **Gửi tiền** (`200000 VND`) → bấm **Lịch sử GD** xem danh sách toàn bộ giao dịch kèm ngày giờ.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `ThucHanh7/Bai7_2_2/`:

```bash
# Biên dịch và chạy kiểm thử tự động (19 pass, 0 fail)
rm -rf ATMServer/build && mkdir -p ATMServer/build/classes ATMServer/build/test/classes
javac -encoding UTF-8 -d ATMServer/build/classes ATMServer/src/remoteatm/*.java ATMServer/src/atmserver/*.java
javac -encoding UTF-8 -cp ATMServer/build/classes -d ATMServer/build/test/classes ATMServer/test/atmserver/TestBai7_2_2.java
java -Djava.awt.headless=true -cp ATMServer/build/test/classes:ATMServer/build/classes atmserver.TestBai7_2_2

# Terminal 1 — chạy ATMServer (cổng 3457)
java -cp ATMServer/build/classes atmserver.ServerATM
```

```bash
# Terminal 2 — biên dịch và chạy ATMClient
mkdir -p ATMClient/build/classes
javac -encoding UTF-8 -d ATMClient/build/classes ATMClient/src/remoteatm/*.java ATMClient/src/atmclient/*.java
java -cp ATMClient/build/classes atmclient.FormATMClient
```
