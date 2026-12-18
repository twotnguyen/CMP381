package thuchanh2;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Bai 2.3.2: tach so nguyen thanh cac mang toi da 100 phan tu, ghi ra Mang.txt. */
public final class MangIO {

    public static final int KICH_THUOC_TOI_DA = 100;

    private MangIO() {
    }

    public static List<int[]> tach(Path file) throws IOException {
        String noiDung = Files.readString(file, StandardCharsets.UTF_8).trim();
        List<int[]> cacMang = new ArrayList<>();
        if (noiDung.isEmpty()) {
            return cacMang;
        }
        int[] boDem = new int[KICH_THUOC_TOI_DA];
        int soLuong = 0;
        for (String token : noiDung.split("[\\s,;]+")) {
            if (token.isEmpty()) {
                continue;
            }
            try {
                boDem[soLuong++] = Integer.parseInt(token);
            } catch (NumberFormatException e) {
                throw new IOException("Phan tu khong phai so nguyen: " + token, e);
            }
            if (soLuong == KICH_THUOC_TOI_DA) {
                cacMang.add(Arrays.copyOf(boDem, soLuong));
                soLuong = 0;
            }
        }
        if (soLuong > 0) {
            cacMang.add(Arrays.copyOf(boDem, soLuong));
        }
        return cacMang;
    }

    public static void ghi(Path file, List<int[]> cacMang) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (int[] mang : cacMang) {
                out.write(Arrays.toString(mang));
                out.newLine();
            }
        }
    }
}
