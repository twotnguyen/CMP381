package de2;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Test headless cho De 2: cau lenh "LIST <ten thu muc>" qua TCP Client-Server. */
public class TestDe2 {

    private static int pass;
    private static int fail;

    public static void main(String[] args) throws Exception {
        System.out.println("=== TEST DE 2 (LIST THU MUC) ===");
        Path tmp = Files.createTempDirectory("cmp381-de2-");
        try {
            Path goc = tmp.resolve("thu muc mau");
            Path con = goc.resolve("sub-folder");
            Path rong = tmp.resolve("empty-dir");
            Path tapTin = goc.resolve("notes.txt");
            Files.createDirectories(con);
            Files.createDirectories(rong);
            Files.writeString(tapTin, "xin chao de 2", StandardCharsets.UTF_8);

            kiemTraHelper(goc, rong, tapTin, tmp.resolve("khong-ton-tai"));
            kiemTraTcp(goc, rong, tapTin, tmp.resolve("khong-ton-tai"));
        } finally {
            try (Stream<Path> s = Files.walk(tmp)) {
                for (Path p : s.sorted(Comparator.reverseOrder()).toList()) {
                    Files.deleteIfExists(p);
                }
            }
        }
        System.out.println("=== KET QUA DE 2: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) {
            System.exit(1);
        }
    }

    private static void kiemTraHelper(Path goc, Path rong, Path tapTin, Path khongCo) {
        List<String> kq = DirectoryLister.xuLyLenh("LIST " + goc);
        check("LIST thu muc co khoang trang tra ve du thu muc con va file",
                kq.size() == 3
                        && kq.get(1).equals("[DIR]  sub-folder")
                        && kq.get(2).startsWith("[FILE] notes.txt"));

        List<String> kqNgoac = DirectoryLister.xuLyLenh("list \"" + goc + "\"");
        check("list chu thuong kem ngoac kep hoat dong",
                kqNgoac.size() == 3 && kqNgoac.get(1).equals("[DIR]  sub-folder"));

        List<String> kqRong = DirectoryLister.xuLyLenh("LIST " + rong);
        check("LIST thu muc rong bao rong",
                kqRong.size() == 1 && kqRong.get(0).startsWith("Thư mục rỗng:"));

        List<String> kqKhongCo = DirectoryLister.xuLyLenh("LIST " + khongCo);
        check("LIST thu muc khong ton tai bao loi",
                kqKhongCo.size() == 1 && kqKhongCo.get(0).startsWith("Thư mục không tồn tại:"));

        List<String> kqFile = DirectoryLister.xuLyLenh("LIST " + tapTin);
        check("LIST duong dan la tap tin bao khong phai thu muc",
                kqFile.size() == 1 && kqFile.get(0).startsWith("Đường dẫn không phải là thư mục:"));

        check("sai cu phap DIR bao loi",
                DirectoryLister.xuLyLenh("DIR " + goc).get(0).startsWith("Cú pháp không hợp lệ"));
        check("thieu tham so LIST bao loi",
                DirectoryLister.xuLyLenh("LIST").get(0).startsWith("Cú pháp không hợp lệ"));
        check("chuoi rong bao loi",
                DirectoryLister.xuLyLenh("   ").get(0).startsWith("Cú pháp không hợp lệ"));
    }

    private static void kiemTraTcp(Path goc, Path rong, Path tapTin, Path khongCo) throws Exception {
        try (ListServer server = new ListServer(0)) {
            server.batDauNen();
            int port = server.port();

            List<String> kq = ListClient.guiMotLenh("127.0.0.1", port, "LIST " + goc);
            check("TCP guiMotLenh nhan dung [DIR] va [FILE]",
                    kq.size() == 3
                            && kq.get(1).equals("[DIR]  sub-folder")
                            && kq.get(2).startsWith("[FILE] notes.txt"));

            // Phien tuong tac nhieu lenh lien tiep
            String nhap = "LIST " + goc + "\nLIST " + rong + "\nLIST " + khongCo + "\nLIST " + tapTin + "\nexit\n";
            ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
            ListClient.chayPhien("127.0.0.1", port,
                    new ByteArrayInputStream(nhap.getBytes(StandardCharsets.UTF_8)),
                    new PrintStream(outBuf, true, StandardCharsets.UTF_8));
            String out = outBuf.toString(StandardCharsets.UTF_8);
            check("TCP phien tuong tac hien [DIR] sub-folder", out.contains("[DIR]  sub-folder"));
            check("TCP phien tuong tac hien [FILE] notes.txt", out.contains("[FILE] notes.txt"));
            check("TCP phien tuong tac hien thu muc rong", out.contains("Thư mục rỗng:"));
            check("TCP phien tuong tac hien thu muc khong ton tai",
                    out.contains("Thư mục không tồn tại:"));
            check("TCP phien tuong tac hien khong phai thu muc",
                    out.contains("Đường dẫn không phải là thư mục:"));
            check("TCP phien tuong tac thoat sach", out.contains("Đã thoát chương trình client"));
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
