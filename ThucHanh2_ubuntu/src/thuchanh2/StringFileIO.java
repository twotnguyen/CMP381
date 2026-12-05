package thuchanh2;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Bai 2.2: ghi/doc mot chuoi o che do nhi phan va van ban. */
public final class StringFileIO {

    private StringFileIO() {
    }

    public static void ghiNhiPhan(Path file, String chuoi) throws IOException {
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(file)))) {
            out.write(chuoi.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static String docNhiPhan(Path file) throws IOException {
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(file)))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static void ghiVanBan(Path file, String chuoi) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            out.write(chuoi);
        }
    }

    public static String docVanBan(Path file) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            char[] boDem = new char[1024];
            int soKyTu;
            while ((soKyTu = in.read(boDem)) != -1) {
                sb.append(boDem, 0, soKyTu);
            }
        }
        return sb.toString();
    }
}
