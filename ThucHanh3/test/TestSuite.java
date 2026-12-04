package thuchanh3;

import java.util.List;

/** Test headless cho Bai 3: chi dung dia chi literal/local, khong can DNS ngoai. */
public class TestSuite {

    private static int soPass;
    private static int soFail;

    public static void main(String[] args) {
        System.out.println("=== BAI 3 TEST SUITE ===");
        check("3.2.1 dia chi IPv4", "IPv4".equals(InetAddressHelper.phanLoaiIp("127.0.0.1")));
        check("3.2.1 dia chi IPv6", "IPv6".equals(InetAddressHelper.phanLoaiIp("::1")));
        check("3.2.1 ten sai tra ve thong bao",
                InetAddressHelper.phanLoaiIp("khong-the-co-!@#").startsWith("Khong tim thay"));

        List<String> tatCa = InetAddressHelper.tatCaDiaChi("localhost");
        check("3.2.2 localhost co it nhat mot IP",
                !tatCa.isEmpty() && (tatCa.contains("127.0.0.1") || tatCa.contains("::1")));
        check("3.2.2 ten sai tra ve danh sach rong",
                InetAddressHelper.tatCaDiaChi("khong-the-co-!@#").isEmpty());

        String tenMien = InetAddressHelper.tenMien("127.0.0.1");
        check("3.2.3 tim ten tu IP loopback", !tenMien.isEmpty() && !tenMien.startsWith("Khong"));

        String ipMay = InetAddressHelper.ipMayCucBo();
        check("3.2.4 IP may cuc bo khong rong",
                !ipMay.isEmpty() && !ipMay.startsWith("Khong")
                        && (ipMay.contains(".") || ipMay.contains(":")));

        String loopback = InetAddressHelper.dacDiem("127.0.0.1");
        check("3.2.5 loopback duoc nhan dien", loopback.contains("loopback"));
        String multicast = InetAddressHelper.dacDiem("224.0.0.1");
        check("3.2.5 multicast duoc nhan dien", multicast.contains("multicast"));
        String cucBo = InetAddressHelper.dacDiem("192.168.1.1");
        check("3.2.5 site-local duoc nhan dien", cucBo.contains("cuc bo"));
        String publicIp = InetAddressHelper.dacDiem("8.8.8.8");
        check("3.2.5 IP public khong co dac diem rieng", publicIp.contains("public"));

        check("3.2.6 hai cung mot IP la giong nhau",
                InetAddressHelper.cungDiaChi("127.0.0.1", "127.0.0.1"));
        check("3.2.6 hai IP khac nhau",
                !InetAddressHelper.cungDiaChi("127.0.0.1", "192.168.1.1"));
        check("3.2.6 ten sai khong so sanh duoc",
                !InetAddressHelper.cungDiaChi("khong-the-co-!@#", "127.0.0.1"));

        System.out.println("=== KET QUA: " + soPass + " pass, " + soFail + " fail ===");
        if (soFail > 0) {
            System.exit(1);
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
