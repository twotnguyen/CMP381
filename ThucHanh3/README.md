# Bài 3 — INETADDRESS (ThucHanh3)

Cửa sổ chính `ThucHanh3` (menu **Hệ thống** / **Chức năng**) mở 6 bài thực hành dưới dạng `JInternalFrame`:

| Bài | Form | Chức năng |
|---|---|---|
| 3.2.1 | `FrmKiemTraIP` | Kiểm tra tên miền/IP là IPv4 hay IPv6 |
| 3.2.2 | `FrmTimIPCuaTenMien` | Liệt kê tất cả IP của tên miền |
| 3.2.3 | `FrmTimTenMienCuaIP` | Tìm tên miền tương ứng với IP |
| 3.2.4 | `FrmIPMayCucBo` | Hiển thị IP của máy cục bộ |
| 3.2.5 | `FrmLoaiDiaChiIP` | Kiểm tra Multicast / Loopback / Localhost |
| 3.2.6 | `FrmSoSanhTenMien` | Hai tên miền có cùng tập IP không |
| Mở rộng | `FrmTinhSubnet` | Nhập IPv4 + prefix `/n`, tính mask, network, broadcast (thập phân và nhị phân) |

Logic nằm trong `src/thuchanh3/InetAddressHelper.java`; mỗi form có cặp `.form` (NetBeans Design) + `.java`.

## Build, test, chạy (từ thư mục `ThucHanh3/`)

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanh3/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh3.TestSuite
java -cp build/classes thuchanh3.ThucHanh3        # chạy GUI
```

Kỳ vọng: `=== KET QUA: 41 pass, 0 fail ===`, exit code 0. (Trên máy mà IP cục bộ là loopback, ca "IP của chinh may la Localhost" bị SKIP nên tổng là 40 pass.)

Test chỉ dùng IP literal và `127.0.0.1`/`localhost`, không cần Internet. Lưu ý `InetAddress.getLocalHost()` trong test vẫn cần hostname của máy phân giải được (có thể lỗi trong container/Ubuntu cấu hình lạ). Các bài hỏi tên miền thật (`www.google.com`, `yahoomail.com`) cần Internet và đã được kiểm tra bằng CUA ngày 19/12/2026 (xem `TEST_CASES.md`).

## Test tay trên GUI (cần Internet)

Bộ tên miền lấy từ `LT_BAI_TAP_LOP/BUOI4/VD1/VD1-3.java`:

| Bài | Nhập | Kỳ vọng |
|---|---|---|
| 3.2.6 | `hutech.edu.vn` & `www.hutech.edu.vn` | Cùng IP |
| 3.2.6 | `en.wikipedia.org` & `vi.wikipedia.org` | Cùng IP |
| 3.2.6 | `facebook.com` & `youtube.com` | Khác IP |
| 3.2.6 | `https://www.hutech.edu.vn/` & `www.hutech.edu.vn` | Cùng IP (URL dán vào được tách host) |
| 3.2.2 | `https://www.google.com/search` | Liệt kê IP của `www.google.com` |
| 3.2.2 | `ten mien loi!` | Báo "Địa chỉ của bạn nhập sai!!!" |

Lưu ý: một số ISP chuyển hướng tên miền không tồn tại sang một IP trang thông báo, nên đừng dùng tên miền "không có thật" để kiểm tra lỗi; dùng chuỗi có ký tự không hợp lệ như `ten mien loi!`.


## Kiểm thử bằng DSH CUA (macOS, 19/12/2026)

Đã mở app thật, mở đủ 7 form qua menu **Chức năng**, nhập liệu và bấm nút qua cây accessibility: 3.2.1 IPv4 `127.0.0.1` / IPv6 `2001:db8::1` / sai → hộp thoại đúng; 3.2.2 google 16 IP, localhost 2 IP, tên sai báo lỗi; 3.2.3 `74.125.71.103` → `wn-in-f103.1e100.net`, `127.0.0.1` → `localhost`; 3.2.4 `192.168.1.55` khớp `ipconfig getifaddr en0`; 3.2.5 Loopback/Multicast/Localhost/Không đặc biệt + lỗi; 3.2.6 hutech cùng, facebook/youtube khác, URL hutech cùng, tên sai báo lỗi; subnet /25, /0, /32 đúng; /33 và octet 256 báo lỗi. Bảng chi tiết ở `TEST_CASES.md` mục DSH computer use.
