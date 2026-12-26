package udpserver;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Bai 6.2.1: UDPServer da luong nhan chuoi tu client va tra ve chu in hoa. */
public class UDPServer {

    static final int PORT = 1234; // Khai bao Port su dung
    private DatagramSocket socket = null; // Khai bao DatagramSocket de luu ket noi
    private final ExecutorService pool;

    public UDPServer() {
        this(PORT);
    }

    public UDPServer(int port) {
        this.pool = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "udp-upper-worker");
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

    public static String xuLyChuoi(String chuoi) {
        if (chuoi == null) {
            return "";
        }
        return chuoi.trim().toUpperCase();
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
                        StandardCharsets.UTF_8);
                // Xu ly moi goi tin tren mot luong rieng (multithread)
                pool.submit(() -> {
                    String chuoi = xuLyChuoi(duLieu); // Chuyen thanh chu in hoa
                    if (!chuoi.isEmpty()) {
                        try {
                            send(chuoi, host, clientPort);
                        } catch (IOException e) {
                            if (!socket.isClosed()) {
                                e.printStackTrace();
                            }
                        }
                    }
                });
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
        byte[] buffer = chuoi.getBytes(StandardCharsets.UTF_8); // chuyen chuoi thanh byte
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
