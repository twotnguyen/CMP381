# Bài 7 — Lập trình RMI (ThucHanh7)

Cửa sổ chính `ThucHanh7` (menu **Hệ thống** / **Chức năng**) mở 2 bài thực hành dưới dạng `JInternalFrame`, dùng chung một máy chủ RMI (`ServerRmi`):

| Bài | Form | Lớp logic | Chức năng |
|---|---|---|---|
| 7.2.1 | `FrmRmiCalc` | `InterfaceCalc`, `Calc`, `Phanso` | Client nhập địa chỉ/cổng RMI, gọi từ xa cộng hai số nguyên hoặc cộng hai phân số |
| 7.2.2 | `FrmAtm` | `InterfaceAtm`, `QuanLyAtm`, `TaiKhoan`, `GiaoDich` | Client ATM: thêm người dùng (tên, CMND, mật khẩu, lãi suất), tìm theo tên + mật khẩu, gửi/rút tiền, xem lịch sử giao dịch |

Mỗi form có cặp `.form` (NetBeans Design) + `.java`; mọi lời gọi RMI chạy ở luồng nền để không chặn giao diện. Phân số được rút gọn, mẫu dương, dùng `BigInteger` nên không tràn; kết quả cộng số nguyên báo lỗi khi vượt giới hạn `int`. Tên tài khoản và CMND không được trùng; lãi suất từ 0 đến 100 (%); số dư khởi tạo 0; lịch sử lưu trong bộ nhớ máy chủ theo thứ tự giao dịch (mốc thời gian UTC). Dữ liệu chỉ sống trong phiên chạy máy chủ — đây là bài lab, không lưu mật khẩu an toàn và không dùng cho dữ liệu thật.

## Build, test, chạy (từ thư mục `ThucHanh7/`)

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanh7/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh7.TestSuite
```

Kỳ vọng: `=== KET QUA: 30 pass, 0 fail ===`, exit code 0. Trên Windows dùng `;` thay `:` trong `-cp`.

Chạy máy chủ RMI và giao diện (2 terminal):

```bash
java -cp build/classes thuchanh7.ServerRmi 2099     # terminal 1, in ra cổng thật (truyền 0 để hệ điều hành cấp cổng)
java -cp build/classes thuchanh7.ThucHanh7          # terminal 2
```

Trong form nhập `127.0.0.1` (hoặc IP máy chủ) và cổng RMI (ví dụ `2099`). Thử 7.2.1: `28` và `-9` → **Cộng số nguyên** = `19`; `3/4` và `1/6` → **Cộng phân số** = `11/12`. Thử 7.2.2: điền Tên, Mật khẩu, CMND, Lãi suất → **Thêm người dùng**; sau đó **Tìm người dùng**, **Gửi tiền**, **Rút tiền**, **Lịch sử**.

Mặc định máy chủ lắng nghe trên `127.0.0.1`; muốn thử trong LAN lab đặt `-Djava.rmi.server.hostname=<IPv4-cục-bộ-máy-chủ>` trước tên lớp `ServerRmi`, client nhập IP đó và cổng đã chọn. Registry và cả hai dịch vụ dùng chung một cổng TCP.

## Đối chiếu giáo trình và sai khác với code mẫu trong sách

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 7.2.1 | Interface từ xa, server tạo đối tượng thư viện cộng hai phân số; client gọi từ xa | `InterfaceCalc`, `Calc`, `Phanso`, `ServerRmi` (tên `rmiCalc`), `FrmRmiCalc`; có thêm cộng số nguyên như sách |
| 7.2.2 | Server quản lý tài khoản ATM (tên, CMND, mật khẩu, số tiền, lãi suất, giao dịch); thêm, tìm theo tên + mật khẩu, gửi/rút tiền; máy ATM gọi từ xa | `InterfaceAtm`, `QuanLyAtm`, `TaiKhoan`, `GiaoDich`, `ServerRmi` (tên `rmiAtm`), `FrmAtm` |

Sai khác có chủ ý so với code mẫu/hướng dẫn trong sách:

- Không dùng `rmic`: từ Java 5 trở đi stub được sinh động khi export, không cần chạy `rmic` như sách. `ServerRmi` tạo registry bằng `LocateRegistry.createRegistry` (không cần khởi động `rmiregistry` riêng) và export cả hai dịch vụ dùng chung cổng TCP với registry (kể cả khi truyền cổng 0), để chạy/thu dọn sạch trong test và trên máy lab.
- Sách để logic trực tiếp trong form sự kiện; bản này tách hợp đồng RMI (`InterfaceCalc`, `InterfaceAtm`) và lớp thực thi (`Calc`, `QuanLyAtm`) để test được không cần GUI, và mọi lời gọi RMI chạy trên luồng nền tránh đơ giao diện.
- Sách dùng `Phanso` với kiểu `int` và có thể chưa rút gọn; bản này chuẩn hoá mẫu dương, rút gọn bằng `BigInteger.gcd` và trả `TaiKhoan` không chứa mật khẩu (chỉ server giữ mật khẩu).
- Xác thực theo tên và mật khẩu (đúng chữ trong đề); CMND chỉ kèm theo tài khoản khi thêm mới.

## Kiểm thử đã làm

- Headless `TestSuite`: 30 pass — 13 kiểm tra logic trực tiếp (phân số, tràn số, ATM với đồng hồ cố định; bổ sung thiếu thông tin, lãi suất ngoài 0..100, biên 0/100, gửi/rút 0 hoặc âm, rút vượt số dư không đổi số dư/lịch sử), khởi động `ServerRmi` thật trên cổng 0, 14 kiểm tra gọi RMI qua `127.0.0.1`, 1 kiểm tra đóng máy chủ ngừng registry và dịch vụ, cộng 2 kiểm tra khởi tạo form. Chạy trên macOS JDK 25.
- GUI E2E driver tạm (không commit): 17 pass — mở 2 form qua menu, gọi RMI thật tới `ServerRmi` cổng ephemeral: cộng số nguyên, cộng phân số, mẫu 0, thêm/tìm/gửi/rút/lịch sử, sai mật khẩu, rút vượt số dư, tắt server báo mất kết nối, các nút Thoát đóng form. Chi tiết ở `TEST_CASES.md`.
- Render PNG 2 form đã xem bố cục.
- DSH CUA (macOS, 19/12/2026) trên app thật + `ServerRmi 2099`: mở 7.2.1, nhập 28 và -9 → **Cộng số nguyên** = `19`; nhập 3/4 và 1/6 → **Cộng phân số** = `11/12`; mẫu B=0 → `Mẫu số phải khác 0.`. Mở 7.2.2: thêm `An` (pass 123, CMND 999, lãi suất 2) → `Đã thêm | An | CMND: 999 | Số dư: 0 VND | Lãi suất: 2%`; gửi 100 → `Đã gửi tiền | Số dư: 100 VND`; rút 40 → `Đã rút tiền | Số dư: 60 VND`; rút 999 → `Số dư không đủ.`; lịch sử → `Số giao dịch: 2` + 2 dòng UTC đúng thứ tự; tìm người dùng → `An | CMND: 999 | Số dư: 60 VND | Lãi suất: 2%`; mật khẩu sai → `Tên hoặc mật khẩu không đúng.`; sửa lại đúng → tìm thấy. Chi tiết ở `TEST_CASES.md`.
- Thử bằng Orca CUA (trước đây): cùng luồng 7.2.1/7.2.2 — lịch sử, không thay cho lần chạy DSH CUA ở trên.

Chưa kiểm chứng: kết nối RMI giữa hai máy khác nhau trong LAN (đã thử loopback `127.0.0.1`), build Ant, chạy trên Ubuntu/Windows.
