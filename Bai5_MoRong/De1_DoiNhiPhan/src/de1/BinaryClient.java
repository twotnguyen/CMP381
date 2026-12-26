package de1;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * De 1: TCP Client nhap chuoi so nguyen tu ban phim, gui den BinaryServer
 * va in chuoi nhi phan nhan duoc. Nhap "exit" de thoat client.
 */
public class BinaryClient {

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : BinaryServer.DEFAULT_PORT;
        try {
            chayPhien(host, port, System.in, System.out);
        } catch (IOException e) {
            System.err.println("Lỗi kết nối tới Server (" + host + ":" + port + "): " + e.getMessage());
        }
    }

    /** Chay mot phien client tu luong nhap/xuat bat ky (ho tro ca console lan test). */
    public static void chayPhien(String host, int port, InputStream nhap, PrintStream xuat)
            throws IOException {
        if (host == null || host.trim().isEmpty()) {
            throw new IOException("Chưa nhập địa chỉ Server");
        }
        xuat.println("Đang kết nối tới Server " + host + ":" + port
                + " (nếu có client khác đang kết nối, vui lòng chờ)...");
        try (Socket socket = new Socket(host.trim(), port)) {
            BufferedReader serverIn = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter serverOut = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader userIn = new BufferedReader(
                    new InputStreamReader(nhap, StandardCharsets.UTF_8));

            // Doi den khi Server chap nhan phuc vu phien nay.
            String tinHieu = serverIn.readLine();
            if (!BinaryServer.READY_SIGNAL.equals(tinHieu)) {
                xuat.println("Server đã đóng kết nối.");
                return;
            }
            xuat.println("Đã kết nối tới Server!");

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
                String ketQua = serverIn.readLine();
                if (ketQua == null) {
                    xuat.println("Server đã ngắt kết nối.");
                    break;
                }
                xuat.println("Kết quả: " + ketQua);
            }
        }
    }
}
