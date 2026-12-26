package udpftpclient;

import java.io.IOException;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Bai 6.3.1: helper client giao tiep FTP qua UDP Socket (LIST, UPLOAD, DOWNLOAD). */
public final class UdpFtpClient {

    public static final int DEFAULT_PORT = 10001;
    private static final int CHUNK_SIZE = 4096;
    private static final int MAX_RETRIES = 3;

    private UdpFtpClient() {
    }

    private static void kiemTraDich(String host, int port) throws IOException {
        if (host == null || host.isBlank()) {
            throw new IOException("Địa chỉ server không hợp lệ");
        }
        if (port < 1 || port > 65535) {
            throw new IOException("Cổng không hợp lệ");
        }
    }

    public static List<String> listFiles(String host, int port, int timeoutMs) throws IOException {
        kiemTraDich(host, port);
        InetAddress addr = InetAddress.getByName(host.trim());
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(timeoutMs);
            byte[] req = "LIST\n".getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(req, req.length, addr, port));
            DatagramPacket reply = new DatagramPacket(new byte[65507], 65507);
            socket.receive(reply);
            String body = new String(reply.getData(), reply.getOffset(), reply.getLength(),
                    StandardCharsets.UTF_8);
            String[] lines = body.split("\r?\n");
            if (lines.length == 0) {
                throw new IOException("Phản hồi rỗng từ server");
            }
            if (lines[0].startsWith("LOI")) {
                throw new IOException(lines[0]);
            }
            if (!lines[0].startsWith("FILES ")) {
                throw new IOException("Phản hồi không hợp lệ: " + lines[0]);
            }
            List<String> result = new ArrayList<>();
            for (int i = 1; i < lines.length; i++) {
                if (!lines[i].isEmpty()) {
                    result.add(lines[i]);
                }
            }
            return result;
        }
    }

    public static int uploadFile(Path sourceFile, String host, int port, int timeoutMs)
            throws IOException {
        kiemTraDich(host, port);
        if (sourceFile == null || !Files.isRegularFile(sourceFile)) {
            throw new IOException("Tập tin nguồn không tồn tại");
        }
        String fileName = sourceFile.getFileName().toString();
        if (fileName.indexOf('\n') >= 0 || fileName.indexOf('\r') >= 0) {
            throw new IOException("Tên tập tin không hợp lệ");
        }
        byte[] allBytes = Files.readAllBytes(sourceFile);
        InetAddress addr = InetAddress.getByName(host.trim());

        try (DatagramSocket socket = new DatagramSocket()) {
            byte[] start = ("UPLOAD " + allBytes.length + " " + fileName + "\n")
                    .getBytes(StandardCharsets.UTF_8);
            DatagramPacket ready = guiVaChoAck(socket, addr, port, start, "READY", timeoutMs, true);
            int dataPort = ready.getPort();

            int seq = 0;
            for (int pos = 0; pos < allBytes.length; pos += CHUNK_SIZE, seq++) {
                int len = Math.min(CHUNK_SIZE, allBytes.length - pos);
                byte[] header = ("DATA " + seq + " " + len + "\n").getBytes(StandardCharsets.UTF_8);
                byte[] pkt = new byte[header.length + len];
                System.arraycopy(header, 0, pkt, 0, header.length);
                System.arraycopy(allBytes, pos, pkt, header.length, len);
                guiVaChoAck(socket, addr, dataPort, pkt, "ACK " + seq, timeoutMs, true);
            }
            guiVaChoAck(socket, addr, dataPort,
                    "END\n".getBytes(StandardCharsets.UTF_8), "DONE", Math.min(timeoutMs, 500), false);
            return allBytes.length;
        }
    }

    public static Path downloadFile(String fileName, Path destDir, String host, int port, int timeoutMs)
            throws IOException {
        kiemTraDich(host, port);
        if (fileName == null || fileName.isBlank() || fileName.indexOf('/') >= 0
                || fileName.indexOf('\\') >= 0 || "..".equals(fileName) || ".".equals(fileName)) {
            throw new IOException("Tên tập tin không hợp lệ");
        }
        InetAddress addr = InetAddress.getByName(host.trim());
        Files.createDirectories(destDir);

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(timeoutMs);
            byte[] req = ("DOWNLOAD " + fileName + "\n").getBytes(StandardCharsets.UTF_8);
            DatagramPacket startPkt = null;
            for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
                socket.send(new DatagramPacket(req, req.length, addr, port));
                DatagramPacket reply = new DatagramPacket(new byte[65507], 65507);
                try {
                    socket.receive(reply);
                    startPkt = reply;
                    break;
                } catch (SocketTimeoutException ignored) {
                }
            }
            if (startPkt == null) {
                throw new IOException("Hết thời gian chờ phản hồi từ UDPFTPServer");
            }
            String startLine = new String(startPkt.getData(), startPkt.getOffset(), startPkt.getLength(),
                    StandardCharsets.UTF_8).trim();
            if (startLine.startsWith("LOI")) {
                throw new IOException(startLine);
            }
            String[] parts = startLine.split(" ", 3);
            if (parts.length != 3 || !"START".equals(parts[0])) {
                throw new IOException("Gói START không hợp lệ: " + startLine);
            }
            long size = Long.parseLong(parts[1]);
            int dataPort = startPkt.getPort();
            InetAddress dataAddr = startPkt.getAddress();

            Path target = destDir.resolve(fileName);
            Path temp = Files.createTempFile(destDir, ".udp-", ".part");
            boolean moved = false;
            try {
                long received = 0;
                int expectedSeq = 0;
                byte[] buf = new byte[65507];
                try (OutputStream out = Files.newOutputStream(temp)) {
                    guiThongDiep(socket, "READY", dataAddr, dataPort);
                    while (received < size) {
                        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                        socket.receive(pkt);
                        String header = docHeader(pkt);
                        if (header == null) {
                            continue;
                        }
                        if (header.startsWith("START ")) {
                            guiThongDiep(socket, "READY", dataAddr, dataPort);
                            continue;
                        }
                        String[] p = header.split(" ");
                        if (p.length != 3 || !"DATA".equals(p[0])) {
                            continue;
                        }
                        int seq = Integer.parseInt(p[1]);
                        int len = Integer.parseInt(p[2]);
                        int dataPos = viTriDuLieu(pkt);
                        int avail = pkt.getLength() - (dataPos - pkt.getOffset());
                        if (len < 0 || len > avail || received + len > size) {
                            continue;
                        }
                        if (seq == expectedSeq) {
                            out.write(pkt.getData(), dataPos, len);
                            received += len;
                            guiThongDiep(socket, "ACK " + seq, dataAddr, dataPort);
                            expectedSeq++;
                        } else if (seq < expectedSeq) {
                            guiThongDiep(socket, "ACK " + seq, dataAddr, dataPort);
                        }
                    }
                }
                try {
                    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
                }
                moved = true;

                socket.setSoTimeout(Math.min(timeoutMs, 700));
                try {
                    while (true) {
                        DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                        socket.receive(pkt);
                        String header = docHeader(pkt);
                        if ("END".equals(header)) {
                            guiThongDiep(socket, "DONE", dataAddr, dataPort);
                            break;
                        }
                        if (header != null && header.startsWith("DATA ")) {
                            String[] p = header.split(" ");
                            if (p.length == 3) {
                                int seq = Integer.parseInt(p[1]);
                                if (seq < expectedSeq) {
                                    guiThongDiep(socket, "ACK " + seq, dataAddr, dataPort);
                                }
                            }
                        }
                    }
                } catch (SocketTimeoutException ignored) {
                }
                return target;
            } finally {
                if (!moved) {
                    Files.deleteIfExists(temp);
                }
            }
        }
    }

    private static DatagramPacket guiVaChoAck(DatagramSocket socket, InetAddress addr, int port,
            byte[] payload, String expectedAck, int timeoutMs, boolean required) throws IOException {
        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            socket.send(new DatagramPacket(payload, payload.length, addr, port));
            long deadline = System.nanoTime() + timeoutMs * 1_000_000L;
            while (true) {
                long remain = (deadline - System.nanoTime()) / 1_000_000L;
                if (remain <= 0) {
                    break;
                }
                socket.setSoTimeout((int) remain);
                DatagramPacket reply = new DatagramPacket(new byte[512], 512);
                try {
                    socket.receive(reply);
                } catch (SocketTimeoutException e) {
                    break;
                }
                String text = new String(reply.getData(), reply.getOffset(), reply.getLength(),
                        StandardCharsets.UTF_8).trim();
                if (expectedAck.equals(text)) {
                    return reply;
                }
                if (text.startsWith("LOI")) {
                    throw new IOException(text);
                }
            }
        }
        if (required) {
            throw new IOException("Không nhận được phản hồi " + expectedAck);
        }
        return null;
    }

    private static void guiThongDiep(DatagramSocket socket, String text,
            InetAddress addr, int port) throws IOException {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        socket.send(new DatagramPacket(data, data.length, addr, port));
    }

    private static String docHeader(DatagramPacket pkt) {
        int pos = viTriDuLieu(pkt);
        if (pos < 0) {
            return null;
        }
        return new String(pkt.getData(), pkt.getOffset(), pos - pkt.getOffset() - 1,
                StandardCharsets.UTF_8).trim();
    }

    private static int viTriDuLieu(DatagramPacket pkt) {
        byte[] data = pkt.getData();
        int end = pkt.getOffset() + pkt.getLength();
        for (int i = pkt.getOffset(); i < end; i++) {
            if (data[i] == '\n') {
                return i + 1;
            }
        }
        return -1;
    }
}
