package thuchanh6;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/** Bai 6.2.1: client UDP gui mot chuoi va nhan phan hoi tu server. */
public final class UdpClient {

    private UdpClient() {
    }

    public static String gui(String host, int cong, String yeuCau, int timeoutMs) throws IOException {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(timeoutMs);
            byte[] duLieu = yeuCau.getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(duLieu, duLieu.length,
                    InetAddress.getByName(host), cong));
            DatagramPacket goi = new DatagramPacket(new byte[65507], 65507);
            socket.receive(goi);
            return new String(goi.getData(), goi.getOffset(), goi.getLength(),
                    StandardCharsets.UTF_8);
        }
    }
}
