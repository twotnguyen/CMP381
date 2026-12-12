package thuchanh3;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

/** Logic InetAddress cho Bai 3 (tach khoi UI de test headless). */
public final class InetAddressHelper {

    private InetAddressHelper() {
    }

    /** InetAddress.getByName("") tra ve loopback, nen chan chuoi rong truoc. */
    private static String chuanHoa(String ten) throws UnknownHostException {
        if (ten == null || ten.isBlank()) {
            throw new UnknownHostException("Chuoi rong");
        }
        return ten.trim();
    }

    /** Bai 3.2.1: tra ve "IPv4" hoac "IPv6". */
    public static String phienBanIP(String ten) throws UnknownHostException {
        InetAddress a = InetAddress.getByName(chuanHoa(ten));
        return a instanceof Inet4Address ? "IPv4" : "IPv6";
    }

    /**
     * Lay ten mien tu chuoi nguoi dung dan vao: "https://www.google.com/abc" -> "www.google.com",
     * "www.google.com/abc" -> "www.google.com".
     */
    static String tenMienTu(String nhap) throws UnknownHostException {
        String s = chuanHoa(nhap);
        try {
            if (s.contains("://")) {
                s = new URI(s).getHost();
            } else if (s.contains("/")) {
                s = s.substring(0, s.indexOf('/'));
            }
        } catch (URISyntaxException e) {
            throw new UnknownHostException(nhap);
        }
        if (s == null || s.isBlank()) {
            throw new UnknownHostException(nhap);
        }
        return s;
    }

    /** Bai 3.2.2: tat ca dia chi IP cua ten mien (dang chuoi). */
    public static List<String> tatCaIP(String tenMien) throws UnknownHostException {
        return Arrays.stream(InetAddress.getAllByName(tenMienTu(tenMien)))
                .map(InetAddress::getHostAddress)
                .toList();
    }

    /** Bai 3.2.3: ten mien tuong ung voi IP (neu khong co thi tra ve chinh IP). */
    public static String tenMienCuaIP(String ip) throws UnknownHostException {
        return InetAddress.getByName(chuanHoa(ip)).getHostName();
    }

    /** Bai 3.2.4: dia chi IP cua may cuc bo. */
    public static String ipMayCucBo() throws UnknownHostException {
        return InetAddress.getLocalHost().getHostAddress();
    }

    /**
     * Bai 3.2.5: multicast, loopback, roi toi cuc bo. Kiem tra loopback truoc
     * localhost de 127.0.0.1 luon ra "Loopback" tren moi may.
     */
    public static String loaiDiaChi(String ip) throws UnknownHostException {
        InetAddress a = InetAddress.getByName(chuanHoa(ip));
        if (a.isMulticastAddress()) {
            return "Đây là địa chỉ Multicast.";
        }
        if (a.isLoopbackAddress()) {
            return "Đây là địa chỉ Loopback.";
        }
        if (a.equals(InetAddress.getLocalHost())) {
            return "Đây là địa chỉ Localhost";
        }
        return "Không thấy gì đặc biệt!";
    }

    /** Ket qua tinh subnet (bai mo rong): dang thap phan va nhi phan. */
    public record Subnet(String ipNhiPhan, String mask, String maskNhiPhan,
                         String network, String networkNhiPhan,
                         String broadcast, String broadcastNhiPhan) {
    }

    /** Bai mo rong: tinh mask, network va broadcast tu IPv4 va prefix (0..32). */
    public static Subnet tinhSubnet(int[] octet, int prefix) {
        if (octet.length != 4 || prefix < 0 || prefix > 32) {
            throw new IllegalArgumentException("IP hoac prefix khong hop le");
        }
        for (int o : octet) {
            if (o < 0 || o > 255) {
                throw new IllegalArgumentException("Octet ngoai 0..255");
            }
        }
        int ip = (octet[0] << 24) | (octet[1] << 16) | (octet[2] << 8) | octet[3];
        // prefix 0: -1 << 32 bi Java lay mod 32 nen phai xu ly rieng
        int mask = prefix == 0 ? 0 : -1 << (32 - prefix);
        int network = ip & mask;
        int broadcast = network | ~mask;
        return new Subnet(nhiPhan(ip), thapPhan(mask), nhiPhan(mask),
                thapPhan(network), nhiPhan(network),
                thapPhan(broadcast), nhiPhan(broadcast));
    }

    private static String thapPhan(int v) {
        return ((v >>> 24) & 0xFF) + "." + ((v >>> 16) & 0xFF) + "." + ((v >>> 8) & 0xFF) + "." + (v & 0xFF);
    }

    private static String nhiPhan(int v) {
        return String.format("%8s", Integer.toBinaryString((v >>> 24) & 0xFF)).replace(' ', '0') + "."
                + String.format("%8s", Integer.toBinaryString((v >>> 16) & 0xFF)).replace(' ', '0') + "."
                + String.format("%8s", Integer.toBinaryString((v >>> 8) & 0xFF)).replace(' ', '0') + "."
                + String.format("%8s", Integer.toBinaryString(v & 0xFF)).replace(' ', '0');
    }

    /** Bai 3.2.6: hai ten mien co cung tap dia chi IP (khong phu thuoc thu tu). */
    public static boolean cungIP(String tenMien1, String tenMien2) throws UnknownHostException {
        return new HashSet<>(tatCaIP(tenMien1)).equals(new HashSet<>(tatCaIP(tenMien2)));
    }
}
