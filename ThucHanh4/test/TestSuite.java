package thuchanh4;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Test headless cho Bai 4: threads, file writer/reader va dong bo hoa. */
public class TestSuite {

    private static int soPass;
    private static int soFail;

    public static void main(String[] args) throws Exception {
        System.out.println("=== BAI 4 TEST SUITE ===");
        Path tmp = Files.createTempDirectory("cmp381-bai4-");
        try {
            kiemTraBall();
            kiemTraSpamStart421();
            kiemTraBalls();
            kiemTraFileThread(tmp);
            kiemTraDongBo(tmp);
            kiemTraMoRong1();
            kiemTraMoRong2();
            kiemTraForm();
        } finally {
            xoaTam(tmp);
        }
        System.out.println("=== KET QUA: " + soPass + " pass, " + soFail + " fail ===");
        if (soFail > 0) {
            System.exit(1);
        }
    }

    private static void kiemTraBall() throws Exception {
        CanvasGia canvas = new CanvasGia(300, 200);
        Ball b = new Ball(canvas);
        b.draw();
        check("4.2.1 draw(): banh 10x10 hien tai (0,0) tren nen xam",
                canvas.mau(5, 5) == Color.BLACK.getRGB()
                        && canvas.mau(10, 10) == canvas.nen());

        b.move();
        check("4.2.1 move(): doi dung (dx,dy), xoa hinh cu, ve hinh moi",
                docInt(b, "x") == 2 && docInt(b, "y") == 2
                        && docInt(b, "dx") == 2 && docInt(b, "dy") == 2
                        && canvas.mau(1, 5) == canvas.nen()
                        && canvas.mau(7, 7) == Color.BLACK.getRGB());

        CanvasGia bien = new CanvasGia(300, 200);
        Ball cham = new Ball(bien);
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        boolean trongBien = true;
        for (int i = 0; i < 1000; i++) {
            cham.move();
            int x = docInt(cham, "x");
            int y = docInt(cham, "y");
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
            trongBien &= x >= 0 && x <= 290 && y >= 0 && y <= 190
                    && Math.abs(docInt(cham, "dx")) == 2
                    && Math.abs(docInt(cham, "dy")) == 2;
        }
        check("4.2.1 move(): banh nay du 4 canh, luon nam trong canvas",
                trongBien && minX == 0 && maxX == 290 && minY == 0 && maxY == 190);

        Thread goi = Thread.currentThread();
        class BallDem extends Ball {
            int soDraw;
            int soMove;
            boolean dungLuongGoi = true;

            BallDem() {
                super(new JPanel());
            }

            @Override
            public void draw() {
                soDraw++;
                dungLuongGoi &= Thread.currentThread() == goi;
            }

            @Override
            public void move() {
                soMove++;
                dungLuongGoi &= Thread.currentThread() == goi;
            }
        }
        BallDem dem = new BallDem();
        long batDau = System.nanoTime();
        dem.bounce();
        long thoiGian = (System.nanoTime() - batDau) / 1_000_000;
        check("4.2.1 bounce(): 1000 buoc, ngu 5ms, dong bo tren luong goi",
                dem.soDraw == 1 && dem.soMove == 1000 && dem.dungLuongGoi
                        && thoiGian >= 4500);
    }

    /** Balls (4.2.2) la mot Thread theo mau sach: start() thi run() tren luong rieng. */
    private static void kiemTraBalls() throws Exception {
        CanvasBalls canvas = new CanvasBalls();
        canvas.setSize(300, 200);
        Balls b = new Balls(canvas);
        b.draw();
        BufferedImage anh = veCanvas(canvas);
        check("4.2.2 draw(): banh 10x10 hien tai (0,0) tren nen xam",
                anh.getRGB(5, 5) == Color.BLACK.getRGB()
                        && anh.getRGB(10, 10) == new Color(240, 240, 240).getRGB());

        b.move();
        anh = veCanvas(canvas);
        check("4.2.2 move(): doi dung (dx,dy), xoa hinh cu, ve hinh moi",
                docInt(b, "x") == 2 && docInt(b, "y") == 2
                        && docInt(b, "dx") == 2 && docInt(b, "dy") == 2
                        && anh.getRGB(1, 5) == new Color(240, 240, 240).getRGB()
                        && anh.getRGB(7, 7) == Color.BLACK.getRGB());

        // Hai banh chong len nhau: banh nay di chuyen ra xa khong duoc cat mat mot phan cua banh kia.
        CanvasBalls canvasChong = new CanvasBalls();
        canvasChong.setSize(300, 200);
        Balls bDiChuyen = new Balls(canvasChong);
        Balls bDungYen = new Balls(canvasChong);
        datInt(bDiChuyen, "x", 10);
        datInt(bDiChuyen, "y", 10);
        datInt(bDungYen, "x", 10);
        datInt(bDungYen, "y", 10);
        for (int i = 0; i < 10; i++) {
            bDiChuyen.move();
        }
        BufferedImage anhChong = veCanvas(canvasChong);
        check("4.2.2 chong banh: di chuyen mot banh khong cat mat phan banh con lai",
                anhChong.getRGB(15, 15) == Color.BLACK.getRGB()
                        && anhChong.getRGB(35, 35) == Color.BLACK.getRGB());

        CanvasBalls bien = new CanvasBalls();
        bien.setSize(300, 200);
        Balls cham = new Balls(bien);
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        boolean trongBien = true;
        for (int i = 0; i < 1000; i++) {
            cham.move();
            int x = docInt(cham, "x");
            int y = docInt(cham, "y");
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minY = Math.min(minY, y);
            maxY = Math.max(maxY, y);
            trongBien &= x >= 0 && x <= 290 && y >= 0 && y <= 190
                    && Math.abs(docInt(cham, "dx")) == 2
                    && Math.abs(docInt(cham, "dy")) == 2;
        }
        check("4.2.2 move(): banh nay du 4 canh, luon nam trong canvas",
                trongBien && minX == 0 && maxX == 290 && minY == 0 && maxY == 190);

        Thread goi = Thread.currentThread();
        class BallsDem extends Balls {
            int soDraw;
            int soMove;
            Thread luongChay;

            BallsDem(JPanel p) {
                super(p);
            }

            @Override
            public void draw() {
                soDraw++;
                luongChay = Thread.currentThread();
            }

            @Override
            public void move() {
                soMove++;
                luongChay = Thread.currentThread();
            }
        }

        CanvasBalls canvasDem = new CanvasBalls();
        BallsDem dem = new BallsDem(canvasDem);
        int soBanhTruocChay = canvasDem.soBanh();
        long batDau = System.nanoTime();
        dem.start();
        dem.join(9000);
        long thoiGian = (System.nanoTime() - batDau) / 1_000_000;
        check("4.2.2 run(): 1 draw, 5000 move, ngu 1ms tren chinh luong Balls, xong thi go khoi canvas",
                !dem.isAlive() && dem.soDraw == 1 && dem.soMove == 5000
                        && dem.luongChay == dem && dem.luongChay != goi
                        && thoiGian >= 4500
                        && soBanhTruocChay == 1 && canvasDem.soBanh() == 0);

        // Bam Start nhieu lan nhu handler cua form: moi lan mot Balls, start() mot luong moi.
        List<BallsDem> nhieu = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            BallsDem b1 = new BallsDem(new JPanel());
            nhieu.add(b1);
            b1.start();
        }
        for (BallsDem b1 : nhieu) {
            b1.join(9000);
        }
        check("4.2.2 nhieu Balls chay song song: ca 3 luong ket thuc, du 5000 move",
                nhieu.stream().noneMatch(Thread::isAlive)
                        && nhieu.stream().allMatch(b1 -> b1.soDraw == 1 && b1.soMove == 5000));
        Set<Thread> cacLuong = new HashSet<>();
        nhieu.forEach(b1 -> cacLuong.add(b1.luongChay));
        check("4.2.2 moi Balls chay tren mot luong khac nhau, khong dung luong goi",
                cacLuong.size() == 3 && !cacLuong.contains(goi));
    }

    private static void kiemTraFileThread(Path tmp) throws Exception {
        List<Path> files = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            files.add(tmp.resolve("so" + i + ".txt"));
        }
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            Thread t = new Thread(new FileTWrite(files.get(i), 10, new Random(i + 1)), "writer-" + i);
            threads.add(t);
            t.start();
        }
        for (Thread t : threads) {
            t.join(3000);
        }
        check("4.3.1 ca 3 luong writer ket thuc", threads.stream().noneMatch(Thread::isAlive));
        List<String> dong = Files.readAllLines(files.get(0), StandardCharsets.UTF_8);
        check("4.3.1 3 writer tao 3 file, moi file 10 dong",
                files.stream().allMatch(Files::exists)
                        && files.stream().allMatch(p -> docSoDong(p) == 10));
        boolean moiDongHopLe = true;
        for (Path p : files) {
            try {
                moiDongHopLe &= Files.readAllLines(p, StandardCharsets.UTF_8).stream()
                        .allMatch(TestSuite::laSoHopLe);
            } catch (IOException e) {
                moiDongHopLe = false;
            }
        }
        check("4.3.1 moi dong trong ca 3 file la so nguyen 0..999", moiDongHopLe);

        FileTReader reader = new FileTReader(files.get(0));
        Thread doc = new Thread(reader, "reader");
        doc.start();
        doc.join(3000);
        check("4.3.2 reader doc dung 10 dong", !doc.isAlive() && reader.loi() == null
                && reader.docDuoc().equals(dong));

        boolean baFileDung = true;
        for (Path p : files) {
            FileTReader r = new FileTReader(p);
            Thread t = new Thread(r, "reader-" + p.getFileName());
            t.start();
            t.join(3000);
            baFileDung &= !t.isAlive() && r.loi() == null
                    && r.docDuoc().equals(Files.readAllLines(p, StandardCharsets.UTF_8));
        }
        check("4.3.2 3 luong reader doc dung noi dung ca 3 file", baFileDung);

        FileTReader thieu = new FileTReader(tmp.resolve("khong-co.txt"));
        Thread docThieu = new Thread(thieu, "reader-thieu");
        docThieu.start();
        docThieu.join(3000);
        check("4.3.2 file khong ton tai: rong va ghi nhan loi",
                !docThieu.isAlive() && thieu.docDuoc().isEmpty() && thieu.loi() != null);
    }

    private static void kiemTraDongBo(Path tmp) throws Exception {
        Path file = tmp.resolve("dongbo.txt");
        FileSync sync = new FileSync();
        Thread[] threads = new Thread[3];
        for (int i = 0; i < 3; i++) {
            String tienTo = "w" + i;
            threads[i] = new Thread(() -> sync.ghi(file, tienTo, 20), "sync-writer-" + tienTo);
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join(3000);
        }
        check("4.3.3 ca 3 luong writer ket thuc", Arrays.stream(threads).noneMatch(Thread::isAlive));
        List<String> dong = sync.doc(file);
        check("4.3.3 dong bo: 3 writer x 20 dong = 60 dong", dong.size() == 60);
        check("4.3.3 khong co dong nao bi garbled", dong.stream().allMatch(s -> s.matches("w[0-2]-[0-9]+")));
        check("4.3.3 moi writer co dung 20 dong",
                Arrays.asList("w0", "w1", "w2").stream()
                        .allMatch(tienTo -> dong.stream().filter(s -> s.startsWith(tienTo + "-")).count() == 20));
        Set<String> mongDoi = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 20; j++) {
                mongDoi.add("w" + i + "-" + j);
            }
        }
        check("4.3.3 du 60 dong duy nhat, khong mat/trung", new HashSet<>(dong).equals(mongDoi));
        check("4.3.3 doc file khong ton tai tra ve rong", sync.doc(tmp.resolve("khong-co.txt")).isEmpty());

        Path file2 = tmp.resolve("dongbo2.txt");
        FileSync docKhac = new FileSync();
        AtomicBoolean xong = new AtomicBoolean(false);
        AtomicBoolean dongLoi = new AtomicBoolean(false);
        Thread docSong = new Thread(() -> {
            while (!xong.get()) {
                for (String s : docKhac.doc(file2)) {
                    if (!s.matches("w[0-2]-[0-9]+")) {
                        dongLoi.set(true);
                    }
                }
                Thread.yield();
            }
        }, "doc-song");
        docSong.start();
        Thread[] writers2 = new Thread[3];
        for (int i = 0; i < 3; i++) {
            String tienTo = "w" + i;
            writers2[i] = new Thread(() -> sync.ghi(file2, tienTo, 20), "ghi-song-" + tienTo);
            writers2[i].start();
        }
        for (Thread t : writers2) {
            t.join(3000);
        }
        xong.set(true);
        docSong.join(3000);
        List<String> dong2 = sync.doc(file2);
        check("4.3.3 doc song song qua FileSync khac van du 60 dong hop le",
                Arrays.stream(writers2).noneMatch(Thread::isAlive) && !docSong.isAlive()
                        && !dongLoi.get() && new HashSet<>(dong2).equals(mongDoi));
    }

    /**
     * Spam Start trong luc mot luot dang chay (bounce() nam tren EDT) khong duoc
     * xep hang chay them luot: nut tat, click bi bo qua; chay xong bat lai va
     * click luc do moi chay luot tiep. Lop con thay the chayMotLuot bang latch
     * de kiem tra ma khong choi bounce() that.
     */
    private static void kiemTraSpamStart421() throws Exception {
        class FrmDem extends FrmSingleBall {
            volatile int soLuot;
            final CountDownLatch daVaoLuot = new CountDownLatch(1);
            final CountDownLatch choXong = new CountDownLatch(1);

            @Override
            void chayMotLuot() {
                soLuot++;
                daVaoLuot.countDown();
                try {
                    choXong.await(10, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        FrmDem form = new FrmDem();
        Field truongNut = FrmSingleBall.class.getDeclaredField("btnStart");
        truongNut.setAccessible(true);
        JButton btnStart = (JButton) truongNut.get(form);

        Thread luotDau = new Thread(btnStart::doClick, "click-start-luot-dau");
        luotDau.start();
        boolean daVao = form.daVaoLuot.await(5, TimeUnit.SECONDS);
        for (int i = 0; i < 5; i++) {
            btnStart.doClick();
        }
        check("4.2.1 spam Start khi dang chay: nut tat va khong them luot nao",
                daVao && !btnStart.isEnabled() && form.soLuot == 1);

        form.choXong.countDown();
        luotDau.join(5000);
        long han = System.nanoTime() + 2_000_000_000L;
        while (!btnStart.isEnabled() && System.nanoTime() < han) {
            SwingUtilities.invokeAndWait(() -> {
            });
            Thread.sleep(20);
        }
        check("4.2.1 luot hien tai chay xong: nut Start bat lai",
                !luotDau.isAlive() && btnStart.isEnabled() && form.soLuot == 1);

        btnStart.doClick();
        check("4.2.1 bam Start sau khi da xong: moi chay luot tiep theo", form.soLuot == 2);
    }

    /** Bai mo rong 1: 2 luong in xen ke ten-dia chi dung thu tu 1-2-1-2, du lieu mac dinh khop anh mau. */
    private static void kiemTraMoRong1() throws Exception {
        String[] ten = {"An", "Binh"};
        String[] diaChi = {"Hue", "Da Lat"};
        String mongDoi = String.join(System.lineSeparator(),
                "Họ và tên: An", "Địa Chỉ: Hue", "Họ và tên: Binh", "Địa Chỉ: Da Lat")
                + System.lineSeparator();
        boolean dungThuTu = true;
        for (int i = 0; i < 3; i++) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(bo, true, StandardCharsets.UTF_8);
            new MoRong1(ten, diaChi, out, 0).chay();
            out.flush();
            dungThuTu &= mongDoi.equals(bo.toString(StandardCharsets.UTF_8));
        }
        check("Mo rong 1: 2 luong in xen ke ten-dia chi dung thu tu (3 lan chay)", dungThuTu);

        ByteArrayOutputStream boMacDinh = new ByteArrayOutputStream();
        PrintStream outMacDinh = new PrintStream(boMacDinh, true, StandardCharsets.UTF_8);
        new MoRong1(MoRong1.HO_TEN, MoRong1.DIA_CHI, outMacDinh, 0).chay();
        outMacDinh.flush();
        String mongDoiMacDinh = String.join(System.lineSeparator(),
                "Họ và tên: Lê Đình Lâm", "Địa Chỉ: DakLak",
                "Họ và tên: Nguyễn Đình Cẩn", "Địa Chỉ: Hà Nội",
                "Họ và tên: Trần Lê Vân", "Địa Chỉ: Đồng Nai",
                "Họ và tên: Trần Ngọc Kiến Phúc", "Địa Chỉ: Bến Tre",
                "Họ và tên: Nguyễn Văn Hiếu", "Địa Chỉ: Sài Gòn")
                + System.lineSeparator();
        check("Mo rong 1: du lieu mac dinh khop anh mau (10 dong xen ke ten-dia chi)",
                mongDoiMacDinh.equals(boMacDinh.toString(StandardCharsets.UTF_8)));
    }

    /** Bai mo rong 2: so nguyen to di qua luong 2, so con lai qua luong 3; khong bao gio co 1-2-3 hay 1-3-2. */
    private static void kiemTraMoRong2() throws Exception {
        boolean dungBien = !MoRong2.laSoNguyenTo(1) && MoRong2.laSoNguyenTo(2)
                && !MoRong2.laSoNguyenTo(4) && !MoRong2.laSoNguyenTo(91)
                && MoRong2.laSoNguyenTo(97);
        check("Mo rong 2: kiem tra so nguyen to dung o cac bien 1, 2, 4, 91, 97", dungBien);

        int[] dayCoDinh = {13, 16, 14, 2, 1, 4, 100};
        String mongDoi = String.join(System.lineSeparator(),
                "Luồng 1: 13",
                "Luồng 2 - số nguyên tố : 13",
                "Luồng 1: 16",
                "Luồng 3 - chia hết cho 4: 256",
                "Luồng 1: 14",
                "Luồng 3 - không chia hết cho 4: 14",
                "Luồng 1: 2",
                "Luồng 2 - số nguyên tố : 2",
                "Luồng 1: 1",
                "Luồng 3 - không chia hết cho 4: 1",
                "Luồng 1: 4",
                "Luồng 3 - chia hết cho 4: 16",
                "Luồng 1: 100",
                "Luồng 3 - chia hết cho 4: 10000")
                + System.lineSeparator();
        boolean dungThuTu = true;
        for (int i = 0; i < 5; i++) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(bo, true, StandardCharsets.UTF_8);
            new MoRong2(new RandomCoDinh(dayCoDinh), out, dayCoDinh.length, 1).chay();
            out.flush();
            dungThuTu &= mongDoi.equals(bo.toString(StandardCharsets.UTF_8));
        }
        check("Mo rong 2: moi so chi di qua dung mot luong 2 hoac 3, thu tu 1-2/1-3 (5 lan chay)",
                dungThuTu);
    }

    /** Khoi tao tung form trong headless: bat loi som neu .form/.java lech nhau. */
    private static void kiemTraForm() {
        check("form 4.2.1 SingleBall khoi tao", khoiTao(FrmSingleBall::new));
        check("form 4.2.2 MultiBall khoi tao", khoiTao(FrmMultiBall::new));
        check("form 4.3.1 FileTWrite khoi tao", khoiTao(FrmFileTWrite::new));
        check("form 4.3.2 FileTReader khoi tao", khoiTao(FrmFileTReader::new));
        check("form 4.3.3 DongBo khoi tao", khoiTao(FrmDongBo::new));
    }

    private static boolean khoiTao(java.util.concurrent.Callable<Object> tao) {
        try {
            return tao.call() != null;
        } catch (Throwable t) {
            System.out.println("   loi: " + t);
            return false;
        }
    }

    /** Random gia lap: tra cac so co dinh theo thu tu khi MoRong2 goi nextInt(100). */
    private static final class RandomCoDinh extends Random {
        private final int[] cacSo;
        private int viTri;

        RandomCoDinh(int... cacSo) {
            this.cacSo = cacSo;
        }

        @Override
        public int nextInt(int bound) {
            return cacSo[viTri++] - 1;
        }
    }

    /** Canvas gia lap trong bo nho de goi Graphics that ma khong can cua so. */
    private static final class CanvasGia extends JPanel {
        private final BufferedImage anh;

        CanvasGia(int rong, int cao) {
            setSize(rong, cao);
            setBackground(new Color(240, 240, 240));
            anh = new BufferedImage(rong, cao, BufferedImage.TYPE_INT_RGB);
            Graphics g = anh.getGraphics();
            g.setColor(getBackground());
            g.fillRect(0, 0, rong, cao);
            g.dispose();
        }

        @Override
        public Graphics getGraphics() {
            java.awt.Graphics2D g = anh.createGraphics();
            g.setColor(Color.BLACK); // mac dinh cua JPanel
            return g;
        }

        int nen() {
            return getBackground().getRGB();
        }

        int mau(int x, int y) {
            return anh.getRGB(x, y);
        }
    }

    /** Ve canvas ra anh trong bo nho bang dung paintComponent() that cua no. */
    private static BufferedImage veCanvas(CanvasBalls canvas) {
        BufferedImage anh = new BufferedImage(
                canvas.getWidth(), canvas.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics g = anh.getGraphics();
        canvas.paintComponent(g);
        g.dispose();
        return anh;
    }

    private static int docInt(Object doiTuong, String tenTruong) throws Exception {
        Field truong = doiTuong.getClass().getDeclaredField(tenTruong);
        truong.setAccessible(true);
        return truong.getInt(doiTuong);
    }

    private static void datInt(Object doiTuong, String tenTruong, int giaTri) throws Exception {
        Field truong = doiTuong.getClass().getDeclaredField(tenTruong);
        truong.setAccessible(true);
        truong.setInt(doiTuong, giaTri);
    }

    private static boolean laSoHopLe(String s) {
        try {
            int n = Integer.parseInt(s);
            return n >= 0 && n < 1000;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static int docSoDong(Path p) {
        try {
            return Files.readAllLines(p, StandardCharsets.UTF_8).size();
        } catch (IOException e) {
            return -1;
        }
    }

    private static void xoaTam(Path tmp) throws IOException {
        try (Stream<Path> paths = Files.walk(tmp)) {
            List<Path> tatCa = paths.sorted(Comparator.reverseOrder()).toList();
            for (Path p : tatCa) {
                Files.deleteIfExists(p);
            }
        }
    }

    private static void check(String ten, boolean dung) {
        System.out.println((dung ? "PASS - " : "FAIL - ") + ten);
        if (dung) {
            soPass++;
        } else {
            soFail++;
        }
    }
}
