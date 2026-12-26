package thuchanh5;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;

/** Bai 5.3.1: server da luong nhan chuoi va tra ve chu in hoa. */
public class TcpUpperServer extends MultiThreadServer {

    /** Cong mac dinh giong sach (5.3.1). */
    public static final int PORT = 1234;

    public TcpUpperServer(int port) throws IOException {
        super(port);
    }

    /** Chuyen chuoi thanh chu in hoa, dung chung cho server va test. */
    public static String xuLy(String chuoi) {
        return chuoi.toUpperCase(Locale.ROOT);
    }

    /** Chay server doc lap: java thuchanh5.TcpUpperServer [cong]. */
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : PORT;
        try (TcpUpperServer server = new TcpUpperServer(port)) {
            server.batDau();
            System.out.println("TCP chu hoa dang chay tren cong " + server.port());
            new CountDownLatch(1).await();
        }
    }

    @Override
    protected void xuLy(Socket client) throws IOException {
        InputStream in = client.getInputStream();
        OutputStream out = client.getOutputStream();
        String dong;
        while ((dong = SocketIO.docDong(in)) != null) {
            SocketIO.ghiDong(out, xuLy(dong));
            out.flush();
        }
    }
}
