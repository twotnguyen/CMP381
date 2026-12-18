# Bài 6 — UDP Socket (ThucHanh6)

Cửa sổ chính `ThucHanh6` (menu **Hệ thống** / **Chức năng**) mở 6 bài thực hành dưới dạng `JInternalFrame`:

| Bài | Form | Lớp logic | Chức năng |
|---|---|---|---|
| 6.2.1 | `FrmUppercase` | `UdpServer`, `UdpClient` | Client gửi chuỗi UDP, server đa luồng trả chữ in hoa |
| 6.2.2 | `FrmCalculator` | `PhepTinh`, `UdpServer`, `UdpClient` | Client gửi 2 số + phép toán, server tính và trả kết quả (phép chia trả số thực như sách) |
| 6.2.3 | `FrmChat` | `ChatPeer` | Hai peer chat UDP vừa gửi vừa nhận trên một socket, luồng nhận riêng |
| 6.2.4 | `FrmMulticastChat` | `MulticastChat` | Chat nhóm multicast, nút Kết nối/Ngắt kết nối, join/leave nhóm |
| 6.3.1 | `FrmFileTransfer` | `UdpFileSender`, `UdpFileReceiver` | Truyền file kiểu FTP qua UDP: từng gói có ACK, gửi lại tối đa 3 lần; chịu được mất READY/DONE; ghi file tạm rồi move |
| 6.3.2 | `FrmMulticastOne` | `MulticastMotTin` | Gia nhập nhóm multicast, gửi một tin và nhận lại |

Mỗi form có cặp `.form` (NetBeans Design) + `.java`. Phần lớn thao tác mạng chạy trên luồng nền, UI cập nhật bằng `SwingUtilities.invokeLater()`; riêng thao tác gửi tin trong `FrmChat`/`FrmMulticastChat` hiện vẫn gọi DNS/send ngắn trên EDT (điểm cần cải thiện, chưa ảnh hưởng lab). Cổng mặc định: 1234 (chữ hoa), 1235 (máy tính), 1234/1235 (chat), 1234 (chat multicast), 1236 (file), 1237 (multicast một tin). Server UDP chạy độc lập: `java -cp build/classes thuchanh6.UdpServer 1234` hoặc `java -cp build/classes thuchanh6.UdpServer 1235 tinh`.

## Build, test, chạy (từ thư mục `ThucHanh6/`)

```bash
rm -rf build && mkdir -p build/classes build/test/classes
javac -encoding UTF-8 -d build/classes src/thuchanh6/*.java
javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh6.TestSuite
java -cp build/classes thuchanh6.ThucHanh6        # chạy GUI
```

Kỳ vọng: `=== KET QUA: 53 pass, 0 fail ===`, exit code 0. Trên Windows dùng `;` thay `:` trong `-cp`.

Test headless chỉ dùng `127.0.0.1` và các nhóm multicast `239.255.6.10/11`, cổng ephemeral, đóng mọi socket/thread trong `finally`, không cần DNS/Internet. Multicast test dùng **interface mặc định** của hệ điều hành (không ép loopback — lý do ở mục dưới). Giao thức truyền file 6.3.1: `START size ten` → `READY`, `DATA seq len` + byte → `ACK seq`, `END` → `DONE`; tên file bị từ chối nếu rỗng, `.`, `..`, chứa `/`, `\`, `:` để không ghi ra ngoài thư mục đích.

## Đối chiếu giáo trình và sai khác với code mẫu trong sách

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 6.2.1 | Client gửi chuỗi, server in hoa, multithread | `UdpServer` (mỗi gói một luồng), `UdpClient`, `FrmUppercase` |
| 6.2.2 | Gửi 2 số nguyên + phép toán, server tính, multithread | `PhepTinh`, `UdpServer.XuLy`, `FrmCalculator` |
| 6.2.3 | Hai máy chat UDP, luồng lắng nghe riêng | `ChatPeer`, `FrmChat` |
| 6.2.4 | Chat multicast, Kết nối/Ngắt kết nối, join/leave nhóm | `MulticastChat`, `FrmMulticastChat` |
| 6.3.1 | FTP qua UDP: gửi file dạng datagram, nhận và ghi ra đĩa | `UdpFileSender`, `UdpFileReceiver`, `FrmFileTransfer` |
| 6.3.2 | Gia nhập multicast, gửi một tin và nhận các tin gửi tới | `MulticastMotTin`, `FrmMulticastOne` |

Sai khác có chủ ý so với code mẫu trong sách:

- `MulticastSocket.joinGroup(group)` một tham số đã bị lỗi thời và không chọn được interface trên máy nhiều card mạng; bản này dùng dạng `joinGroup(SocketAddress, NetworkInterface)` (truyền `null` để hệ điều hành chọn interface mặc định) và `setTimeToLive(1)` để tin chỉ đi trong LAN.
- Form multicast không tắt hẳn việc cập nhật UI trên luồng nhận mà luôn đẩy hiển thị về EDT bằng `invokeLater`, tránh sửa Swing từ luồng khác; kết nối/ngắt kết nối chạy ở luồng nền.
- Mục 6.3 không có sẵn code mẫu; giao thức truyền file stop-and-wait có độ dài/ACK tường minh (không dùng UDP trần không tin cậy). Bản này xử lý thêm mất gói: receiver trả lời lại `READY` khi nhận lại `START`; sender gửi lại `END` sau timeout ngắn, receiver nhận đủ byte + ghi file xong thì coi như hoàn tất dù `END/DONE` bị mất; file được ghi vào file tạm rồi `move` thay thế nên lỗi giữa chừng không cắt file cũ và được dọn sạch.
- `PhepTinh` phép chia trả `float` giống code mẫu trong sách (`7 / 2` → `3.5`), không chia nguyên.
- Các helper UDP kiểm tra host rỗng và cổng ngoài 1..65535, ném `IOException` để form báo lỗi thay vì làm chết luồng nền (port 70000 không còn crash form).
- **Lưu ý macOS**: ép interface loopback `lo0` cho multicast thì gói gửi đi không được giao lại cho các socket cùng join trên `lo0` (đã kiểm chứng bằng probe: timeout), nên test dùng interface mặc định (`en0`) và chạy ổn định. Form chạy thật dùng mặc định như sách.
- Trên máy nhiều card mạng / Wi-Fi + Ethernet, chat multicast chỉ hoạt động giữa các máy dùng chung một subnet với interface mặc định; đây là giới hạn TTL=1 của multicast LAN, không phải lỗi chương trình.

## Kiểm thử đã làm

- Headless `TestSuite`: 53 pass, 0 fail (macOS JDK 25), gồm logic UDP/chat/multicast/file + khởi tạo 6 form; bổ sung test mất `READY`, mất `DONE` qua relay UDP, lỗi giữa chừng giữ nguyên file cũ & xóa file tạm, cổng 70000/host rỗng báo lỗi.
- GUI E2E driver tạm (không commit, trước tinh chỉnh): 32 pass — mở 6 form qua menu, gọi UDP thật tới server ephemeral, chat hai chiều, multicast hai chiều, truyền file 7000 byte cả hai chiều qua form và receiver ngoài, kiểm tra byte trên đĩa. Driver không nằm trong repo nên không tái lập được từ repo.
- Render PNG 6 form (trước tinh chỉnh) và đã xem bố cục.
- DSH CUA (macOS, 19/12/2026) trên app thật (menu + accessibility + bàn phím):
  - 6.2.1: gửi `Xin chào UDP` → `XIN CHÀO UDP`; cổng `abc` → `Lỗi: cổng không hợp lệ`.
  - 6.2.2: 7+6→13; chọn `*` 7×6→42; chọn `/` 7÷2→3.5; 5÷0→`Lỗi: chia cho 0`.
  - 6.2.3: hai app (A nghe 1234 remote 1235; B nghe 1235 remote 1234) kết nối; A gửi `chao Binh` → B nhận; B trả `chao An` → A nhận; B Ngắt kết nối → `Đã ngắt kết nối`.
  - 6.2.4: hai app cùng nhóm 239.0.0.36:1234 (An/Binh); A gửi `xin chao nhom` → cả A và B đều thấy `An: xin chao nhom`; B ngắt → `Đã ngắt kết nối`.
  - 6.3.1: receiver form ghi vào `recv2`, sender gửi `tep-gui.txt` 8000 byte → `Đã gửi 8000 byte` / `Đã nhận tep-gui.txt (8000 byte)`; sha256 hai file khớp.
  - 6.3.2: gửi `tin e2e CUA` nhóm 239.0.0.36:1237 → nhận lại đúng `tin e2e CUA`; nhóm 127.0.0.1 → `Lỗi: Địa chỉ không phải multicast: 127.0.0.1`.
  Chi tiết bảng ở `TEST_CASES.md`.
- Thử bằng Orca CUA (trước đây): server UDP cổng 1235, nhập 7 và 6, bấm Tính → `13` — lịch sử, không thay cho lần chạy DSH CUA ở trên.

Chưa kiểm chứng: chat multicast giữa hai máy LAN thật (chỉ thử trên một máy với interface mặc định), build Ant, chạy trên Ubuntu/Windows, và chưa thử UI với cổng 70000 (mới test helper/headless).
