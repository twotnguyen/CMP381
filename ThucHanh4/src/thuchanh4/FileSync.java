package thuchanh4;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Bai 4.3.3: ghi/doc cung mot tap tin tu nhieu luong co dong bo hoa. */
public class FileSync {

    // Khoa dung chung cho moi doi tuong FileSync trong cung JVM.
    private static final Object KHOA = new Object();

    public void ghi(Path file, String tienTo, int soLuong) {
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            for (int i = 0; i < soLuong; i++) {
                // Khoa theo tung dong: luong doc chi bi chan dung mot dong,
                // khong bao gio doc duoc nua dong dang ghi.
                synchronized (KHOA) {
                    out.write(tienTo + "-" + i);
                    out.newLine();
                    out.flush();
                }
                Thread.yield();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public List<String> doc(Path file) {
        synchronized (KHOA) {
            try {
                return Files.readAllLines(file, StandardCharsets.UTF_8);
            } catch (IOException e) {
                return List.of();
            }
        }
    }

    /** Chay doc lap: 3 luong ghi va 1 luong doc dongbo.txt trong thu muc hien hanh. */
    public static void main(String[] args) throws Exception {
        Path file = Paths.get("dongbo.txt");
        Files.deleteIfExists(file);
        FileSync sync = new FileSync();
        AtomicBoolean vietXong = new AtomicBoolean(false);
        AtomicBoolean coDongLoi = new AtomicBoolean(false);
        Thread doc = new Thread(() -> {
            while (!vietXong.get()) {
                for (String s : sync.doc(file)) {
                    if (!s.matches("w[0-2]-[0-9]+")) {
                        coDongLoi.set(true);
                    }
                }
                Thread.yield();
            }
        }, "FileSync-doc");
        doc.start();
        Thread[] writers = new Thread[3];
        AtomicReference<RuntimeException> loiGhi = new AtomicReference<>();
        for (int i = 0; i < 3; i++) {
            String tienTo = "w" + i;
            writers[i] = new Thread(() -> {
                try {
                    sync.ghi(file, tienTo, 20);
                } catch (RuntimeException e) {
                    loiGhi.compareAndSet(null, e);
                }
            }, "FileSync-" + tienTo);
            writers[i].start();
        }
        for (Thread t : writers) {
            t.join();
        }
        vietXong.set(true);
        doc.join();
        if (loiGhi.get() != null) {
            throw new IOException("Ghi file thất bại", loiGhi.get());
        }
        List<String> dong = sync.doc(file);
        if (coDongLoi.get() || dong.size() != 60) {
            throw new IOException("Đồng bộ thất bại: " + dong.size() + " dòng");
        }
        System.out.println("Đã ghi " + dong.size() + " dòng, đọc đồng bộ " + dong.size() + " dòng");
    }
}
