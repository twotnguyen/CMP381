package thuchanh5;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Stream;

/** Test headless cho Bai 5: TCP, chat, quet cong, thong tin socket va FTP mo phong. */
public class TestSuite {

    private static int soPass;
    private static int soFail;

    public static void main(String[] args) throws Exception {
        System.out.println("=== BAI 5 TEST SUITE ===");
        Path tmp = Files.createTempDirectory("cmp381-bai5-");
        try {
            kiemTraChuHoa();
            kiemTraMayTinh();
            kiemTraChat();
            kiemTraQuetCong();
            kiemTraSocketInfo();
            kiemTraFtp(tmp);
        } finally {
            xoaTam(tmp);
        }
        System.out.println("=== KET QUA: " + soPass + " pass, " + soFail + " fail ===");
        if (soFail > 0) {
            System.exit(1);
        }
    }

    private static void kiemTraChuHoa() throws Exception {
        check("5.3.1 xuLy chuyen chuoi thanh chu hoa",
                "XIN CHAO".equals(TcpUpperServer.xuLy("xin chao")));

        try (TcpUpperServer server = new TcpUpperServer(0)) {
            server.batDau();
            check("5.3.1 client nhan ket qua chu hoa",
                    "HELLO".equals(TcpUpperClient.gui("127.0.0.1", server.port(), "hello")));

            int soClient = 8;
            ExecutorService pool = Executors.newFixedThreadPool(soClient);
            try {
                CountDownLatch cungLuc = new CountDownLatch(1);
                List<Future<String>> ketQua = new ArrayList<>();
                for (int i = 0; i < soClient; i++) {
                    int chiSo = i;
                    ketQua.add(pool.submit(() -> {
                        cungLuc.await();
                        return TcpUpperClient.gui("127.0.0.1", server.port(), "client" + chiSo);
                    }));
                }
                cungLuc.countDown();
                boolean dung = true;
                for (int i = 0; i < soClient; i++) {
                    dung &= ("CLIENT" + i).equals(ketQua.get(i).get(5, TimeUnit.SECONDS));
                }
                check("5.3.1 server da luong phuc vu " + soClient + " client cung luc", dung);
            } finally {
                pool.shutdownNow();
            }

            int cong = server.port();
            server.dong();
            check("5.3.1 dong server giai phong cong", !moDuoc("127.0.0.1", cong));
        }
    }

    private static void kiemTraMayTinh() throws Exception {
        check("5.3.2 phep cong", "12".equals(TcpCalculatorServer.tinh(7, 5, "+")));
        check("5.3.2 phep tru", "2".equals(TcpCalculatorServer.tinh(7, 5, "-")));
        check("5.3.2 phep nhan", "35".equals(TcpCalculatorServer.tinh(7, 5, "*")));
        check("5.3.2 phep chia nguyen", "1".equals(TcpCalculatorServer.tinh(7, 5, "/")));
        check("5.3.2 chia cho 0 bao loi",
                "Khong the chia cho 0".equals(TcpCalculatorServer.tinh(7, 0, "/")));
        check("5.3.2 phep toan khong hop le bao loi",
                "Phep toan khong hop le".equals(TcpCalculatorServer.tinh(7, 5, "%")));

        try (TcpCalculatorServer server = new TcpCalculatorServer(0)) {
            server.batDau();
            check("5.3.2 client tinh qua socket",
                    "12".equals(TcpCalculatorClient.tinh("127.0.0.1", server.port(), 7, 5, "+")));
            check("5.3.2 client nhan loi chia cho 0",
                    "Khong the chia cho 0".equals(
                            TcpCalculatorClient.tinh("127.0.0.1", server.port(), 7, 0, "/")));

            int soClient = 6;
            ExecutorService pool = Executors.newFixedThreadPool(soClient);
            try {
                CountDownLatch cungLuc = new CountDownLatch(1);
                List<Future<String>> ketQua = new ArrayList<>();
                for (int i = 0; i < soClient; i++) {
                    int chiSo = i;
                    ketQua.add(pool.submit(() -> {
                        cungLuc.await();
                        return TcpCalculatorClient.tinh("127.0.0.1", server.port(),
                                chiSo, chiSo, "+");
                    }));
                }
                cungLuc.countDown();
                boolean dung = true;
                for (int i = 0; i < soClient; i++) {
                    dung &= String.valueOf(i + i).equals(ketQua.get(i).get(5, TimeUnit.SECONDS));
                }
                check("5.3.2 server da luong phuc vu " + soClient + " client cung luc", dung);
            } finally {
                pool.shutdownNow();
            }

            try (Socket socket = new Socket("127.0.0.1", server.port())) {
                socket.setSoTimeout(3000);
                OutputStream out = socket.getOutputStream();
                out.write("abc\n5\n+\n".getBytes(StandardCharsets.UTF_8));
                out.flush();
                String traLoi = SocketIO.docDong(socket.getInputStream());
                check("5.3.2 so nguyen sai tra ve thong bao",
                        "So nguyen khong hop le".equals(traLoi));
            }
        }
    }

    private static void kiemTraChat() throws Exception {
        List<String> nhanAn = new CopyOnWriteArrayList<>();
        List<String> nhanBinh = new CopyOnWriteArrayList<>();
        try (ChatPeer an = new ChatPeer("An", nhanAn::add);
                ChatPeer binh = new ChatPeer("Binh", nhanBinh::add)) {
            an.langNghe(0);
            check("5.3.3 lang nghe cap cong dong", an.port() > 0);

            binh.ketNoi("127.0.0.1", an.port());
            check("5.3.3 peer chu dong ket noi duoc", binh.daKetNoi());

            long han = System.currentTimeMillis() + 3000;
            while (!an.daKetNoi() && System.currentTimeMillis() < han) {
                Thread.sleep(20);
            }
            check("5.3.3 peer lang nghe chap nhan ket noi", an.daKetNoi());

            binh.gui("chao An");
            check("5.3.3 An nhan duoc tin cua Binh",
                    doiCho(nhanAn, "Binh: chao An", 3000));

            an.gui("chao Binh");
            check("5.3.3 Binh nhan duoc tin cua An",
                    doiCho(nhanBinh, "An: chao Binh", 3000));

            try (ChatPeer motMinh = new ChatPeer("Mot", tin -> { })) {
                boolean baoLoi = false;
                try {
                    motMinh.gui("x");
                } catch (IllegalStateException e) {
                    baoLoi = true;
                }
                check("5.3.3 gui khi chua ket noi bao loi", baoLoi);
            }

            binh.dong();
            check("5.3.3 dong peer ngat ket noi", !binh.daKetNoi());
        }
    }

    private static void kiemTraQuetCong() throws Exception {
        try (ServerSocket mo = new ServerSocket(0)) {
            int congMo = mo.getLocalPort();
            check("5.3.4 tim thay cong dang mo",
                    PortScanner.quet("127.0.0.1", congMo, congMo, 500).equals(List.of(congMo)));

            int congDong = timCongDong();
            check("5.3.4 cong da dong khong nam trong ket qua",
                    PortScanner.quet("127.0.0.1", congDong, congDong, 200).isEmpty());
        }

        boolean loiThuTu = false;
        try {
            PortScanner.quet("127.0.0.1", 100, 99, 100);
        } catch (IllegalArgumentException e) {
            loiThuTu = true;
        }
        check("5.3.4 khoang cong nguoc bao loi", loiThuTu);

        boolean loiGioiHan = false;
        try {
            PortScanner.quet("127.0.0.1", 65535, 70000, 100);
        } catch (IllegalArgumentException e) {
            loiGioiHan = true;
        }
        check("5.3.4 cong vuot 65535 bao loi", loiGioiHan);
    }

    private static void kiemTraSocketInfo() throws Exception {
        String cucBo = SocketInfo.thongTinCucBo();
        check("5.3.5 thong tin socket cuc bo",
                cucBo.contains("May cuc bo") && cucBo.contains("Socket cuc bo"));

        try (ServerSocket server = new ServerSocket(0)) {
            String ketNoi = SocketInfo.thongTinKetNoi("127.0.0.1", server.getLocalPort(), 1000);
            check("5.3.5 thong tin ket noi toi may chu",
                    ketNoi.contains("Socket may chu")
                            && ketNoi.contains(":" + server.getLocalPort())
                            && ketNoi.contains("Da ket noi: true"));
        }

        int congDong = timCongDong();
        boolean baoLoi = false;
        try {
            SocketInfo.thongTinKetNoi("127.0.0.1", congDong, 300);
        } catch (IOException e) {
            baoLoi = true;
        }
        check("5.3.5 ket noi cong dong bao loi", baoLoi);
    }

    private static void kiemTraFtp(Path tmp) throws Exception {
        Path goc = tmp.resolve("ftp-root");
        Files.createDirectories(goc.resolve("sub"));
        byte[] noiDung = "Noi dung FTP\nTieng Viet: xin chao".getBytes(StandardCharsets.UTF_8);
        Files.write(goc.resolve("hello.txt"), noiDung);
        Files.write(goc.resolve("sub").resolve("note.txt"),
                "ghi chu trong thu muc con".getBytes(StandardCharsets.UTF_8));
        Files.write(tmp.resolve("ngoai.txt"), "bi mat".getBytes(StandardCharsets.UTF_8));

        FtpXacThuc xacThuc = (user, pass) ->
                "demo".equals(user) && "123".equals(pass) ? goc.toString() : null;

        try (FtpServer server = new FtpServer(0, xacThuc)) {
            server.batDau();

            try (FtpClient client = new FtpClient("127.0.0.1", server.port(), 2000)) {
                String thuMuc = client.dangNhap("demo", "123");
                check("5.3.6 dang nhap tra ve thu muc goc",
                        goc.toFile().getCanonicalPath()
                                .equals(new File(thuMuc).getCanonicalPath()));

                check("5.3.6 tai file dung noi dung",
                        Arrays.equals(noiDung, client.tai("hello.txt")));
                check("5.3.6 tai file trong thu muc con",
                        "ghi chu trong thu muc con".equals(new String(
                                client.tai("sub/note.txt"), StandardCharsets.UTF_8)));

                check("5.3.6 file khong ton tai bao loi",
                        loiKhiTai(client, "khong-co.txt", "Khong tim thay"));
                check("5.3.6 duong dan thoat thu muc goc bi chan",
                        loiKhiTai(client, "../ngoai.txt", "Duong dan khong hop le"));
                check("5.3.6 yeu cau thu muc bao loi",
                        loiKhiTai(client, "sub", "Khong phai tap tin"));
                check("5.3.6 duong dan rong bao loi",
                        loiKhiTai(client, "  ", "Duong dan khong hop le"));
                check("5.3.6 duong dan tuyet doi bi chan",
                        loiKhiTai(client, tmp.resolve("ngoai.txt").toAbsolutePath().toString(),
                                "Duong dan khong hop le"));
            }

            boolean saiMatKhau = false;
            String thongBao = "";
            try (FtpClient client = new FtpClient("127.0.0.1", server.port(), 2000)) {
                try {
                    client.dangNhap("demo", "sai");
                } catch (FtpException e) {
                    saiMatKhau = true;
                    thongBao = e.getMessage();
                }
            }
            check("5.3.6 sai mat khau bao loi",
                    saiMatKhau && thongBao.contains("Dang nhap khong thanh cong"));

            try (FtpClient client = new FtpClient("127.0.0.1", server.port(), 2000)) {
                boolean chuaDangNhap = false;
                try {
                    client.tai("hello.txt");
                } catch (FtpException e) {
                    chuaDangNhap = "Chua dang nhap".equals(e.getMessage());
                }
                check("5.3.6 chua dang nhap khong tai duoc", chuaDangNhap);
            }

            kiemTraTuanTu(server);
            int cong = server.port();
            server.dong();
            check("5.3.6 dong server giai phong cong", !moDuoc("127.0.0.1", cong));
        }
    }

    private static void kiemTraTuanTu(FtpServer server) throws Exception {
        try (FtpClient client1 = new FtpClient("127.0.0.1", server.port(), 2000)) {
            client1.dangNhap("demo", "123");
            ExecutorService pool = Executors.newSingleThreadExecutor();
            try {
                Future<String> client2 = pool.submit(() -> {
                    try (FtpClient c = new FtpClient("127.0.0.1", server.port(), 2000)) {
                        return c.dangNhap("demo", "123");
                    }
                });
                boolean biChan = false;
                try {
                    client2.get(300, TimeUnit.MILLISECONDS);
                } catch (TimeoutException e) {
                    biChan = true;
                }
                check("5.3.6 server xu ly tuan tu client thu hai", biChan);
                client1.dong();
                String thuMuc = client2.get(5, TimeUnit.SECONDS);
                check("5.3.6 client thu hai tiep tuc sau khi client dau dong",
                        thuMuc != null && !thuMuc.isEmpty());
            } finally {
                pool.shutdownNow();
            }
        }
    }

    private static boolean loiKhiTai(FtpClient client, String duongDan, String batDauThongBao)
            throws IOException {
        try {
            client.tai(duongDan);
            return false;
        } catch (FtpException e) {
            return e.getMessage() != null && e.getMessage().startsWith(batDauThongBao);
        }
    }

    private static int timCongDong() throws IOException {
        try (ServerSocket tam = new ServerSocket(0)) {
            return tam.getLocalPort();
        }
    }

    private static boolean moDuoc(String host, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), 300);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean doiCho(List<String> danhSach, String canTim, long timeoutMs)
            throws InterruptedException {
        long han = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < han) {
            if (danhSach.contains(canTim)) {
                return true;
            }
            Thread.sleep(20);
        }
        return danhSach.contains(canTim);
    }

    private static void xoaTam(Path tmp) throws IOException {
        try (Stream<Path> paths = Files.walk(tmp)) {
            List<Path> tatCa = paths.sorted(Comparator.reverseOrder()).toList();
            for (Path p : tatCa) {
                Files.deleteIfExists(p);
            }
        }
    }

    private static void check(String ten, boolean dung) {
        System.out.println((dung ? "PASS - " : "FAIL - ") + ten);
        if (dung) {
            soPass++;
        } else {
            soFail++;
        }
    }
}
