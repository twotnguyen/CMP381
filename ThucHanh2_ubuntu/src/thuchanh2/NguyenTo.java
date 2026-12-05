package thuchanh2;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Bai mo rong 2: liet ke so trong khoang, loc/ghi/doc cac so nguyen to. */
public final class NguyenTo {

    private NguyenTo() {
    }

    public static boolean laNguyenTo(int n) {
        if (n < 2) {
            return false;
        }
        for (int i = 2; (long) i * i <= n; i++) {
            if (n % i == 0) {
                return false;
            }
        }
        return true;
    }

    public static List<Integer> trongKhoang(int batDau, int ketThuc) {
        if (batDau > ketThuc) {
            throw new IllegalArgumentException(
                    "So bat dau phai nho hon hoac bang so ket thuc");
        }
        List<Integer> ds = new ArrayList<>();
        for (int i = batDau; ; i++) {
            ds.add(i);
            if (i == ketThuc) {
                break;
            }
        }
        return ds;
    }

    public static List<Integer> locNguyenTo(List<Integer> ds) {
        return ds.stream().filter(NguyenTo::laNguyenTo).collect(Collectors.toList());
    }

    public static List<Integer> trongKhoangNguyenTo(int batDau, int ketThuc) {
        return locNguyenTo(trongKhoang(batDau, ketThuc));
    }

    public static void ghi(Path file, List<Integer> ds) throws IOException {
        Files.write(file, ds.stream().map(String::valueOf).collect(Collectors.toList()),
                StandardCharsets.UTF_8);
    }

    public static List<Integer> doc(Path file) throws IOException {
        String noiDung = Files.readString(file, StandardCharsets.UTF_8).trim();
        List<Integer> ds = new ArrayList<>();
        if (noiDung.isEmpty()) {
            return ds;
        }
        for (String token : noiDung.split("[\\s,;]+")) {
            ds.add(Integer.parseInt(token));
        }
        return ds;
    }
}
