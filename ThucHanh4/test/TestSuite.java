package thuchanh4;

import java.io.IOException;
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
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

/** Test headless cho Bai 4: threads, file writer/reader va dong bo hoa. */
public class TestSuite {

    private static int soPass;
    private static int soFail;

    public static void main(String[] args) throws Exception {
        System.out.println("=== BAI 4 TEST SUITE ===");
        Path tmp = Files.createTempDirectory("cmp381-bai4-");
        try {
            kiemTraBall();
            kiemTraBalls();
            kiemTraFileThread(tmp);
            kiemTraDongBo(tmp);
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
        Ball b = new Ball(10, 10, 2, 3, 300, 200, 20);
        b.buoc();
        check("4.2.1 buoc di chuyen dung huong", b.viTriX() == 12 && b.viTriY() == 13);

        Ball cham = new Ball(278, 100, 5, 0, 300, 200, 20);
        cham.buoc();
        check("4.2.1 cham bien thi doi huong",
                cham.viTriX() == 277 && cham.vanTocX() == -5);

        Ball traiTren = new Ball(0, 0, -2, -3, 300, 200, 20);
        traiTren.buoc();
        check("4.2.1 cham bien trai/tren doi huong dung",
                traiTren.viTriX() == 2 && traiTren.viTriY() == 3
                        && traiTren.vanTocX() == 2 && traiTren.vanTocY() == 3);
        Ball duoi = new Ball(10, 185, 0, 5, 300, 200, 20);
        duoi.buoc();
        check("4.2.1 cham bien duoi doi huong dung",
                duoi.viTriY() == 170 && duoi.vanTocY() == -5);

        Ball song = new Ball(50, 80, 3, 2, 300, 200, 20);
        song.batDau();
        long han = System.nanoTime() + 2_000_000_000L;
        int x0 = song.viTriX();
        while (song.viTriX() == x0 && System.nanoTime() < han) {
            Thread.sleep(10);
        }
        check("4.2.1 batDau chay banh tren luong rieng", song.viTriX() != x0);
        song.dung();
        int x1 = song.viTriX();
        Thread.sleep(80);
        check("4.2.1 dung() lam banh dung han", song.viTriX() == x1);
        song.batDau();
        han = System.nanoTime() + 2_000_000_000L;
        while (song.viTriX() == x1 && System.nanoTime() < han) {
            Thread.sleep(10);
        }
        check("4.2.1 batDau lai sau dung hoat dong", song.viTriX() != x1);
        song.dung();
    }

    private static void kiemTraBalls() {
        Balls balls = new Balls(300, 200);
        balls.them();
        balls.them();
        balls.them();
        check("4.2.2 them 3 banh", balls.soBanh() == 3);

        balls.batDau();
        check("4.2.2 batDau dat co dang chay", balls.dangChay());
        balls.dung();
        check("4.2.2 dung tat ca banh", !balls.dangChay());
        balls.them();
        check("4.2.2 them banh sau khi dung -> 4 banh", balls.soBanh() == 4);
        balls.batDau();
        check("4.2.2 batDau lai sau dung -> dang chay", balls.dangChay());
        balls.dung();
        check("4.2.2 dung lai lan hai -> tat ca dung", !balls.dangChay());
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
