package thuchanh5;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

/** Bai 5.3.5: doc thong tin socket cuc bo va socket ket noi toi may chu. */
public final class SocketInfo {

    private SocketInfo() {
    }

    public static String thongTinCucBo() {
        StringBuilder ketQua = new StringBuilder();
        try {
            InetAddress may = InetAddress.getLocalHost();
            ketQua.append("Máy cục bộ: ").append(may.getHostName()).append('\n');
            ketQua.append("Địa chỉ IP: ").append(may.getHostAddress()).append('\n');
        } catch (IOException e) {
            ketQua.append("Máy cục bộ: không xác định\n");
        }
        try (ServerSocket socket = new ServerSocket(0)) {
            ketQua.append("Socket cục bộ: ")
                    .append(socket.getInetAddress().getHostAddress())
                    .append(':')
                    .append(socket.getLocalPort())
                    .append('\n');
            // Socket chi mo tam trong try-with-resources de doc so cong, da dong khi tra ve.
            ketQua.append("Trạng thái: socket tạm đã đóng sau khi đọc thông tin");
        } catch (IOException e) {
            ketQua.append("Socket cục bộ: không mở được");
        }
        return ketQua.toString();
    }

    public static String thongTinKetNoi(String host, int port, int timeoutMs) throws IOException {
        if (host == null || host.trim().isEmpty()) {
            throw new UnknownHostException("Chưa nhập tên miền hoặc địa chỉ IP");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Cổng phải trong khoảng 1..65535");
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host.trim(), port), timeoutMs);
            StringBuilder ketQua = new StringBuilder();
            ketQua.append("Socket cục bộ: ")
                    .append(socket.getLocalAddress().getHostAddress())
                    .append(':')
                    .append(socket.getLocalPort())
                    .append('\n');
            ketQua.append("Socket máy chủ: ")
                    .append(socket.getInetAddress().getHostAddress())
                    .append(':')
                    .append(socket.getPort())
                    .append('\n');
            ketQua.append("Đã kết nối: ").append(socket.isConnected());
            return ketQua.toString();
        }
    }
}
