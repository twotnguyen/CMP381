package thuchanh3;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Test headless cho Bai 3. Chi dung IP literal va "127.0.0.1" de khong phu thuoc DNS/mang,
 * nen ket qua on dinh. Cac bai hoi ten mien that (www.google.com, yahoomail.com) kiem tra
 * bang tay theo README.md.
 */
public class TestSuite {

    private static int soPass;
    private static int soFail;

    public static void main(String[] args) throws Exception {
        System.out.println("=== BAI 3 TEST SUITE ===");
        kiemTra31();
        kiemTra32();
        kiemTra33();
        kiemTra34();
        kiemTra35();
        kiemTra36();
        kiemTraSubnet();
        kiemTraForm();
        System.out.println("=== KET QUA: " + soPass + " pass, " + soFail + " fail ===");
        if (soFail > 0) {
            System.exit(1);
        }
    }

    private static void kiemTra31() {
        check("3.2.1 IPv4 literal -> IPv4", eq(() -> InetAddressHelper.phienBanIP("192.168.1.1"), "IPv4"));
        check("3.2.1 IPv6 literal -> IPv6",
                eq(() -> InetAddressHelper.phienBanIP("2001:0f68:0000:0000:0000:0000:1986:69af"), "IPv6"));
        check("3.2.1 ::1 la IPv6", eq(() -> InetAddressHelper.phienBanIP("::1"), "IPv6"));
        check("3.2.1 chuoi rong bao loi (khong roi ve loopback)",
                throwsUnknownHost(() -> InetAddressHelper.phienBanIP("   ")));
        check("3.2.1 null bao loi", throwsUnknownHost(() -> InetAddressHelper.phienBanIP(null)));
    }

    private static void kiemTra32() {
        check("3.2.2 127.0.0.1 chi co 1 IP",
                eq(() -> InetAddressHelper.tatCaIP("127.0.0.1"), List.of("127.0.0.1")));
        check("3.2.2 localhost co 127.0.0.1",
                tatCaChua(() -> InetAddressHelper.tatCaIP("localhost"), "127.0.0.1"));
        check("3.2.2 chuoi rong bao loi", throwsUnknownHost(() -> InetAddressHelper.tatCaIP("")));
        check("3.2.2 URL day du duoc tach lay host",
                eq(() -> InetAddressHelper.tatCaIP("https://127.0.0.1/trang?x=1"), List.of("127.0.0.1")));
        check("3.2.2 ten mien co duong dan khong co scheme",
                eq(() -> InetAddressHelper.tatCaIP("127.0.0.1/abc"), List.of("127.0.0.1")));
        check("3.2.2 URL khong co host bao loi",
                throwsUnknownHost(() -> InetAddressHelper.tatCaIP("https:///abc")));
        check("3.2.2 tenMienTu bo phan duong dan",
                eq(() -> InetAddressHelper.tenMienTu("https://www.hutech.edu.vn/"), "www.hutech.edu.vn"));
    }

    private static void kiemTra33() {
        check("3.2.3 IP loopback co ten mien khong rong",
                khongRong(() -> InetAddressHelper.tenMienCuaIP("127.0.0.1")));
        check("3.2.3 chuoi rong bao loi", throwsUnknownHost(() -> InetAddressHelper.tenMienCuaIP("")));
    }

    private static void kiemTra34() throws UnknownHostException {
        String local = InetAddress.getLocalHost().getHostAddress();
        check("3.2.4 IP may cuc bo la IP literal hop le",
                eq(() -> InetAddress.getByName(InetAddressHelper.ipMayCucBo()).getHostAddress(), local));
    }

    private static void kiemTra35() throws UnknownHostException {
        check("3.2.5 224.0.0.0 la Multicast",
                eq(() -> InetAddressHelper.loaiDiaChi("224.0.0.0"), "Đây là địa chỉ Multicast."));
        check("3.2.5 127.0.0.1 la Loopback",
                eq(() -> InetAddressHelper.loaiDiaChi("127.0.0.1"), "Đây là địa chỉ Loopback."));
        check("3.2.5 8.8.8.8 khong dac biet",
                eq(() -> InetAddressHelper.loaiDiaChi("8.8.8.8"), "Không thấy gì đặc biệt!"));
        InetAddress local = InetAddress.getLocalHost();
        if (!local.isLoopbackAddress()) {
            check("3.2.5 IP cua chinh may la Localhost",
                    eq(() -> InetAddressHelper.loaiDiaChi(local.getHostAddress()),
                            "Đây là địa chỉ Localhost"));
        } else {
            System.out.println("SKIP - 3.2.5 IP cua chinh may la Localhost (may khong co IP LAN)");
        }
        check("3.2.5 chuoi rong bao loi", throwsUnknownHost(() -> InetAddressHelper.loaiDiaChi(" ")));
    }

    private static void kiemTra36() {
        check("3.2.6 cung dia chi -> true", eq(() -> InetAddressHelper.cungIP("127.0.0.1", "127.0.0.1"), true));
        check("3.2.6 khac dia chi -> false", eq(() -> InetAddressHelper.cungIP("127.0.0.1", "8.8.8.8"), false));
        check("3.2.6 chuoi rong bao loi", throwsUnknownHost(() -> InetAddressHelper.cungIP("", "127.0.0.1")));
    }

    private static void kiemTraSubnet() {
        InetAddressHelper.Subnet kq = InetAddressHelper.tinhSubnet(new int[]{192, 168, 1, 10}, 25);
        check("MR subnet 192.168.1.10/25 -> mask 255.255.255.128",
                eq(() -> kq.mask(), "255.255.255.128"));
        check("MR subnet 192.168.1.10/25 -> network 192.168.1.0",
                eq(() -> kq.network(), "192.168.1.0"));
        check("MR subnet 192.168.1.10/25 -> broadcast 192.168.1.127",
                eq(() -> kq.broadcast(), "192.168.1.127"));
        check("MR subnet nhi phan IP 11000000.10101000.00000001.00001010",
                eq(() -> kq.ipNhiPhan(), "11000000.10101000.00000001.00001010"));
        check("MR subnet nhi phan mask 11111111.11111111.11111111.10000000",
                eq(() -> kq.maskNhiPhan(), "11111111.11111111.11111111.10000000"));
        check("MR subnet nhi phan network 11000000.10101000.00000001.00000000",
                eq(() -> kq.networkNhiPhan(), "11000000.10101000.00000001.00000000"));
        check("MR subnet nhi phan broadcast 11000000.10101000.00000001.01111111",
                eq(() -> kq.broadcastNhiPhan(), "11000000.10101000.00000001.01111111"));
        InetAddressHelper.Subnet k0 = InetAddressHelper.tinhSubnet(new int[]{10, 0, 0, 5}, 0);
        check("MR subnet /0 -> mask 0.0.0.0 va broadcast 255.255.255.255",
                eq(() -> k0.mask(), "0.0.0.0") && eq(() -> k0.broadcast(), "255.255.255.255"));
        InetAddressHelper.Subnet k32 = InetAddressHelper.tinhSubnet(new int[]{10, 0, 0, 5}, 32);
        check("MR subnet /32 -> network = broadcast = IP",
                eq(() -> k32.network(), "10.0.0.5") && eq(() -> k32.broadcast(), "10.0.0.5"));
        check("MR subnet octet 256 bao loi", argLoi(() -> InetAddressHelper.tinhSubnet(new int[]{256, 0, 0, 1}, 24)));
        check("MR subnet prefix 33 bao loi", argLoi(() -> InetAddressHelper.tinhSubnet(new int[]{10, 0, 0, 1}, 33)));
    }

    private static boolean argLoi(Callable<?> c) {
        try {
            c.call();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Khoi tao tung form trong headless: bat loi som neu .form/.java lech nhau. */
    private static void kiemTraForm() {
        check("form Bai 1 khoi tao", khoiTao(FrmKiemTraIP::new));
        check("form Bai 2 khoi tao", khoiTao(FrmTimIPCuaTenMien::new));
        check("form Bai 3 khoi tao", khoiTao(FrmTimTenMienCuaIP::new));
        check("form Bai 4 khoi tao", khoiTao(FrmIPMayCucBo::new));
        check("form Bai 5 khoi tao", khoiTao(FrmLoaiDiaChiIP::new));
        check("form Bai 6 khoi tao", khoiTao(FrmSoSanhTenMien::new));
        check("form MR subnet khoi tao", khoiTao(FrmTinhSubnet::new));
    }

    private static boolean khoiTao(Callable<Object> tao) {
        try {
            return tao.call() != null;
        } catch (Throwable t) {
            System.out.println("   loi: " + t);
            return false;
        }
    }

    private static boolean eq(Callable<?> c, Object mong) {
        try {
            return mong.equals(c.call());
        } catch (Exception e) {
            System.out.println("   loi: " + e);
            return false;
        }
    }

    private static boolean tatCaChua(Callable<List<String>> c, String ip) {
        try {
            return c.call().contains(ip);
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean khongRong(Callable<String> c) {
        try {
            String s = c.call();
            return s != null && !s.isBlank();
        } catch (Exception e) {
            return false;
        }
    }

    private static boolean throwsUnknownHost(Callable<?> c) {
        try {
            c.call();
            return false;
        } catch (UnknownHostException e) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static void check(String ten, boolean ketQua) {
        if (ketQua) {
            soPass++;
            System.out.println("PASS - " + ten);
        } else {
            soFail++;
            System.out.println("FAIL - " + ten);
        }
    }
}
