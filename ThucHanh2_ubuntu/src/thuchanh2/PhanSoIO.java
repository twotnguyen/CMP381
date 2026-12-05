package thuchanh2;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/** Bai 2.3.1: ghi phan so ra phanso.dat, doc lai va loc mau so nguyen to. */
public final class PhanSoIO {

    private PhanSoIO() {
    }

    public static List<PhanSo> taoVaGhi(Path file, int n, Random random) throws IOException {
        if (n <= 0) {
            throw new IllegalArgumentException("So luong phai lon hon 0");
        }
        List<PhanSo> ds = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            ds.add(new PhanSo(1 + random.nextInt(99), 2 + random.nextInt(99)));
        }
        ghi(file, ds);
        return ds;
    }

    public static List<PhanSo> taoNgauNhien(int n, int giaTriLonNhat, Random random) {
        if (n <= 0) {
            throw new IllegalArgumentException("So luong phai lon hon 0");
        }
        if (giaTriLonNhat < 1) {
            throw new IllegalArgumentException("Gia tri lon nhat phai lon hon 0");
        }
        List<PhanSo> ds = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            ds.add(new PhanSo(1 + random.nextInt(giaTriLonNhat),
                    1 + random.nextInt(giaTriLonNhat)));
        }
        return ds;
    }

    public static void ghi(Path file, List<PhanSo> ds) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(Files.newOutputStream(file)))) {
            for (PhanSo p : ds) {
                out.writeObject(p);
            }
        }
    }

    public static List<PhanSo> doc(Path file) throws IOException, ClassNotFoundException {
        List<PhanSo> ds = new ArrayList<>();
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            while (true) {
                try {
                    ds.add((PhanSo) in.readObject());
                } catch (EOFException e) {
                    break;
                }
            }
        }
        return ds;
    }

    public static List<PhanSo> locMauNguyenTo(List<PhanSo> ds) {
        return ds.stream().filter(PhanSo::coMauNguyenTo).collect(Collectors.toList());
    }
}
