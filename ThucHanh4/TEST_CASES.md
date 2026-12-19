# Bộ test case — Bài 4 (Xử lý luồng)

Kết quả thật trên macOS (Temurin JDK 25.0.5.1, ngày 19/12/2026, sau khi sửa 4.2.1 và 4.2.2 theo giáo trình):

- **Headless** `test/TestSuite.java`: `32 pass, 0 fail`, exit 0. Gồm 4 ca `Ball` 4.2.1, 3 ca spam **Start** 4.2.1, 7 ca `Balls` 4.2.2, 6 ca file 4.3.1/4.3.2, 7 ca đồng bộ 4.3.3 và 5 ca khởi tạo form.
- **Render PNG** `FrmSingleBall` và `FrmMultiBall` bằng `printAll` soi trực tiếp: ảnh 436×343; `canvas` 400×250 nền `rgb(240,240,240)`; nút **Start** rộng 400 ngay dưới; không còn control nào khác.
- **GUI driver tạm** (ngoài repo, không phải CUA) cho 4.2.2: mở `FrmMultiBall` trong cửa sổ thật trên macOS, bấm nút **Start** thật 3 lần cách nhau 700 ms; số luồng `Balls` còn sống lần lượt là 1, 2, 3. Ảnh `Robot` chụp vùng canvas tại thời điểm cả 3 luồng còn sống cho thấy banh đen 10×10 trên nền xám (chi tiết ở bảng 4.2.2). Sau khi sửa cách vẽ: spam 15 lần cách nhau 150 ms cho 15 banh nguyên hình tròn trong cả 3 ảnh chụp (mỗi banh 66 px đen thuần; một cụm 130 px là hai banh chồng nhau), và spam 40 lần cho 37 banh còn sống đều nguyên hình tròn tại ảnh chụp đầu — không còn banh bị cắt mất phần như cùng driver trước khi sửa. Ảnh tĩnh không đo được độ mượt theo thời gian.
- **GUI driver tạm** (ngoài repo, không phải CUA) cho spam 4.2.1 sau khi sửa: mở `FrmSingleBall` trong cửa sổ thật, bấm **Start** rồi gửi thêm 4 click `doClick()` qua `SwingUtilities.invokeLater(...)` trong lúc chạy; nút chỉ bật lại một lần ở ~6782 ms và đứng yên ở trạng thái bật, không có lượt xếp hàng chạy thêm (chi tiết ở bảng 4.2.1).
- **GUI thật** bằng DSH CUA trên app `ThucHanh4` build sạch: mở từ menu **Chức năng → 4.2.1 - SingleThread**. Cây accessibility chỉ có nhóm `Bài 4.2.1 - SingleThread: một banh` và nút `Start`. Các ảnh chụp được phân tích bằng Pillow: mỗi khung có đúng một vùng đen 20×20 px (viên banh 10×10 điểm ảnh ở tỉ lệ màn hình 2x), không có vệt kéo.

## Bài 4.2.1 — SingleThread một banh (`FrmSingleBall`, `Ball`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Mở form từ menu | Chỉ có canvas xám nền 240,240,240 và nút Start; không có Stop/Thoát/ô trạng thái | Pass (CUA + render PNG) |
| 2 | `draw()` trên canvas giả 300×200 | Tâm banh tại (5,5) màu đen, ngoài banh là nền 240 | Pass (TestSuite) |
| 3 | `move()` một bước | Tâm cũ (1,5) trở về nền, tâm mới (7,7) đen; `x=y=2`, `dx=dy=2` | Pass (TestSuite) |
| 4 | `move()` 1000 lần trên canvas giả 300×200 | Luôn trong biên; chạm đủ trái/phải/trên/dưới: x chạm 0 và 290, y chạm 0 và 190; `|dx|=|dy|=2` | Pass (TestSuite) |
| 5 | `bounce()` trên lớp con đếm lời gọi | Gọi `draw()` 1 lần, `move()` 1000 lần, tất cả trên đúng luồng gọi (không tạo luồng khác), thời gian >= 4,5 s do `Thread.sleep(5)` | Pass (TestSuite) |
| 6 | Bấm **Start** lần 1 trên app thật | Một banh đen xuất hiện từ góc trên trái, vẽ sạch không vệt; ảnh ở ~2,32 s / 2,51 s / 2,75 s / 2,99 s cho vị trí khác nhau trên quỹ đạo, mỗi khung đúng 1 banh (306 px đen) | Pass (CUA) |
| 7 | Spam **Start** liên tục trong lúc một lượt đang chạy: (a) headless, lớp con giữ lượt chạy bằng latch rồi `doClick()` 5 lần; (b) GUI thật, bấm **Start** rồi gửi 4 click `doClick()` qua `invokeLater` khi `bounce()` đang chiếm EDT | (a) Nút **Start** tắt trong lúc chạy, 5 click spam không thêm lượt nào (`soLuot` vẫn 1). (b) Nút chỉ bật lại một lần ở ~6782 ms và ở nguyên trạng thái bật thêm 1,5 s — các click đã xếp hàng trong EDT bị bỏ qua, không chạy thêm lượt nào. (Trước lần sửa này, CUA ghi nhận các click được xếp hàng chạy lần lượt từng lượt; hành vi đó nay đã gỡ.) | Pass (TestSuite + GUI driver) |
| 8 | Sau khi lượt hiện tại chạy xong, bấm **Start** lại (headless, cùng lớp con giữ lượt ở ca 7) | Nút đã bật lại trước đó; click này mới bắt đầu lượt tiếp theo (`soLuot` = 2) | Pass (TestSuite) |
| 9 | Nhận xét hành vi đúng mẫu | Trong lúc `bounce()` chạy, EDT bị chiếm nên giao diện đứng (trừ nút Start đã tắt); đây là SingleThread theo sách, không phải lỗi | Quan sát thực tế (CUA timeout accessibility khi đang chạy, trước lần sửa spam) |
| 10 | GUI thật trên build sau khi chuyển `Ball` sang double-buffer (`BufferedImage` + `drawImage` nguyên frame), bấm **Start** qua accessibility rồi chụp khung giữa lượt (~1,2 s và ~3,0 s sau khi bấm) | Mỗi khung đúng một banh đen nguyên vẹn ở vị trí khác nhau trên quỹ đạo, không vệt ma/bóng thứ hai; lượt xong nút **Start** bật lại | Pass (CUA 19/12/2026) |

## Bài 4.2.2 — MultiThread nhiều banh (`FrmMultiBall`, `Balls extends Thread`)

`Balls` và `FrmMultiBall` đã làm lại theo mẫu sách (trang 46–49): `Balls(JPanel p)` giữ `box`, `XSIZE`/`YSIZE` = 10, `x = y = 0`, `dx = dy = 2`; form chỉ có `canvas` và nút **Start**; handler tạo `new Balls(canvas)` rồi gọi `start()`. Lớp `BallChay` và toàn bộ control tự chế trước đây (ô số banh, **Stop**, **Thoát**, ô trạng thái) đã xoá. Cách vẽ khác mẫu ở điểm then chốt: mẫu để mỗi luồng tự vẽ/xoá bằng `getGraphics()` (dòng `fillOval(x, y, dx, XSIZE)` còn dùng nhầm `dx`, XOR `Color.GREEN` để lại vệt trên nền 240); khi spam nhiều banh, bước xoá hình cũ của banh này tô màu nền cắt mất một phần banh khác đang chồng ở đó (vệt vuông) và mỗi luồng lại đẩy vùng vẽ lên màn hình gây giật. Bản này giữ mô hình/vòng lặp của mẫu nhưng các luồng chỉ cập nhật vị trí rồi `repaint()` theo vùng, còn `CanvasBalls.paintComponent()` vẽ lại nền và mọi banh trong cùng một frame trên EDT; luồng chạy xong tự gỡ khỏi canvas. Lý do và đối chiếu ghi rõ trong `README.md`.

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Mở form từ menu / render PNG | Chỉ có canvas xám nền 240,240,240 (400×250) và nút **Start** rộng 400 ngay dưới; không có ô số banh, **Stop**/Thoát/ô trạng thái | Pass (render PNG + driver) |
| 2 | `draw()` rồi vẽ `CanvasBalls` 300×200 ra ảnh bằng chính `paintComponent()` | Tâm banh tại (5,5) màu đen, ngoài banh là nền 240 | Pass (TestSuite) |
| 3 | `move()` một bước rồi vẽ lại canvas ra ảnh | Tâm cũ (1,5) trở về nền, tâm mới (7,7) đen; `x=y=2`, `dx=dy=2` | Pass (TestSuite) |
| 4 | Hai banh đặt chồng lên nhau tại (10,10) trên `CanvasBalls`, cho một banh `move()` 10 lần ra xa rồi vẽ lại canvas ra ảnh | Tâm banh đứng yên (15,15) vẫn đen nguyên vẹn (không bị bước xoá hình cũ của banh kia cắt mất), tâm banh đã đi (35,35) cũng đen | Pass (TestSuite) |
| 5 | `move()` 1000 lần trên `CanvasBalls` 300×200 | Luôn trong biên; chạm đủ trái/phải/trên/dưới: x chạm 0 và 290, y chạm 0 và 190; `|dx|=|dy|=2` | Pass (TestSuite) |
| 6 | `start()` trên lớp con đếm lời gọi (canvas là `CanvasBalls`) | `run()` gọi `draw()` 1 lần, `move()` 5000 lần, tất cả trên chính đối tượng luồng `Balls` (không phải luồng gọi), thời gian >= 4,5 s do `sleep(1)`; trước khi chạy canvas có 1 banh, chạy xong tự gỡ còn 0 | Pass (TestSuite) |
| 7 | Tạo và `start()` 3 đối tượng `Balls` (đúng kiểu handler, bấm Start 3 lần) | Cả 3 luồng kết thúc sau 5000 `move()`; mỗi `Balls` chạy trên một luồng khác nhau, không dùng luồng gọi | Pass (TestSuite) |
| 8 | Bấm **Start** 3 lần cách nhau 700 ms trên cửa sổ thật (driver tạm) | Số luồng `Balls` còn sống tăng 1 → 2 → 3 và còn 3 tại thời điểm chụp; không có nút dừng như sách, mỗi luồng tự kết thúc sau 5000 bước | Pass (GUI driver) |
| 9 | Spam **Start** 15 lần cách nhau 150 ms trên cửa sổ thật, chụp canvas bằng `Robot` 3 lần (driver tạm) | Cả 3 ảnh đều có đủ 15 luồng còn sống và 15 banh vẽ nguyên hình tròn: mỗi banh đúng 66 px đen thuần (lõi của banh 10×10), trừ một cụm 130 px là hai banh chồng lên nhau hợp thành một hình chung. Không còn banh bị cắt còn mảnh lõm 3–9 px như cùng driver này trước khi sửa cách vẽ (ảnh chụp trước khi sửa thấy rõ banh bị cắt ở chỗ chồng nhau và ở mép) | Pass (GUI driver + phân tích Pillow; chưa chạy lại bằng CUA accessibility) |
| 10 | Spam **Start** 40 lần cách nhau 150 ms trên cửa sổ thật, chụp canvas bằng `Robot` (driver tạm) | Tại ảnh chụp đầu, còn 37 luồng sống (3 luồng đầu đã chạy xong 5000 bước trong lúc gửi click và tự gỡ khỏi canvas); cả 37 banh đều nguyên hình tròn, không vệt vuông/cắt mất phần. Ảnh tĩnh không đo độ mượt theo thời gian/ping EDT | Pass (GUI driver + quan sát ảnh; chưa chạy lại bằng CUA accessibility) |

## Bài 4.3.1 — FileTWrite (`FrmFileTWrite`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Bấm **Ghi 3 file** | Trạng thái "Đã ghi 3 file" | Pass (E2E trước đó) |
| 2 | Kiểm tra `so1.txt`, `so2.txt`, `so3.txt` | Mỗi file đúng 10 dòng, mỗi dòng số nguyên 0–999 | Pass (TestSuite) |
| 3 | 3 luồng writer ghi 3 file | Cả 3 luồng kết thúc, mỗi file 10 dòng hợp lệ | Pass (TestSuite) |

## Bài 4.3.2 — FileTReader (`FrmFileTReader`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Bấm **Đọc 3 file** sau 4.3.1 | Trạng thái "Đọc được 30 dòng"; text area hiển thị nội dung `so1.txt`..`so3.txt` | Pass (CUA trước đó) |
| 2 | Reader đọc 1 file và 3 file | Nội dung đọc bằng đúng file; cả 3 luồng reader kết thúc | Pass (TestSuite) |
| 3 | Đọc file không tồn tại | Danh sách rỗng và `loi()` khác null | Pass (TestSuite) |

## Bài 4.3.3 — Đồng bộ hóa (`FrmDongBo` + `FileSync`)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | Bấm **Chạy đồng bộ** | 60 dòng `w0-*`..`w2-*`, mỗi writer 20 dòng, không dòng vỡ; trạng thái báo tổng số dòng reader thực đọc (có thể >60 do đọc lặp snapshot) | Pass (CUA trước đó) |
| 2 | 3 writer × 20 dòng | Đúng 60 dòng duy nhất, đủ `w[0-2]-[0-19]` | Pass (TestSuite) |
| 3 | Đọc file không tồn tại qua `FileSync` | Danh sách rỗng | Pass (TestSuite) |
| 4 | 3 writer + 1 reader song song, thêm instance `FileSync` khác | Không dòng lỗi định dạng; file cuối đủ 60 dòng duy nhất | Pass (TestSuite) |

## Bài mở rộng 1 — Tên/địa chỉ xen kẽ (`MoRong1`, console)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | `new MoRong1({An,Binh},{Hue,Da Lat},out,0).chay()`, lặp 3 lần | Output đúng thứ tự `Họ và tên: An`, `Địa Chỉ: Hue`, `Họ và tên: Binh`, `Địa Chỉ: Da Lat` cả 3 lần (2 luồng luân phiên 1-2-1-2) | Pass (TestSuite) |
| 2 | Dữ liệu mặc định với nhịp nghỉ 0 | 10 dòng khớp ảnh `Mo-rong/mo-rong-1.jpg`: 5 tên xen 5 địa chỉ đúng thứ tự | Pass (TestSuite) |
| 3 | Chạy `main` thật: `java -cp build/classes thuchanh4.MoRong1` | In 10 dòng như ảnh mẫu, nhịp 1000 ms cho mỗi lần in của một luồng, toàn trình ~5 giây | Pass (chạy tay 19/12/2026, đo `real 0m5.056s`) |

## Bài mở rộng 2 — Số nguyên tố / chia hết cho 4 (`MoRong2`, console)

| # | Thao tác | Kỳ vọng | Đã chạy |
|---|---|---|---|
| 1 | `laSoNguyenTo` với 1, 2, 4, 91, 97 | 1 sai, 2 đúng, 4 sai, 91 sai (7×13), 97 đúng | Pass (TestSuite) |
| 2 | Dãy cố định `{13,16,14,2,1,4,100}` qua `Random` giả lập, lặp 5 lần với nhịp 1 ms | Output y hệt cả 5 lần: mỗi số chỉ đi qua đúng luồng 2 (`13`, `2`) hoặc luồng 3 (`16→256`, `14` không chia hết, `1` không chia hết, `4→16`, `100→10000`); không xuất hiện `1-2-3` hay `1-3-2` | Pass (TestSuite) |
| 3 | Chạy `main` thật: `java -cp build/classes thuchanh4.MoRong2` | 20 số random 1–100, mỗi số đúng một dòng luồng 2 hoặc luồng 3 theo sau dòng `Luồng 1`, toàn trình ~2 giây như ảnh mẫu | Pass (chạy tay 19/12/2026, đo `real 0m2.142s`; mẫu ra gồm `31`/`53`/`43` nguyên tố, `32→1024`, `80→6400`, `24→576`, `4→16` chia hết cho 4) |

## Lưu ý khi chạy lại bằng tay

- 4.2.1 chạy `bounce()` đồng bộ trên EDT: giao diện đứng trong suốt một lượt (~1000 bước × 5 ms cộng thời gian vẽ; đo trên máy này ~6,8 s/lượt, đúng SingleThread). Bấm Start thêm khi đang chạy bị bỏ qua (nút tắt, click spam không xếp hàng thành lượt mới); chỉ khi lượt hiện tại xong và bấm lại thì mới chạy lượt tiếp, mỗi lượt mới xoá canvas nên mỗi thời điểm chỉ một banh, sau khi xong banh đứng yên ở điểm cuối. Muốn chạy song song phải sang 4.2.2.
- Đóng form 4.2.1 khi không chạy (nút đóng của internal frame). 4.2.2 không có nút dừng như sách: mỗi luồng `Balls` chạy 5000 bước (`sleep(1)`/bước) rồi tự kết thúc và tự gỡ khỏi canvas (banh biến mất ở vị trí cuối, không để lại banh đứng yên như cách vẽ trực tiếp của mẫu); tốc độ `dx = dy = 2` giữ nguyên như sách nên banh phóng rất nhanh qua canvas. Đóng form 4.2.2 lúc banh đang chạy thì các luồng vẫn chạy nốt vòng lặp của mình nhưng chỉ cập nhật vị trí và gọi `repaint()` lên canvas đã đóng (không vẽ trực tiếp nữa) nên không in lỗi ra console.
- Form ghi/đọc làm việc với file trong **thư mục hiện hành** của lệnh `java`: chạy 4.3.1 trước 4.3.2. `FileTWrite` ghi đè file mỗi lần chạy; `FrmDongBo` xoá `dongbo.txt` cũ trước khi chạy.
- Chưa làm lần này: chạy lại 4.2.1/4.2.2 bằng DSH CUA theo accessibility sau các lần sửa gần nhất (đã chạy GUI driver tạm với cửa sổ thật + `Robot`/`doClick` ở trên; riêng ca spam 4.2.1 chưa bấm lượt thứ hai trên GUI thật sau khi nút bật lại — ca đó được kiểm bằng TestSuite), đo độ mượt của 4.2.2 theo thời gian bằng video/ping EDT, mở `.form` trong NetBeans Design sau khi sửa XML bằng tay (riêng `FrmMultiBall.form` nay dùng component tuỳ biến `CanvasBalls` cho `canvas`), build bằng Ant, chạy trên Ubuntu/Windows.
