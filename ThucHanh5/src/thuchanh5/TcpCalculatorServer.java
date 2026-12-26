package thuchanh5;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;

/** Bai 5.3.2: server da luong tinh toan hai so nguyen theo phep toan. */
public class TcpCalculatorServer extends MultiThreadServer {

    /** Cong mac dinh (tach khoi 1234 cua bai 5.3.1 de mo dong thoi trong ThucHanh5). */
    public static final int PORT = 1235;
    public static final String LOI_CHIA_ZERO = "Không thể chia cho 0";
    public static final String LOI_PHEP_TOAN = "Phép toán không hợp lệ";
    public static final String LOI_SO_NGUYEN = "Số nguyên không hợp lệ";

    public TcpCalculatorServer(int port) throws IOException {
        super(port);
    }

    /** Tinh ket qua va tra ve chuoi loi ro rang khi du lieu khong hop le. */
    public static String tinh(int a, int b, String phepToan) {
        if (phepToan == null) {
            return LOI_PHEP_TOAN;
        }
        switch (phepToan.trim()) {
            case "+":
                return String.valueOf(a + b);
            case "-":
                return String.valueOf(a - b);
            case "*":
                return String.valueOf(a * b);
            case "/":
                if (b == 0) {
                    return LOI_CHIA_ZERO;
                }
                // Giong code mau trong sach: phep chia tra ve so thuc (float).
                return Float.toString((float) a / b);
            default:
                return LOI_PHEP_TOAN;
        }
    }

    /** Chay server doc lap: java thuchanh5.TcpCalculatorServer [cong]. */
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : PORT;
        try (TcpCalculatorServer server = new TcpCalculatorServer(port)) {
            server.batDau();
            System.out.println("May tinh TCP dang chay tren cong " + server.port());
            new CountDownLatch(1).await();
        }
    }

    @Override
    protected void xuLy(Socket client) throws IOException {
        InputStream in = client.getInputStream();
        OutputStream out = client.getOutputStream();
        while (true) {
            String dong1 = SocketIO.docDong(in);
            if (dong1 == null) {
                return;
            }
            String dongA;
            String dongB;
            String phepToan;
            if (dong1.contains("@")) {
                // Giao thuc trong sach: so1@pheptoan@so2 tren 1 dong.
                String[] phan = dong1.trim().split("@", -1);
                if (phan.length != 3) {
                    SocketIO.ghiDong(out, LOI_SO_NGUYEN);
                    out.flush();
                    continue;
                }
                dongA = phan[0];
                phepToan = phan[1];
                dongB = phan[2];
            } else {
                // Ho tro ca dang 3 dong (so1 / so2 / phepToan).
                dongA = dong1;
                dongB = SocketIO.docDong(in);
                phepToan = SocketIO.docDong(in);
                if (dongB == null || phepToan == null) {
                    return;
                }
            }
            String ketQua;
            try {
                int a = Integer.parseInt(dongA.trim());
                int b = Integer.parseInt(dongB.trim());
                ketQua = tinh(a, b, phepToan);
            } catch (NumberFormatException e) {
                ketQua = LOI_SO_NGUYEN;
            }
            SocketIO.ghiDong(out, ketQua);
            out.flush();
        }
    }
}
