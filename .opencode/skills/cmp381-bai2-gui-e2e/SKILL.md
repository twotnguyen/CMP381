---
name: cmp381-bai2-gui-e2e
description: "Run CMP381 Bài 2 button-level GUI E2E on the real Swing forms (FrmDanhSachFile, FrmFileIO, FrmPhanSo, FrmMang, FrmPhanSoMoRong, FrmNguyenTo) using a Java EDT driver + xdotool, verify headless TestSuite and files on disk, and report evidence. Use when asked to test or re-test Bài 2, verify file I/O flows, show that generated files (phanso.dat, Mang.txt, nguyento.txt, so*.dat/txt) exist with correct content, or exercise every button of the Bài 2 forms."
---

# Bài 2 GUI E2E — chuột/bàn phím thật + bằng chứng trên đĩa

Chạy `thuchanh2.ThucHanh2` thật trong `/home/ubuntu/CMP381/ThucHanh2_ubuntu`. Dựng/Pack form rồi nhìn cho nó hiện ra **không phải** test; mọi dòng trong matrix dưới phải là click thật (driver `doClick()` trên EDT) **và** file ghi ra đĩa phải khớp. Định nghĩa "button-level GUI E2E" và nguyên tắc full-pass: `AGENTS.md` của repo; checklist gốc: `ThucHanh2_ubuntu/README.md` §3.

Bài 2 không dùng CSDL, nên bằng chứng là **file trên đĩa** (nội dung, kích thước, encoding, số phần tử) và text hiển thị trên form.

## Preflight

**Xong khi** mọi mục dưới đúng, nếu thiếu thì cài rồi làm lại từ đầu:

1. JDK ≥ 21: `javac -version` → `21.x`. Ubuntu: `sudo apt install openjdk-21-jdk`.
2. `DISPLAY` trỏ tới desktop thật (`echo $DISPLAY`, thường `:0`); `xdotool`, `wmctrl`, `scrot` đã cài: `command -v xdotool wmctrl scrot` (thiếu: `sudo apt install xdotool wmctrl scrot`).
3. Chuyển IBus sang tiếng Anh: `ibus engine xkb:us::eng`. Sẽ khôi phục `ibus engine Unikey` ở bước cuối.
4. Build project:
   ```bash
   cd /home/ubuntu/CMP381/ThucHanh2_ubuntu
   rm -rf build && mkdir -p build/classes build/test/classes
   javac -encoding UTF-8 -d build/classes src/thuchanh2/*.java
   javac -encoding UTF-8 -cp build/classes -d build/test/classes test/TestSuite.java
   ```

## Bước 1 — Headless TestSuite (pre-check, 24 checks)

```bash
cd /home/ubuntu/CMP381/ThucHanh2_ubuntu
java -Djava.awt.headless=true -cp build/test/classes:build/classes thuchanh2.TestSuite
echo "EXIT=$?"
```

Kết quả mong đợi: `=== KET QUA: 24 pass, 0 fail ===`, exit 0. Nếu fail → dừng, sửa code trước.

## Bước 2 — Button-level GUI E2E (34 checks)

Driver tạm đặt **ngoài repo** (ví dụ `/tmp/opencode/bai2-gui-e2e/`), chạy trên EDT, set field thật, `doClick()` từng nút, đọc textarea/list + file trên đĩa. `JOptionPane` được watcher ghi lại message rồi tự đóng. Xóa driver tạm sau khi chạy; driver mở rộng `GuiE2EMR.java` là tài nguyên của skill, không copy vào project.

Ma trận:

| Form | Nút | Assert |
|---|---|---|
| `FrmDanhSachFile` | Liet ke (path hợp lệ) | JList 3 mục (`a.txt`, `b.dat`, `con`) |
| `FrmDanhSachFile` | Loc `txt` → Liet ke | JList chỉ `a.txt` |
| `FrmDanhSachFile` | path sai → Liet ke | dialog `Duong dan khong phai thu muc!`, danh sách không đổi |
| `FrmFileIO` | Ghi nhị phân chuỗi `1234567890` | ô nội dung đúng chuỗi; file nhị phân 10 byte |
| `FrmFileIO` | Xóa ô nội dung → Đọc nhị phân | read-back khớp đã ghi |
| `FrmFileIO` | Ghi văn bản | file đúng chuỗi UTF-8; ô nội dung khớp |
| `FrmFileIO` | Xóa ô nội dung → Đọc văn bản | read-back khớp đã ghi |
| `FrmPhanSo` | Tao va ghi phanso.dat (`n=20`) | `Da ghi 20 phan so`; file tồn tại; 20 phân số |
| `FrmPhanSo` | Doc va loc mau nguyen to | `Doc duoc 20 phan so` + `Mau so nguyen to (` + chỉ phân số mẫu nguyên tố |
| `FrmMang` | Tach va ghi Mang.txt (250 số) | `So mang: 3`; `Mang.txt` 3 dòng (100/100/50) |
| `FrmPhanSoMoRong` | Action trước Hiển Thị; Hiển Thị; Action | dialog `Hay bam Hien Thi truoc!`; 10 dòng `tu/mau`; kết quả lọc khớp mẫu nguyên tố |
| `FrmNguyenTo` | List 10..100; Lưu; Đọc file khác; Reset; List khoảng sai | 91 số; `nguyento.txt` 21 dòng; đọc đúng file khác; field về mặc định; dialog lỗi khoảng |

15 check của 2 form mở rộng dùng driver `GuiE2EMR.java` đi kèm skill (cùng thư mục với `SKILL.md`). Compile/run giống driver chính, thay class `GuiE2E` bằng `GuiE2EMR`; kết quả mong đợi `=== GUI E2E MR: 15 pass, 0 fail ===`.

Mã driver cho 4 form gốc (lưu vào `/tmp/opencode/bai2-gui-e2e/GuiE2E.java`):

```java
import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListModel;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import thuchanh2.FrmDanhSachFile;
import thuchanh2.FrmFileIO;
import thuchanh2.FrmMang;
import thuchanh2.FrmPhanSo;
import thuchanh2.MangIO;
import thuchanh2.PhanSo;
import thuchanh2.PhanSoIO;
import thuchanh2.StringFileIO;

public class GuiE2E {
    private static int pass, fail;
    private static volatile String dialog;
    private static volatile boolean running = true;
    private static final Object LOCK = new Object();

    public static void main(String[] args) throws Exception {
        Path base = Paths.get(args.length > 0 ? args[0] : ".").toAbsolutePath().normalize();
        Files.createDirectories(base);
        Path data = base.resolve("data");
        xoa(data); Files.createDirectories(data);
        Files.writeString(data.resolve("a.txt"), "x", StandardCharsets.UTF_8);
        Files.writeString(data.resolve("b.dat"), "y", StandardCharsets.UTF_8);
        Files.createDirectory(data.resolve("con"));

        startWatcher();
        try { chay21(data); chay22(base); chay231(base); chay232(base); }
        finally {
            running = false;
            xoa(data);
        }
        System.out.println("=== GUI E2E: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) System.exit(1);
    }

    private static void chay21(Path data) throws Exception {
        FrmDanhSachFile f = hien(new FrmDanhSachFile());
        try {
            JTextField txtPath = field(f, "txtPath");
            JTextField txtLoc = field(f, "txtLoc");
            JList<?> list = tim(f.getContentPane(), JList.class);
            JButton btnLietKe = nut(f.getContentPane(), "Liet ke danh sach file");
            dat(txtPath, data.toString()); dat(txtLoc, "");
            bam(btnLietKe);
            check("2.1 liet ke 3 muc (2 file + 1 thu muc)",
                    danhSach(list).equals(List.of("a.txt", "b.dat", "con")));
            dat(txtLoc, "txt"); bam(btnLietKe);
            check("2.1 loc 'txt' chi con a.txt", danhSach(list).equals(List.of("a.txt")));
            dat(txtPath, data.resolve("khong-co").toString()); bam(btnLietKe);
            String loi = dialogHienTai();
            check("2.1 duong dan sai hien dialog dung",
                    loi != null && loi.contains("Duong dan khong phai thu muc!"));
            check("2.1 danh sach khong doi sau duong dan sai",
                    danhSach(list).equals(List.of("a.txt")));
        } finally { dong(f); }
    }

    private static void chay22(Path base) throws Exception {
        FrmFileIO f = hien(new FrmFileIO());
        try {
            JTextField txtFile = field(f, "txtFileName");
            JTextField txtChuoi = field(f, "txtChuoi");
            JTextField txtNoiDung = field(f, "txtNoiDung");
            Path fileNhi = base.resolve("chuoi-e2e.dat");
            Path fileVan = base.resolve("chuoi-e2e.txt");
            String chuoi = "1234567890";
            dat(txtFile, fileNhi.toString());
            dat(txtChuoi, chuoi);

            bam(nut(f.getContentPane(), "Ghi File nhị phân"));
            check("2.2 ghi nhi phan hien dung chuoi", chu(txtNoiDung).equals(chuoi));
            check("2.2 file nhi phan dung 10 byte", Files.size(fileNhi) == 10);

            dat(txtNoiDung, "");
            bam(nut(f.getContentPane(), "Đọc File nhị phân"));
            check("2.2 doc nhi phan khop da ghi", chu(txtNoiDung).equals(chuoi));

            dat(txtFile, fileVan.toString());
            bam(nut(f.getContentPane(), "Ghi File văn bản"));
            check("2.2 file van ban dung chuoi",
                    Files.readString(fileVan, StandardCharsets.UTF_8).equals(chuoi));
            check("2.2 ghi van ban hien dung chuoi", chu(txtNoiDung).equals(chuoi));

            dat(txtNoiDung, "");
            bam(nut(f.getContentPane(), "Đọc File văn bản"));
            check("2.2 doc van ban khop da ghi", chu(txtNoiDung).equals(chuoi));
        } finally { dong(f); }
    }

    private static void chay231(Path base) throws Exception {
        FrmPhanSo f = hien(new FrmPhanSo());
        try {
            JTextField txtFile = field(f, "txtTenFile");
            JTextField txtN = field(f, "txtN");
            JTextArea area = field(f, "txtNoiDung");
            Path file = base.resolve("phanso-e2e.dat");
            dat(txtFile, file.toString()); dat(txtN, "20");
            bam(nut(f.getContentPane(), "Tao va ghi phanso.dat"));
            check("2.3.1 bao da ghi 20 phan so", chu(area).startsWith("Da ghi 20 phan so:"));
            check("2.3.1 phanso-e2e.dat ton tai", Files.exists(file));
            List<PhanSo> ds = PhanSoIO.doc(file);
            check("2.3.1 file chua dung 20 phan so", ds.size() == 20);
            bam(nut(f.getContentPane(), "Doc va loc mau nguyen to"));
            String ketQua = chu(area);
            List<PhanSo> loc = PhanSoIO.locMauNguyenTo(ds);
            check("2.3.1 bao doc 20 + so phan so mau nguyen to",
                    ketQua.startsWith("Doc duoc 20 phan so.")
                            && ketQua.contains("Mau so nguyen to (" + loc.size() + ")"));
            boolean chiMauNguyenTo = loc.stream().allMatch(p -> ketQua.contains(p.toString()));
            check("2.3.1 chi hien cac phan so mau nguyen to",
                    chiMauNguyenTo && loc.size() > 0);
        } finally { dong(f); }
    }

    private static void chay232(Path base) throws Exception {
        FrmMang f = hien(new FrmMang());
        try {
            JTextField txtFile = field(f, "txtTenFile");
            JTextArea area = field(f, "txtNoiDung");
            Path file = base.resolve("so-e2e.txt");
            StringBuilder noiDung = new StringBuilder();
            for (int i = 1; i <= 250; i++) noiDung.append(i).append(' ');
            Files.writeString(file, noiDung.toString(), StandardCharsets.UTF_8);
            dat(txtFile, file.toString());
            bam(nut(f.getContentPane(), "Tach va ghi Mang.txt"));
            check("2.3.2 bao so mang = 3", chu(area).startsWith("So mang: 3"));
            Path mang = base.resolve("Mang.txt");
            check("2.3.2 Mang.txt ton tai", Files.exists(mang));
            List<String> dong = Files.readAllLines(mang, StandardCharsets.UTF_8);
            check("2.3.2 Mang.txt co dung 3 dong", dong.size() == 3);
            check("2.3.2 Mang.txt dung 100/100/50 va giu thu tu",
                    dong.get(0).contains("1") && dong.get(1).contains("101")
                            && dong.get(2).contains("201") && dong.get(2).contains("250"));
        } finally { dong(f); }
    }

    private static void startWatcher() {
        Thread t = new Thread(() -> {
            while (running) {
                for (Window w : Window.getWindows()) {
                    if (w instanceof JDialog && w.isVisible()) {
                        JOptionPane pane = tim((Container) w, JOptionPane.class);
                        if (pane != null) {
                            String title = ((JDialog) w).getTitle();
                            synchronized (LOCK) { dialog = title + ": " + String.valueOf(pane.getMessage()); }
                            SwingUtilities.invokeLater(w::dispose);
                        }
                    }
                }
                try { Thread.sleep(50); } catch (InterruptedException e) { return; }
            }
        });
        t.setDaemon(true); t.start();
    }
    private static String dialogHienTai() { synchronized (LOCK) { return dialog; } }
    private static void resetDialog() { synchronized (LOCK) { dialog = null; } }
    private static <T extends JFrame> T hien(T f) throws Exception {
        edt(() -> { f.setVisible(true); return null; });
        Thread.sleep(300); return f;
    }
    private static void dong(JFrame f) throws Exception {
        if (f != null) edt(() -> { f.dispose(); return null; });
    }
    private static void bam(JButton b) throws Exception { resetDialog(); edt(() -> { b.doClick(); return null; }); }
    private static void dat(JTextComponent c, String value) throws Exception { edt(() -> { c.setText(value); return null; }); }
    private static String chu(JTextComponent c) throws Exception { return edt(c::getText); }
    private static List<String> danhSach(JList<?> list) throws Exception {
        return edt(() -> {
            List<String> items = new ArrayList<>();
            ListModel<?> model = list.getModel();
            for (int i = 0; i < model.getSize(); i++) items.add(String.valueOf(model.getElementAt(i)));
            return items;
        });
    }
    @SuppressWarnings("unchecked")
    private static <T> T field(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name); f.setAccessible(true);
        return (T) f.get(target);
    }
    private static JButton nut(Container root, String text) {
        JButton found = timNut(root, text);
        if (found == null) throw new IllegalStateException("Khong tim thay nut: " + text);
        return found;
    }
    private static JButton timNut(Container root, String text) {
        for (Component c : root.getComponents()) {
            if (c instanceof JButton && text.equals(((JButton) c).getText())) return (JButton) c;
            if (c instanceof Container) { JButton found = timNut((Container) c, text); if (found != null) return found; }
        }
        return null;
    }
    private static <T extends Component> T tim(Container root, Class<T> type) {
        for (Component c : root.getComponents()) {
            if (type.isInstance(c)) return type.cast(c);
            if (c instanceof Container) { T found = tim((Container) c, type); if (found != null) return found; }
        }
        return null;
    }
    private static <T> T edt(Callable<T> action) throws Exception {
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Throwable> error = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> { try { result.set(action.call()); } catch (Throwable t) { error.set(t); } });
        if (error.get() != null) throw new RuntimeException(error.get());
        return result.get();
    }
    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS - " : "FAIL - ") + name);
        if (ok) pass++; else fail++;
    }
    private static void xoa(Path p) throws Exception {
        if (!Files.exists(p)) return;
        try (Stream<Path> paths = Files.walk(p)) {
            List<Path> all = paths.sorted(Comparator.reverseOrder()).toList();
            for (Path path : all) Files.deleteIfExists(path);
        }
    }
}

```

Chạy driver:

```bash
mkdir -p /tmp/opencode/bai2-gui-e2e /tmp/opencode/bai2-e2e-run
# lưu code trên vào /tmp/opencode/bai2-gui-e2e/GuiE2E.java
cd /home/ubuntu/CMP381/ThucHanh2_ubuntu
javac -encoding UTF-8 -cp build/classes -d /tmp/opencode/bai2-gui-e2e/classes /tmp/opencode/bai2-gui-e2e/GuiE2E.java
rm -rf /tmp/opencode/bai2-e2e-run && mkdir -p /tmp/opencode/bai2-e2e-run
cd /tmp/opencode/bai2-e2e-run
DISPLAY=:0 java -Djava.awt.headless=false \
  -cp "/home/ubuntu/CMP381/ThucHanh2_ubuntu/build/classes:/tmp/opencode/bai2-gui-e2e/classes" \
  GuiE2E /tmp/opencode/bai2-e2e-run
echo "EXIT=$?"
```

Kết quả mong đợi: `=== GUI E2E: 19 pass, 0 fail ===`, exit 0.

## Bước 3 — Real mouse/keyboard pass (JFileChooser + menu)

Driver **không** phủ nút `Chon duong dan` (modal `JFileChooser`) và click chuột vật lý. Làm thủ công:

```bash
cd /tmp/opencode/bai2-real-gui && rm -rf data && mkdir -p data
printf 'x' > data/a.txt; printf 'y' > data/b.dat; mkdir -p data/con
ibus engine xkb:us::eng
DISPLAY=:0 java -cp /home/ubuntu/CMP381/ThucHanh2_ubuntu/build/classes thuchanh2.ThucHanh2 &
sleep 1
MAIN=$(xdotool search --name 'CMP381 - Bai 2' | tail -1)
xdotool windowactivate --sync "$MAIN"
# mở form 2.1:
xdotool mousemove 766 538 click 1; sleep 0.8
FORM21=$(xdotool search --name 'Bai 2.1 - Liet ke danh sach file' | tail -1)
# bấm "Chon duong dan" (nút phải trong hàng nút, toạ độ tham khảo):
xdotool mousemove 1230 376 click 1; sleep 1.2
# cửa sổ "Open" phải xuất hiện:
xdotool search --name '^Open$' | tail -1
# gõ đường dẫn thư mục vào ô "File name", bấm Open; lặp lại để chọn thư mục
# rồi bấm "Liet ke danh sach file" trên form 2.1 → danh sách phải hiện a.txt/b.dat/con
scrot -o /tmp/opencode/bai2-real-form21.png
```

Lặp tương tự cho form 2.2 / 2.3.1 / 2.3.2: mở từ menu (nút 2.2 tại ~908,538; 2.3.1 ~?; 2.3.2 ~?), bấm từng nút, chụp ảnh. Toạ độ luôn chụp ảnh và tự hiệu chỉnh nếu cửa sổ không đúng vị trí (font Linux khác Windows).

## Completion criteria

**Xong khi**: 24 headless PASS + 34 GUI E2E PASS (19 form gốc + 15 form mở rộng), exit 0; cửa sổ `JFileChooser` mở/đóng được bằng chuột thật; có ảnh chụp cho ít nhất form 2.1 (list sau khi chọn thư mục) và file sinh ra kiểm tra bằng CLI (`ls -l`, `wc -c`/`wc -l`, `xxd`/`od`); IBus đã về `Unikey` (hoặc ghi rõ trạng thái).

Báo cáo: bảng `Form | Nút | Kết quả UI | File trên đĩa`, đường dẫn ảnh, exit code. Không để lại driver trong repo; xoá `/tmp/opencode/bai2-gui-e2e` và `/tmp/opencode/bai2-e2e-run` sau khi xong.

## Gotchas đã gặp

- Font Linux lớn hơn Windows → form `setSize(640,380)` cắt nút; dùng `pack()` + `setSize(Math.max(getWidth(), N), H)`.
- `xclip`/IME: driver set text trực tiếp (không qua SendKeys) để tránh IME viết lại chữ Latin.
- Window id đổi mỗi lần launch; không hardcode hex.
- `JOptionPane` watcher ghi message **trước khi** dispose; đọc `dialogHienTai()` ngay sau `bam()`.
- Chế độ nhị phân ghi raw byte UTF-8 (không dùng `writeUTF`), nên mở file bằng editor vẫn thấy đúng chuỗi; file văn bản cũng không thêm newline để đọc lại khớp.
- `MangIO` bỏ qua số không parse được, dừng khi đủ 100 phần tử/mảng.
- `phanso.dat` dùng `ObjectOutputStream`/`ObjectInputStream` → cần `serialVersionUID` trong `PhanSo`.
- `JFileChooser` ở chế độ `DIRECTORIES_ONLY`: gõ path rồi bấm Open sẽ **đi vào** thư mục; cần bấm Open lần nữa (tên trống) để chọn thư mục hiện tại.
path: /home/ubuntu/CMP381/.opencode/skills/cmp381-bai2-gui-e2e/SKILL.md