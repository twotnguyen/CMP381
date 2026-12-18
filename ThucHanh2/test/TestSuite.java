package thuchanh2;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Test headless cho toan bo Bai 2: 2.1, 2.2, 2.3.1 va 2.3.2. */
public class TestSuite {

    private static int soPass;
    private static int soFail;

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("cmp381-bai2-");
        System.out.println("=== BAI 2 TEST SUITE ===");
        try {
            kiemTra21(tmp);
            kiemTra22(tmp);
            kiemTra231(tmp);
            kiemTra232(tmp);
            kiemTraForm();
        } finally {
            xoaTam(tmp);
        }
        System.out.println("=== KET QUA: " + soPass + " pass, " + soFail + " fail ===");
        if (soFail > 0) {
            System.exit(1);
        }
    }

    private static void kiemTra21(Path tmp) throws IOException {
        Path a = tmp.resolve("a.txt");
        Path b = tmp.resolve("b.dat");
        Path con = tmp.resolve("con");
        Files.writeString(a, "x");
        Files.writeString(b, "y");
        Files.createDirectory(con);

        check("2.1 liet ke ca tap tin va thu muc",
                FileList.lietKe(tmp.toString(), "").equals(Arrays.asList("a.txt", "b.dat", "con")));
        check("2.1 loc theo ten",
                FileList.lietKe(tmp.toString(), "txt").equals(Arrays.asList("a.txt")));
        check("2.1 duong dan sai tra ve danh sach rong",
                FileList.lietKe(tmp.resolve("khong-co").toString(), "").isEmpty());
        check("2.1 phan biet thu muc va tap tin",
                FileList.laThuMuc(tmp.toString()) && !FileList.laThuMuc(a.toString()));
    }

    private static void kiemTra22(Path tmp) throws IOException {
        Path nhi = tmp.resolve("nhi.dat");
        int[] soNhi = SoNgauNhienIO.ghiNhiPhan(nhi, 50, new Random(7));
        check("2.2 ghi/doc nhi phan khop",
                Arrays.equals(soNhi, SoNgauNhienIO.docNhiPhan(nhi)));
        check("2.2 luong dinh kieu ghi 4 + 4*n byte", Files.size(nhi) == 4 + 4L * 50);

        Path van = tmp.resolve("van.txt");
        int[] soVan = SoNgauNhienIO.ghiVanBan(van, 50, new Random(7));
        check("2.2 ghi/doc van ban khop",
                Arrays.equals(soVan, SoNgauNhienIO.docVanBan(van)));
        check("2.2 so luong n <= 0 bi tu choi", tuChoiSoLuongKhongHopLe());
    }

    private static boolean tuChoiSoLuongKhongHopLe() {
        try {
            SoNgauNhienIO.ghiVanBan(java.nio.file.Paths.get("khong-dung.txt"), 0, new Random(1));
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static void kiemTra231(Path tmp) throws Exception {
        check("2.3.1 nhan dien mau so nguyen to",
                PhanSo.laNguyenTo(2) && PhanSo.laNguyenTo(97)
                        && !PhanSo.laNguyenTo(1) && !PhanSo.laNguyenTo(4)
                        && !PhanSo.laNguyenTo(100));

        List<PhanSo> goc = Arrays.asList(
                new PhanSo(1, 2), new PhanSo(3, 4), new PhanSo(5, 7), new PhanSo(9, 9));
        List<PhanSo> loc = PhanSoIO.locMauNguyenTo(goc);
        check("2.3.1 chi giu phan so co mau nguyen to",
                loc.size() == 2 && loc.get(0).mau() == 2
                        && loc.get(1).mau() == 7);

        Path file = tmp.resolve("phanso.dat");
        PhanSoIO.ghi(file, goc);
        check("2.3.1 ghi/doc phanso.dat khop",
                PhanSoIO.doc(file).toString().equals(goc.toString()));

        List<PhanSo> tao = PhanSoIO.taoVaGhi(tmp.resolve("phanso2.dat"), 20, new Random(3));
        check("2.3.1 tao va ghi 20 phan so ngau nhien",
                tao.size() == 20 && PhanSoIO.doc(tmp.resolve("phanso2.dat")).size() == 20);
    }

    private static void kiemTra232(Path tmp) throws IOException {
        StringBuilder noiDung = new StringBuilder();
        for (int i = 1; i <= 250; i++) {
            noiDung.append(i).append(' ');
        }
        Path so = tmp.resolve("so.txt");
        Files.writeString(so, noiDung.toString(), StandardCharsets.UTF_8);

        List<int[]> cacMang = MangIO.tach(so);
        check("2.3.2 tach thanh cac mang 100/100/50",
                cacMang.size() == 3 && cacMang.get(0).length == 100
                        && cacMang.get(1).length == 100 && cacMang.get(2).length == 50
                        && cacMang.get(0)[0] == 1 && cacMang.get(1)[0] == 101
                        && cacMang.get(2)[0] == 201 && cacMang.get(2)[49] == 250);

        Path mang = tmp.resolve("Mang.txt");
        MangIO.ghi(mang, cacMang);
        List<String> dong = Files.readAllLines(mang, StandardCharsets.UTF_8);
        check("2.3.2 Mang.txt co dung 3 dong", dong.size() == 3);
        check("2.3.2 noi dung Mang.txt khop cac mang",
                dong.get(0).equals(Arrays.toString(cacMang.get(0)))
                        && dong.get(1).equals(Arrays.toString(cacMang.get(1)))
                        && dong.get(2).equals(Arrays.toString(cacMang.get(2))));

        Path rong = tmp.resolve("rong.txt");
        Files.writeString(rong, "", StandardCharsets.UTF_8);
        check("2.3.2 file rong khong tao mang", MangIO.tach(rong).isEmpty());

        Path dauPhay = tmp.resolve("dauphay.txt");
        Files.writeString(dauPhay, ",1;2, 3;", StandardCharsets.UTF_8);
        List<int[]> mangDauPhay = MangIO.tach(dauPhay);
        check("2.3.2 dau phan cach o dau/cuoi duoc bo qua",
                mangDauPhay.size() == 1 && Arrays.equals(mangDauPhay.get(0), new int[] {1, 2, 3}));
    }

    /** Khoi tao tung form trong headless: bat loi som neu .form/.java lech nhau. */
    private static void kiemTraForm() {
        check("form 2.1 DanhSachFile khoi tao", khoiTao(FrmDanhSachFile::new));
        check("form 2.2 FileIO khoi tao", khoiTao(FrmFileIO::new));
        check("form 2.3.1 PhanSo khoi tao", khoiTao(FrmPhanSo::new));
        check("form 2.3.2 Mang khoi tao", khoiTao(FrmMang::new));
    }

    private static boolean khoiTao(java.util.concurrent.Callable<Object> tao) {
        try {
            return tao.call() != null;
        } catch (Throwable t) {
            System.out.println("   loi: " + t);
            return false;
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

    private static void xoaTam(Path tmp) throws IOException {
        try (Stream<Path> paths = Files.walk(tmp)) {
            List<Path> tatCa = paths.sorted(Comparator.reverseOrder()).collect(Collectors.toList());
            for (Path p : tatCa) {
                Files.deleteIfExists(p);
            }
        }
    }
}
