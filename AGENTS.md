# Repository Guidelines

## Project Overview
CMP381 computer-networking labs. Goal: finish labs at home **ahead of the Ubuntu lab session**, so every change must run on both Windows (home) and Ubuntu (school). Bài 1–7 are implemented in `ThucHanh1/`–`ThucHanh7/`; `CMP381.md` / `CMP381.pdf` are the lab guide. Run the Environment preflight below before any build/test. README commands are Ubuntu-specific and must be adapted on Windows.

## Architecture & Data Flow
- `FrmMain` menu opens `FrmDangKyUser` / `FrmDangNhap`; each button action creates a fresh `DBAccess`.
- Registration: `FrmDangKyUser.dangKy()` → `DBAccess.Update()` → `MyConnection.getConnection()` → MariaDB JDBC → `taikhoan`. Login: `FrmDangNhap.dangNhap()` → `DBAccess.Query()` → row → `tenQuyen()`.
- Permission codes are fixed: `0=Read, 1=Write, 2=Full` (`FrmDangKyUser.java:88-94`, `FrmDangNhap.java:84-90`). Keep them in sync.
- Failure sentinels: `Update()` returns `0`; `Query()` / `getConnection()` return `null`. Errors go to `JOptionPane` with `e.toString()`; no logging or exceptions escape. Connections and `Query()`'s Statement/ResultSet are not closed — lab-style code; change deliberately.
- `escape()` is duplicated in both forms (`FrmDangKyUser.java:113-115`, `FrmDangNhap.java:93-95`); edit both callers together. The comment at `FrmDangKyUser.java:97` claiming `PreparedStatement` is stale.
- `MyConnectionSQLServer.java` is an unused alternative; using it requires `sqljdbc.jar` and a Windows-specific URL (`localhost\\SQLEXPRESS:1433`).

## Key Directories
- `CMP381.md`, `CMP381.pdf` — full lab guide, Bài 1–7. Page markers `<!-- trang N -->`; figures `hinh-anh/trangN_hinh-M.png` embedded as `![trangN_hinh-M](...)` followed by `*Ảnh gốc: ...*`. Preserve this convention for new notes.
- `ThucHanh1/src/thuchanh1/` — all Java sources, package `thuchanh1`.
- `ThucHanh1/test/TestSuite.java` — standalone smoke test, not JUnit.
- `ThucHanh1/lib/mariadb-java-client-3.5.2.jar` — committed JDBC driver; required to compile/run.
- `ThucHanh1/nbproject/` — NetBeans Ant metadata; `project.properties` uses portable `${base}`; `private/` is gitignored. `build/` and `dist/` are generated and ignored (`.gitignore`).
- `hinh-anh/` — PDF screenshots, named by page and figure number.

## Development Commands
**Detect OS first**: Ubuntu `uname -s`; Windows PowerShell `$env:OS`. Classpath separator is `:` on Ubuntu, `;` on Windows. Do not reuse README paths (`/home/ubuntu/...`) on Windows.

Ubuntu (README-documented, from `ThucHanh1/`):
```bash
javac -encoding UTF-8 -cp lib/mariadb-java-client-3.5.2.jar -d build/classes src/thuchanh1/*.java
java -cp build/classes:lib/mariadb-java-client-3.5.2.jar thuchanh1.ThucHanh1
```
Windows PowerShell (from `ThucHanh1/`):
```powershell
javac -encoding UTF-8 -cp lib\mariadb-java-client-3.5.2.jar -d build\classes (Get-ChildItem src\thuchanh1\*.java)
java -cp "build\classes;lib\mariadb-java-client-3.5.2.jar" thuchanh1.ThucHanh1
```
NetBeans: open `ThucHanh1/`, press F6. Ant targets (`compile`, `jar`, `run`, `clean`) live in generated `nbproject/build-impl.xml`; edit `build.xml`, never the generated file.

## Code Conventions & Common Patterns
- 4-space indent, K&R braces, UTF-8, PascalCase classes, camelCase methods, UPPER_SNAKE constants.
- Vietnamese *unaccented* comments/labels; `Frm` prefix for frames, `txt`/`cbo`/`btn`/`item` for widgets (`txtUsername`, `cboFull`, `btnDangKy`).
- All `main` methods use `SwingUtilities.invokeLater`; button/menu handlers run on the EDT and perform blocking DB calls. Keep UI changes on the EDT; move DB work off it only with a deliberate refactor.
- SQL is concatenated with manual `escape()` (backslashes and quotes doubled). Use uppercase SQL keywords and explicit columns when adding statements.
- Error UI: `JOptionPane` with titles `"Loi"` / `"Loi ket noi CSDL"`, parent `this` in forms and `null` in helpers.

## Important Files
- `ThucHanh1/src/thuchanh1/ThucHanh1.java:11` — `main()` → `FrmMain`.
- `ThucHanh1/src/thuchanh1/FrmMain.java`, `FrmDangKyUser.java`, `FrmDangNhap.java` — UI + event handlers.
- `ThucHanh1/src/thuchanh1/DBAccess.java:14-49` — shared `Update()` / `Query()`; `MyConnection.java:16-18` — hardcoded driver/URL/credentials.
- `ThucHanh1/src/thuchanh1/MyConnectionSQLServer.java` — optional SQL Server variant.
- `ThucHanh1/test/TestSuite.java` — manual smoke test.
- `ThucHanh1/nbproject/project.properties:48-49,38-39,80-83` — JDK 21 target, UTF-8, jar classpath.
- `ThucHanh1/README.md:33-69,106-183` — DB schema, setup SQL, build/test commands.
- `ThucHanh1/TESTING.md` — full Bài 1 verification flow (DB, TestSuite, GUI E2E, IME caveat).
- `CMP381.md:103-355` — Bài 1 spec; `CMP381.md:996-1041` — Bài 5.3.6 FTP exercise that reuses the Bài 1 user DB.
- `ThucHanh3/src/thuchanh3/InetAddressHelper.java` — logic InetAddress thuần, test headless; `ThucHanh3/src/thuchanh3/ThucHanh3.java` — menu 6 demo; `ThucHanh3/README.md` — build/test commands + ma trận E2E 20 checks.
- `ThucHanh4/src/thuchanh4/Ball.java`, `Balls.java`, `FileTWrite.java`, `FileTReader.java`, `FileSync.java` — logic luồng/đồng bộ, test headless; `ThucHanh4/README.md` — ma trận E2E 15 checks.
- `ThucHanh5/src/thuchanh5/` — TCP uppercase/calculator/chat, port scanner, socket info, FTP simulation (DB auth from Bài 1, injectable `FtpXacThuc`); `ThucHanh5/README.md` — ma trận E2E 43 checks.
- `ThucHanh7/src/thuchanh7/` — RMI fraction calculator + ATM service; `ThucHanh7/README.md` — ma trận E2E 16 checks.
- `ThucHanh6/src/thuchanh6/` — UDP uppercase/calculator/chat/multicast/file transfer; `ThucHanh6/README.md` — ma trận E2E 34 checks.

## Environment preflight (làm trước mỗi session)

Mục tiêu: biết chính xác máy đang có gì, cài cái thiếu, rồi mới build/chạy/test. **Xong khi** mọi dòng "bắt buộc" trong bảng cho kết quả đúng, trong đó DB probe trả về `1`; nếu thiếu, chạy cột "Cài/fix" rồi lặp lại từ đầu. Ghi kết quả kiểm tra vào báo cáo, đừng giả định máy giống lần trước.

| Công cụ | Cần cho | Check | Cài/fix nếu thiếu |
|---|---|---|---|
| JDK ≥ 21 | mọi bài | `javac -version` → `21.x`; `java -version` | Ubuntu: `sudo apt install openjdk-21-jdk`; Windows: cài JDK 21+ và set `JAVA_HOME` |
| NetBeans + Ant | chạy F6, Ant targets | `snap list netbeans`; `/snap/netbeans/current/netbeans/extide/ant/bin/ant -version` | `sudo snap install netbeans --classic`. Ant đi kèm snap, **không có trên PATH** — dùng đường dẫn trên hoặc F6 |
| MariaDB/MySQL server + client + CSDL `quanlytaikhoan` + user `qltk` + dòng mẫu | Bài 1, Bài 5.3.6 FTP auth | `systemctl is-active mariadb`; `MYSQL_PWD=qltk123 mysql -u qltk -h 127.0.0.1 -N -e "SELECT COUNT(*) FROM quanlytaikhoan.taikhoan;"` → `1` | `sudo apt install mariadb-server mariadb-client`; tạo DB/user bằng SQL trong `ThucHanh1/README.md:50-65` + `INSERT IGNORE` ở `ThucHanh1/TESTING.md:8-11` (dùng `sudo -n mysql`) |
| `lib/mariadb-java-client-3.5.2.jar` | compile/run Bài 1 & 5 | `ls ThucHanh1/lib/mariadb-java-client-3.5.2.jar` | đã commit trong repo; clone lại nếu thiếu |
| git, curl, unzip | clone repo, tải/giải nén tool | `command -v git curl unzip` | `sudo apt install git curl unzip` |
| Apache + PHP 8.3 + phpMyAdmin 5.2.3 | **tuỳ** — chỉ khi cần web UI | `systemctl is-active apache2`; `php -v`; `curl -s -o /dev/null -w '%{http_code}\n' http://localhost/phpmyadmin/` → `200` | `sudo apt install apache2 libapache2-mod-php php php-mysql php-mbstring php-xml php-intl`; copy bản giải nén vào `/var/www/html/phpmyadmin` (không symlink nếu home dir `750`) và tạo `config.inc.php` với `auth_type=cookie`, `$i = 0; $i++;` → server index **1** |
| IBus engine (`Unikey`) | cảnh báo IME khi gõ/automation | `ibus engine` | chuyển sang `ibus engine xkb:us::eng` cho GUI automation |

Maven/Gradle không dùng; repo chỉ có Ant/NetBeans (`mvn` có thể có sẵn nhưng không liên quan).

Trạng thái đã xác nhận trên máy Ubuntu này (2026-12-05): JDK 21.0.12, NetBeans snap 32 + Ant 1.10.17, MariaDB 10.11.14, Apache 2.4.58 + PHP 8.3.6, phpMyAdmin 5.2.3 tại port **80**, JDBC/jar OK, `TestSuite` Bài 1 = 7/7. Vẫn chạy lại checklist — cấu hình máy có thể thay đổi.

Chi tiết auth/ports/khác OS: xem `Runtime/Tooling Preferences` và `ThucHanh1/TESTING.md`. DB hỏng thường biểu hiện là `ERROR 1698` hoặc `Dang nhap that bai!` dù input đúng; root **không** login được qua TCP trên máy này — dùng `qltk/qltk123` (`sudo -n mysql` chỉ để tạo schema/user).

## Runtime/Tooling Preferences
- JDK ≥ 21 (`javac.source=21`, `javac.target=21`, UTF-8). Home machine has JDK 24; NetBeans 25 (`C:\Program Files\NetBeans-25`) supports it. Lab Ubuntu JDK may differ — detect `javac -version`.
- No Maven/Gradle; Ant is bundled with NetBeans. The JDBC jar is committed in `lib/`, so no dependency download is needed.
- DB home: `quanlytaikhoan.taikhoan(username,password,duongdan,quyen)`, user `qltk`/`qltk123` (`MyConnection.java:16-18`). Lab: MariaDB 10.11; home: MySQL 8.4.3 in Laragon. Recreate from `README.md:50-65`.
- MySQL 8.4 disables `mysql_native_password`; the committed MariaDB driver has `CachingSha2PasswordPlugin` but the URL lacks `allowPublicKeyRetrieval=true`. Verify auth after starting DB; add that option or enable native auth deliberately.
- Ports: JDBC `3306`, SQL Server `1433`. Home Apache listens on **88** (`D:\laragon\bin\apache\...\conf\httpd.conf:54`) → `http://localhost:88/phpmyadmin/`; Ubuntu lab normally uses port 80 → `http://localhost/phpmyadmin/`. Confirm before documenting URLs.
- Cross-OS transfer checklist: detect OS; adapt path/classpath separators and absolute paths; verify JDK/Ant; recreate DB/user; check ports and auth plugin; keep `${base}` in NetBeans config; never commit `nbproject/private/`, `build/`, `dist/`.
- Windows home has a Vietnamese IME active: GUI keystroke automation with `SendKeys` rewrites Latin letters (`e` → `‚`, e.g. `testgui001` became `t‚tgui001`). Put text on the clipboard and paste with `^v` into Swing fields; verify the DB row byte-for-byte.

## Testing & QA
- **Full-pass rule:** a lab is done only after its entire test matrix passes on the machine in use, then again on the Ubuntu lab machine. Bài 1 = DB login check → 7/7 `TestSuite` → GUI E2E (register, confirm DB row, log in with that account, reject wrong password, delete test row). See `ThucHanh1/TESTING.md`. Partial checks never close a lab.
- **Test Bài 1 bằng chuột/bàn phím thật:** invoke skill `cmp381-bai1-gui-e2e` (file `.opencode/skills/cmp381-bai1-gui-e2e/SKILL.md`) — nó chạy form thật qua `xdotool`, đối chiếu row trong MariaDB/phpMyAdmin tại từng bước và lưu ảnh chụp; dùng khi yêu cầu test lại Bài 1 hoặc kiểm chứng account vừa tạo có trong CSDL.
- No test framework: `TestSuite.main()` prints `PASS`/`FAIL` via `check(name, boolean)` and exits `1` on failure (`TestSuite.java:14-22,57-58`). Expected output is 7 pass / 0 fail. `ant test` will not discover it (no JUnit jar, pattern `**/*Test.java`).
- Manual run on Ubuntu:
```bash
javac -encoding UTF-8 -cp build/classes:lib/mariadb-java-client-3.5.2.jar -d build/test/classes test/TestSuite.java
java -Djava.awt.headless=true -cp build/test/classes:build/classes:lib/mariadb-java-client-3.5.2.jar thuchanh1.TestSuite
```
Windows PowerShell: same command with `;` instead of `:` in both `-cp` values.
- Tests require a running DB and sample row `nguyenvana`. Failure paths call `JOptionPane`, which throws `HeadlessException` and masks the real SQL error.
- Known weak spots: `TestSuite.java:46` passes on query failure (`wrong == null || !wrong.next()`); `:49-51` assumes exactly one sample row; cleanup at `:54` only runs on the success path; resources are never closed.
- When adding tests: stay headless and deterministic, keep the output/exit-code contract and unique usernames, guarantee cleanup in `finally`, close resources, use explicit column lists / `PreparedStatement`, and externalize DB config so Windows and Ubuntu can differ. No coverage tooling exists.

### Button-level GUI E2E — yêu cầu cho mọi bài
- **Definition (keep this meaning):** "Button-level GUI E2E = không chỉ mở form cho nó hiện ra, mà bấm từng nút với dữ liệu nhập thật, rồi so sánh kết quả hiển thị và file ghi ra đĩa." Constructing/packing a form is only a smoke check; it does not exercise any `ActionListener`.
- **Applies to every lab, not just Bài 2.** A lab is done only after its deterministic/headless checks **and** this button matrix pass on the current machine, then again on the Ubuntu lab machine. The headless suite is the fast pre-check, never a substitute. Assert the side effect appropriate to the lab: DB row/state for Bài 1, files on disk for Bài 2, endpoint/socket state for network labs. For labs without GUI, apply the same rule to every entry point (`main`, CLI, menu): real inputs, assert output and side effects.
- **Harness:** no framework — a throwaway Java driver outside the repo, running on the EDT, sets input components (`JTextField`, `JComboBox`, ...) with real values, finds `JButton`s by label and calls `doClick()`, then reads the UI output components and the side effects. Never call `invokeAndWait` from inside the EDT. Delete the driver after the run; do not commit it.
- **Per-lab matrix:** enumerate every button/action of every form in the lab. For each: set realistic input, click, assert the visible result **and** the state outside the UI; include at least one invalid-input path where the lab defines error handling. Use unique test names/rows and clean up in `finally`. Keep the check list and expected counts in the lab's README/TESTING.md when one exists.
- **Ví dụ — Bài 2 (14 checks, all must PASS):**

  | Form | Button flow | Assert |
  |---|---|---|
  | `FrmDanhSachFile` | Seed temp dir with `a.txt`, `b.dat`, `con`; enter path → **Liet ke danh sach file**; enter `txt` → click again; enter a missing path → click again | JList shows 3 entries, then only `a.txt`; bad path shows "Duong dan khong phai thu muc!" and leaves the list unchanged |
  | `FrmFileIO` | `so-e2e.dat`, `n=20` → **Ghi file nhi phan** → **Doc file nhi phan** → **Ghi file van ban** → **Doc file van ban** | text shows 20 numbers, binary/text read-backs match what was written, binary file is 84 bytes (check before the text write overwrites it), text file has 20 lines |
  | `FrmPhanSo` | `phanso-e2e.dat`, `n=20` → **Tao va ghi phanso.dat** → **Doc va loc mau nguyen to** | "Da ghi 20 phan so", file exists, "Doc duoc 20 phan so" + "Mau so nguyen to (" |
  | `FrmMang` | Write 250 ints to `so-e2e.txt` → **Tach va ghi Mang.txt** | "So mang: 3", `Mang.txt` has 3 lines |

- **IME caveat:** never drive Swing fields with `SendKeys` on the Windows home machine (Vietnamese IME rewrites Latin letters). Driver sets text directly; manual runs paste from the clipboard (`^v`) and verify the resulting file/row byte-for-byte.
- **Result contract:** print `PASS -`/`FAIL -` per check, summary `=== GUI E2E: N pass, M fail ===`, exit `1` on any fail.
- **Full rerun Bài 1–7 (Windows JDK 24, 2026-12-05), all exit 0 — headless / GUI E2E:** Bài 1 = 7 / 15, Bài 2 = 16 / 14, Bài 3 = 14 / 20, Bài 4 = 13 / 15, Bài 5 = 41 / 43, Bài 6 = 41 / 34, Bài 7 = 22 / 16. Bài 5 GUI E2E needs MySQL running (FTP auth uses the Bài 1 DB); the DB must end with only the sample row `nguyenvana`. Ubuntu lab rerun is still required.
- **Known gap:** `Chon duong dan` (modal `JFileChooser`) and physical mouse clicks are not covered by the driver; exercise those manually. `JOptionPane` is covered by the watcher: it records the message before dismissing.
