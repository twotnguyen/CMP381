package thuchanh5;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;

/** Bai 5.3.1: client gui mot chuoi va nhan ket qua chu in hoa. */
public final class TcpUpperClient {

    private static final int TIMEOUT_MS = 5000;

    private TcpUpperClient() {
    }

    public static String gui(String host, int port, String chuoi) throws IOException {
        if (host == null || host.trim().isEmpty()) {
            throw new UnknownHostException("Chưa nhập địa chỉ máy chủ");
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host.trim(), port), TIMEOUT_MS);
            socket.setSoTimeout(TIMEOUT_MS);
            OutputStream out = socket.getOutputStream();
            SocketIO.ghiDong(out, chuoi);
            out.flush();
            return SocketIO.docDong(socket.getInputStream());
        }
    }
}
