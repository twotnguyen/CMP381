# Bộ test case — Bài 7 (Lập trình RMI)

Các kết quả dưới đây là kết quả thật đã chạy trên macOS (Temurin JDK 25.0.5.1, ngày 18/12/2026):

- **Headless** `test/TestSuite.java`: 24 pass, 0 fail (logic phân số/ATM trực tiếp + gọi đủ phương thức RMI qua `127.0.0.1` tới `ServerRmi` cổng ephemeral + 2 kiểm tra khởi tạo form).
- **GUI E2E**: driver tạm ngoài repo (không commit) mở 2 form qua menu chính của `ThucHanh7`, bấm nút thật bằng `doClick()` tới `ServerRmi` thật: 17 pass, 0 fail.
- **Render PNG** 2 form đã xem bằng mắt: nhãn/ô nhập/nút thẳng cột, không cắt chữ.
- **Orca CUA** trên cửa sổ app thật với `ServerRmi 2099`: xem mục cuối file.

## Bài 7.2.1 — Cộng phân số / số nguyên RMI (`InterfaceCalc`, `Calc`, `FrmRmiCalc`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | `Phanso(6, -8)`; `Phanso(0, -3)` | Rút gọn `-3/4`; `0/1` | Pass (TestSuite) |
| 2 | `Phanso(3, 0)` | Từ chối, báo `Mẫu số phải khác 0.` | Pass (TestSuite) |
| 3 | Cộng trực tiếp `-5 + 8`, phân số khổng lồ vượt `long` | `3`; kết quả rút gọn chính xác (BigInteger) | Pass (TestSuite) |
| 4 | Form: cổng ephemeral, `28` và `-9`, bấm **Cộng số nguyên** | Ô kết quả `19` (gọi RMI thật) | Pass (E2E + CUA) |
| 5 | Form: `3/4` + `1/6`, bấm **Cộng phân số** | Ô kết quả `11/12` | Pass (E2E + CUA) |
| 6 | Form: mẫu B = `0` | Báo `Mẫu số phải khác 0.` | Pass (E2E) |
| 7 | RMI: tràn `Integer.MAX_VALUE + 1` | Ném `ArithmeticException` | Pass (TestSuite) |
| 8 | Tắt `ServerRmi` rồi bấm lại | Báo `Không kết nối được RMI...` | Pass (E2E) |
| 9 | Đóng máy chủ | Registry, dịch vụ Calc và ATM đều không gọi được nữa | Pass (TestSuite) |

## Bài 7.2.2 — Quản lý tài khoản ATM RMI (`InterfaceAtm`, `QuanLyAtm`, `FrmAtm`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Thêm người dùng `An` (CMND `001`, mật khẩu `mat-khau`, lãi suất 2.5) | Trả `TaiKhoan` không có mật khẩu, số dư 0 | Pass (TestSuite + E2E + CUA) |
| 2 | Tên trùng / CMND trùng / thiếu thông tin / lãi suất ngoài 0..100 | Bị từ chối với thông báo rõ ràng | Pass (TestSuite) |
| 3 | Tìm bằng tên + mật khẩu đúng / sai | Trả thông tin đúng / báo `Tên hoặc mật khẩu không đúng.` | Pass (TestSuite + E2E + CUA) |
| 4 | Gửi 150 VND rồi rút 40 VND (headless: 150/40; CUA: 100) | Số dư lần lượt 150 → 110 (CUA: 0 → 100) | Pass (TestSuite + E2E + CUA) |
| 5 | Rút vượt số dư (111 khi còn 110) | Báo `Số dư không đủ.`, số dư/lịch sử giữ nguyên | Pass (TestSuite + E2E) |
| 6 | Gửi số tiền âm / 0 | Bị từ chối | Pass (TestSuite) |
| 7 | Tràn số dư (`Long.MAX_VALUE` rồi gửi thêm 1) | Bị từ chối, số dư/lịch sử giữ nguyên | Pass (TestSuite) |
| 8 | Sai mật khẩu khi gửi/rút/xem lịch sử | Bị từ chối cả 3 thao tác | Pass (TestSuite + E2E) |
| 9 | Lịch sử sau 2 giao dịch thành công | Đúng thứ tự, đúng ngày (UTC), loại, số tiền; 2 dòng trong ô lịch sử | Pass (TestSuite + E2E) |
| 10 | Form: nút **Thoát** | Đóng form ATM, menu và dữ liệu máy chủ giữ nguyên | Pass (E2E) |
| 11 | Đồng hồ cố định `2025-01-02T03:04:05Z` | Giao dịch lưu đúng `Instant` | Pass (TestSuite) |

## Kiểm thử bằng Orca CUA trên cửa sổ thật

- App `ThucHanh7` chạy thật + `java -cp build/classes thuchanh7.ServerRmi 2099` (in `Đã đăng ký rmiCalc và rmiAtm tại 127.0.0.1:2099`).
- Mở form 7.2.1 bằng `orca computer drag --restore-window` từ tiêu đề **Chức năng** xuống mục đầu (vì cửa sổ Swing inactive không nhận phím từ các lệnh Orca rời rạc); cây AX hiện đủ 21 điều khiển của form.
- Nhập `2099` (Cổng RMI), `28`, `-9` bằng click element + CmdOrCtrl+A + `paste-text` (vì text field Java từ chối `set-value`/`type-text --element-index`; bộ gõ tiếng Việt còn có thể đổi `type-text`).
- Bấm **Cộng số nguyên** → ô Kết quả thành `19` (`wait --text "19"` thành công).
- Nhập `3`, `4`, `1`, `6` vào Tử/Mẫu A/B, bấm **Cộng phân số** → ô Kết quả `11/12`.
- Đóng form; drag mở form 7.2.2 ATM; nhập cổng `2099`, thêm người dùng `An`/`123`/CMND `999`/lãi suất `2` → `Đã thêm | An | CMND: 999 | Số dư: 0 VND | Lãi suất: 2%`; gửi `100` VND → `Số dư: 100 VND`; bấm **Lịch sử** → `Số giao dịch: 1`.
- Bấm **Thoát** và nút đóng cửa sổ → app exit 0; tắt `ServerRmi` sau đó.

## Lưu ý khi chạy lại bằng tay

- Máy chủ và form phải dùng cùng cổng RMI; nếu truyền `0` cho `ServerRmi`, đọc cổng in ra ở terminal rồi nhập vào form.
- Dữ liệu ATM nằm trong bộ nhớ máy chủ: tắt máy chủ là mất, chạy lại là danh sách trống.
- Mật khẩu trong form được hiển thị dạng ẩn (`JPasswordField`) và không được trả về client khi tìm người dùng.
