package thuchanh2;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Bai 2.2: ghi/doc day so ngau nhien o che do nhi phan va van ban. */
public final class SoNgauNhienIO {

    private SoNgauNhienIO() {
    }

    public static int[] ghiNhiPhan(Path file, int n, Random random) throws IOException {
        kiemTraSoLuong(n);
        int[] so = taoSo(n, random);
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.writeInt(so.length);
            for (int value : so) {
                out.writeInt(value);
            }
        }
        return so;
    }

    public static int[] docNhiPhan(Path file) throws IOException {
        List<Integer> so = new ArrayList<>();
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            try {
                int n = in.readInt();
                if (n < 0) {
                    throw new IOException("So luong khong hop le: " + n);
                }
                for (int i = 0; i < n; i++) {
                    so.add(in.readInt());
                }
            } catch (EOFException e) {
                throw new IOException("File nhi phan khong du du lieu", e);
            }
        }
        return toArray(so);
    }

    public static int[] ghiVanBan(Path file, int n, Random random) throws IOException {
        kiemTraSoLuong(n);
        int[] so = taoSo(n, random);
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (int value : so) {
                out.write(Integer.toString(value));
                out.newLine();
            }
        }
        return so;
    }

    public static int[] docVanBan(Path file) throws IOException {
        List<Integer> so = new ArrayList<>();
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String dong;
            while ((dong = in.readLine()) != null) {
                if (!dong.trim().isEmpty()) {
                    try {
                        so.add(Integer.parseInt(dong.trim()));
                    } catch (NumberFormatException e) {
                        throw new IOException("Dong khong phai so nguyen: " + dong.trim(), e);
                    }
                }
            }
        }
        return toArray(so);
    }

    private static void kiemTraSoLuong(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("So luong phia tren 0");
        }
    }

    private static int[] taoSo(int n, Random random) {
        int[] so = new int[n];
        for (int i = 0; i < n; i++) {
            so[i] = random.nextInt(1000);
        }
        return so;
    }

    private static int[] toArray(List<Integer> so) {
        int[] ketQua = new int[so.size()];
        for (int i = 0; i < so.size(); i++) {
            ketQua[i] = so.get(i);
        }
        return ketQua;
    }

    public static String hienThi(int[] so) {
        return Arrays.toString(so);
    }
}
