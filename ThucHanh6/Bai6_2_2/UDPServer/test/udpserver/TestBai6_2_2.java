package udpserver;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/** Kiem thu headless cho Bai 6.2.2 (UDPServer may tinh 2 so nguyen). */
public class TestBai6_2_2 {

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

    private static String guiNhan(int port, String expr) throws Exception {
        try (DatagramSocket client = new DatagramSocket()) {
            client.setSoTimeout(2000);
            byte[] data = expr.getBytes(StandardCharsets.UTF_8);
            client.send(new DatagramPacket(data, data.length, InetAddress.getByName("127.0.0.1"), port));
            DatagramPacket resp = new DatagramPacket(new byte[65507], 65507);
            client.receive(resp);
            return new String(resp.getData(), resp.getOffset(), resp.getLength(), StandardCharsets.UTF_8).trim();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== TEST BAI 6.2.2 (UDP CALCULATOR) ===");
        check("1 + 2 = 3", "3".equals(UDPServer.tinhToan("1@+@2")));
        check("7 - 5 = 2", "2".equals(UDPServer.tinhToan("7@-@5")));
        check("-3 * 4 = -12", "-12".equals(UDPServer.tinhToan("-3@*@4")));
        check("7 / 2 = 3.5 (so thuc theo sach)", "3.5".equals(UDPServer.tinhToan("7@/@2")));
        check("chia cho 0 bao loi", "Không thể chia cho 0".equals(UDPServer.tinhToan("5@/@0")));
        check("sai dinh dang so", UDPServer.tinhToan("abc@+@2").startsWith("Lỗi"));
        check("phep toan la", UDPServer.tinhToan("5@%@2").startsWith("Phép toán"));
        check("chuoi rong", UDPServer.tinhToan("").startsWith("Lỗi"));

        UDPServer server = new UDPServer(0);
        int port = server.getLocalPort();
        Thread t = new Thread(server::action, "test-udp-calc");
        t.setDaemon(true);
        t.start();
        try {
            Thread.sleep(100);
            check("UDP 12 + 8 = 20", "20".equals(guiNhan(port, "12@+@8")));
            check("UDP 7 / 2 = 3.5", "3.5".equals(guiNhan(port, "7@/@2")));
            check("UDP 9 / 0 bao loi va server van song",
                    "Không thể chia cho 0".equals(guiNhan(port, "9@/@0"))
                            && "42".equals(guiNhan(port, "6@*@7")));
        } finally {
            server.stop();
            t.join(1500);
        }

        System.out.println("=== KET QUA BAI 6.2.2: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) {
            System.exit(1);
        }
    }
}
