package thuchanh6;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Bai 6.3.1: gui tap tin qua UDP theo kieu FTP, tung goi duoc xac nhan (stop-and-wait). */
public final class UdpFileSender {

    private static final int KICH_THUOC_GOI = 4096;
    private static final int SO_LAN_GUI = 3;

    private UdpFileSender() {
    }

    public static int gui(Path nguon, String host, int cong, int timeoutMs) throws IOException {
        if (cong < 1 || cong > 65535) {
            throw new IOException("Cổng không hợp lệ");
        }
        if (host == null || host.isBlank()) {
            throw new IOException("Địa chỉ server không hợp lệ");
        }
        byte[] toanBo = Files.readAllBytes(nguon);
        String ten = nguon.getFileName().toString();
        if (ten.indexOf('\n') >= 0 || ten.indexOf('\r') >= 0) {
            throw new IOException("Tên file không hợp lệ");
        }
        InetAddress dich = InetAddress.getByName(host);
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(timeoutMs);
            byte[] goiDau = ("START " + toanBo.length + " " + ten + "\n")
                    .getBytes(StandardCharsets.UTF_8);
            guiVaChoAck(socket, dich, cong, goiDau, "READY", timeoutMs, true);

            int so = 0;
            for (int viTri = 0; viTri < toanBo.length; viTri += KICH_THUOC_GOI, so++) {
                int doDai = Math.min(KICH_THUOC_GOI, toanBo.length - viTri);
                byte[] header = ("DATA " + so + " " + doDai + "\n")
                        .getBytes(StandardCharsets.UTF_8);
                byte[] goi = new byte[header.length + doDai];
                System.arraycopy(header, 0, goi, 0, header.length);
                System.arraycopy(toanBo, viTri, goi, header.length, doDai);
                guiVaChoAck(socket, dich, cong, goi, "ACK " + so, timeoutMs, true);
            }

            // END la xac nhan hoan tat; ben nhan da nhan du byte va ghi file xong.
            // Neu DONE bi mat, gui lai END vai lan roi coi nhu thanh cong.
            guiVaChoAck(socket, dich, cong, "END\n".getBytes(StandardCharsets.UTF_8),
                    "DONE", Math.min(timeoutMs, 500), false);
        }
        return toanBo.length;
    }

    private static void guiVaChoAck(DatagramSocket socket, InetAddress dich, int cong,
            byte[] goi, String ackMongDoi, int timeoutMs, boolean batBuoc) throws IOException {
        for (int lan = 0; lan < SO_LAN_GUI; lan++) {
            socket.send(new DatagramPacket(goi, goi.length, dich, cong));
            long han = System.nanoTime() + timeoutMs * 1_000_000L;
            while (true) {
                long conLai = (han - System.nanoTime()) / 1_000_000L;
                if (conLai <= 0) {
                    break;
                }
                socket.setSoTimeout((int) conLai);
                DatagramPacket traLoi = new DatagramPacket(new byte[512], 512);
                try {
                    socket.receive(traLoi);
                } catch (SocketTimeoutException e) {
                    break;
                }
                String noiDung = new String(traLoi.getData(), traLoi.getOffset(),
                        traLoi.getLength(), StandardCharsets.UTF_8).trim();
                if (noiDung.equals(ackMongDoi)) {
                    return;
                }
                if (noiDung.startsWith("LOI")) {
                    throw new IOException(noiDung);
                }
            }
        }
        if (batBuoc) {
            throw new IOException("Không nhận được phản hồi " + ackMongDoi);
        }
    }
}
