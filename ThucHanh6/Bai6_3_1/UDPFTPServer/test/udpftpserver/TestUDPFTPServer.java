package udpftpserver;

import java.io.ByteArrayOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Kiem thu headless cho Bai 6.3.1 (UDPFTPServer: LIST, UPLOAD, DOWNLOAD, bao mat ten file). */
public class TestUDPFTPServer {

    private static int pass = 0;
    private static int fail = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            System.out.println("PASS - " + name);
            pass++;
        } else {
            System.out.println("FAIL - " + name);
            fail++;
        }
    }

    private static String guiVaDoc(DatagramSocket s, InetAddress addr, int port, byte[] payload)
            throws Exception {
        s.send(new DatagramPacket(payload, payload.length, addr, port));
        DatagramPacket reply = new DatagramPacket(new byte[65507], 65507);
        s.receive(reply);
        return new String(reply.getData(), reply.getOffset(), reply.getLength(), StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== TEST BAI 6.3.1 (UDP FTP SERVER) ===");
        check("tenHopLe hop le", UDPFTPServer.tenHopLe("hello.txt"));
        check("tenHopLe chan ../", !UDPFTPServer.tenHopLe("../evil.txt"));
        check("tenHopLe chan /", !UDPFTPServer.tenHopLe("sub/a.txt"));
        check("tenHopLe chan ..", !UDPFTPServer.tenHopLe(".."));
        check("tenHopLe chan rong", !UDPFTPServer.tenHopLe("   "));

        Path tempDir = Files.createTempDirectory("test-udpftp-");
        Path sample = tempDir.resolve("hello.txt");
        byte[] sampleBytes = "Xin chào UDP FTP 6.3.1!".getBytes(StandardCharsets.UTF_8);
        Files.write(sample, sampleBytes);

        try (UDPFTPServer server = new UDPFTPServer(tempDir, 0)) {
            int port = server.getLocalPort();
            Thread t = new Thread(server::action, "test-udpftp-srv");
            t.setDaemon(true);
            t.start();
            Thread.sleep(100);
            InetAddress local = InetAddress.getByName("127.0.0.1");

            // 1. LIST
            try (DatagramSocket c = new DatagramSocket()) {
                c.setSoTimeout(2000);
                String listResp = guiVaDoc(c, local, port, "LIST\n".getBytes(StandardCharsets.UTF_8));
                check("LIST tra ve hello.txt", listResp.startsWith("FILES 1") && listResp.contains("hello.txt"));
            }

            // 2. UPLOAD multi-chunk (10000 byte) + gui trung goi 0 de kiem tra idempotency
            byte[] uploadBytes = new byte[10000];
            for (int i = 0; i < uploadBytes.length; i++) {
                uploadBytes[i] = (byte) ((i * 31 + 7) & 0xFF);
            }
            try (DatagramSocket c = new DatagramSocket()) {
                c.setSoTimeout(2000);
                byte[] start = ("UPLOAD " + uploadBytes.length + " data.bin\n").getBytes(StandardCharsets.UTF_8);
                c.send(new DatagramPacket(start, start.length, local, port));
                DatagramPacket ready = new DatagramPacket(new byte[512], 512);
                c.receive(ready);
                String readyTxt = new String(ready.getData(), 0, ready.getLength(), StandardCharsets.UTF_8).trim();
                int dataPort = ready.getPort();
                check("UPLOAD nhan READY tren cong du lieu rieng", "READY".equals(readyTxt) && dataPort != port);

                int seq = 0;
                for (int pos = 0; pos < uploadBytes.length; pos += UDPFTPServer.CHUNK_SIZE, seq++) {
                    int len = Math.min(UDPFTPServer.CHUNK_SIZE, uploadBytes.length - pos);
                    byte[] h = ("DATA " + seq + " " + len + "\n").getBytes(StandardCharsets.UTF_8);
                    byte[] pkt = new byte[h.length + len];
                    System.arraycopy(h, 0, pkt, 0, h.length);
                    System.arraycopy(uploadBytes, pos, pkt, h.length, len);
                    String ack = guiVaDoc(c, local, dataPort, pkt).trim();
                    if (!("ACK " + seq).equals(ack)) {
                        check("UPLOAD ACK " + seq, false);
                    }
                    if (seq == 0) {
                        // Gui lap goi 0 de test chong ghi dup
                        String dupAck = guiVaDoc(c, local, dataPort, pkt).trim();
                        check("UPLOAD gui trung goi 0 van tra ACK 0", "ACK 0".equals(dupAck));
                    }
                }
                String done = guiVaDoc(c, local, dataPort, "END\n".getBytes(StandardCharsets.UTF_8)).trim();
                check("UPLOAD nhan DONE", "DONE".equals(done));
                check("UPLOAD file tren dia khop 10000 byte",
                        Arrays.equals(uploadBytes, Files.readAllBytes(tempDir.resolve("data.bin"))));
            }

            // 3. DOWNLOAD data.bin (10000 byte)
            try (DatagramSocket c = new DatagramSocket()) {
                c.setSoTimeout(2000);
                byte[] req = "DOWNLOAD data.bin\n".getBytes(StandardCharsets.UTF_8);
                c.send(new DatagramPacket(req, req.length, local, port));
                DatagramPacket st = new DatagramPacket(new byte[512], 512);
                c.receive(st);
                String stLine = new String(st.getData(), 0, st.getLength(), StandardCharsets.UTF_8).trim();
                int dataPort = st.getPort();
                check("DOWNLOAD nhan START 10000 data.bin", "START 10000 data.bin".equals(stLine));

                byte[] ready = "READY".getBytes(StandardCharsets.UTF_8);
                c.send(new DatagramPacket(ready, ready.length, local, dataPort));
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                while (baos.size() < uploadBytes.length) {
                    DatagramPacket pkt = new DatagramPacket(new byte[65507], 65507);
                    c.receive(pkt);
                    int nl = -1;
                    for (int i = 0; i < pkt.getLength(); i++) {
                        if (pkt.getData()[i] == '\n') {
                            nl = i;
                            break;
                        }
                    }
                    String h = new String(pkt.getData(), 0, nl, StandardCharsets.UTF_8).trim();
                    String[] p = h.split(" ");
                    baos.write(pkt.getData(), nl + 1, Integer.parseInt(p[2]));
                    byte[] ack = ("ACK " + p[1]).getBytes(StandardCharsets.UTF_8);
                    c.send(new DatagramPacket(ack, ack.length, local, dataPort));
                }
                DatagramPacket endPkt = new DatagramPacket(new byte[512], 512);
                c.receive(endPkt);
                String endTxt = new String(endPkt.getData(), 0, endPkt.getLength(), StandardCharsets.UTF_8).trim();
                byte[] done = "DONE".getBytes(StandardCharsets.UTF_8);
                c.send(new DatagramPacket(done, done.length, local, dataPort));
                check("DOWNLOAD nhan END va khop 10000 byte",
                        "END".equals(endTxt) && Arrays.equals(uploadBytes, baos.toByteArray()));
            }

            // 4. Bao mat + file khong ton tai
            try (DatagramSocket c = new DatagramSocket()) {
                c.setSoTimeout(2000);
                String badUp = guiVaDoc(c, local, port,
                        "UPLOAD 5 ../hack.txt\n".getBytes(StandardCharsets.UTF_8)).trim();
                check("chan UPLOAD path traversal", badUp.startsWith("LOI"));
                String badDl = guiVaDoc(c, local, port,
                        "DOWNLOAD khong-ton-tai.txt\n".getBytes(StandardCharsets.UTF_8)).trim();
                check("DOWNLOAD file khong ton tai bao LOI", badDl.startsWith("LOI"));
            }
        } finally {
            Files.walk(tempDir)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (Exception ignored) {
                        }
                    });
        }

        System.out.println("=== KET QUA BAI 6.3.1: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) {
            System.exit(1);
        }
    }
}
