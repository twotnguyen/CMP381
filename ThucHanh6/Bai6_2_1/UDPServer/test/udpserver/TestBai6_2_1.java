package udpserver;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Kiem thu headless cho Bai 6.2.1 (UDPServer chuyen chuoi thanh chu in hoa). */
public class TestBai6_2_1 {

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

    private static String guiNhan(int port, String text) throws Exception {
        try (DatagramSocket client = new DatagramSocket()) {
            client.setSoTimeout(2000);
            byte[] data = text.getBytes(StandardCharsets.UTF_8);
            client.send(new DatagramPacket(data, data.length, InetAddress.getByName("127.0.0.1"), port));
            DatagramPacket resp = new DatagramPacket(new byte[65507], 65507);
            client.receive(resp);
            return new String(resp.getData(), resp.getOffset(), resp.getLength(), StandardCharsets.UTF_8).trim();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== TEST BAI 6.2.1 (UDP UPPERCASE) ===");
        check("xuLyChuoi ASCII", "HELLO UDP".equals(UDPServer.xuLyChuoi("  hello udp  ")));
        check("xuLyChuoi tieng Viet UTF-8", "XIN CHÀO BÀI 6".equals(UDPServer.xuLyChuoi("xin chào bài 6")));
        check("xuLyChuoi rong", "".equals(UDPServer.xuLyChuoi("   ")));
        check("xuLyChuoi null", "".equals(UDPServer.xuLyChuoi(null)));

        UDPServer server = new UDPServer(0);
        int port = server.getLocalPort();
        Thread t = new Thread(server::action, "test-udp-upper");
        t.setDaemon(true);
        t.start();
        try {
            Thread.sleep(100);
            check("UDP don le tieng Viet", "XIN CHÀO UDP".equals(guiNhan(port, "Xin chào UDP")));

            ExecutorService clients = Executors.newFixedThreadPool(5);
            try {
                List<Future<Boolean>> futures = new ArrayList<>();
                for (int i = 1; i <= 5; i++) {
                    final int idx = i;
                    Callable<Boolean> task = () -> ("CLIENT " + idx + " OK")
                            .equals(guiNhan(port, "client " + idx + " ok"));
                    futures.add(clients.submit(task));
                }
                boolean allOk = true;
                for (Future<Boolean> f : futures) {
                    if (!Boolean.TRUE.equals(f.get())) {
                        allOk = false;
                    }
                }
                check("UDP da luong 5 client dong thoi", allOk);
            } finally {
                clients.shutdownNow();
            }
        } finally {
            server.stop();
            t.join(1500);
        }

        System.out.println("=== KET QUA BAI 6.2.1: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) {
            System.exit(1);
        }
    }
}
