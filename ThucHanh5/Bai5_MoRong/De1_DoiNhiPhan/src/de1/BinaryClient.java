package de1;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * De 1: TCP Client nhap chuoi so nguyen tu ban phim, gui den BinaryServer
 * va in chuoi nhi phan nhan duoc.
 * Neu dang co 1 client khac ket noi toi server, client nay van cho nhap va gui,
 * sau do hien thong bao phai cho va se nhan ket qua ngay khi client truoc exit.
 */
public class BinaryClient {

    /** Nguong (ms) de nhan biet server dang ban phuc vu client khac va in thong bao cho. */
    static final int NGUONG_CHO_MS = 300; // chờ server
    public static final String THONG_BAO_CHO =
            "Đang có 1 client khác kết nối đến server, bạn cần phải chờ...";

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : BinaryServer.DEFAULT_PORT;
        try {
            chayPhien(host, port, System.in, System.out, NGUONG_CHO_MS);
        } catch (IOException e) {
            System.err.println("Lỗi kết nối tới Server (" + host + ":" + port + "): " + e.getMessage());
        }
    }

    /** Chay mot phien client tu luong nhap/xuat bat ky (ho tro ca console lan test). */
    public static void chayPhien(String host, int port, InputStream nhap, PrintStream xuat)
            throws IOException {
        chayPhien(host, port, nhap, xuat, NGUONG_CHO_MS);
    }

    static void chayPhien(String host, int port, InputStream nhap, PrintStream xuat,
            int nguongChoMs) throws IOException {
        if (host == null || host.trim().isEmpty()) {
            throw new IOException("Chưa nhập địa chỉ Server");
        }
        try (Socket socket = new Socket(host.trim(), port)) {
            InputStream serverIn = socket.getInputStream();
            PrintWriter serverOut = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader userIn = new BufferedReader(
                    new InputStreamReader(nhap, StandardCharsets.UTF_8));

            xuat.println("Đã kết nối tới Server " + host + ":" + port);

            while (true) {
                xuat.print("Nhập chuỗi số nguyên (gõ 'exit' để thoát): ");
                xuat.flush();
                String dong = userIn.readLine();
                if (dong == null || BinaryConverter.laLenhThoat(dong)) {
                    serverOut.println("exit");
                    xuat.println("Đã thoát chương trình client.");
                    break;
                }
                serverOut.println(dong);
                String ketQua = docDongCoThongBaoCho(socket, serverIn, xuat, nguongChoMs);
                if (ketQua == null) {
                    xuat.println("Server đã ngắt kết nối.");
                    break;
                }
                xuat.println("Kết quả: " + ketQua);
            }
        }
    }

    /**
     * Doc 1 dong UTF-8 tu server. Neu qua nguongChoMs ma chua co phan hoi
     * (do server dang phuc vu client khac), in thong bao cho va tiep tuc doi
     * cho toi khi nhan duoc ket qua xu ly chuoi vua gui.
     */
    private static String docDongCoThongBaoCho(Socket socket, InputStream in,
            PrintStream xuat, int nguongChoMs) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        boolean daBaoCho = false;
        socket.setSoTimeout(Math.max(50, nguongChoMs)); // chờ server
        try {
            while (true) {
                int b;
                try {
                    b = in.read(); // nhan byte tu server thoat cho
                } catch (SocketTimeoutException e) { // thong bao cho
                    if (!daBaoCho) {
                        xuat.println(THONG_BAO_CHO);
                        daBaoCho = true;
                    }
                    socket.setSoTimeout(0); // tat che do cho - cho vo han
                    continue; // vong lap cho
                }
                if (b == -1) {
                    return bo.size() == 0 ? null : bo.toString(StandardCharsets.UTF_8);
                }
                if (b == '\n') {
                    return bo.toString(StandardCharsets.UTF_8);
                }
                if (b != '\r') {
                    bo.write(b);
                }
            }
        } finally {
            socket.setSoTimeout(0);
        }
    }
}
