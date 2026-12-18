package thuchanh4;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/** Bai 4.3.3: ghi/doc cung mot tap tin tu nhieu luong co dong bo hoa. */
public class FileSync {

    private final Object khoa = new Object();

    public void ghi(Path file, String tienTo, int soLuong) {
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            for (int i = 0; i < soLuong; i++) {
                // Khoa theo tung dong: luong doc chi bi chan dung mot dong,
                // khong bao gio doc duoc nua dong dang ghi.
                synchronized (khoa) {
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
        synchronized (khoa) {
            try {
                return Files.readAllLines(file, StandardCharsets.UTF_8);
            } catch (IOException e) {
                return List.of();
            }
        }
    }
}
