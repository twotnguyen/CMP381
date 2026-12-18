# Bộ test case thủ công — Bài 3 (INETADDRESS) và bài mở rộng

Các kết quả dưới đây được lấy bằng cách chạy đúng logic trong `InetAddressHelper` (và các form tương ứng) trên máy có Internet.

**Lưu ý chung**
- Các bài có tên miền thật (`www.google.com`, `hutech.edu.vn`, `facebook.com`…) phụ thuộc DNS: IP có thể đổi theo thời gian và theo mạng. Kết quả ghi trong file là *ví dụ tại thời điểm kiểm tra*; phần quan trọng là **loại kết quả** (cùng/khác IP, IPv4/IPv6, có lỗi hay không).
- Bài 3.2.4 và Bài 3.2.5 ("IP của chính máy") phụ thuộc máy: IP LAN khác nhau theo máy/mạng. Trên Ubuntu, `getLocalHost()` đôi khi trả `127.0.1.1`, khi đó kết quả là `Loopback` chứ không phải `Localhost`.
- Các lỗi nhập sai hiện hộp thoại trong GUI; cột "Kỳ vọng" ghi nội dung hộp thoại.

Ký hiệu: **Pass** = đúng kỳ vọng; "Lỗi nhập" = hộp thoại báo lỗi.

---

## Bài 3.2.1 — Kiểm tra IPv4 hay IPv6 (`FrmKiemTraIP`)

Nhập vào ô "Nhập địa chỉ IP cần kiểm tra", bấm **Kiểm tra**.

| # | Nhập | Kỳ vọng (hộp thoại) | Ghi chú |
|---|---|---|---|
| 1 | `192.168.1.1` | Đây là IPv4! | IP literal, không cần mạng |
| 2 | `8.8.8.8` | Đây là IPv4! | IP công cộng |
| 3 | `2001:0f68:0000:0000:0000:0000:1986:69af` | Đây là IPv6! | Mặc định của form (ảnh sách) |
| 4 | `::1` | Đây là IPv6! | IPv6 loopback |
| 5 | `hutech.edu.vn` | Đây là IPv4! | Tên miền → phân giải IPv4 |
| 6 | `www.google.com` | Đây là IPv4! | Tên miền → phân giải IPv4 |
| 7 | `ipv6.google.com` | Đây là IPv6! | Tên miền chỉ có AAAA (cần mạng có IPv6) |
| 8 | `999.1.1.1` | Lỗi nhập | Octet > 255 |
| 9 | `ten mien loi!` | Lỗi nhập | Ký tự không hợp lệ |
| 10 | *(để trống)* | Lỗi nhập | Chuỗi rỗng bị chặn, không rơi về loopback |

---

## Bài 3.2.2 — Tìm tất cả IP của tên miền (`FrmTimIPCuaTenMien`)

Nhập vào "Nhập tên miền", bấm **Tìm IP**; danh sách hiện bên dưới.

| # | Nhập | Kỳ vọng | Ghi chú |
|---|---|---|---|
| 1 | `www.google.com` | Danh sách nhiều IP, gồm cả IPv4 (`142.251.x.x`) và IPv6 (`2001:4860:…`) | Số lượng và IP thay đổi theo thời gian |
| 2 | `https://www.hutech.edu.vn/` | `103.63.115.9` (một IP) | URL dán vào được tách host |
| 3 | `www.hutech.edu.vn/abc` | `103.63.115.9` | Có đường dẫn, không có scheme |
| 4 | `127.0.0.1` | `127.0.0.1` | IP literal → đúng một dòng |
| 5 | `localhost` | `127.0.0.1` và `0:0:0:0:0:0:0:1` | Có cả IPv4 và IPv6 |
| 6 | `8.8.8.8` | `8.8.8.8` | IP literal |
| 7 | `https:///abc` | Lỗi nhập | URL không có host |
| 8 | `ten mien loi!` | Lỗi nhập ("Địa chỉ của bạn nhập sai!!!") | Ký tự không hợp lệ |
| 9 | *(để trống)* | Lỗi nhập | Chuỗi rỗng |

---

## Bài 3.2.3 — Tìm tên miền của IP (`FrmTimTenMienCuaIP`)

Nhập vào "Nhập IP", bấm **Tìm tên miền**; ô "Tên miền" hiện kết quả (ô này chỉ đọc).

| # | Nhập | Kỳ vọng | Ghi chú |
|---|---|---|---|
| 1 | `8.8.8.8` | `dns.google` | Reverse DNS |
| 2 | `74.125.71.103` | `wn-in-f103.1e100.net` | Ví dụ trong ảnh sách là `hx-in-f103.1e100.net` (khác nhau theo thời gian) |
| 3 | `1.1.1.1` | `one.one.one.one` | |
| 4 | `127.0.0.1` | `localhost` | Loopback |
| 5 | `10.0.0.1` | `10.0.0.1` | IP nội bộ không có reverse DNS → trả về chính IP |
| 6 | `abc` | Lỗi nhập ("Bạn nhập sai IP rồi!!!") | Không phân giải được |
| 7 | `ten mien loi!` | Lỗi nhập | Ký tự không hợp lệ |
| 8 | *(để trống)* | Lỗi nhập | Chuỗi rỗng |

---

## Bài 3.2.4 — IP của máy cục bộ (`FrmIPMayCucBo`)

Không có đầu vào. Bấm **Tìm IP**; ô "IP của máy cục bộ" hiện IP LAN của máy.

| # | Kỳ vọng | Ghi chú |
|---|---|---|
| 1 | IP LAN của máy, ví dụ `192.168.x.x` hoặc `10.x.x.x` | Khác nhau theo máy; ví dụ máy kiểm tra: `10.12.182.214` |
| 2 | Trên Ubuntu có thể ra `127.0.1.1` | Đây là cấu hình `/etc/hosts` bình thường, không phải lỗi |

---

## Bài 3.2.5 — Kiểm tra loại địa chỉ IP (`FrmLoaiDiaChiIP`)

Nhập vào "Nhập IP", bấm **Kiểm tra**; ô "Kết quả" hiện loại địa chỉ. Thứ tự kiểm tra: Multicast → Loopback → Localhost (IP của chính máy) → còn lại.

| # | Nhập | Kỳ vọng (ô Kết quả) | Ghi chú |
|---|---|---|---|
| 1 | `127.0.0.1` | Đây là địa chỉ Loopback. | Mặc định của form |
| 2 | `127.0.0.2` | Đây là địa chỉ Loopback. | Cả dải 127.0.0.0/8 là loopback |
| 3 | `::1` | Đây là địa chỉ Loopback. | IPv6 loopback |
| 4 | `224.0.0.0` | Đây là địa chỉ Multicast. | |
| 5 | `239.255.255.255` | Đây là địa chỉ Multicast. | Multicast mức cao |
| 6 | `ff02::1` | Đây là địa chỉ Multicast. | IPv6 multicast |
| 7 | `8.8.8.8` | Không thấy gì đặc biệt! | IP công cộng |
| 8 | `10.0.0.1` | Không thấy gì đặc biệt! | IP nội bộ (không phải loại trong đề) |
| 9 | `0.0.0.0` | Không thấy gì đặc biệt! | Địa chỉ "any", đề không yêu cầu nên không xét |
| 10 | IP LAN của chính máy (lấy từ Bài 3.2.4) | Đây là địa chỉ Localhost | Chỉ đúng khi IP không phải loopback |
| 11 | `ten mien loi!` | Lỗi nhập ("Địa chỉ IP của bạn nhập sai!!!") | |
| 12 | *(để trống)* | Lỗi nhập | Không được rơi về loopback |

---

## Bài 3.2.6 — Hai tên miền có cùng IP không (`FrmSoSanhTenMien`)

Nhập hai tên miền, bấm **Kiểm tra**. Hộp thoại báo "cùng" nếu hai tập IP giống nhau (không phụ thuộc thứ tự).

| # | Tên miền 1 | Tên miền 2 | Kỳ vọng | Ghi chú |
|---|---|---|---|---|
| 1 | `hutech.edu.vn` | `www.hutech.edu.vn` | Hai tên miền có cùng địa chỉ IP | Gợi ý trong `VD1-3.java` |
| 2 | `https://www.hutech.edu.vn/` | `www.hutech.edu.vn` | Cùng địa chỉ IP | URL dán vào được tách host |
| 3 | `en.wikipedia.org` | `vi.wikipedia.org` | Cùng địa chỉ IP | Dùng chung CDN |
| 4 | `facebook.com` | `youtube.com` | Hai tên miền không cùng địa chỉ IP | Gợi ý trong `VD1-3.java` |
| 5 | `127.0.0.1` | `127.0.0.1` | Cùng địa chỉ IP | IP literal |
| 6 | `127.0.0.1` | `8.8.8.8` | Không cùng địa chỉ IP | |
| 7 | `www.google.com` | `8.8.8.8` | Không cùng địa chỉ IP | |
| 8 | `ten mien loi!` | `hutech.edu.vn` | Lỗi nhập (hiện chi tiết ngoại lệ) | |

---

## Bài mở rộng — Tính Subnet (`FrmTinhSubnet`)

Nhập 4 octet và prefix, bấm **Tính**. Hệ thống trả về mask, network, broadcast (thập phân và nhị phân).

| # | IP / prefix | Mask | Network | Broadcast | Ghi chú |
|---|---|---|---|---|---|
| 1 | `192.168.1.10 / 25` | `255.255.255.128` | `192.168.1.0` | `192.168.1.127` | Ví dụ trong ảnh đề |
| 2 | `192.168.1.0 / 24` | `255.255.255.0` | `192.168.1.0` | `192.168.1.255` | Mạng /24 chuẩn |
| 3 | `172.16.5.4 / 16` | `255.255.0.0` | `172.16.0.0` | `172.16.255.255` | |
| 4 | `10.0.0.5 / 0` | `0.0.0.0` | `0.0.0.0` | `255.255.255.255` | Biên dưới: prefix 0 |
| 5 | `10.0.0.5 / 32` | `255.255.255.255` | `10.0.0.5` | `10.0.0.5` | Biên trên: một máy duy nhất |
| 6 | `300.1.1.1 / 24` | Lỗi nhập | | | Octet > 255 |
| 7 | `10.0.0.1 / 33` | Lỗi nhập | | | Prefix > 32 |
| 8 | *(ô octet để trống)* | Lỗi nhập | | | Không phân tích được số |

---

## Chạy lại nhanh

- Tự động (không cần mạng cho đa số ca): `TestSuite` — xem `README.md`.
- Thủ công trên GUI: mở `ThucHanh3`, chọn từng bài trong menu **Chức năng**, nhập theo bảng trên.


## Kiểm thử bằng DSH computer use (macOS, 19/12/2026)

App `ThucHanh3` thật (JDK 25), mở từng form bằng menu **Chức năng**, nhập liệu/bấm nút qua cây accessibility DSH CUA. Máy có Internet tại thời điểm chạy; IP tên miền thật có thể đổi.

| Bài | Nhập / thao tác | Kết quả quan sát |
|---|---|---|
| 3.2.1 | `127.0.0.1` → **Kiểm tra** | Hộp thoại `Đây là IPv4!` |
| 3.2.1 | `2001:db8::1` → **Kiểm tra** | `Đây là IPv6!` |
| 3.2.1 | `khong phai ip!!!` | `Địa chỉ IP của bạn nhập sai!!!` |
| 3.2.2 | `www.google.com` → **Tìm IP** | 16 dòng: 8 IPv4 `142.251.15x.119` + 8 IPv6 `2001:4860:482x:7700::` |
| 3.2.2 | `localhost` | `127.0.0.1`, `0:0:0:0:0:0:0:1` |
| 3.2.2 | `ten mien loi!` | `Địa chỉ của bạn nhập sai!!!` |
| 3.2.3 | `74.125.71.103` → **Tìm tên miền** | `wn-in-f103.1e100.net` |
| 3.2.3 | `127.0.0.1` | `localhost` |
| 3.2.3 | `999.999.999.999` | `Bạn nhập sai IP rồi!!!` |
| 3.2.4 | **Tìm IP** | `192.168.1.55` (khớp `ipconfig getifaddr en0`) |
| 3.2.5 | `127.0.0.1` | `Đây là địa chỉ Loopback.` |
| 3.2.5 | `224.0.0.1` | `Đây là địa chỉ Multicast.` |
| 3.2.5 | `192.168.1.55` (IP máy) | `Đây là địa chỉ Localhost` |
| 3.2.5 | `8.8.8.8` | `Không thấy gì đặc biệt!` |
| 3.2.5 | `abc!` | `Địa chỉ IP của bạn nhập sai!!!` |
| 3.2.6 | `hutech.edu.vn` / `www.hutech.edu.vn` | `Hai tên miền có cùng địa chỉ IP` |
| 3.2.6 | `https://www.hutech.edu.vn/` / `www.hutech.edu.vn` | `Hai tên miền có cùng địa chỉ IP` |
| 3.2.6 | `facebook.com` / `youtube.com` | `Hai tên miền không cùng địa chỉ IP` |
| 3.2.6 | `ten mien loi!` / `www.google.com` | `Địa chỉ của bạn nhập sai!!!` + `UnknownHostException` |
| Mở rộng | `192.168.1.10 / 25` → **Tính** | Mask `255.255.255.128`, Network `192.168.1.0`, Broadcast `192.168.1.127`, nhị phân đúng |
| Mở rộng | `/0` | Mask `0.0.0.0`, Network `0.0.0.0`, Broadcast `255.255.255.255` |
| Mở rộng | `/32` | Network = Broadcast = `192.168.1.10` |
| Mở rộng | prefix `33` hoặc octet `256` | Hộp thoại `IP hoặc prefix không hợp lệ (octet 0-255, prefix 0-32)!` |
