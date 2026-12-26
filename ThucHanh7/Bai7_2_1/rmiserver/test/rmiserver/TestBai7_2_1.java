package rmiserver;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import remoteapp.InterfaceCalc;
import remoteapp.PhanSo;

/** Kiem thu headless cho Bai 7.2.1 (RMI cong so nguyen va cong phan so). */
public class TestBai7_2_1 {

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
        System.out.println("=== TEST BAI 7.2.1 (RMI CALC) ===");

        // Unit test PhanSo
        PhanSo p1 = new PhanSo(1, 2).sum(new PhanSo(1, 3));
        check("1/2 + 1/3 = 5/6", p1.getTu() == 5 && p1.getMau() == 6);

        PhanSo p2 = new PhanSo(3, 4).sum(new PhanSo(1, 6));
        check("3/4 + 1/6 = 11/12 (rut gon)", p2.getTu() == 11 && p2.getMau() == 12);

        PhanSo p3 = new PhanSo(1, 4).sum(new PhanSo(1, 4));
        check("1/4 + 1/4 = 1/2 (rut gon)", p3.getTu() == 1 && p3.getMau() == 2);

        PhanSo p4 = new PhanSo(-1, 2).sum(new PhanSo(1, 2));
        check("-1/2 + 1/2 = 0/1", p4.getTu() == 0 && p4.getMau() == 1);

        PhanSo p5 = new PhanSo(1, -2);
        check("chuan hoa mau am 1/-2 -> -1/2", p5.getTu() == -1 && p5.getMau() == 2);

        try {
            new PhanSo(1, 0);
            check("chan mau so bang 0", false);
        } catch (IllegalArgumentException e) {
            check("chan mau so bang 0", true);
        }

        // RMI integration test
        int port;
        try (Serverrmi.ServerHandle server = Serverrmi.startServer(0)) {
            port = server.getPort();
            Registry reg = LocateRegistry.getRegistry("127.0.0.1", port);
            InterfaceCalc calc = (InterfaceCalc) reg.lookup(Serverrmi.SERVICE_NAME);

            check("RMI sum(28, -9) = 19", calc.sum(28, -9) == 19);
            check("RMI sum(0, 0) = 0", calc.sum(0, 0) == 0);

            try {
                calc.sum(Integer.MAX_VALUE, 1);
                check("RMI chan tran so int", false);
            } catch (Exception e) {
                check("RMI chan tran so int", true);
            }

            PhanSo r1 = calc.sum(new PhanSo(3, 4), new PhanSo(1, 6));
            check("RMI sum(3/4, 1/6) = 11/12", r1.getTu() == 11 && r1.getMau() == 12);

            PhanSo r2 = calc.sum(new PhanSo(-2, 5), new PhanSo(3, 10));
            check("RMI sum(-2/5, 3/10) = -1/10", r2.getTu() == -1 && r2.getMau() == 10);
        }

        // Sau khi dong server, lookup phai that bai
        try {
            LocateRegistry.getRegistry("127.0.0.1", port).lookup(Serverrmi.SERVICE_NAME);
            check("dong server ngung registry sach", false);
        } catch (Exception e) {
            check("dong server ngung registry sach", true);
        }

        System.out.println("=== KET QUA BAI 7.2.1: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) {
            System.exit(1);
        }
    }
}
