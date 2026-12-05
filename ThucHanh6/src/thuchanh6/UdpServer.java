package thuchanh6;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Bai 6.2.1: server UDP da luong, moi goi tin duoc xu ly tren mot luong rieng. */
public class UdpServer implements AutoCloseable {

    /** Ham xu ly yeu cau cua client va tra ve noi dung phan hoi. */
    public interface XuLy {
        String xuLy(String yeuCau);
    }

    private static final int THOI_GIAN_CHO = 200;

    private final DatagramSocket socket;
    private final XuLy xuLy;
    private final List<Thread> luongKhach = new ArrayList<>();
    private volatile boolean dangChay;
    private Thread luongNhan;

    public UdpServer(int cong) throws IOException {
        this(cong, UdpServer::chuHoa);
    }

    public UdpServer(int cong, XuLy xuLy) throws IOException {
        this.socket = new DatagramSocket(cong);
        this.socket.setSoTimeout(THOI_GIAN_CHO);
        this.xuLy = xuLy;
    }

    public int cong() {
        return socket.getLocalPort();
    }

    public synchronized void start() {
        if (luongNhan != null) {
            return;
        }
        dangChay = true;
        luongNhan = new Thread(this::vongNhan, "udp-server-" + cong());
        luongNhan.setDaemon(true);
        luongNhan.start();
    }

    private void vongNhan() {
        byte[] dem = new byte[65507];
        while (dangChay) {
            DatagramPacket goi = new DatagramPacket(dem, dem.length);
            try {
                socket.receive(goi);
            } catch (SocketTimeoutException e) {
                continue;
            } catch (IOException e) {
                break;
            }
            byte[] duLieu = Arrays.copyOfRange(goi.getData(), goi.getOffset(),
                    goi.getOffset() + goi.getLength());
            InetAddress diaChi = goi.getAddress();
            int congKhach = goi.getPort();
            Thread khach = new Thread(() -> traLoi(duLieu, diaChi, congKhach),
                    "udp-khach-" + congKhach);
            khach.setDaemon(true);
            synchronized (luongKhach) {
                luongKhach.add(khach);
            }
            khach.start();
        }
    }

    private void traLoi(byte[] duLieu, InetAddress diaChi, int congKhach) {
        try {
            String yeuCau = new String(duLieu, StandardCharsets.UTF_8);
            byte[] phanHoi = xuLy.xuLy(yeuCau).getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(phanHoi, phanHoi.length, diaChi, congKhach));
        } catch (IOException e) {
            // Socket da dong hoac client khong con nhan duoc.
        }
    }

    @Override
    public synchronized void close() {
        dangChay = false;
        socket.close();
        join(luongNhan);
        luongNhan = null;
        List<Thread> khach;
        synchronized (luongKhach) {
            khach = new ArrayList<>(luongKhach);
            luongKhach.clear();
        }
        for (Thread t : khach) {
            join(t);
        }
    }

    private static void join(Thread t) {
        if (t == null) {
            return;
        }
        try {
            t.join(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static String chuHoa(String s) {
        return s.toUpperCase(Locale.ROOT);
    }

    /** Chay server doc lap: tham so 1 la port, tham so 2 la "tinh" de chay may tinh. */
    public static void main(String[] args) throws Exception {
        int cong = args.length > 0 ? Integer.parseInt(args[0]) : 1234;
        XuLy xuLy = args.length > 1 && "tinh".equals(args[1])
                ? PhepTinh::tinh
                : UdpServer::chuHoa;
        UdpServer server = new UdpServer(cong, xuLy);
        server.start();
        System.out.println("UDP server dang chay o cong " + cong);
        Runtime.getRuntime().addShutdownHook(new Thread(server::close));
        Thread.currentThread().join();
    }
}
