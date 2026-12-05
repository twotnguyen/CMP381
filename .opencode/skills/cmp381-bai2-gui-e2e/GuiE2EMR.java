import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import thuchanh2.FrmNguyenTo;
import thuchanh2.FrmPhanSoMoRong;
import thuchanh2.NguyenTo;
import thuchanh2.PhanSo;
import thuchanh2.PhanSoIO;

public class GuiE2EMR {
    private static int pass, fail;
    private static volatile String dialog;
    private static volatile boolean running = true;
    private static final Object LOCK = new Object();

    public static void main(String[] args) throws Exception {
        Path base = Paths.get(args.length > 0 ? args[0] : ".").toAbsolutePath().normalize();
        Files.createDirectories(base);
        startWatcher();
        try {
            chayMR1();
            chayMR2(base);
        } finally {
            running = false;
            Files.deleteIfExists(base.resolve("nguyento.txt"));
            Files.deleteIfExists(base.resolve("nguyento-doc.txt"));
        }
        System.out.println("=== GUI E2E MR: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) System.exit(1);
    }

    private static void chayMR1() throws Exception {
        FrmPhanSoMoRong f = hien(new FrmPhanSoMoRong());
        try {
            JTextArea trai = field(f, "txtDanhSach");
            JTextArea phai = field(f, "txtNguyenTo");
            JButton hienThi = nut(f.getContentPane(), "Hiển Thị");
            JButton action = nut(f.getContentPane(), "Action");

            resetDialog();
            bam(action);
            String loi = dialogHienTai();
            check("MR1 Action truoc khi Hien Thi bao loi",
                    loi != null && loi.contains("Hay bam Hien Thi truoc!"));
            check("MR1 Action truoc khi Hien Thi khong ghi ket qua", chu(phai).isEmpty());

            bam(hienThi);
            List<String> tatCa = dong(trai);
            check("MR1 Hien Thi tao 10 phan so", tatCa.size() == 10);
            List<PhanSo> ds = new ArrayList<>();
            boolean hopLe = true;
            for (String s : tatCa) {
                String[] p = s.split("/");
                if (p.length != 2) { hopLe = false; break; }
                ds.add(new PhanSo(Integer.parseInt(p[0]), Integer.parseInt(p[1])));
            }
            check("MR1 moi dong co dang tu/mau", hopLe);
            List<String> mongDoi = ds.stream().filter(PhanSo::coMauNguyenTo)
                    .map(PhanSo::toString).collect(Collectors.toList());
            bam(action);
            check("MR1 Action loc dung mau nguyen to", dong(phai).equals(mongDoi));
        } finally { dong(f); }
    }

    private static void chayMR2(Path base) throws Exception {
        FrmNguyenTo f = hien(new FrmNguyenTo());
        try {
            JTextField batDau = field(f, "txtBatDau");
            JTextField ketThuc = field(f, "txtKetThuc");
            JTextField tenFile = field(f, "txtTenFile");
            JTextArea so = field(f, "txtSo");
            JTextArea nguyenTo = field(f, "txtNguyenTo");
            JButton list = nut(f.getContentPane(), "List");
            JButton reset = nut(f.getContentPane(), "Reset");
            JButton luu = nut(f.getContentPane(), "Lưu Nguyên Tố");
            JButton doc = nut(f.getContentPane(), "Đọc số Nguyên Tố");
            Path file = base.resolve("nguyento.txt");

            dat(tenFile, file.toString());
            batDau.setText("10");
            ketThuc.setText("100");
            bam(list);
            String textSo = chu(so);
            check("MR2 List co dong tieu de dung",
                    textSo.startsWith("Số thứ tự từ 10 và 100 là:"));
            List<Integer> day = soTrong(textSo.substring(textSo.indexOf('\n') + 1));
            check("MR2 List du 91 so tu 10 den 100",
                    day.size() == 91 && day.get(0) == 10 && day.get(90) == 100);

            bam(luu);
            check("MR2 Luu tao file nguyento.txt", Files.exists(file));
            List<String> dongFile = Files.readAllLines(file, StandardCharsets.UTF_8);
            List<Integer> dsLuu = dongFile.stream().map(Integer::parseInt).collect(Collectors.toList());
            List<Integer> dsNguyenTo = NguyenTo.trongKhoangNguyenTo(10, 100);
            check("MR2 file co 21 so nguyen to dung thu tu",
                    dsLuu.equals(dsNguyenTo) && dsLuu.size() == 21);
            check("MR2 Luu hien 21 so nguyen to", soTrong(chu(nguyenTo)).equals(dsNguyenTo));

            Path fileDoc = base.resolve("nguyento-doc.txt");
            Files.writeString(fileDoc, "2\n3\n5\n7\n", StandardCharsets.UTF_8);
            dat(tenFile, fileDoc.toString());
            bam(doc);
            check("MR2 Doc hien dung noi dung file khac",
                    soTrong(chu(nguyenTo)).equals(List.of(2, 3, 5, 7)));

            bam(reset);
            check("MR2 Reset dua field ve mac dinh",
                    batDau.getText().equals("10") && ketThuc.getText().equals("100")
                            && tenFile.getText().equals("nguyento.txt"));
            check("MR2 Reset xoa 2 vung ket qua",
                    chu(so).isEmpty() && chu(nguyenTo).isEmpty());

            resetDialog();
            batDau.setText("100");
            ketThuc.setText("10");
            bam(list);
            String loi = dialogHienTai();
            check("MR2 khoang sai hien dialog",
                    loi != null && loi.contains("So bat dau phai nho hon hoac bang so ket thuc"));
            check("MR2 khoang sai khong ghi vung so", chu(so).isEmpty());
        } finally { dong(f); }
    }

    private static List<Integer> soTrong(String text) {
        List<Integer> ds = new ArrayList<>();
        Matcher m = Pattern.compile("-?\\d+").matcher(text);
        while (m.find()) ds.add(Integer.parseInt(m.group()));
        return ds;
    }

    private static List<String> dong(JTextArea area) throws Exception {
        String s = chu(area).trim();
        if (s.isEmpty()) return List.of();
        return List.of(s.split("\\R"));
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
        edt(() -> { f.dispose(); return null; });
        Thread.sleep(100);
    }

    private static void dat(JTextField field, String value) throws Exception {
        edt(() -> { field.setText(value); return null; });
    }

    private static void bam(JButton button) throws Exception {
        edt(() -> { button.doClick(); return null; });
        Thread.sleep(120);
    }

    private static String chu(JTextArea area) throws Exception {
        return edt(area::getText);
    }

    @SuppressWarnings("unchecked")
    private static <T> T field(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return (T) f.get(o);
    }

    private static <T extends Component> T tim(Container root, Class<T> type) {
        for (Component c : root.getComponents()) {
            if (type.isInstance(c)) return type.cast(c);
            if (c instanceof Container) {
                T found = tim((Container) c, type);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static JButton nut(Container root, String text) {
        JButton found = timNut(root, text);
        if (found == null) throw new IllegalStateException("Khong tim thay nut: " + text);
        return found;
    }

    private static JButton timNut(Container root, String text) {
        for (Component c : root.getComponents()) {
            if (c instanceof JButton b && text.equals(b.getText())) return b;
            if (c instanceof Container) {
                JButton found = timNut((Container) c, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static <T> T edt(Callable<T> action) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) return action.call();
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Exception> error = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try { result.set(action.call()); } catch (Exception e) { error.set(e); }
        });
        if (error.get() != null) throw error.get();
        return result.get();
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS - " : "FAIL - ") + name);
        if (ok) pass++; else fail++;
    }
}
