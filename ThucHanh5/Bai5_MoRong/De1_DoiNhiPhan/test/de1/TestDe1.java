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

/** Test headless cho De 1: doi so nguyen sang nhi phan & client 2 gui truoc, doi client 1 exit. */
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

            // 1. Phien client don: tra ket qua ngay, khong in thong bao phai cho
            String input = "10\nabc\n-5\nexit\n";
            ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
            BinaryClient.chayPhien("127.0.0.1", port,
                    new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                    new PrintStream(outBuf, true, StandardCharsets.UTF_8), 300);
            String outText = outBuf.toString(StandardCharsets.UTF_8);
            check("client 1 nhan 1010 cho 10", outText.contains("Kết quả: 1010"));
            check("client 1 nhan thong bao loi cho abc",
                    outText.contains("Kết quả: không phải là số nguyên"));
            check("client 1 nhan -101 cho -5", outText.contains("Kết quả: -101"));
            check("client 1 khong bi in thong bao cho khi server ranh",
                    !outText.contains(BinaryClient.THONG_BAO_CHO));
            check("client 1 thoat khi go exit", outText.contains("Đã thoát chương trình client"));

            // 2. Client 1 dang giu ket noi -> Client 2 nhap & gui "13" + "exit":
            //    Client 2 chua ra ket qua lien, in thong bao phai cho;
            //    khi Client 1 go exit thi server xu ly ngay "13" -> "1101" cho Client 2.
            try (Socket c1 = new Socket("127.0.0.1", port)) {
                c1.setSoTimeout(3000);
                BufferedReader in1 = new BufferedReader(
                        new InputStreamReader(c1.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out1 = new PrintWriter(
                        new OutputStreamWriter(c1.getOutputStream(), StandardCharsets.UTF_8), true);

                // Dam bao Server da accept Client 1 truoc khi Client 2 ket noi
                out1.println("7");
                check("client 1 hoat dong truoc (7 -> 111)", "111".equals(in1.readLine()));

                ByteArrayOutputStream out2Buf = new ByteArrayOutputStream();
                ExecutorService pool = Executors.newSingleThreadExecutor();
                try {
                    Future<String> ketQuaC2 = pool.submit(() -> {
                        BinaryClient.chayPhien("127.0.0.1", port,
                                new ByteArrayInputStream("13\nexit\n".getBytes(StandardCharsets.UTF_8)),
                                new PrintStream(out2Buf, true, StandardCharsets.UTF_8), 150);
                        return out2Buf.toString(StandardCharsets.UTF_8);
                    });

                    boolean client2DangDoi = false;
                    try {
                        ketQuaC2.get(400, TimeUnit.MILLISECONDS);
                    } catch (TimeoutException e) {
                        client2DangDoi = true;
                    }
                    check("client 2 chua nhan ket qua khi client 1 chua exit", client2DangDoi);
                    check("client 2 hien thong bao phai cho trong luc doi",
                            out2Buf.toString(StandardCharsets.UTF_8)
                                    .contains(BinaryClient.THONG_BAO_CHO));

                    // Client 1 exit -> server nhan va xu ly luon chuoi "13" client 2 da gui truoc do
                    out1.println("exit");
                    c1.close();

                    String kq2 = ketQuaC2.get(5, TimeUnit.SECONDS);
                    check("client 2 nhan ngay 1101 cho chuoi 13 da gui truoc khi client 1 exit",
                            kq2.contains("Kết quả: 1101"));
                } finally {
                    pool.shutdownNow();
                }
            }

            // 3. Server van song sau khi client ngat dot ngot khong gui exit
            try (Socket cDotNgot = new Socket("127.0.0.1", port)) {
                // Ket noi roi dong ngay
            }
            try (Socket c3 = new Socket("127.0.0.1", port)) {
                c3.setSoTimeout(3000);
                BufferedReader in3 = new BufferedReader(
                        new InputStreamReader(c3.getInputStream(), StandardCharsets.UTF_8));
                PrintWriter out3 = new PrintWriter(
                        new OutputStreamWriter(c3.getOutputStream(), StandardCharsets.UTF_8), true);
                out3.println("15");
                check("server van phuc vu client 3 sau khi moi client truoc da thoat (15 -> 1111)",
                        "1111".equals(in3.readLine()));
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
