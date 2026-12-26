package udpchat;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/** Kiem thu headless cho Bai 6.2.3 (UDPChat hai may chat voi nhau). */
public class TestBai6_2_3 {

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

    private static void checkThrows(String name, Runnable r) {
        try {
            r.run();
            check(name, false);
        } catch (IllegalArgumentException e) {
            check(name, true);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== TEST BAI 6.2.3 (UDP CHAT) ===");
        String[] a = Chat.tachDiaChi("localhost", Chat.PORT);
        check("tach host mac dinh cong 1234", "localhost".equals(a[0]) && "1234".equals(a[1]));

        String[] b = Chat.tachDiaChi("127.0.0.1:1235", Chat.PORT);
        check("tach host:port", "127.0.0.1".equals(b[0]) && "1235".equals(b[1]));

        checkThrows("chan host rong", () -> Chat.tachDiaChi("   ", Chat.PORT));
        checkThrows("chan cong > 65535", () -> Chat.tachDiaChi("127.0.0.1:70000", Chat.PORT));
        checkThrows("chan cong khong phai so", () -> Chat.tachDiaChi("127.0.0.1:abc", Chat.PORT));

        // Kiem tra mo 2 cong lien tiep va gui/nhan UDP tieng Viet
        try (DatagramSocket s1 = Main.moCongLangNghe(45120);
                DatagramSocket s2 = Main.moCongLangNghe(s1.getLocalPort())) {
            check("mo cong ke tiep khi cong dau ban", s2.getLocalPort() > s1.getLocalPort());
            s2.setSoTimeout(2000);
            byte[] msg = "Xin chào từ peer 1!".getBytes(StandardCharsets.UTF_8);
            s1.send(new DatagramPacket(msg, msg.length,
                    InetAddress.getByName("127.0.0.1"), s2.getLocalPort()));
            DatagramPacket pkt = new DatagramPacket(new byte[1024], 1024);
            s2.receive(pkt);
            String recv = new String(pkt.getData(), pkt.getOffset(), pkt.getLength(),
                    StandardCharsets.UTF_8);
            check("gui nhan UDP UTF-8 giua 2 peer", "Xin chào từ peer 1!".equals(recv));
        }

        System.out.println("=== KET QUA BAI 6.2.3: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) {
            System.exit(1);
        }
    }
}
