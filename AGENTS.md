# Repository Guidelines

## Project Overview
CMP381 computer-networking labs. Goal: finish labs at home **ahead of the Ubuntu lab session**, so every change must run on both Windows (home) and Ubuntu (school). Only **Bài 1** is implemented (`ThucHanh1/`); Bài 2–7 are reference material in `CMP381.md` / `CMP381.pdf`. Commit `f0b1049` was pushed from the Ubuntu lab machine; README commands are Ubuntu-specific and must be adapted on Windows.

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
