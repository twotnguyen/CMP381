package thuchanh4;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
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

    private static void kiemTraBall() {
        Ball b = new Ball(10, 10, 2, 3, 300, 200, 20);
        b.buoc();
        check("4.2.1 buoc di chuyen dung huong", b.viTriX() == 12 && b.viTriY() == 13);

        Ball cham = new Ball(278, 100, 5, 0, 300, 200, 20);
        cham.buoc();
        check("4.2.1 cham bien thi doi huong",
                cham.viTriX() == 277 && cham.vanTocX() == -5);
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
        List<String> dong = Files.readAllLines(files.get(0), StandardCharsets.UTF_8);
        check("4.3.1 3 writer tao 3 file, moi file 10 dong",
                files.stream().allMatch(Files::exists)
                        && files.stream().allMatch(p -> docSoDong(p) == 10));
        check("4.3.1 moi dong la so nguyen 0..999", dong.stream().allMatch(TestSuite::laSoHopLe));

        FileTReader reader = new FileTReader(files.get(0));
        Thread doc = new Thread(reader, "reader");
        doc.start();
        doc.join(3000);
        check("4.3.2 reader doc dung 10 dong", reader.docDuoc().equals(dong));

        FileTReader thieu = new FileTReader(tmp.resolve("khong-co.txt"));
        Thread docThieu = new Thread(thieu, "reader-thieu");
        docThieu.start();
        docThieu.join(3000);
        check("4.3.2 file khong ton tai tra ve danh sach rong", thieu.docDuoc().isEmpty());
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
        List<String> dong = sync.doc(file);
        check("4.3.3 dong bo: 3 writer x 20 dong = 60 dong", dong.size() == 60);
        check("4.3.3 khong co dong nao bi garbled", dong.stream().allMatch(s -> s.matches("w[0-2]-[0-9]+")));
        check("4.3.3 moi writer co dung 20 dong",
                Arrays.asList("w0", "w1", "w2").stream()
                        .allMatch(tienTo -> dong.stream().filter(s -> s.startsWith(tienTo + "-")).count() == 20));
        check("4.3.3 doc file khong ton tai tra ve rong", sync.doc(tmp.resolve("khong-co.txt")).isEmpty());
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
