# Bài 6.2.4 — Chương trình chat dùng Multicast (`Multicast_Chat`)

Project NetBeans Java with Ant (logo tách trà) khớp chính xác tên project, package và giao diện hình trang 92–96:

- `Multicast_Chat/` (`multicast_chat.Main`, `multicast_chat.frmChat implements Runnable`):
  - Cột trái: `Nhập địa chỉ Multicast` (`txtgroup` mặc định `239.0.0.36`), `Port` (`txtport` mặc định `1234`), `Nick` (`txtnick` mặc định `Tuấn`), nút **Kết nối** (`btnketnoi`, chuyển thành **Ngắt kết nối** khi đã vào nhóm), nút **Đóng** (`btndong`).
  - Cột phải: khung hiển thị hội thoại (`txtchat`), khung nhập nội dung có thanh cuộn (`txtnoidung`), nút **Send** (`btnsend`).

## Cách chạy và test trong Apache NetBeans

1. **File → Open Project...** → vào `ThucHanh6/Bai6_2_4/` → mở **`Multicast_Chat`**.
2. **Mở cửa sổ 1:** bấm **Run Project** (`F6`) hoặc chuột phải `frmChat.java` → **Run File** (`Shift+F6`). Giữ nhóm `239.0.0.36`, Port `1234`, Nick `Tuấn` → bấm **Kết nối**.
3. **Mở cửa sổ 2 (trên cùng máy hoặc trên máy khác cùng mạng LAN):** chạy `frmChat.java` lần nữa, giữ cùng nhóm `239.0.0.36`, Port `1234`, đổi **Nick** thành `Lan` → bấm **Kết nối**.
4. Gõ tin nhắn vào ô phía dưới rồi bấm **Send** — tất cả cửa sổ đang tham gia cùng địa chỉ Multicast và Port đều nhận được tin dạng `Tuấn: ...` / `Lan: ...`.
5. Thử nhập địa chỉ không phải Multicast (ví dụ `127.0.0.1`) rồi bấm **Kết nối** → chương trình hiện thông báo `"Địa chỉ nhập sai rồi!!"`.
6. Bấm **Ngắt kết nối** để rời nhóm (các ô `txtgroup`, `txtport`, `txtnick` được mở khóa lại) hoặc bấm **Đóng** để thoát sạch.

## Cách biên dịch, test và chạy bằng Terminal (macOS / Ubuntu)

Chạy từ thư mục `ThucHanh6/Bai6_2_4/`:

```bash
# Biên dịch và chạy kiểm thử tự động
rm -rf Multicast_Chat/build && mkdir -p Multicast_Chat/build/classes Multicast_Chat/build/test/classes
javac -encoding UTF-8 -d Multicast_Chat/build/classes Multicast_Chat/src/multicast_chat/*.java
javac -encoding UTF-8 -cp Multicast_Chat/build/classes -d Multicast_Chat/build/test/classes Multicast_Chat/test/multicast_chat/TestBai6_2_4.java
java -Djava.awt.headless=true -cp Multicast_Chat/build/test/classes:Multicast_Chat/build/classes multicast_chat.TestBai6_2_4

# Chạy giao diện (có thể mở nhiều cửa sổ cùng lúc)
java -cp Multicast_Chat/build/classes multicast_chat.Main
```

*(Sai khác sửa lỗi so với code mẫu sách: dùng `joinGroup(InetSocketAddress, null)` / `leaveGroup(InetSocketAddress, null)` chuẩn JDK 21, kiểm tra địa chỉ multicast & port hợp lệ trước khi đổi nút sang `"Ngắt kết nối"`, cập nhật `txtchat` an toàn trên EDT bằng `SwingUtilities.invokeLater`, và thoát luồng sạch khi ngắt kết nối.)*
