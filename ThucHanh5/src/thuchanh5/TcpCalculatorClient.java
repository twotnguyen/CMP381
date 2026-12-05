package thuchanh5;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

/** Bai 5.3.2: client gui hai so nguyen va phep toan, nhan ket qua tu server. */
public final class TcpCalculatorClient {

    private static final int TIMEOUT_MS = 5000;

    private TcpCalculatorClient() {
    }

    public static String tinh(String host, int port, int a, int b, String phepToan)
            throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), TIMEOUT_MS);
            socket.setSoTimeout(TIMEOUT_MS);
            OutputStream out = socket.getOutputStream();
            SocketIO.ghiDong(out, String.valueOf(a));
            SocketIO.ghiDong(out, String.valueOf(b));
            SocketIO.ghiDong(out, phepToan);
            out.flush();
            return SocketIO.docDong(socket.getInputStream());
        }
    }
}
