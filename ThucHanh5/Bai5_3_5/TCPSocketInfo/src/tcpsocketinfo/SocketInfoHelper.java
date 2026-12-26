package tcpsocketinfo;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

/** Bai 5.3.5: doc thong tin socket may cuc bo va socket ket noi cong 80. */
public final class SocketInfoHelper {

    private SocketInfoHelper() {
    }

    public static String thongTinCucBo() {
        StringBuilder kq = new StringBuilder();
        try {
            InetAddress may = InetAddress.getLocalHost();
            kq.append("Máy cục bộ: ").append(may.getHostName()).append('\n');
            kq.append("Địa chỉ IP: ").append(may.getHostAddress()).append('\n');
        } catch (IOException e) {
            kq.append("Máy cục bộ: không xác định\n");
        }
        try (ServerSocket socket = new ServerSocket(0)) {
            kq.append("Socket cục bộ: ")
                    .append(socket.getInetAddress().getHostAddress())
                    .append(':')
                    .append(socket.getLocalPort())
                    .append('\n');
            kq.append("Trạng thái: socket tạm đã đóng sau khi đọc thông tin");
        } catch (IOException e) {
            kq.append("Socket cục bộ: không mở được");
        }
        return kq.toString();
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
            StringBuilder kq = new StringBuilder();
            kq.append("Socket cục bộ: ")
                    .append(socket.getLocalAddress().getHostAddress())
                    .append(':')
                    .append(socket.getLocalPort())
                    .append('\n');
            kq.append("Socket máy chủ: ")
                    .append(socket.getInetAddress().getHostAddress())
                    .append(':')
                    .append(socket.getPort())
                    .append('\n');
            kq.append("Đã kết nối: ").append(socket.isConnected());
            return kq.toString();
        }
    }
}
