package de2;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * De 2: TCP Client cho phep nguoi dung nhap cau lenh "LIST <ten thu muc>",
 * gui den ListServer, nhan danh sach ket qua va hien thi ra man hinh.
 */
public class ListClient {

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : ListServer.DEFAULT_PORT;
        try {
            chayPhien(host, port, System.in, System.out);
        } catch (IOException e) {
            System.err.println("Lỗi kết nối tới Server (" + host + ":" + port + "): " + e.getMessage());
        }
    }

    /** Gui mot lenh don le toi Server va tra ve danh sach cac dong phan hoi. */
    public static List<String> guiMotLenh(String host, int port, String cauLenh) throws IOException {
        if (host == null || host.trim().isEmpty()) {
            throw new IOException("Chưa nhập địa chỉ Server");
        }
        try (Socket socket = new Socket(host.trim(), port)) {
            socket.setSoTimeout(5000);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            out.println(cauLenh);
            List<String> ketQua = docPhanHoi(in);
            out.println("exit");
            return ketQua;
        }
    }

    /** Chay phien tuong tac nhap cau lenh tu luong nhap va hien ket qua ra luong xuat. */
    public static void chayPhien(String host, int port, InputStream nhap, PrintStream xuat)
            throws IOException {
        if (host == null || host.trim().isEmpty()) {
            throw new IOException("Chưa nhập địa chỉ Server");
        }
        try (Socket socket = new Socket(host.trim(), port)) {
            BufferedReader serverIn = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter serverOut = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader userIn = new BufferedReader(
                    new InputStreamReader(nhap, StandardCharsets.UTF_8));

            xuat.println("Đã kết nối tới ListServer " + host + ":" + port);
            while (true) {
                xuat.print("Nhập câu lệnh (LIST <tên thư mục>, gõ 'exit' để thoát): ");
                xuat.flush();
                String cauLenh = userIn.readLine();
                if (cauLenh == null || DirectoryLister.laLenhThoat(cauLenh)) {
                    serverOut.println("exit");
                    xuat.println("Đã thoát chương trình client.");
                    break;
                }
                serverOut.println(cauLenh);
                List<String> phanHoi = docPhanHoi(serverIn);
                if (phanHoi == null) {
                    xuat.println("Server đã đóng kết nối.");
                    break;
                }
                for (String dong : phanHoi) {
                    xuat.println(dong);
                }
            }
        }
    }

    private static List<String> docPhanHoi(BufferedReader in) throws IOException {
        String demDong = in.readLine();
        if (demDong == null) {
            return null;
        }
        int soDong;
        try {
            soDong = Integer.parseInt(demDong.trim());
        } catch (NumberFormatException e) {
            throw new IOException("Phản hồi từ Server không hợp lệ: " + demDong);
        }
        List<String> ketQua = new ArrayList<>(Math.max(0, soDong));
        for (int i = 0; i < soDong; i++) {
            String dong = in.readLine();
            if (dong == null) {
                throw new IOException("Server đóng kết nối giữa chừng");
            }
            ketQua.add(dong);
        }
        return ketQua;
    }
}
