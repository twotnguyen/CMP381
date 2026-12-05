# ThucHanh6 — CMP381 Bài 6: UDP Socket

Project Java thuần (Swing + `java.net`, không dependency) hiện thực toàn bộ 6 bài thực hành 6.2.1–6.2.4 và 6.3.1–6.3.2: UDP client-server đa luồng, chat UDP, chat multicast, truyền file kiểu FTP qua UDP và gửi/nhận một thông điệp multicast. Chạy được trên Windows (máy nhà) và Ubuntu (phòng lab).

## 1. Cấu trúc

```
ThucHanh6/
├── src/thuchanh6/
│   ├── ThucHanh6.java         # menu 6 nút
│   ├── UdpServer.java         # 6.2.1/6.2.2: server UDP đa luồng + main chạy độc lập
│   ├── UdpClient.java         # 6.2.1/6.2.2: client gửi/nhận một gói
│   ├── PhepTinh.java          # 6.2.2: xử lý "so1 toanTu so2"
│   ├── ChatPeer.java          # 6.2.3: peer chat UDP, luồng nhận riêng
│   ├── MulticastChat.java     # 6.2.4: chat nhóm multicast, kết nối/ngắt kết nối
│   ├── UdpFileSender.java     # 6.3.1: gửi file theo gói có ACK
│   ├── UdpFileReceiver.java   # 6.3.1: nhận file, ghi ra đĩa
│   ├── MulticastMotTin.java   # 6.3.2: gửi và nhận một tin multicast
│   ├── FrmUppercase.java      # form 6.2.1
│   ├── FrmCalculator.java     # form 6.2.2
│   ├── FrmChat.java           # form 6.2.3
│   ├── FrmMulticastChat.java  # form 6.2.4
│   ├── FrmFileTransfer.java   # form 6.3.1
│   └── FrmMulticastOne.java   # form 6.3.2
├── test/TestSuite.java        # 41 test headless
├── .gitignore
└── README.md
```

## 2. Biên dịch và chạy demo

JDK ≥ 21, UTF-8. Từ thư mục `ThucHanh6/`.

Windows PowerShell:

```powershell
javac --release 21 -encoding UTF-8 -d build\classes (Get-ChildItem src\thuchanh6\*.java)
java -cp build\classes thuchanh6.ThucHanh6
```

Ubuntu:

```bash
javac --release 21 -encoding UTF-8 -d build/classes src/thuchanh6/*.java
java -cp build/classes thuchanh6.ThucHanh6
```

Menu có 6 nút, mỗi nút mở đúng form tương ứng. Có thể chạy riêng từng form, ví dụ `java -cp build/classes thuchanh6.FrmChat`.

### Chạy server 6.2.1/6.2.2 độc lập

```powershell
# Terminal 1: server chữ hoa, port 1234
java -cp build\classes thuchanh6.UdpServer 1234

# Terminal 2: server máy tính, port 1235
java -cp build\classes thuchanh6.UdpServer 1235 tinh
```

Mở form 6.2.1 nhập `127.0.0.1`, port `1234`, chuỗi bất kỳ rồi bấm **Truyen chuoi**. Form 6.2.2 mặc định port `1235`, chọn phép toán và bấm **Tinh**.

### Chat và multicast

- 6.2.3 (chat UDP): chạy 2 form trên 2 máy (hoặc 2 tiến trình). Máy A: port bạn `1234`, port nhận của mình `1235`; máy B ngược lại. Bấm **Ket noi** ở cả hai rồi **Send**.
- 6.2.4 (chat multicast): cả hai máy nhập cùng nhóm `239.0.0.36`, cùng port `1234`, nick khác nhau, bấm **Ket noi**. TTL = 1 nên chỉ trong LAN.
- 6.3.1 (file): bên nhận bấm **Nhan file** (port `1236`, thư mục lưu), bên gửi nhập host/port/đường dẫn file rồi bấm **Gui file**.
- 6.3.2: nhập nhóm/port/nội dung rồi bấm **Gui va nhan**; chương trình tự nhận lại thông điệp của mình qua multicast loopback.

Nếu Windows Firewall hỏi, cho phép `java` trên mạng riêng để UDP vào/ra hoạt động.

## 3. Test headless (41 checks)

```powershell
javac --release 21 -encoding UTF-8 -cp build\classes -d build\test\classes test\TestSuite.java
java -Djava.awt.headless=true -cp "build\test\classes;build\classes" thuchanh6.TestSuite
```

Ubuntu: dùng `:` thay `;` trong `-cp`. Kết quả mong đợi:

```
=== KET QUA: 41 pass, 0 fail ===
```

exit `0`. Đã đo trên Windows JDK 24: **41 pass / 0 fail** (khoảng 4 giây).

Test chỉ dùng `127.0.0.1`/`localhost` và các nhóm multicast literal `239.255.6.10`, `239.255.6.11`; không DNS ngoài, không Internet. Mọi `DatagramSocket`/`MulticastSocket` đóng trong `try/finally` hoặc `try-with-resources`, mọi thread được `join`/`close`, thư mục tạm bị xóa trong `finally`. Socket nhận dùng timeout 200 ms để vòng lặp nhận thoát được khi đóng; client/receiver dùng timeout ngắn (300–5000 ms) nên test không treo.

Phân bố: 6.2.1 = 6, 6.2.2 = 10, 6.2.3 = 6, 6.2.4 = 6, 6.3.1 = 9, 6.3.2 = 4.

## 4. Button-level GUI E2E (34 checks)

Áp dụng định nghĩa chung trong `../AGENTS.md`: mở form thật từ menu, set text field thật, tìm `JButton` theo nhãn và gọi `doClick()` trên EDT, rồi assert cả text hiển thị lẫn side effect thật (socket nhận được tin, file trên đĩa đúng byte). Driver chỉ dùng `Class.forName("thuchanh6.…")` + reflection để tạo form/server/peer và đọc/ghi field, không phụ thuộc lúc biên dịch vào các lớp của bài. Driver nằm **ngoài repo**, hiện giữ tại:

```
C:/Users/Admin/AppData/Local/Temp/opencode/bai6-e2e/Bai6E2E.java
C:/Users/Admin/AppData/Local/Temp/opencode/bai6-e2e/Bai6E2E.class
```

Không commit driver. Lệnh chạy lại (từ thư mục driver, sau khi đã build `ThucHanh6/build/classes`):

```powershell
javac -encoding UTF-8 -cp "D:\Documents\CODE\LTM\TH_BAI_TAP_BUOI\CMP381\ThucHanh6\build\classes" -d . Bai6E2E.java
java -cp ".;D:\Documents\CODE\LTM\TH_BAI_TAP_BUOI\CMP381\ThucHanh6\build\classes" Bai6E2E
```

Driver tự khởi động server UDP chữ hoa, server máy tính, peer chat UDP và peer multicast trước khi bấm nút; đóng tất cả trong `finally`.

| Nút / form | Input thật | Assert | Số check |
|---|---|---|---|
| Menu 6 nút | bấm lần lượt từng nút | Mở đúng `FrmUppercase`, `FrmCalculator`, `FrmChat`, `FrmMulticastChat`, `FrmFileTransfer`, `FrmMulticastOne` | 6 |
| `FrmUppercase` / `Truyen chuoi` | `127.0.0.1`, port server thật, `xin chao e2e`; rồi port `abc` | `XIN CHAO E2E`; `Loi: port khong hop le`; **Thoat** đóng form | 3 |
| `FrmCalculator` / `Tinh` | `7`, `*`, `6`; `5`, `/`, `0`; `abc`, `+`, `3` | `42`; `Loi: chia cho 0`; `Loi: so nguyen khong hop le`; **Thoat** | 4 |
| `FrmChat` / `Ket noi`, `Send`, `Ngat ket noi`, `Dong` | local port thật, remote port của peer ngoài; gửi `chao e2e`; peer ngoài trả `tra loi e2e`; local port `abc` | Trạng thái `Da ket noi`; peer ngoài nhận đúng tin; `txtChat` có `Nhan: tra loi e2e`; `Da ngat ket noi`; port sai báo lỗi; **Dong** đóng form | 6 |
| `FrmMulticastChat` / `Ket noi`, `Send`, `Ngat ket noi`, `Dong` | nhóm `239.255.6.20`, port thật, nick `An`; peer ngoài gửi/nhận; nhóm sai `127.0.0.1` | `Da tham gia`; form nhận `Ngoai: chao tu ngoai`; peer ngoài nhận `An: chao tu form`; `Da ngat ket noi`; `Dia chi khong phai multicast`; **Dong** | 6 |
| `FrmFileTransfer` / `Gui file`, `Nhan file` | file nguồn 7000 byte; receiver ngoài nhận; receiver của form nhận file 3000 byte | `Da gui 7000 byte`; file trên đĩa giống hệt; `Da nhan ... (3000 byte)`; file trong thư mục đích giống hệt; **Thoat** | 5 |
| `FrmMulticastOne` / `Gui va nhan` | nhóm `239.255.6.21`, port thật, `tin e2e`; rồi nhóm `127.0.0.1` | `tin e2e`; peer multicast ngoài nhận đúng; nhóm sai → `Loi:`; **Thoat** | 4 |

Kết quả đo trên Windows JDK 24:

```
=== GUI E2E: 34 pass, 0 fail ===
```

exit `0` (khoảng 7 giây). Bài chỉ xong khi cả 41 headless + 34 E2E pass trên máy hiện tại, rồi lặp lại trên Ubuntu lab.

## 5. Đối chiếu giáo trình

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 6.2.1 | Client gửi chuỗi, server in hoa, multithread phục vụ nhiều client | `UdpServer` (mỗi gói một thread), `UdpClient`, `FrmUppercase` |
| 6.2.2 | Client gửi hai số nguyên + phép toán, server tính và trả kết quả, multithread | `PhepTinh`, `UdpServer.XuLy`, `FrmCalculator` |
| 6.2.3 | Hai máy chat UDP, luồng lắng nghe riêng | `ChatPeer`, `FrmChat` |
| 6.2.4 | Chat multicast, nút Kết nối/Ngắt kết nối, join/leave group | `MulticastChat`, `FrmMulticastChat` |
| 6.3.1 | FTP qua UDP: gửi file dạng datagram, nhận và ghi ra đĩa | `UdpFileSender`, `UdpFileReceiver`, `FrmFileTransfer` |
| 6.3.2 | Gia nhập multicast, gửi một thông điệp và nhận thông điệp | `MulticastMotTin`, `FrmMulticastOne` |

## 6. Ghi chú

- Giao thức file 6.3.1: `START size ten` → `READY`, từng gói `DATA seq len` + byte → `ACK seq` (stop-and-wait, tối đa 3 lần gửi lại), kết thúc `END` → `DONE`. Kích thước gói 4096 byte. Tên file bị kiểm tra: từ chối rỗng, `.`, `..`, chứa `/`, `\`, `:` để không ghi ra ngoài thư mục đích.
- Multicast dùng TTL = 1 (chỉ LAN). Test headless ép `NetworkInterface` loopback để deterministic; form dùng giao diện mặc định của hệ điều hành. Chat multicast nhận cả tin của chính mình do multicast loopback bật mặc định — giống hành vi chương trình mẫu trong giáo trình.
- `toUpperCase(Locale.ROOT)` xử lý đúng tiếng Việt có dấu (`tiếng việt` → `TIẾNG VIỆT`).
- Form 6.3.1 nhận file ở luồng nền nên EDT không bị chặn; đóng form sẽ đóng socket nhận và join luồng. Timeout chờ file khi thao tác tay là 60 giây.
- Port mặc định: 6.2.1 = 1234, 6.2.2 = 1235, 6.2.3 = 1234/1235, 6.2.4 = 1234, 6.3.1 = 1236, 6.3.2 = 1237.
- Chưa chạy trên Ubuntu lab; cần lặp lại full matrix (41 headless + 34 E2E) trước buổi lab.
