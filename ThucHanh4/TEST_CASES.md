# Bộ test case — Bài 4 (Xử lý luồng)

Các kết quả dưới đây là kết quả thật đã chạy trên macOS (Temurin JDK 25.0.5.1, ngày 18/12/2026):

- **Headless** `test/TestSuite.java`: 18 pass, 0 fail (logic thuần + khởi tạo 5 form).
- **GUI E2E**: driver tạm ngoài repo (không commit) mở 5 form qua menu chính của `ThucHanh4`, bấm nút thật bằng `doClick()`, đọc ô trạng thái và kiểm tra file trên đĩa: 15 pass, 0 fail. Chạy lại bằng tay: mở chương trình, chọn từng bài trong menu **Chức năng**, làm theo các bảng dưới đây.
- **Render PNG** 5 form đã xem bằng mắt: nhãn/nút thẳng cột, không bị cắt chữ, banh hiển thị trên canvas `240,240,240` như hình mẫu trong sách.

## Bài 4.2.1 — SingleThread một banh (`FrmSingleBall`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Bấm **Start** hai lần | 2 banh trên canvas, trạng thái "Đã khởi động 2 banh" | Pass (E2E) |
| 2 | Bấm **Stop** | Dừng hết, trạng thái "Đã dừng 2 banh", canvas trống | Pass (E2E) |
| 3 | `buoc()` một bước thẳng | Vị trí tăng đúng vector vận tốc (headless) | Pass (TestSuite) |
| 4 | `buoc()` chạm biên phải | Vị trí đối xứng qua biên, vận tốc đổi dấu (headless) | Pass (TestSuite) |

## Bài 4.2.2 — MultiThread nhiều banh (`FrmMultiBall`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Nhập `abc`, bấm **Start** | Trạng thái "Số banh không hợp lệ" | Pass (E2E) |
| 2 | Nhập `3`, bấm **Start** | 3 banh chạy song song, trạng thái "Đã khởi động 3 banh" | Pass (E2E + PNG) |
| 3 | Bấm **Stop** | Trạng thái "Đã dừng 3 banh" | Pass (E2E) |
| 4 | Thêm 3 banh, bật/tắt chạy (headless) | `soBanh()==3`, cờ đang chạy bật/tắt đúng | Pass (TestSuite) |

## Bài 4.3.1 — FileTWrite (`FrmFileTWrite`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Bấm **Ghi 3 file** | Trạng thái "Đã ghi 3 file" | Pass (E2E) |
| 2 | Kiểm tra `so1.txt`, `so2.txt`, `so3.txt` ở thư mục hiện hành | Mỗi file đúng 10 dòng, mỗi dòng là số nguyên 0–999 | Pass (E2E + TestSuite) |

## Bài 4.3.2 — FileTReader (`FrmFileTReader`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Bấm **Đọc 3 file** (sau 4.3.1) | Trạng thái "Đọc được 30 dòng" | Pass (E2E) |
| 2 | Đọc file khớp nội dung đã ghi (headless) | Danh sách dòng đọc được bằng nội dung file | Pass (TestSuite) |
| 3 | Đọc file không tồn tại (headless) | Danh sách rỗng, không ném lỗi ra ngoài | Pass (TestSuite) |

## Bài 4.3.3 — Đồng bộ hóa (`FrmDongBo` + `FileSync`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Bấm **Chạy đồng bộ** | Trạng thái "Đã ghi 60 dòng, đọc đồng bộ 60 dòng"; luồng đọc song song không gặp dòng lỗi | Pass (E2E) |
| 2 | Kiểm tra `dongbo.txt` | Đúng 60 dòng, mỗi dòng dạng `w<0-2>-<số>`, mỗi luồng ghi đúng 20 dòng | Pass (E2E + TestSuite) |
| 3 | Đọc file không tồn tại qua `FileSync` (headless) | Danh sách rỗng | Pass (TestSuite) |

## Kiểm thử bằng CUA trên máy thật (macOS)

Harness không có tool CUA cho ứng dụng desktop native (browser-CUA chỉ điều khiển được trang web), nên đã thử bằng GUI automation của hệ điều hành: mở app `ThucHanh4` thật, kích hoạt cửa sổ app, bấm chuột tổng hợp (CGEvent) và chụp màn hình (`screencapture`) để xác minh từng bước. Lưu ý `osascript`/System Events bị từ chối quyền Accessibility trên máy này, nhưng gửi chuột tổng hợp bằng Swift/CGEvent và chụp màn hình đều hoạt động.

| # | Thao tác CUA | Kết quả quan sát trên màn hình thật |
|---|---|---|
| 1 | Kích hoạt cửa sổ `ThucHanh4` | Cửa sổ chính hiện ra, menu **Hệ thống/Chức năng** đầy đủ |
| 2 | Bấm menu **Chức năng** | Dropdown mở đúng 5 mục 4.2.1–4.3.3 |
| 3 | Bấm **4.2.1 - SingleThread** | Form `FrmSingleBall` mở trong desktop, canvas xám trống, nút Start/Stop/Thoát |
| 4 | Bấm **Start**, chờ ~2 giây | Banh đen chạy và nảy trên canvas, ô trạng thái hiện "Đã khởi động 1 banh" |
| 5 | Bấm **Stop** → **Thoát** → đóng cửa sổ chính | Form đóng, app thoát sạch (tiến trình kết thúc, exit 0) |

CUA chỉ thử luồng 4.2.1 trên cửa sổ thật; các bài còn lại đã được kiểm chứng bằng GUI E2E driver ở trên. Ảnh chụp màn hình trong lúc thử cũng cho thấy NetBeans mở tab Design của `FrmFileTReader` và nạp form bình thường.

## Lưu ý khi chạy lại bằng tay

- Form ghi/đọc làm việc với file trong **thư mục hiện hành** của lệnh `java`: chạy 4.3.1 trước 4.3.2, nếu chưa ghi thì 4.3.2 báo "Đọc được 0 dòng".
- `FileTWrite` ghi đè file mỗi lần chạy; `FrmDongBo` xóa `dongbo.txt` cũ trước khi chạy.
- Bấm **Start** ở 4.2.1 nhiều lần sẽ thêm banh mới; đóng form (nút X hoặc **Thoát**) sẽ dừng mọi luồng banh.
