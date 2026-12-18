package thuchanh4;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Bai 4.3.2: luong doc noi dung tap tin. */
public class FileTReader implements Runnable {

    private final Path file;
    private final List<String> ketQua = Collections.synchronizedList(new ArrayList<>());
    private volatile IOException loi;

    public FileTReader(Path file) {
        this.file = file;
    }

    @Override
    public void run() {
        try {
            ketQua.addAll(Files.readAllLines(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            ketQua.clear();
            loi = e;
        }
    }

    /** Loi doc file (neu co) de tang goi hien thi thay vi bao "0 dong". */
    public IOException loi() {
        return loi;
    }

    public List<String> docDuoc() {
        synchronized (ketQua) {
            return List.copyOf(ketQua);
        }
    }

    /** Chay doc lap: tao 3 luong doc va in noi dung so1.txt..so3.txt. */
    public static void main(String[] args) throws Exception {
        FileTReader[] readers = new FileTReader[3];
        Thread[] threads = new Thread[3];
        for (int i = 0; i < 3; i++) {
            readers[i] = new FileTReader(Paths.get("so" + (i + 1) + ".txt"));
            threads[i] = new Thread(readers[i], "FileTReader-" + (i + 1));
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }
        boolean coLoi = false;
        for (int i = 0; i < readers.length; i++) {
            System.out.println("=== so" + (i + 1) + ".txt ===");
            if (readers[i].loi() != null) {
                System.err.println("Lỗi đọc so" + (i + 1) + ".txt: " + readers[i].loi());
                coLoi = true;
            }
            for (String s : readers[i].docDuoc()) {
                System.out.println(s);
            }
        }
        if (coLoi) {
            throw new IOException("Một hoặc nhiều file đọc lỗi");
        }
    }
}
