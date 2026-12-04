package thuchanh3;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Bai 3: cac thao tac InetAddress dung chung cho cac form va test. */
public final class InetAddressHelper {

    private static final String KHONG_TIM_THAY = "Khong tim thay dia chi: ";

    private InetAddressHelper() {
    }

    /** 3.2.1: IPv4 hay IPv6. */
    public static String phanLoaiIp(String host) {
        try {
            byte[] diaChi = InetAddress.getByName(host.trim()).getAddress();
            return diaChi.length == 4 ? "IPv4" : "IPv6";
        } catch (UnknownHostException e) {
            return KHONG_TIM_THAY + host;
        }
    }

    /** 3.2.2: tat ca IP cua ten mien. */
    public static List<String> tatCaDiaChi(String host) {
        try {
            return Arrays.stream(InetAddress.getAllByName(host.trim()))
                    .map(InetAddress::getHostAddress)
                    .collect(Collectors.toList());
        } catch (UnknownHostException e) {
            return List.of();
        }
    }

    /** 3.2.3: ten mien tu dia chi IP. */
    public static String tenMien(String ip) {
        try {
            String ten = InetAddress.getByName(ip.trim()).getHostName();
            return ten == null || ten.isEmpty() ? "Khong tim thay ten mien: " + ip : ten;
        } catch (UnknownHostException e) {
            return "Khong tim thay ten mien: " + ip;
        }
    }

    /** 3.2.4: IP cua may cuc bo. */
    public static String ipMayCucBo() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return "Khong tim thay IP may cuc bo";
        }
    }

    /** 3.2.5: dac diem cua mot dia chi IP. */
    public static String dacDiem(String ip) {
        try {
            InetAddress diaChi = InetAddress.getByName(ip.trim());
            List<String> ketQua = new ArrayList<>();
            if (diaChi.isLoopbackAddress()) {
                ketQua.add("loopback");
            }
            if (diaChi.isMulticastAddress()) {
                ketQua.add("multicast");
            }
            if (diaChi.isSiteLocalAddress()) {
                ketQua.add("cuc bo (site-local)");
            }
            if (ketQua.isEmpty()) {
                ketQua.add("public");
            }
            return String.join(", ", ketQua);
        } catch (UnknownHostException e) {
            return KHONG_TIM_THAY + ip;
        }
    }

    /** 3.2.6: hai ten mien/IP co chung mot dia chi hay khong. */
    public static boolean cungDiaChi(String host1, String host2) {
        try {
            Set<String> mot = tatCaDiaChi(host1).stream().collect(Collectors.toSet());
            Set<String> hai = tatCaDiaChi(host2).stream().collect(Collectors.toSet());
            mot.retainAll(hai);
            return !mot.isEmpty();
        } catch (RuntimeException e) {
            return false;
        }
    }
}
