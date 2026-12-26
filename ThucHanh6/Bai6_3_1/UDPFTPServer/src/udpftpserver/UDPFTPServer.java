package udpftpserver;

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
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

/**
 * Bai 6.3.1: server mo phong giao thuc FTP qua UDP Socket (stop-and-wait ACK).
 * Ho tro cac lenh: LIST, UPLOAD <size> <ten>, DOWNLOAD <ten>.
 */
public class UDPFTPServer implements AutoCloseable {

    public static final int DEFAULT_PORT = 10001;
    public static final int CHUNK_SIZE = 4096;
    private static final int TRANSFER_TIMEOUT_MS = 2500;
    private static final int MAX_RETRIES = 3;

    private final Path rootDir;
    private final DatagramSocket mainSocket;
    private final ExecutorService pool;

    public UDPFTPServer(Path rootDir, int port) throws IOException {
        this.rootDir = rootDir.toAbsolutePath().normalize();
        Files.createDirectories(this.rootDir);
        this.mainSocket = new DatagramSocket(port);
        this.pool = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "udp-ftp-worker");
            t.setDaemon(true);
            return t;
        });
    }

    public int getLocalPort() {
        return mainSocket.getLocalPort();
    }

    public Path getRootDir() {
        return rootDir;
    }

    public static boolean tenHopLe(String ten) {
        return ten != null && !ten.isBlank() && !".".equals(ten) && !"..".equals(ten)
                && ten.indexOf('/') < 0 && ten.indexOf('\\') < 0 && ten.indexOf(':') < 0
                && ten.indexOf('\n') < 0 && ten.indexOf('\r') < 0;
    }

    public void action() {
        byte[] buffer = new byte[65507];
        while (!mainSocket.isClosed()) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                mainSocket.receive(packet);
                final InetAddress clientAddr = packet.getAddress();
                final int clientPort = packet.getPort();
                final String cmd = new String(
                        packet.getData(), packet.getOffset(), packet.getLength(),
                        StandardCharsets.UTF_8).trim();
                if (cmd.isEmpty()) {
                    continue;
                }
                pool.submit(() -> xuLyLenh(cmd, clientAddr, clientPort));
            } catch (IOException e) {
                if (!mainSocket.isClosed()) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void xuLyLenh(String cmd, InetAddress clientAddr, int clientPort) {
        try {
            if ("LIST".equalsIgnoreCase(cmd)) {
                xuLyList(clientAddr, clientPort);
            } else if (cmd.startsWith("UPLOAD ")) {
                xuLyUpload(cmd, clientAddr, clientPort);
            } else if (cmd.startsWith("DOWNLOAD ")) {
                xuLyDownload(cmd.substring("DOWNLOAD ".length()).trim(), clientAddr, clientPort);
            } else {
                guiThongDiep(mainSocket, "LOI Lệnh không hợp lệ", clientAddr, clientPort);
            }
        } catch (IOException e) {
            if (!mainSocket.isClosed()) {
                e.printStackTrace();
            }
        }
    }

    private void xuLyList(InetAddress clientAddr, int clientPort) throws IOException {
        List<String> files = new ArrayList<>();
        try (Stream<Path> stream = Files.list(rootDir)) {
            stream.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .filter(name -> !name.startsWith(".udp-"))
                    .forEach(files::add);
        }
        Collections.sort(files, String.CASE_INSENSITIVE_ORDER);
        StringBuilder sb = new StringBuilder();
        sb.append("FILES ").append(files.size()).append('\n');
        for (String name : files) {
            sb.append(name).append('\n');
        }
        guiThongDiep(mainSocket, sb.toString(), clientAddr, clientPort);
    }

    private void xuLyUpload(String cmd, InetAddress clientAddr, int clientPort) throws IOException {
        String[] parts = cmd.split(" ", 3);
        if (parts.length != 3) {
            guiThongDiep(mainSocket, "LOI Cú pháp UPLOAD không hợp lệ", clientAddr, clientPort);
            return;
        }
        long size;
        try {
            size = Long.parseLong(parts[1]);
            if (size < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            guiThongDiep(mainSocket, "LOI Kích thước tập tin không hợp lệ", clientAddr, clientPort);
            return;
        }
        String fileName = parts[2];
        if (!tenHopLe(fileName)) {
            guiThongDiep(mainSocket, "LOI Tên tập tin không hợp lệ", clientAddr, clientPort);
            return;
        }

        Path target = rootDir.resolve(fileName).normalize();
        if (!target.startsWith(rootDir)) {
            guiThongDiep(mainSocket, "LOI Tên tập tin không hợp lệ", clientAddr, clientPort);
            return;
        }

        Path temp = Files.createTempFile(rootDir, ".udp-", ".part");
        boolean moved = false;
        try (DatagramSocket dataSocket = new DatagramSocket(0)) {
            dataSocket.setSoTimeout(TRANSFER_TIMEOUT_MS);
            guiThongDiep(dataSocket, "READY", clientAddr, clientPort);

            byte[] buf = new byte[65507];
            long received = 0;
            int expectedSeq = 0;
            try (OutputStream out = Files.newOutputStream(temp)) {
                while (received < size) {
                    DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                    dataSocket.receive(pkt);
                    if (!pkt.getAddress().equals(clientAddr) || pkt.getPort() != clientPort) {
                        continue;
                    }
                    String header = docHeader(pkt);
                    if (header == null) {
                        continue;
                    }
                    if (header.startsWith("UPLOAD ")) {
                        guiThongDiep(dataSocket, "READY", clientAddr, clientPort);
                        continue;
                    }
                    String[] p = header.split(" ");
                    if (p.length != 3 || !"DATA".equals(p[0])) {
                        continue;
                    }
                    int seq;
                    int len;
                    try {
                        seq = Integer.parseInt(p[1]);
                        len = Integer.parseInt(p[2]);
                    } catch (NumberFormatException e) {
                        continue;
                    }
                    int dataPos = viTriDuLieu(pkt);
                    int avail = pkt.getLength() - (dataPos - pkt.getOffset());
                    if (len < 0 || len > avail || received + len > size) {
                        continue;
                    }
                    if (seq == expectedSeq) {
                        out.write(pkt.getData(), dataPos, len);
                        received += len;
                        guiThongDiep(dataSocket, "ACK " + seq, clientAddr, clientPort);
                        expectedSeq++;
                    } else if (seq < expectedSeq) {
                        guiThongDiep(dataSocket, "ACK " + seq, clientAddr, clientPort);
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

            // Cho goi END de phan hoi DONE (neu mat END/DONE thi file van da ghi du)
            dataSocket.setSoTimeout(700);
            try {
                while (true) {
                    DatagramPacket pkt = new DatagramPacket(buf, buf.length);
                    dataSocket.receive(pkt);
                    String header = docHeader(pkt);
                    if ("END".equals(header)) {
                        guiThongDiep(dataSocket, "DONE", clientAddr, clientPort);
                        break;
                    }
                    if (header != null && header.startsWith("DATA ")) {
                        String[] p = header.split(" ");
                        if (p.length == 3) {
                            try {
                                int seq = Integer.parseInt(p[1]);
                                if (seq < expectedSeq) {
                                    guiThongDiep(dataSocket, "ACK " + seq, clientAddr, clientPort);
                                }
                            } catch (NumberFormatException ignored) {
                            }
                        }
                    }
                }
            } catch (SocketTimeoutException ignored) {
            }
            System.out.println("Da nhan tap tin: " + fileName + " (" + received + " byte)");
        } finally {
            if (!moved) {
                Files.deleteIfExists(temp);
            }
        }
    }

    private void xuLyDownload(String fileName, InetAddress clientAddr, int clientPort) throws IOException {
        if (!tenHopLe(fileName)) {
            guiThongDiep(mainSocket, "LOI Tên tập tin không hợp lệ", clientAddr, clientPort);
            return;
        }
        Path file = rootDir.resolve(fileName).normalize();
        if (!file.startsWith(rootDir) || !Files.isRegularFile(file)) {
            guiThongDiep(mainSocket, "LOI Không tìm thấy tập tin: " + fileName, clientAddr, clientPort);
            return;
        }
        byte[] allBytes = Files.readAllBytes(file);
        try (DatagramSocket dataSocket = new DatagramSocket(0)) {
            byte[] startPacket = ("START " + allBytes.length + " " + fileName + "\n")
                    .getBytes(StandardCharsets.UTF_8);
            if (!guiVaChoPhanHoi(dataSocket, clientAddr, clientPort, startPacket, "READY",
                    TRANSFER_TIMEOUT_MS)) {
                return;
            }
            int seq = 0;
            for (int pos = 0; pos < allBytes.length; pos += CHUNK_SIZE, seq++) {
                int len = Math.min(CHUNK_SIZE, allBytes.length - pos);
                byte[] header = ("DATA " + seq + " " + len + "\n").getBytes(StandardCharsets.UTF_8);
                byte[] pkt = new byte[header.length + len];
                System.arraycopy(header, 0, pkt, 0, header.length);
                System.arraycopy(allBytes, pos, pkt, header.length, len);
                if (!guiVaChoPhanHoi(dataSocket, clientAddr, clientPort, pkt, "ACK " + seq,
                        TRANSFER_TIMEOUT_MS)) {
                    return;
                }
            }
            guiVaChoPhanHoi(dataSocket, clientAddr, clientPort,
                    "END\n".getBytes(StandardCharsets.UTF_8), "DONE", 500);
            System.out.println("Da gui tap tin: " + fileName + " (" + allBytes.length + " byte)");
        }
    }

    private static boolean guiVaChoPhanHoi(DatagramSocket socket, InetAddress addr, int port,
            byte[] payload, String expected, int timeoutMs) throws IOException {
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
                if (expected.equals(text)) {
                    return true;
                }
            }
        }
        return false;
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

    @Override
    public void close() {
        if (!mainSocket.isClosed()) {
            mainSocket.close();
        }
        pool.shutdownNow();
    }
}
