package thuchanh4;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Bai 4.3.2: luong doc noi dung tap tin. */
public class FileTReader implements Runnable {

    private final Path file;
    private final List<String> ketQua = Collections.synchronizedList(new ArrayList<>());

    public FileTReader(Path file) {
        this.file = file;
    }

    @Override
    public void run() {
        try {
            ketQua.addAll(Files.readAllLines(file, StandardCharsets.UTF_8));
        } catch (IOException e) {
            ketQua.clear();
        }
    }

    public List<String> docDuoc() {
        synchronized (ketQua) {
            return List.copyOf(ketQua);
        }
    }
}
