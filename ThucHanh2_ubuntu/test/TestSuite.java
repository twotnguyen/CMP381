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

/** Test headless cho toan bo Bai 2: 2.1, 2.2, 2.3.1, 2.3.2 va 2 bai mo rong. */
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
            kiemTraMoRong(tmp);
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
        String chuoi = "1234567890";
        Path nhi = tmp.resolve("chuoi.dat");
        StringFileIO.ghiNhiPhan(nhi, chuoi);
        check("2.2 ghi/doc nhi phan chuoi khop",
                StringFileIO.docNhiPhan(nhi).equals(chuoi));
        check("2.2 file nhi phan dung UTF-8 length",
                Files.size(nhi) == chuoi.getBytes(StandardCharsets.UTF_8).length);

        Path van = tmp.resolve("chuoi.txt");
        StringFileIO.ghiVanBan(van, chuoi);
        check("2.2 ghi/doc van ban chuoi khop",
                StringFileIO.docVanBan(van).equals(chuoi));
        check("2.2 file van ban dung UTF-8",
                Files.readString(van, StandardCharsets.UTF_8).equals(chuoi));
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
                        && cacMang.get(2)[0] == 201 && cacMang.get(2)[49] == 250);

        Path mang = tmp.resolve("Mang.txt");
        MangIO.ghi(mang, cacMang);
        List<String> dong = Files.readAllLines(mang, StandardCharsets.UTF_8);
        check("2.3.2 Mang.txt co dung 3 dong", dong.size() == 3);
        check("2.3.2 noi dung Mang.txt khop cac mang",
                dong.get(0).equals(Arrays.toString(cacMang.get(0)))
                        && dong.get(2).equals(Arrays.toString(cacMang.get(2))));

        Path rong = tmp.resolve("rong.txt");
        Files.writeString(rong, "", StandardCharsets.UTF_8);
        check("2.3.2 file rong khong tao mang", MangIO.tach(rong).isEmpty());
    }

    private static void kiemTraMoRong(Path tmp) throws IOException {
        List<PhanSo> ds = PhanSoIO.taoNgauNhien(10, 13, new Random(11));
        check("MR1 tao 10 phan so ngau nhien",
                ds.size() == 10 && ds.stream().allMatch(
                        p -> p.tu() >= 1 && p.tu() <= 13
                                && p.mau() >= 1 && p.mau() <= 13));

        List<PhanSo> loc = PhanSoIO.locMauNguyenTo(ds);
        long soMauNguyenTo = ds.stream().filter(PhanSo::coMauNguyenTo).count();
        check("MR1 loc dung cac phan so mau nguyen to",
                loc.size() == soMauNguyenTo
                        && loc.stream().allMatch(PhanSo::coMauNguyenTo));

        check("MR2 nhan dien so nguyen to",
                NguyenTo.laNguyenTo(2) && NguyenTo.laNguyenTo(3)
                        && NguyenTo.laNguyenTo(97) && !NguyenTo.laNguyenTo(-1)
                        && !NguyenTo.laNguyenTo(0) && !NguyenTo.laNguyenTo(1)
                        && !NguyenTo.laNguyenTo(4) && !NguyenTo.laNguyenTo(100));

        List<Integer> day = NguyenTo.trongKhoang(10, 100);
        check("MR2 liet ke du 91 so tu 10 den 100",
                day.size() == 91 && day.get(0) == 10 && day.get(90) == 100);
        check("MR2 khoang mot so tra ve dung so do",
                NguyenTo.trongKhoang(5, 5).equals(List.of(5)));

        List<Integer> nguyenTo = NguyenTo.trongKhoangNguyenTo(10, 100);
        check("MR2 loc du 21 so nguyen to trong 10..100",
                nguyenTo.size() == 21 && nguyenTo.get(0) == 11
                        && nguyenTo.get(20) == 97);

        Path file = tmp.resolve("nguyento.txt");
        NguyenTo.ghi(file, nguyenTo);
        check("MR2 ghi/doc nguyento.txt khop",
                NguyenTo.doc(file).equals(nguyenTo)
                        && Files.readAllLines(file, StandardCharsets.UTF_8).size() == 21);

        check("MR2 khoang sai bi tu choi", khoangSaiBiTuChoi());
    }

    private static boolean khoangSaiBiTuChoi() {
        try {
            NguyenTo.trongKhoang(100, 10);
            return false;
        } catch (IllegalArgumentException e) {
            return true;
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
