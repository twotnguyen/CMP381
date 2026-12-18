package thuchanh4;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

/** Bai 4.3.1: luong ghi day so ngau nhien vao tap tin. */
public class FileTWrite implements Runnable {

    private final Path file;
    private final int soLuong;
    private final Random random;

    public FileTWrite(Path file, int soLuong, Random random) {
        this.file = file;
        this.soLuong = soLuong;
        this.random = random;
    }

    @Override
    public void run() {
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (int i = 0; i < soLuong; i++) {
                out.write(Integer.toString(random.nextInt(1000)));
                out.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Chay doc lap: tao 3 luong ghi so1.txt..so3.txt trong thu muc hien hanh. */
    public static void main(String[] args) throws Exception {
        Thread[] threads = new Thread[3];
        AtomicReference<Throwable> loi = new AtomicReference<>();
        for (int i = 0; i < 3; i++) {
            int so = i + 1;
            Path file = Paths.get("so" + so + ".txt");
            threads[i] = new Thread(() -> {
                try {
                    new FileTWrite(file, 10, new Random()).run();
                } catch (Throwable ex) {
                    loi.compareAndSet(null, ex);
                }
            }, "FileTWrite-" + so);
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        if (loi.get() != null) {
            throw new IOException("Ghi file thất bại", loi.get());
        }
        System.out.println("Đã ghi 3 file: so1.txt, so2.txt, so3.txt");
    }
}
