package thuchanh5;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;

/** Bai 5.3.2: server da luong tinh toan hai so nguyen theo phep toan. */
public class TcpCalculatorServer extends MultiThreadServer {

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
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5002;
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
            String dongA = SocketIO.docDong(in);
            if (dongA == null) {
                return;
            }
            String dongB = SocketIO.docDong(in);
            String phepToan = SocketIO.docDong(in);
            if (dongB == null || phepToan == null) {
                return;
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
