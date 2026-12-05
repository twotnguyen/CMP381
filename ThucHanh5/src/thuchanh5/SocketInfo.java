package thuchanh5;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

/** Bai 5.3.5: doc thong tin socket cuc bo va socket ket noi toi may chu. */
public final class SocketInfo {

    private SocketInfo() {
    }

    public static String thongTinCucBo() {
        StringBuilder ketQua = new StringBuilder();
        try {
            InetAddress may = InetAddress.getLocalHost();
            ketQua.append("May cuc bo: ").append(may.getHostName()).append('\n');
            ketQua.append("Dia chi IP: ").append(may.getHostAddress()).append('\n');
        } catch (IOException e) {
            ketQua.append("May cuc bo: khong xac dinh\n");
        }
        try (ServerSocket socket = new ServerSocket(0)) {
            ketQua.append("Socket cuc bo: ")
                    .append(socket.getInetAddress().getHostAddress())
                    .append(':')
                    .append(socket.getLocalPort())
                    .append('\n');
            ketQua.append("Trang thai: dang mo va cho ket noi");
        } catch (IOException e) {
            ketQua.append("Socket cuc bo: khong mo duoc");
        }
        return ketQua.toString();
    }

    public static String thongTinKetNoi(String host, int port, int timeoutMs) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            StringBuilder ketQua = new StringBuilder();
            ketQua.append("Socket cuc bo: ")
                    .append(socket.getLocalAddress().getHostAddress())
                    .append(':')
                    .append(socket.getLocalPort())
                    .append('\n');
            ketQua.append("Socket may chu: ")
                    .append(socket.getInetAddress().getHostAddress())
                    .append(':')
                    .append(socket.getPort())
                    .append('\n');
            ketQua.append("Da ket noi: ").append(socket.isConnected());
            return ketQua.toString();
        }
    }
}
