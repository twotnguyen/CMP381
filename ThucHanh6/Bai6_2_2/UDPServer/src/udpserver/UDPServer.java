package udpserver;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Bai 6.2.2: UDPServer da luong nhan so1@pheptoan@so2 va tra ve ket qua phep toan. */
public class UDPServer {

    static final int PORT = 1234; // Khai bao Port su dung
    private DatagramSocket socket = null; // Khai bao DatagramSocket de luu ket noi
    private final ExecutorService pool;

    public UDPServer() {
        this(PORT);
    }

    public UDPServer(int port) {
        this.pool = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "udp-calc-worker");
            t.setDaemon(true);
            return t;
        });
        try {
            socket = new DatagramSocket(port);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Khong the mo cong UDP " + port);
        }
    }

    public int getLocalPort() {
        return socket == null ? -1 : socket.getLocalPort();
    }

    public static String tinhToan(String chuoi) {
        if (chuoi == null || chuoi.trim().isEmpty()) {
            return "Lỗi dữ liệu đầu vào";
        }
        try (Scanner sc = new Scanner(chuoi.trim())) {
            sc.useDelimiter("@"); // Cat chuoi theo ky tu @
            if (!sc.hasNext()) {
                return "Lỗi dữ liệu đầu vào";
            }
            int so1 = Integer.parseInt(sc.next().trim()); // Lay so1 la phan truoc chu @ dau tien
            if (!sc.hasNext()) {
                return "Lỗi dữ liệu đầu vào";
            }
            String pheptoan = sc.next().trim(); // Phep toan la phan truoc chu @ thu hai
            if (!sc.hasNext()) {
                return "Lỗi dữ liệu đầu vào";
            }
            int so2 = Integer.parseInt(sc.next().trim()); // so2 la phan sau chu @ thu hai
            if (sc.hasNext()) {
                return "Lỗi dữ liệu đầu vào";
            }
            if (pheptoan.equals("+")) { // Neu phep toan la phep cong
                return (so1 + so2) + "";
            } else if (pheptoan.equals("-")) { // Neu phep toan la phep tru
                return (so1 - so2) + "";
            } else if (pheptoan.equals("*")) { // Neu phep toan la phep nhan
                return (so1 * so2) + "";
            } else if (pheptoan.equals("/")) { // Neu phep toan la phep chia
                if (so2 == 0) {
                    return "Không thể chia cho 0";
                }
                return ((float) so1 / so2) + "";
            }
            return "Phép toán không hợp lệ: " + pheptoan;
        } catch (NumberFormatException e) {
            return "Lỗi dữ liệu đầu vào";
        }
    }

    public void action() {
        if (socket == null) {
            pool.shutdownNow();
            return;
        }
        try {
            System.out.println("Server is listening");
            while (!socket.isClosed()) { // vong lap cho
                DatagramPacket packet = receive(); // Nhan du lieu tu client truyen qua
                final InetAddress host = packet.getAddress(); // Lay thong tin dia chi may client
                final int clientPort = packet.getPort(); // Lay thong tin port may client
                final String duLieu = new String(
                        packet.getData(), packet.getOffset(), packet.getLength(),
                        StandardCharsets.UTF_8).trim();
                if (!duLieu.isEmpty()) {
                    // Xu ly moi yeu cau tren mot luong rieng (multithread)
                    pool.submit(() -> {
                        String ketQua = tinhToan(duLieu);
                        try {
                            send(ketQua, host, clientPort); // Truyen chuoi tra ve cho client
                        } catch (IOException e) {
                            if (!socket.isClosed()) {
                                e.printStackTrace();
                            }
                        }
                    });
                }
            }
        } catch (Exception e) {
            if (!socket.isClosed()) {
                e.printStackTrace();
            }
        } finally {
            stop();
        }
    }

    public void stop() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
        pool.shutdownNow();
    }

    private void send(String chuoi, InetAddress host, int port) throws IOException {
        byte[] buffer = chuoi.getBytes(StandardCharsets.UTF_8); // chuyen chuoi truyen thanh byte
        // Sau do dua chuoi truyen vao goi tin gui di
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, host, port);
        socket.send(packet);
    }

    private DatagramPacket receive() throws IOException {
        byte[] buffer = new byte[65507]; // Khai bao mang byte nhan
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        socket.receive(packet); // Nhan du lieu
        return packet;
    }

    public static void main(String[] args) {
        new UDPServer().action();
    }
}
