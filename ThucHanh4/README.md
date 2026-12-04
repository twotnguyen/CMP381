# ThucHanh4 — CMP381 Bài 4: Xử lý tiến trình/luồng

Project Java thuần (Swing + `Thread`, không dependency) hiện thực 4.2.1–4.2.2 (bóng di chuyển với SingleThread/MultiThread) và 4.3.1–4.3.3 (ghi/đọc file đa luồng, đồng bộ hóa). Chạy được Windows và Ubuntu.

## 1. Cấu trúc

```
ThucHanh4/
├── src/thuchanh4/
│   ├── ThucHanh4.java      # menu 5 nút
│   ├── Ball.java           # 4.2.1: một bóng + luồng riêng, va chạm tường
│   ├── Balls.java          # 4.2.2: quản lý nhiều bóng
│   ├── FileTWrite.java     # 4.3.1: luồng ghi dãy số ngẫu nhiên
│   ├── FileTReader.java    # 4.3.2: luồng đọc file
│   ├── FileSync.java       # 4.3.3: ghi/đọc cùng file, synchronized
│   ├── FrmSingleBall.java
│   ├── FrmMultiBall.java
│   ├── FrmFileTWrite.java
│   ├── FrmFileTReader.java
│   └── FrmDongBo.java
├── test/TestSuite.java     # 13 test headless
└── README.md
```

## 2. Biên dịch và chạy demo

JDK ≥ 21, UTF-8. Từ thư mục `ThucHanh4/`.

Windows PowerShell:

```powershell
javac --release 21 -encoding UTF-8 -d build\classes (Get-ChildItem src\thuchanh4\*.java)
java -cp build\classes thuchanh4.ThucHanh4
```

Ubuntu:

```bash
javac --release 21 -encoding UTF-8 -d build/classes src/thuchanh4/*.java
java -cp build/classes thuchanh4.ThucHanh4
```

Menu có 5 nút; mỗi nút mở đúng form tương ứng. Có thể chạy riêng, ví dụ `java -cp build/classes thuchanh4.FrmMultiBall`.

## 3. Test headless (13 checks)

```powershell
javac --release 21 -encoding UTF-8 -cp build\classes -d build\test\classes test\TestSuite.java
java -Djava.awt.headless=true -cp "build\test\classes;build\classes" thuchanh4.TestSuite
```

Ubuntu: dùng `:` thay `;` trong `-cp`. Kết quả mong đợi: `=== KET QUA: 13 pass, 0 fail ===`, exit `0`.

Test dùng thư mục tạm, join mọi thread, dọn file trong `finally`; không đụng dữ liệu của các bài khác. Các phép kiểm tra bóng chạy thuần `buoc()` nên không phụ thuộc thời gian.

## 4. Button-level GUI E2E (15 checks)

Áp dụng định nghĩa chung trong `../AGENTS.md`: set field thật, `doClick()` từng nút trên EDT, assert status text, số bóng và file trên đĩa. Driver tạm ngoài repo, xóa sau khi chạy; không commit.

| Nút / form | Input thật | Assert |
|---|---|---|
| Menu 5 nút | — | Mở đúng 5 form tương ứng |
| `FrmSingleBall` / `Start`, `Stop` | bấm Start 2 lần, rồi Stop | Status `1 banh`, `2 banh`, `Da dung 2 banh`; số bóng 1 → 2 → 0 |
| `FrmMultiBall` / `Start`, `Stop` | `0`, rồi `3` | `So banh khong hop le`; `Da khoi dong 3 banh`; `Da dung 3 banh` |
| `FrmFileTWrite` / `Ghi 3 file` | — | Status `Da ghi 3 file`; `so1.txt`, `so2.txt`, `so3.txt` mỗi file 10 dòng |
| `FrmFileTReader` / `Doc 3 file` | 3 file đã ghi ở trên | Status `Doc du 30 dong` |
| `FrmDongBo` / `Chay dong bo` | — | Status có `60 dong`; `dongbo.txt` đúng 60 dòng |

Kết quả Windows JDK 24: **15 pass / 0 fail**, exit `0`. Bài chỉ xong khi cả 13 headless + 15 E2E pass trên máy hiện tại, rồi lặp lại trên Ubuntu lab.

## 5. Đối chiếu giáo trình

| Mục | Yêu cầu | Hiện thực |
|---|---|---|
| 4.2.1 | SingleThread, một bóng chạy trên màn hình; bấm Start nhiều lần | `Ball`, `FrmSingleBall` |
| 4.2.2 | MultiThread, nhiều bóng; bấm Start nhiều lần | `Balls`, `FrmMultiBall` |
| 4.3.1 | `FileTWrite` extends Thread/implements Runnable, ghi số ngẫu nhiên, 3 luồng | `FileTWrite`, `FrmFileTWrite` |
| 4.3.2 | `FileTReader` đọc file, 3 luồng | `FileTReader`, `FrmFileTReader` |
| 4.3.3 | Đọc/ghi cùng file ở các luồng riêng, có đồng bộ hóa | `FileSync`, `FrmDongBo` |

## 6. Ghi chú

- Các luồng bóng được `dung()` khi bấm Stop/file thread được `join()` trong handler; không để thread chạy sai vòng đời form.
- `FileTWrite` ghi đè file mỗi lần chạy; `FileSync.ghi` append có `synchronized` trên một lock chung.
- File tạo ra (`so1.txt`…, `dongbo.txt`) nằm ở thư mục hiện hành khi chạy `java`.
- Chưa chạy trên Ubuntu lab; cần lặp lại full matrix trước buổi lab.
