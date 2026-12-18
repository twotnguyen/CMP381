# Bộ test case — Bài 6 (UDP Socket)

Các kết quả dưới đây là kết quả thật đã chạy trên macOS (Temurin JDK 25.0.5.1, ngày 18/12/2026):

- **Headless** `test/TestSuite.java`: 53 pass, 0 fail (logic UDP/multicast/file trên `127.0.0.1` và nhóm `239.255.6.x` + khởi tạo 6 form; chạy lại 19/12/2026 sau tinh chỉnh).
- **GUI E2E**: driver tạm ngoài repo (không commit) mở 6 form qua menu chính của `ThucHanh6`, bấm nút thật bằng `doClick()`, dựng server/peer ephemeral và kiểm tra file trên đĩa: 32 pass, 0 fail.
- **Render PNG** 6 form đã xem bằng mắt: nhãn/nút thẳng hàng, không bị cắt chữ.
- **Orca CUA** trên cửa sổ app thật: xem mục cuối file này.

## Bài 6.2.1 — UDP chữ hoa đa luồng (`FrmUppercase` + `UdpServer`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Gửi `xin chao` tới server ephemeral bằng nút **Truyền chuỗi** | Ô kết quả `XIN CHAO` | Pass (TestSuite + E2E) |
| 2 | Chuỗi tiếng Việt có dấu | In hoa đúng (`Locale.ROOT`) | Pass (TestSuite) |
| 3 | 8 client gửi đồng thời | Server mỗi gói một luồng trả đủ 8 kết quả đúng | Pass (TestSuite) |
| 4 | Cổng nhập `abc` | Báo `Lỗi: cổng không hợp lệ` | Pass (E2E) |
| 5 | Không có server | Client timeout sau 3 giây, báo lỗi | Pass (TestSuite) |

## Bài 6.2.2 — UDP máy tính (`FrmCalculator` + `PhepTinh`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | `5+3`, `10-4`, `6*7`, `7/2` | `8`, `6`, `42`, `3.5` (chia số thực như sách) | Pass (TestSuite) |
| 2 | `5 / 0` | `Lỗi: chia cho 0` | Pass (TestSuite + E2E) |
| 3 | Phép toán sai `^`, số `abc`, thiếu toán hạng | Báo lỗi đúng loại | Pass (TestSuite) |
| 4 | Form: `7`, `*`, `6` → **Tính** | `42` | Pass (CUA) |
| 5 | Form: số `abc` / cổng `xyz` | Báo `số nguyên không hợp lệ` / `cổng không hợp lệ` | Pass (E2E) |
| 6 | 6 client tính đồng thời | Mọi kết quả đúng | Pass (TestSuite) |

## Bài 6.2.3 — Chat UDP (`FrmChat` + `ChatPeer`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Hai peer, A gửi B nhận, B trả lời A nhận (kể cả Unicode) | Đúng nội dung, A không nhận lại tin của mình | Pass (TestSuite) |
| 2 | Form: bấm **Send** khi chưa kết nối | Báo `Chưa kết nối` | Pass (E2E) |
| 3 | Form A + B lắng nghe cổng 0, B gửi `chao An` | A thấy `Nhận: chao An`, B thấy `Gửi: chao An` | Pass (E2E) |
| 4 | A trả lời `chao Binh` | B nhận đúng | Pass (E2E) |
| 5 | B ngắt kết nối | Trạng thái `Đã ngắt kết nối`, socket đóng | Pass (TestSuite + E2E) |

## Bài 6.2.4 — Chat multicast (`FrmMulticastChat` + `MulticastChat`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Hai peer cùng nhóm multicast | B nhận `An: ...`, A cũng nhận tin của chính mình (loopback) | Pass (TestSuite) |
| 2 | Địa chỉ `127.0.0.1` | Từ chối `Địa chỉ không phải multicast` | Pass (TestSuite + E2E) |
| 3 | Form tham gia nhóm thật (interface mặc định) | Trạng thái `Đã tham gia nhóm`, gửi/nhận với peer ngoài đúng hai chiều | Pass (E2E) |
| 4 | Bấm **Ngắt kết nối** | Trạng thái `Đã ngắt kết nối`, dừng luồng nhận | Pass (TestSuite + E2E) |

## Bài 6.3.1 — Truyền file qua UDP (`FrmFileTransfer` + `UdpFileSender`/`UdpFileReceiver`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Nhận file 5000 byte ngẫu nhiên | File tạo đúng tên, nội dung giống hệt | Pass (TestSuite) |
| 2 | File rỗng; file 100000 byte nhiều gói | Đều nhận đúng | Pass (TestSuite) |
| 3 | File nguồn không tồn tại / receiver timeout | Báo lỗi rõ ràng | Pass (TestSuite) |
| 4 | Tên file `../xau.txt` gửi thẳng gói START | Receiver trả `LOI`, không ghi file ra ngoài | Pass (TestSuite) |
| 5 | Form **Gửi file** 7000 byte tới receiver ngoài | Báo `Đã gửi 7000 byte`, receiver ngoài nhận đúng byte | Pass (E2E) |
| 6 | Form **Nhận file** ở cổng ephemeral, sender ngoài gửi | Báo `Đã nhận tep-gui.txt (7000 byte)`, file đúng byte | Pass (E2E) |

## Bài 6.3.2 — Multicast một tin (`FrmMulticastOne` + `MulticastMotTin`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Gửi/nhận một tin qua nhóm multicast | Tự nhận lại đúng thông điệp (kể cả Unicode) | Pass (TestSuite) |
| 2 | Peer khác trong nhóm | Cũng nhận được thông điệp | Pass (TestSuite + E2E) |
| 3 | Form với nhóm `239.255.6.21` gửi `tin e2e` | Ô kết quả `tin e2e`, peer ngoài nhận đúng | Pass (E2E) |
| 4 | Nhóm `127.0.0.1` | Báo `Địa chỉ không phải multicast` | Pass (TestSuite + E2E) |

## Kiểm thử bằng Orca CUA trên cửa sổ thật

- App `ThucHanh6` chạy thật + `java -cp build/classes thuchanh6.UdpServer 1235 tinh` (UDP máy tính).
- Mở menu bằng phím sau khi click tiêu đề menu với `--restore-window` (cửa sổ Swing inactive không nhận phím nền) → mở form `Bài 6.2.2 - UDP máy tính`; cây AX thấy đủ ô nhập, combo, nút.
- Nhập ô Số thứ nhất `7` (click tọa độ `--restore-window` + `type-text`), ô Số thứ hai `6` (`type-text` bị bộ gõ tiếng Việt đổi thành `ị`/`du`; dùng CmdOrCtrl+A rồi `paste-text` thì ra đúng `6`).
- Bấm **Tính** → ô Kết quả hiện `13` (7+6, phép `+` mặc định) — server UDP thật đã trả lời qua cổng 1235.
- Bấm **Thoát** rồi nút đóng cửa sổ → app thoát sạch (exit 0); tắt các server UDP thử nghiệm sau đó.

Lưu ý: `set-value`/`type-text --element-index` đều báo text field Java không settable; cách đáng tin là `--restore-window` cho click tọa độ, CmdOrCtrl+A, rồi `paste-text`.

## Lưu ý khi chạy lại bằng tay

- Form UDP gửi/nhận đóng gói theo một gói tin (tối đa ~65KB) — dùng cho nội dung ngắn; file lớn dùng 6.3.1 (có phân mảnh + ACK).
- Chat multicast nhận cả tin của chính mình do loopback multicast bật mặc định — giống chương trình mẫu trong sách.
- Trên macOS/Windows, nếu firewall hỏi quyền cho `java` trên mạng riêng hãy cho phép để UDP vào/ra.


## Kiểm thử lại bằng DSH computer use (macOS, 19/12/2026, sau tinh chỉnh)

App `ThucHanh6` build lại từ working tree, server UDP/`UdpServer` chạy thật; nhập liệu/bấm nút qua accessibility DSH CUA.

| Bài | Thao tác CUA | Kết quả quan sát |
|---|---|---|
| 6.2.1 | Nhập `Xin chào UDP`, **Truyền chuỗi** (server UDP 1234) | `XIN CHÀO UDP` |
| 6.2.1 | Port `abc`, **Truyền chuỗi** | `Lỗi: cổng không hợp lệ` |
| 6.2.2 | 7 + 6 → **Tính** | `13` |
| 6.2.2 | Chọn `*`, 7 và 6 → **Tính** | `42` |
| 6.2.2 | Chọn `/`, 7 và 2 → **Tính** | `3.5` |
| 6.2.2 | Chọn `/`, 5 và 0 → **Tính** | `Lỗi: chia cho 0` |
| 6.2.3 | Hai app: A local 1234 remote 1235; B local 1235 remote 1234; bấm Kết nối | A: `Đã kết nối, nghe cổng 1234`; B: `Đã kết nối, nghe cổng 1235` |
| 6.2.3 | A gửi `chao Binh`; B gửi `chao An` | A chat `Gửi: chao Binh` + `Nhận: chao An`; B `Nhận: chao Binh` + `Gửi: chao An` |
| 6.2.3 | B bấm **Ngắt kết nối** | `Đã ngắt kết nối` |
| 6.2.4 | Hai app cùng group 239.0.0.36:1234, nick An/Binh, Kết nối | `Đã tham gia nhóm 239.0.0.36:1234` cả hai |
| 6.2.4 | A gửi `xin chao nhom` | A: `An: xin chao nhom`; B: `An: xin chao nhom` |
| 6.2.4 | B bấm **Ngắt kết nối** | `Đã ngắt kết nối` |
| 6.3.1 | Receiver form: thư mục `recv2`, **Nhận file**; sender form: `tep-gui.txt`, **Gửi file** | `Đang chờ file ở cổng 1236` → `Đã gửi 8000 byte` / `Đã nhận tep-gui.txt (8000 byte)`; sha256 hai file `3c4d7b5e...593e9` khớp |
| 6.3.2 | Nhập `tin e2e CUA`, **Gửi và nhận** (239.0.0.36:1237) | Ô kết quả `tin e2e CUA` (tự nhận lại do loopback multicast) |
| 6.3.2 | Nhóm `127.0.0.1`, **Gửi và nhận** | `Lỗi: Địa chỉ không phải multicast: 127.0.0.1` |

Ghi chú: mất gói READY/DONE, file tạm và cổng 70000 được kiểm bằng headless TestSuite (relay UDP) chứ không mô phỏng được bằng CUA.
