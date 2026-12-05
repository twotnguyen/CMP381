package thuchanh6;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/** Bai 6.2.4: chat nhom bang dia chi multicast, co the ket noi/ngat ket noi. */
public class MulticastChat implements AutoCloseable {

    public static final String NHOM_MAC_DINH = "239.0.0.36";

    private static final int THOI_GIAN_CHO = 200;
    private static final int TTL = 1;

    private final InetAddress nhom;
    private final int cong;
    private final String nick;
    private final NetworkInterface giaoDien;
    private final MulticastSocket socket;
    private volatile boolean dangChay;
    private Thread luongNhan;
    private boolean daDong;

    public MulticastChat(String diaChiNhom, int cong, String nick) throws IOException {
        this(diaChiNhom, cong, nick, null);
    }

    public MulticastChat(String diaChiNhom, int cong, String nick,
            NetworkInterface giaoDien) throws IOException {
        InetAddress diaChi = InetAddress.getByName(diaChiNhom);
        if (!diaChi.isMulticastAddress()) {
            throw new IllegalArgumentException("Dia chi khong phai multicast: " + diaChiNhom);
        }
        MulticastSocket moi = new MulticastSocket(cong);
        try {
            moi.setTimeToLive(TTL);
            if (giaoDien != null) {
                moi.setNetworkInterface(giaoDien);
            }
            moi.joinGroup(new InetSocketAddress(diaChi, cong), giaoDien);
            moi.setSoTimeout(THOI_GIAN_CHO);
        } catch (IOException | RuntimeException e) {
            moi.close();
            throw e;
        }
        this.nhom = diaChi;
        this.cong = cong;
        this.nick = nick == null ? "" : nick.trim();
        this.giaoDien = giaoDien;
        this.socket = moi;
    }

    public int cong() {
        return cong;
    }

    public String nick() {
        return nick;
    }

    public synchronized void start(Consumer<String> nhan) {
        if (luongNhan != null) {
            return;
        }
        dangChay = true;
        luongNhan = new Thread(() -> vongNhan(nhan), "multicast-nhan-" + cong);
        luongNhan.setDaemon(true);
        luongNhan.start();
    }

    private void vongNhan(Consumer<String> nhan) {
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
            nhan.accept(new String(goi.getData(), goi.getOffset(), goi.getLength(),
                    StandardCharsets.UTF_8));
        }
    }

    public void gui(String noiDung) throws IOException {
        byte[] duLieu = (nick + ": " + noiDung).getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(duLieu, duLieu.length, nhom, cong));
    }

    public boolean dangChay() {
        return dangChay;
    }

    public static boolean laMulticast(String diaChi) {
        try {
            return InetAddress.getByName(diaChi).isMulticastAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }

    @Override
    public void close() {
        ngatKetNoi();
    }

    public synchronized void ngatKetNoi() {
        if (daDong) {
            return;
        }
        daDong = true;
        dangChay = false;
        try {
            socket.leaveGroup(new InetSocketAddress(nhom, cong), giaoDien);
        } catch (IOException e) {
            // Socket co the da dong hoac giao dien khong con.
        }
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
