package thuchanh6;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/** Bai 6.2.3: mot peer chat UDP, vua gui vua nhan tren cung mot socket. */
public class ChatPeer implements AutoCloseable {

    /** Nhan noi dung khi co goi tin chat den. */
    public interface Nhan {
        void nhan(String noiDung);
    }

    private static final int THOI_GIAN_CHO = 200;

    private final DatagramSocket socket;
    private volatile boolean dangChay;
    private Thread luongNhan;

    public ChatPeer(int cong) throws IOException {
        this.socket = new DatagramSocket(cong);
        this.socket.setSoTimeout(THOI_GIAN_CHO);
    }

    public int cong() {
        return socket.getLocalPort();
    }

    public synchronized void start(Nhan nhan) {
        if (luongNhan != null) {
            return;
        }
        dangChay = true;
        luongNhan = new Thread(() -> vongNhan(nhan), "chat-nhan-" + cong());
        luongNhan.setDaemon(true);
        luongNhan.start();
    }

    private void vongNhan(Nhan nhan) {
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
            String noiDung = new String(goi.getData(), goi.getOffset(), goi.getLength(),
                    StandardCharsets.UTF_8);
            nhan.nhan(noiDung);
        }
    }

    public void gui(String noiDung, String host, int cong) throws IOException {
        if (host == null || host.isBlank()) {
            throw new IOException("địa chỉ máy bạn không hợp lệ");
        }
        if (cong < 1 || cong > 65535) {
            throw new IOException("cổng không hợp lệ");
        }
        byte[] duLieu = noiDung.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(duLieu, duLieu.length,
                InetAddress.getByName(host), cong));
    }

    public boolean dangChay() {
        return dangChay;
    }

    @Override
    public synchronized void close() {
        dangChay = false;
        socket.close();
        if (luongNhan != null) {
            try {
                luongNhan.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            luongNhan = null;
        }
    }
}
