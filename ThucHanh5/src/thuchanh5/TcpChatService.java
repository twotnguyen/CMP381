package thuchanh5;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Bai 5.3.3: dich vu chat TCP theo mo hinh ThreadChat trong sach.
 * Moi cua so mo mot ServerSocket de nhan tin nhan tu may khac; khi gui
 * se ket noi toi dia chi dich (ho tro "host" hoac "host:port") va dong socket.
 */
public class TcpChatService implements Closeable {

    /** Cong mac dinh cho chat TCP (tach khoi 1234/1235 cua bai 5.3.1 va 5.3.2). */
    public static final int DEFAULT_PORT = 1236;
    private static final int TIMEOUT_MS = 3000;

    private final ServerSocket serverSocket;
    private final Consumer<String> khiNhan;
    private volatile boolean dangChay = true;
    private volatile boolean daDong;
    private final Thread luongNhan;

    public TcpChatService(int port, Consumer<String> khiNhan) throws IOException {
        this.khiNhan = Objects.requireNonNull(khiNhan, "khiNhan");
        this.serverSocket = new ServerSocket();
        this.serverSocket.setReuseAddress(true);
        this.serverSocket.bind(new InetSocketAddress(port));
        this.luongNhan = new Thread(this::vongLap, "TcpChatService-" + serverSocket.getLocalPort());
        this.luongNhan.setDaemon(true);
    }

    /**
     * Mo cong lang nghe tu congBatDau; neu cong dang ban (vi du mo 2 cua so chat
     * tren cung 1 may), tu dong thu cac cong ke tiep va cuoi cung lay cong dong.
     */
    public static TcpChatService moCongTuDong(int congBatDau, int soLanThu,
            Consumer<String> khiNhan) throws IOException {
        int thu = Math.max(1, soLanThu);
        for (int i = 0; i < thu; i++) {
            int cong = congBatDau + i;
            if (cong > 65535) {
                break;
            }
            try {
                return new TcpChatService(cong, khiNhan);
            } catch (IOException e) {
                // Cong dang ban: thu cong ke tiep.
            }
        }
        return new TcpChatService(0, khiNhan);
    }

    public int port() {
        return serverSocket.getLocalPort();
    }

    public synchronized void batDau() {
        if (!luongNhan.isAlive() && dangChay) {
            luongNhan.start();
        }
    }

    private void vongLap() {
        while (dangChay) {
            Socket client;
            try {
                client = serverSocket.accept();
            } catch (IOException e) {
                break;
            }
            try (Socket ketNoi = client) {
                ketNoi.setSoTimeout(TIMEOUT_MS);
                InputStream in = ketNoi.getInputStream();
                String dong;
                while ((dong = SocketIO.docDong(in)) != null) {
                    if (!dong.isEmpty()) {
                        try {
                            khiNhan.accept(dong);
                        } catch (RuntimeException e) {
                            // Loi hien thi khong duoc lam dung luong lang nghe.
                        }
                    }
                }
            } catch (IOException e) {
                // Ket noi tu peer bi ngat: bo qua va tiep tuc nhan tin khac.
            }
        }
    }

    /**
     * Gui tin nhan toi diaChi (dang "host" dung congMacDinh, hoac "host:port").
     * Tra ve chuoi da gui dang "nick: noiDung".
     */
    public static String gui(String diaChi, int congMacDinh, String nick, String noiDung)
            throws IOException {
        HostPort dich = phanTichDiaChi(diaChi, congMacDinh);
        if (noiDung == null || noiDung.trim().isEmpty()) {
            throw new IllegalArgumentException("Chưa nhập nội dung tin nhắn");
        }
        String ten = (nick == null || nick.trim().isEmpty()) ? "User" : nick.trim();
        String dongGui = ten + ": " + noiDung.trim().replace("\r\n", " ").replace('\n', ' ');
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(dich.host, dich.port), TIMEOUT_MS);
            socket.setSoTimeout(TIMEOUT_MS);
            OutputStream out = socket.getOutputStream();
            SocketIO.ghiDong(out, dongGui);
            out.flush();
        }
        return dongGui;
    }

    /** Tach "host" hoac "host:port" (ho tro [ipv6]:port). */
    public static HostPort phanTichDiaChi(String diaChi, int congMacDinh) throws IOException {
        if (diaChi == null || diaChi.trim().isEmpty()) {
            throw new UnknownHostException("Chưa nhập IP máy chủ");
        }
        String s = diaChi.trim();
        if (s.startsWith("[")) {
            int dong = s.indexOf(']');
            if (dong < 2) {
                throw new UnknownHostException("Địa chỉ IPv6 không hợp lệ: " + s);
            }
            String host = s.substring(1, dong);
            if (dong + 1 == s.length()) {
                return new HostPort(host, congMacDinh);
            }
            if (s.charAt(dong + 1) != ':') {
                throw new UnknownHostException("Địa chỉ không hợp lệ: " + s);
            }
            int port = docCong(s.substring(dong + 2));
            return new HostPort(host, port);
        }
        int dau = s.indexOf(':');
        int cuoi = s.lastIndexOf(':');
        if (dau > 0 && dau == cuoi) {
            String host = s.substring(0, dau).trim();
            if (host.isEmpty()) {
                throw new UnknownHostException("Chưa nhập IP máy chủ");
            }
            int port = docCong(s.substring(dau + 1).trim());
            return new HostPort(host, port);
        }
        return new HostPort(s, congMacDinh);
    }

    private static int docCong(String chuoi) {
        int port;
        try {
            port = Integer.parseInt(chuoi);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cổng không hợp lệ: " + chuoi);
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Cổng phải trong khoảng 1..65535");
        }
        return port;
    }

    public static final class HostPort {
        public final String host;
        public final int port;

        public HostPort(String host, int port) {
            this.host = host;
            this.port = port;
        }
    }

    public void dong() {
        if (daDong) {
            return;
        }
        daDong = true;
        dangChay = false;
        MultiThreadServer.dongQuiet(serverSocket);
        if (luongNhan.isAlive() && luongNhan != Thread.currentThread()) {
            try {
                luongNhan.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void close() {
        dong();
    }
}
