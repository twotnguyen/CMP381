package thuchanh6;

import java.io.IOException;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Bai 6.3.1: nhan tap tin qua UDP, ghi ra dia va xac nhan tung goi. */
public class UdpFileReceiver implements AutoCloseable {

    private final DatagramSocket socket;

    public UdpFileReceiver(int cong) throws IOException {
        this.socket = new DatagramSocket(cong);
    }

    public int cong() {
        return socket.getLocalPort();
    }

    public Path nhan(Path thuMuc, int timeoutMs) throws IOException {
        socket.setSoTimeout(timeoutMs);
        byte[] dem = new byte[65507];
        DatagramPacket goi = new DatagramPacket(dem, dem.length);
        socket.receive(goi);

        String header = docHeader(goi);
        String[] phan = header == null ? new String[0] : header.split(" ", 3);
        if (phan.length != 3 || !"START".equals(phan[0])) {
            traLoi(goi, "LOI gói đầu tiên không hợp lệ");
            throw new IOException("Gói đầu tiên không hợp lệ");
        }
        long kichThuoc;
        try {
            kichThuoc = Long.parseLong(phan[1]);
            if (kichThuoc < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            traLoi(goi, "LOI kích thước file không hợp lệ");
            throw new IOException("Kích thước file không hợp lệ");
        }
        String ten = phan[2];
        if (!tenHopLe(ten)) {
            traLoi(goi, "LOI tên file không hợp lệ");
            throw new IOException("Tên file không hợp lệ");
        }

        Files.createDirectories(thuMuc);
        Path dich = thuMuc.resolve(ten);
        Path tam = Files.createTempFile(thuMuc, ".udp-", ".part");
        boolean daChuyen = false;
        try {
            long daNhan = 0;
            int mongDoi = 0;
            try (OutputStream out = Files.newOutputStream(tam)) {
                traLoi(goi, "READY");
                while (daNhan < kichThuoc) {
                    goi = new DatagramPacket(dem, dem.length);
                    socket.receive(goi);
                    String dong = docHeader(goi);
                    if (dong == null) {
                        continue;
                    }
                    if (dong.startsWith("START ")) {
                        // READY bi mat: sender gui lai START, tra loi lai READY.
                        traLoi(goi, "READY");
                        continue;
                    }
                    String[] p = dong.split(" ");
                    if (p.length != 3 || !"DATA".equals(p[0])) {
                        continue;
                    }
                    int so;
                    int doDai;
                    try {
                        so = Integer.parseInt(p[1]);
                        doDai = Integer.parseInt(p[2]);
                    } catch (NumberFormatException e) {
                        continue;
                    }
                    int viTri = viTriDuLieu(goi);
                    int conLai = goi.getLength() - (viTri - goi.getOffset());
                    if (doDai < 0 || doDai > conLai || daNhan + doDai > kichThuoc) {
                        continue;
                    }
                    if (so == mongDoi) {
                        out.write(goi.getData(), viTri, doDai);
                        daNhan += doDai;
                        traLoi(goi, "ACK " + so);
                        mongDoi++;
                    } else if (so < mongDoi) {
                        traLoi(goi, "ACK " + so);
                    }
                }
            }
            // Chi thay the file dich sau khi da nhan du va ghi xong; loi giua chung
            // se xoa file tam, file cu (neu co) khong bi cat do.
            try {
                Files.move(tam, dich, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tam, dich, StandardCopyOption.REPLACE_EXISTING);
            }
            daChuyen = true;

            // Cho END. Neu END bi mat, sender se gui lai sau timeout ngan.
            // Het thoi gian ma da du byte thi file coi nhu hoan tat.
            socket.setSoTimeout(Math.min(timeoutMs, 700));
            try {
                while (true) {
                    goi = new DatagramPacket(dem, dem.length);
                    socket.receive(goi);
                    String dong = docHeader(goi);
                    if (dong == null) {
                        continue;
                    }
                    if ("END".equals(dong)) {
                        traLoi(goi, "DONE");
                        break;
                    }
                    if (dong.startsWith("DATA ")) {
                        String[] p = dong.split(" ");
                        if (p.length == 3) {
                            try {
                                int so = Integer.parseInt(p[1]);
                                if (so < mongDoi) {
                                    traLoi(goi, "ACK " + so);
                                }
                            } catch (NumberFormatException e) {
                                // Bo qua goi hong.
                            }
                        }
                    }
                }
            } catch (SocketTimeoutException e) {
                // Da nhan du byte va ghi file xong; END/DONE co the bi mat.
            }
            return dich;
        } finally {
            if (!daChuyen) {
                Files.deleteIfExists(tam);
            }
        }
    }

    private static String docHeader(DatagramPacket goi) {
        int viTri = viTriDuLieu(goi);
        if (viTri < 0) {
            return null;
        }
        return new String(goi.getData(), goi.getOffset(), viTri - goi.getOffset() - 1,
                StandardCharsets.UTF_8);
    }

    private static int viTriDuLieu(DatagramPacket goi) {
        byte[] duLieu = goi.getData();
        for (int i = goi.getOffset(); i < goi.getOffset() + goi.getLength(); i++) {
            if (duLieu[i] == '\n') {
                return i + 1;
            }
        }
        return -1;
    }

    private void traLoi(DatagramPacket goi, String noiDung) throws IOException {
        byte[] duLieu = noiDung.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(duLieu, duLieu.length, goi.getAddress(), goi.getPort()));
    }

    public static boolean tenHopLe(String ten) {
        return ten != null && !ten.isBlank() && !".".equals(ten) && !"..".equals(ten)
                && ten.indexOf('/') < 0 && ten.indexOf('\\') < 0 && ten.indexOf(':') < 0;
    }

    @Override
    public void close() {
        socket.close();
    }
}
