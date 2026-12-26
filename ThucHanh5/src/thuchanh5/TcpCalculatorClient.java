package thuchanh5;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;

/** Bai 5.3.2: client gui hai so nguyen va phep toan, nhan ket qua tu server. */
public final class TcpCalculatorClient {

    private static final int TIMEOUT_MS = 5000;

    private TcpCalculatorClient() {
    }

    public static String tinh(String host, int port, int a, int b, String phepToan)
            throws IOException {
        if (host == null || host.trim().isEmpty()) {
            throw new UnknownHostException("Chưa nhập địa chỉ máy chủ");
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host.trim(), port), TIMEOUT_MS);
            socket.setSoTimeout(TIMEOUT_MS);
            OutputStream out = socket.getOutputStream();
            // Theo giao thuc sach: ghep so1@pheptoan@so2.
            SocketIO.ghiDong(out, a + "@" + phepToan + "@" + b);
            out.flush();
            return SocketIO.docDong(socket.getInputStream());
        }
    }
}
