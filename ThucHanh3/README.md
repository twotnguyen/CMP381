# ThucHanh3 — CMP381 Bài 3: InetAddress

Project Java thuần (Swing + `java.net.InetAddress`, không dependency) hiện thực toàn bộ 6 bài thực hành 3.2.1–3.2.6. Chạy được trên Windows (máy nhà) và Ubuntu (phòng lab).

## 1. Cấu trúc

```
ThucHanh3/
├── src/thuchanh3/
│   ├── ThucHanh3.java        # menu 6 nút
│   ├── InetAddressHelper.java# logic thuần, test headless được
│   ├── FrmKiemTraIP.java     # 3.2.1 IPv4/IPv6
│   ├── FrmTimIP.java         # 3.2.2 tất cả IP của tên miền
│   ├── FrmTimTenMien.java    # 3.2.3 IP → tên miền
│   ├── FrmIPMayCucBo.java    # 3.2.4 IP máy cục bộ
│   ├── FrmDacDiemIP.java     # 3.2.5 loopback/multicast/site-local
│   └── FrmSoSanh.java        # 3.2.6 so sánh 2 tên miền
├── test/TestSuite.java       # 14 test headless
└── README.md
```

## 2. Biên dịch và chạy demo

JDK ≥ 21, UTF-8. Từ thư mục `ThucHanh3/`.

Windows PowerShell:

```powershell
javac --release 21 -encoding UTF-8 -d build\classes (Get-ChildItem src\thuchanh3\*.java)
java -cp build\classes thuchanh3.ThucHanh3
```

Ubuntu:

```bash
javac --release 21 -encoding UTF-8 -d build/classes src/thuchanh3/*.java
java -cp build/classes thuchanh3.ThucHanh3
```

Menu có 6 nút, mỗi nút mở đúng form tương ứng. Có thể chạy riêng từng form, ví dụ `java -cp build/classes thuchanh3.FrmKiemTraIP`.

## 3. Test headless (14 checks)

```powershell
javac --release 21 -encoding UTF-8 -cp build\classes -d build\test\classes test\TestSuite.java
java -Djava.awt.headless=true -cp "build\test\classes;build\classes" thuchanh3.TestSuite
```

Ubuntu: dùng `:` thay `;` trong `-cp`. Kết quả mong đợi: `=== KET QUA: 14 pass, 0 fail ===`, exit `0`.

Test chỉ dùng địa chỉ literal/local (`127.0.0.1`, `::1`, `192.168.1.1`, `224.0.0.1`, `localhost`), không phụ thuộc DNS ngoài.

## 4. Button-level GUI E2E (20 checks)

Áp dụng định nghĩa chung trong `../AGENTS.md`: set field thật, `doClick()` từng nút trên EDT, assert kết quả hiển thị. Driver Java tạm ngoài repo, xóa sau khi chạy; không commit. Network lab không có file/DB để kiểm tra, nên side effect ở đây là kết quả phân giải địa chỉ hiển thị.

| Nút / form | Input thật | Assert |
|---|---|---|
| Menu 6 nút | — | Mở đúng `FrmKiemTraIP`, `FrmTimIP`, `FrmTimTenMien`, `FrmIPMayCucBo`, `FrmDacDiemIP`, `FrmSoSanh` |
| `FrmKiemTraIP` / `Kiem tra` | `127.0.0.1`, `::1`, tên sai | `IPv4`, `IPv6`, `Khong tim thay` |
| `FrmTimIP` / `Tim IP` | `localhost`, tên sai | có `127.0.0.1` hoặc `::1`; sai → `Khong tim thay` |
| `FrmTimTenMien` / `Tim ten mien` | `127.0.0.1`, tên sai | có tên miền (`localhost`); sai → `Khong tim thay` |
| `FrmIPMayCucBo` / `Tim IP` | — | IP không rỗng, có `.` hoặc `:` |
| `FrmDacDiemIP` / `Kiem tra` | `127.0.0.1`, `224.0.0.1`, `192.168.1.1`, tên sai | `loopback`, `multicast`, `cuc bo`, `Khong tim thay` |
| `FrmSoSanh` / `Kiem tra` | `127.0.0.1` vs `127.0.0.1`, rồi vs `192.168.1.1` | `Cung dia chi`, `Khac dia chi` |

Kết quả Windows JDK 24: **20 pass / 0 fail**, exit `0`. Bài chỉ xong khi cả 14 headless + 20 E2E pass trên máy hiện tại, rồi lặp lại trên Ubuntu lab.

## 5. Đối chiếu giáo trình

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 3.2.1 | Kiểm tra tên miền IPv4 hay IPv6 | `FrmKiemTraIP`, `InetAddressHelper.phanLoaiIp` |
| 3.2.2 | Hiện tất cả IP của tên miền | `FrmTimIP`, `InetAddressHelper.tatCaDiaChi` |
| 3.2.3 | Tìm tên miền từ IP | `FrmTimTenMien`, `InetAddressHelper.tenMien` |
| 3.2.4 | IP máy cục bộ | `FrmIPMayCucBo`, `InetAddressHelper.ipMayCucBo` |
| 3.2.5 | Loopback / multicast / địa chỉ cục bộ | `FrmDacDiemIP`, `InetAddressHelper.dacDiem` |
| 3.2.6 | So sánh 2 tên miền có cùng IP không | `FrmSoSanh`, `InetAddressHelper.cungDiaChi` |

## 6. Ghi chú

- Tên không dấu, `Frm` prefix, `txt` prefix, `SwingUtilities.invokeLater` trong `main` — theo convention của Bài 1/2.
- `build/` và `dist/` bị loại bởi `ThucHanh3/.gitignore`.
- Chưa chạy trên Ubuntu lab; cần lặp lại full matrix trước buổi lab.
