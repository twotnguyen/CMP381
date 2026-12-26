package multicast_chat;

import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.nio.charset.StandardCharsets;

/** Kiem thu headless cho Bai 6.2.4 (Multicast_Chat). */
public class TestBai6_2_4 {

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

    public static void main(String[] args) throws Exception {
        System.out.println("=== TEST BAI 6.2.4 (MULTICAST CHAT) ===");
        check("239.0.0.36 la dia chi multicast", frmChat.laDiaChiMulticast("239.0.0.36"));
        check("224.0.0.1 la dia chi multicast", frmChat.laDiaChiMulticast("224.0.0.1"));
        check("127.0.0.1 khong phai multicast", !frmChat.laDiaChiMulticast("127.0.0.1"));
        check("chuoi rong khong phai multicast", !frmChat.laDiaChiMulticast("  "));

        InetAddress group = InetAddress.getByName("239.255.6.24");
        int testPort = 45224;
        InetSocketAddress groupAddr = new InetSocketAddress(group, testPort);
        try (MulticastSocket s1 = new MulticastSocket(testPort);
                MulticastSocket s2 = new MulticastSocket(testPort)) {
            s1.setTimeToLive(1);
            s2.setTimeToLive(1);
            s1.setSoTimeout(3000);
            s2.setSoTimeout(3000);
            s1.joinGroup(groupAddr, null);
            s2.joinGroup(groupAddr, null);
            try {
                byte[] utf = "Tuấn: Xin chào nhóm Multicast".getBytes(StandardCharsets.UTF_8);
                s1.send(new DatagramPacket(utf, utf.length, group, testPort));

                DatagramPacket p1 = new DatagramPacket(new byte[65507], 65507);
                DatagramPacket p2 = new DatagramPacket(new byte[65507], 65507);
                s1.receive(p1);
                s2.receive(p2);
                String m1 = new String(p1.getData(), 0, p1.getLength(), StandardCharsets.UTF_8);
                String m2 = new String(p2.getData(), 0, p2.getLength(), StandardCharsets.UTF_8);
                check("peer 1 nhan lai tin gui trong nhom", "Tuấn: Xin chào nhóm Multicast".equals(m1));
                check("peer 2 nhan dung tin tu peer 1", "Tuấn: Xin chào nhóm Multicast".equals(m2));
            } finally {
                s1.leaveGroup(groupAddr, null);
                s2.leaveGroup(groupAddr, null);
            }
        }

        System.out.println("=== KET QUA BAI 6.2.4: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) {
            System.exit(1);
        }
    }
}
