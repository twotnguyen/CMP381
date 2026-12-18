package thuchanh6;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/** Test headless cho Bai 6: UDP client-server, chat, multicast va truyen file. */
public class TestSuite {

    private static final String NHOM_CHAT = "239.255.6.10";
    private static final String NHOM_MOT_TIN = "239.255.6.11";
    private static int soPass;
    private static int soFail;

    public static void main(String[] args) throws Exception {
        System.out.println("=== BAI 6 TEST SUITE ===");
        Path tmp = Files.createTempDirectory("cmp381-bai6-");
        try {
            kiemTraChuHoa();
            kiemTraMayTinh();
            kiemTraChat();
            kiemTraChatMulticast();
            kiemTraGuiFile(tmp);
            kiemTraMotTin();
            kiemTraForm();
        } finally {
            xoaTam(tmp);
        }
        System.out.println("=== KET QUA: " + soPass + " pass, " + soFail + " fail ===");
        if (soFail > 0) {
            System.exit(1);
        }
    }

    private static void kiemTraChuHoa() throws Exception {
        check("6.2.1 chu hoa ASCII", "XIN CHAO".equals(UdpServer.chuHoa("xin chao")));
        check("6.2.1 chu hoa tieng Viet", "TIẾNG VIỆT".equals(UdpServer.chuHoa("tiếng việt")));

        try (UdpServer server = new UdpServer(0)) {
            server.start();
            String kq = UdpClient.gui("127.0.0.1", server.cong(), "hello", 3000);
            check("6.2.1 client nhan ket qua chu hoa", "HELLO".equals(kq));
            check("6.2.1 chuoi rong duoc xu ly",
                    UdpClient.gui("127.0.0.1", server.cong(), "", 3000).isEmpty());

            int soClient = 8;
            ExecutorService pool = Executors.newFixedThreadPool(soClient);
            try {
                List<Future<String>> ketQua = new ArrayList<>();
                for (int i = 0; i < soClient; i++) {
                    int so = i;
                    ketQua.add(pool.submit(
                            () -> UdpClient.gui("127.0.0.1", server.cong(), "may " + so, 3000)));
                }
                boolean dung = true;
                for (int i = 0; i < soClient; i++) {
                    dung &= ("MAY " + i).equals(ketQua.get(i).get(5, TimeUnit.SECONDS));
                }
                check("6.2.1 server da luong phuc vu 8 client cung luc", dung);
            } finally {
                pool.shutdownNow();
            }
        }

        int congTrong = congTrong();
        boolean hetThoiGian = false;
        try {
            UdpClient.gui("127.0.0.1", congTrong, "khong co server", 300);
        } catch (SocketTimeoutException e) {
            hetThoiGian = true;
        }
        check("6.2.1 client timeout khi khong co server", hetThoiGian);
    }

    private static void kiemTraMayTinh() throws Exception {
        check("6.2.2 phep cong", "8".equals(PhepTinh.tinh("5 + 3")));
        check("6.2.2 phep tru", "6".equals(PhepTinh.tinh("10 - 4")));
        check("6.2.2 phep nhan", "42".equals(PhepTinh.tinh("6 * 7")));
        check("6.2.2 phep chia nguyen", "3".equals(PhepTinh.tinh("7 / 2")));
        check("6.2.2 chia cho 0 tra loi loi", PhepTinh.tinh("5 / 0").startsWith("Lỗi"));
        check("6.2.2 phep toan khong hop le",
                PhepTinh.tinh("5 ^ 3").startsWith("Lỗi"));
        check("6.2.2 so nguyen khong hop le",
                PhepTinh.tinh("abc + 3").startsWith("Lỗi"));
        check("6.2.2 bieu thuc thieu toan hang",
                PhepTinh.tinh("5 +").startsWith("Lỗi"));

        try (UdpServer server = new UdpServer(0, PhepTinh::tinh)) {
            server.start();
            check("6.2.2 client-server tinh dung",
                    "42".equals(UdpClient.gui("127.0.0.1", server.cong(), "6 * 7", 3000)));

            int soClient = 6;
            ExecutorService pool = Executors.newFixedThreadPool(soClient);
            try {
                List<Future<String>> ketQua = new ArrayList<>();
                for (int i = 0; i < soClient; i++) {
                    int so = i;
                    ketQua.add(pool.submit(
                            () -> UdpClient.gui("127.0.0.1", server.cong(), so + " + 10", 3000)));
                }
                boolean dung = true;
                for (int i = 0; i < soClient; i++) {
                    dung &= String.valueOf(i + 10).equals(ketQua.get(i).get(5, TimeUnit.SECONDS));
                }
                check("6.2.2 server da luong phuc vu 6 client cung luc", dung);
            } finally {
                pool.shutdownNow();
            }
        }
    }

    private static void kiemTraChat() throws Exception {
        try (ChatPeer a = new ChatPeer(0); ChatPeer b = new ChatPeer(0)) {
            BlockingQueue<String> nhanA = new LinkedBlockingQueue<>();
            BlockingQueue<String> nhanB = new LinkedBlockingQueue<>();
            a.start(nhanA::add);
            b.start(nhanB::add);
            check("6.2.3 hai peer dang chay", a.dangChay() && b.dangChay());

            a.gui("chao B", "127.0.0.1", b.cong());
            check("6.2.3 A gui thi B nhan", "chao B".equals(nhanB.poll(3, TimeUnit.SECONDS)));
            check("6.2.3 A khong nhan lai tin cua minh", nhanA.poll(300, TimeUnit.MILLISECONDS) == null);

            b.gui("chao A tiếng Việt", "127.0.0.1", a.cong());
            check("6.2.3 B tra loi A nhan dung Unicode",
                    "chao A tiếng Việt".equals(nhanA.poll(3, TimeUnit.SECONDS)));
        }

        ChatPeer mot = new ChatPeer(0);
        mot.start(noiDung -> { });
        mot.close();
        check("6.2.3 close dung luong nhan", !mot.dangChay());
        mot.close();
        check("6.2.3 close lap lai khong loi", !mot.dangChay());
    }

    private static void kiemTraChatMulticast() throws Exception {
        int cong = congTrong();
        NetworkInterface giaoDien = giaoDienMacDinh();
        try (MulticastChat a = new MulticastChat(NHOM_CHAT, cong, "An", giaoDien);
                MulticastChat b = new MulticastChat(NHOM_CHAT, cong, "Binh", giaoDien)) {
            BlockingQueue<String> nhanA = new LinkedBlockingQueue<>();
            BlockingQueue<String> nhanB = new LinkedBlockingQueue<>();
            a.start(nhanA::add);
            b.start(nhanB::add);

            a.gui("chao ca nhom");
            check("6.2.4 B nhan tin cua A kem nick",
                    "An: chao ca nhom".equals(nhanB.poll(3, TimeUnit.SECONDS)));
            check("6.2.4 A cung nhan tin cua chinh minh",
                    "An: chao ca nhom".equals(nhanA.poll(3, TimeUnit.SECONDS)));

            b.gui("Binh tra loi");
            check("6.2.4 A nhan tin tra loi cua B",
                    "Binh: Binh tra loi".equals(nhanA.poll(3, TimeUnit.SECONDS)));
        }

        boolean tuChoi = false;
        try {
            new MulticastChat("127.0.0.1", cong, "Sai", giaoDien);
        } catch (IllegalArgumentException e) {
            tuChoi = true;
        }
        check("6.2.4 tu choi dia chi khong phai multicast", tuChoi);
        check("6.2.4 nhan dien dia chi multicast",
                MulticastChat.laMulticast(NHOM_CHAT) && !MulticastChat.laMulticast("127.0.0.1"));

        MulticastChat mot = new MulticastChat(NHOM_CHAT, congTrong(), "Mot", giaoDien);
        mot.start(noiDung -> { });
        mot.ngatKetNoi();
        check("6.2.4 ngat ket noi dung luong nhan", !mot.dangChay());
        mot.close();
    }

    private static void kiemTraGuiFile(Path tmp) throws Exception {
        byte[] duLieu = new byte[5000];
        new Random(6).nextBytes(duLieu);
        Path nhan = nhanFile(tmp, "nguon.bin", duLieu, congTrong(), 5000);
        check("6.3.1 file nhan duoc tao", Files.exists(nhan));
        check("6.3.1 giu nguyen ten file", "nguon.bin".equals(nhan.getFileName().toString()));
        check("6.3.1 noi dung file giong het (5000 byte)",
                Arrays.equals(duLieu, Files.readAllBytes(nhan)));

        byte[] rong = new byte[0];
        Path nhanRong = nhanFile(tmp, "rong.bin", rong, congTrong(), 5000);
        check("6.3.1 truyen file rong", Files.size(nhanRong) == 0);

        byte[] lon = new byte[100_000];
        new Random(16).nextBytes(lon);
        Path nhanLon = nhanFile(tmp, "lon.bin", lon, congTrong(), 5000);
        check("6.3.1 truyen file lon 100000 byte qua nhieu goi",
                Arrays.equals(lon, Files.readAllBytes(nhanLon)));

        boolean loiNguon = false;
        try {
            UdpFileSender.gui(tmp.resolve("khong-co.bin"), "127.0.0.1", congTrong(), 300);
        } catch (IOException e) {
            loiNguon = true;
        }
        check("6.3.1 file nguon khong ton tai bao loi", loiNguon);

        UdpFileReceiver cho = new UdpFileReceiver(congTrong());
        boolean hetThoiGian = false;
        try {
            cho.nhan(tmp.resolve("nhan-cho"), 300);
        } catch (SocketTimeoutException e) {
            hetThoiGian = true;
        } finally {
            cho.close();
        }
        check("6.3.1 ben nhan timeout khi khong co file", hetThoiGian);

        int cong = congTrong();
        UdpFileReceiver xau = new UdpFileReceiver(cong);
        Thread luongXau = new Thread(() -> {
            try {
                xau.nhan(tmp.resolve("nhan-xau"), 3000);
            } catch (IOException e) {
                // Mong doi: ten file bi tu choi.
            }
        }, "test-nhan-xau");
        luongXau.start();
        String traLoi;
        try (DatagramSocket gui = new DatagramSocket()) {
            gui.setSoTimeout(3000);
            byte[] goi = "START 4 ../xau.txt\n".getBytes(StandardCharsets.UTF_8);
            gui.send(new DatagramPacket(goi, goi.length,
                    InetAddress.getByName("127.0.0.1"), cong));
            DatagramPacket p = new DatagramPacket(new byte[256], 256);
            gui.receive(p);
            traLoi = new String(p.getData(), p.getOffset(), p.getLength(), StandardCharsets.UTF_8);
        } finally {
            luongXau.join(5000);
            xau.close();
        }
        check("6.3.1 tu choi ten file co ../", traLoi.startsWith("LOI"));
        check("6.3.1 khong ghi file ra ngoai thu muc", !Files.exists(tmp.resolve("xau.txt")));
    }

    private static Path nhanFile(Path tmp, String ten, byte[] duLieu, int cong, int timeoutMs)
            throws Exception {
        Path nguon = tmp.resolve(ten);
        Files.write(nguon, duLieu);
        Path thuMuc = tmp.resolve("nhan-" + ten);
        UdpFileReceiver nhan = new UdpFileReceiver(cong);
        Path[] ketQua = new Path[1];
        IOException[] loi = new IOException[1];
        Thread luong = new Thread(() -> {
            try {
                ketQua[0] = nhan.nhan(thuMuc, timeoutMs);
            } catch (IOException e) {
                loi[0] = e;
            }
        }, "test-nhan-" + ten);
        luong.start();
        try {
            UdpFileSender.gui(nguon, "127.0.0.1", cong, 3000);
        } finally {
            luong.join(10_000);
            nhan.close();
        }
        if (loi[0] != null) {
            throw loi[0];
        }
        return ketQua[0];
    }

    private static void kiemTraMotTin() throws Exception {
        int cong = congTrong();
        NetworkInterface giaoDien = giaoDienMacDinh();
        InetAddress nhom = InetAddress.getByName(NHOM_MOT_TIN);
        try (MulticastSocket nghe = new MulticastSocket(cong)) {
            if (giaoDien != null) { nghe.setNetworkInterface(giaoDien); }
            nghe.joinGroup(new java.net.InetSocketAddress(nhom, cong), giaoDien);
            nghe.setSoTimeout(3000);

            String kq = MulticastMotTin.guiVaNhan(NHOM_MOT_TIN, cong,
                    "xin chao multicast", 3000, giaoDien);
            check("6.3.2 gui va nhan lai dung thong diep", "xin chao multicast".equals(kq));

            DatagramPacket goi = new DatagramPacket(new byte[256], 256);
            nghe.receive(goi);
            check("6.3.2 peer khac trong nhom cung nhan duoc",
                    "xin chao multicast".equals(new String(goi.getData(), goi.getOffset(),
                            goi.getLength(), StandardCharsets.UTF_8)));

            String unicode = MulticastMotTin.guiVaNhan(NHOM_MOT_TIN, cong,
                    "tiếng Việt", 3000, giaoDien);
            check("6.3.2 thong diep Unicode", "tiếng Việt".equals(unicode));
        }

        boolean tuChoi = false;
        try {
            MulticastMotTin.guiVaNhan("127.0.0.1", congTrong(), "sai", 300, giaoDien);
        } catch (IllegalArgumentException e) {
            tuChoi = true;
        }
        check("6.3.2 tu choi dia chi khong phai multicast", tuChoi);
    }

    // Mac dinh (null) chu khong ep lo0: tren macOS gui multicast qua lo0
    // khong duoc giao toi cac socket cung join tren lo0 (da kiem chung bang probe),
    // trong khi giao dien mac dinh giao dung ca hai chieu.
    /** Khoi tao tung form trong headless: bat loi som neu .form/.java lech nhau. */
    private static void kiemTraForm() {
        check("form 6.2.1 Uppercase khoi tao", khoiTao(FrmUppercase::new));
        check("form 6.2.2 Calculator khoi tao", khoiTao(FrmCalculator::new));
        check("form 6.2.3 Chat khoi tao", khoiTao(FrmChat::new));
        check("form 6.2.4 MulticastChat khoi tao", khoiTao(FrmMulticastChat::new));
        check("form 6.3.1 FileTransfer khoi tao", khoiTao(FrmFileTransfer::new));
        check("form 6.3.2 MulticastOne khoi tao", khoiTao(FrmMulticastOne::new));
    }

    private static boolean khoiTao(java.util.concurrent.Callable<Object> tao) {
        try {
            return tao.call() != null;
        } catch (Throwable t) {
            System.out.println("   loi: " + t);
            return false;
        }
    }

    private static NetworkInterface giaoDienMacDinh() {
        return null;
    }

    private static int congTrong() throws IOException {
        try (DatagramSocket socket = new DatagramSocket(0)) {
            return socket.getLocalPort();
        }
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
