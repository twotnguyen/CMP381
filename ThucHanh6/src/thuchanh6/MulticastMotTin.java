package thuchanh6;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;

/** Bai 6.3.2: gia nhap mot nhom multicast, gui mot thong diep va nhan lai. */
public final class MulticastMotTin {

    private static final int TTL = 1;

    private MulticastMotTin() {
    }

    public static String guiVaNhan(String diaChiNhom, int cong, String noiDung, int timeoutMs)
            throws IOException {
        return guiVaNhan(diaChiNhom, cong, noiDung, timeoutMs, null);
    }

    public static String guiVaNhan(String diaChiNhom, int cong, String noiDung, int timeoutMs,
            NetworkInterface giaoDien) throws IOException {
        InetAddress nhom = InetAddress.getByName(diaChiNhom);
        if (!nhom.isMulticastAddress()) {
            throw new IllegalArgumentException("Dia chi khong phai multicast: " + diaChiNhom);
        }
        MulticastSocket socket = new MulticastSocket(cong);
        try {
            socket.setTimeToLive(TTL);
            if (giaoDien != null) {
                socket.setNetworkInterface(giaoDien);
            }
            socket.joinGroup(new InetSocketAddress(nhom, cong), giaoDien);
            socket.setSoTimeout(timeoutMs);
            byte[] duLieu = noiDung.getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(duLieu, duLieu.length, nhom, cong));
            DatagramPacket goi = new DatagramPacket(new byte[65507], 65507);
            socket.receive(goi);
            return new String(goi.getData(), goi.getOffset(), goi.getLength(),
                    StandardCharsets.UTF_8);
        } finally {
            try {
                socket.leaveGroup(new InetSocketAddress(nhom, cong), giaoDien);
            } catch (IOException e) {
                // Socket da dong hoac khong con trong nhom.
            }
            socket.close();
        }
    }
}
