package de1;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Test headless cho De 1: doi so nguyen sang nhi phan & hang doi tuan tu 1 client. */
public class TestDe1 {

    private static int pass;
    private static int fail;

    public static void main(String[] args) throws Exception {
        System.out.println("=== TEST DE 1 (DOI NHI PHAN) ===");
        kiemTraHelper();
        kiemTraServerVaHangDoi();
        System.out.println("=== KET QUA DE 1: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) {
            System.exit(1);
        }
    }

    private static void kiemTraHelper() {
        check("0 -> 0", "0".equals(BinaryConverter.doiSangNhiPhan("0")));
        check("1 -> 1", "1".equals(BinaryConverter.doiSangNhiPhan("1")));
        check("10 -> 1010", "1010".equals(BinaryConverter.doiSangNhiPhan("10")));
        check("255 -> 11111111", "11111111".equals(BinaryConverter.doiSangNhiPhan(" 255 ")));
        check("-10 -> -1010", "-1010".equals(BinaryConverter.doiSangNhiPhan("-10")));
        check("so nguyen lon (BigInteger)",
                "100000000000000000000000000000000".equals(
                        BinaryConverter.doiSangNhiPhan("4294967296")));
        check("chuoi chu -> khong phai la so nguyen",
                BinaryConverter.THONG_BAO_LOI.equals(BinaryConverter.doiSangNhiPhan("abc")));
        check("so thap phan -> khong phai la so nguyen",
                BinaryConverter.THONG_BAO_LOI.equals(BinaryConverter.doiSangNhiPhan("12.5")));
        check("chuoi rong -> khong phai la so nguyen",
                BinaryConverter.THONG_BAO_LOI.equals(BinaryConverter.doiSangNhiPhan("   ")));
        check("null -> khong phai la so nguyen",
                BinaryConverter.THONG_BAO_LOI.equals(BinaryConverter.doiSangNhiPhan(null)));
        check("exit nhan dien dung", BinaryConverter.laLenhThoat("exit")
                && BinaryConverter.laLenhThoat(" EXIT "));
    }

    private static void kiemTraServerVaHangDoi() throws Exception {
        try (BinaryServer server = new BinaryServer(0)) {
            server.batDauNen();
            int port = server.port();

            // 1. Phien client tuong tac day du qua BinaryClient.chayPhien
            String input = "10\nabc\n-5\nexit\n";
            ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
            BinaryClient.chayPhien("127.0.0.1", port,
                    new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                    new PrintStream(outBuf, true, StandardCharsets.UTF_8));
            String outText = outBuf.toString(StandardCharsets.UTF_8);
            check("client nhan 1010 cho 10", outText.contains("Kết quả: 1010"));
            check("client nhan thong bao loi cho abc",
                    outText.contains("Kết quả: không phải là số nguyên"));
            check("client nhan -101 cho -5", outText.contains("Kết quả: -101"));
            check("client thoat khi go exit", outText.contains("Đã thoát chương trình client"));

            // 2. Kiem tra 1 client tai 1 thoi diem: client 2 phai doi den khi client 1 ket thuc
            try (Socket c1 = new Socket("127.0.0.1", port)) {
                c1.setSoTimeout(3000);
                BufferedReader in1 = new BufferedReader(
                        new InputStreamReader(c1.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out1 = new PrintWriter(
                        new OutputStreamWriter(c1.getOutputStream(), StandardCharsets.UTF_8), true);
                check("client 1 nhan READY ngay", BinaryServer.READY_SIGNAL.equals(in1.readLine()));

                ExecutorService pool = Executors.newSingleThreadExecutor();
                try {
                    Future<String> ketQuaC2 = pool.submit(() -> {
                        try (Socket c2 = new Socket("127.0.0.1", port)) {
                            c2.setSoTimeout(5000);
                            BufferedReader in2 = new BufferedReader(
                                    new InputStreamReader(c2.getInputStream(), StandardCharsets.UTF_8));
                            PrintWriter out2 = new PrintWriter(
                                    new OutputStreamWriter(c2.getOutputStream(), StandardCharsets.UTF_8), true);
                            String ready = in2.readLine();
                            if (!BinaryServer.READY_SIGNAL.equals(ready)) {
                                return "BAD_READY:" + ready;
                            }
                            out2.println("5");
                            String res = in2.readLine();
                            out2.println("exit");
                            return res;
                        }
                    });

                    boolean client2DangDoi = false;
                    try {
                        ketQuaC2.get(350, TimeUnit.MILLISECONDS);
                    } catch (TimeoutException e) {
                        client2DangDoi = true;
                    }
                    check("client 2 phai doi khi client 1 dang ket noi", client2DangDoi);

                    // Client 1 gui 1 lenh roi exit
                    out1.println("7");
                    check("client 1 van hoat dong binh thuong (7 -> 111)", "111".equals(in1.readLine()));
                    out1.println("exit");
                    c1.close();

                    String kq2 = ketQuaC2.get(5, TimeUnit.SECONDS);
                    check("client 2 hoat dong ngay sau khi client 1 thoat (5 -> 101)", "101".equals(kq2));
                } finally {
                    pool.shutdownNow();
                }
            }

            // 3. Server van song sau khi client ngat dot ngot khong gui exit
            try (Socket cDotNgot = new Socket("127.0.0.1", port)) {
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(cDotNgot.getInputStream(), StandardCharsets.UTF_8));
                in.readLine(); // READY -> dong ngay
            }
            try (Socket c3 = new Socket("127.0.0.1", port)) {
                c3.setSoTimeout(3000);
                BufferedReader in3 = new BufferedReader(
                        new InputStreamReader(c3.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out3 = new PrintWriter(
                        new OutputStreamWriter(c3.getOutputStream(), StandardCharsets.UTF_8), true);
                check("server van phuc vu client 3 sau khi moi client truoc da thoat",
                        BinaryServer.READY_SIGNAL.equals(in3.readLine()));
                out3.println("15");
                check("client 3 nhan 1111 cho 15", "1111".equals(in3.readLine()));
                out3.println("exit");
            }
        }
    }

    private static void check(String ten, boolean dung) {
        System.out.println((dung ? "PASS - " : "FAIL - ") + ten);
        if (dung) {
            pass++;
        } else {
            fail++;
        }
    }
}
