package multicastmessage;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Kiem thu headless cho Bai 6.3.2 (MulticastMessage). */
public class TestBai6_3_2 {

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
        System.out.println("=== TEST BAI 6.3.2 (MULTICAST MESSAGE) ===");
        try {
            new MulticastHelper("127.0.0.1", 45320).close();
            check("chan dia chi khong phai multicast", false);
        } catch (IllegalArgumentException e) {
            check("chan dia chi khong phai multicast", true);
        }

        try {
            new MulticastHelper("   ", 45320).close();
            check("chan dia chi rong", false);
        } catch (IllegalArgumentException e) {
            check("chan dia chi rong", true);
        }

        try {
            new MulticastHelper("239.255.6.32", 70000).close();
            check("chan cong > 65535", false);
        } catch (IllegalArgumentException e) {
            check("chan cong > 65535", true);
        }

        BlockingQueue<String> q1 = new LinkedBlockingQueue<>();
        BlockingQueue<String> q2 = new LinkedBlockingQueue<>();
        try (MulticastHelper m1 = new MulticastHelper("239.255.6.32", 45332);
                MulticastHelper m2 = new MulticastHelper("239.255.6.32", 45332)) {
            m1.startReceiving(q1::add);
            m2.startReceiving(q2::add);
            Thread.sleep(100);

            try {
                m1.sendMessage("   ");
                check("chan gui thong diep rong", false);
            } catch (IllegalArgumentException e) {
                check("chan gui thong diep rong", true);
            }

            m1.sendMessage("Xin chào nhóm Multicast 6.3.2!");
            String r1 = q1.poll(3, TimeUnit.SECONDS);
            String r2 = q2.poll(3, TimeUnit.SECONDS);
            check("peer 1 nhan lai thong diep da gui",
                    r1 != null && r1.endsWith("Xin chào nhóm Multicast 6.3.2!"));
            check("peer 2 nhan dung thong diep tu peer 1",
                    r2 != null && r2.endsWith("Xin chào nhóm Multicast 6.3.2!"));
        }

        System.out.println("=== KET QUA BAI 6.3.2: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) {
            System.exit(1);
        }
    }
}
