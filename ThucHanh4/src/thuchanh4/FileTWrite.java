package thuchanh4;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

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
}
