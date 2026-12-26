package de2;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * De 2: xu ly cau lenh "LIST <ten thu muc>" va tra ve danh sach file,
 * thu muc con neu thu muc ton tai.
 */
public final class DirectoryLister {

    private DirectoryLister() {
    }

    public static boolean laLenhThoat(String chuoi) {
        return chuoi != null && "exit".equalsIgnoreCase(chuoi.trim());
    }

    /** Phan tich cau lenh "LIST <ten thu muc>" va tra ve danh sach dong ket qua. */
    public static List<String> xuLyLenh(String cauLenh) {
        if (cauLenh == null || cauLenh.trim().isEmpty()) {
            return List.of("Cú pháp không hợp lệ. Dùng: LIST <tên thư mục>");
        }
        String s = cauLenh.trim();
        if (s.length() < 5 || !s.substring(0, 4).equalsIgnoreCase("LIST")
                || !Character.isWhitespace(s.charAt(4))) {
            return List.of("Cú pháp không hợp lệ. Dùng: LIST <tên thư mục>");
        }
        String duongDan = s.substring(4).trim();
        // Bo dau ngoac kep boc ngoai neu nguoi dung nhap duong dan co khoang trang: LIST "C:\My Docs"
        if (duongDan.length() >= 2 && duongDan.startsWith("\"") && duongDan.endsWith("\"")) {
            duongDan = duongDan.substring(1, duongDan.length() - 1).trim();
        }
        if (duongDan.isEmpty()) {
            return List.of("Cú pháp không hợp lệ. Dùng: LIST <tên thư mục>");
        }

        File dir = new File(duongDan);
        if (!dir.exists()) {
            return List.of("Thư mục không tồn tại: " + duongDan);
        }
        if (!dir.isDirectory()) {
            return List.of("Đường dẫn không phải là thư mục: " + duongDan);
        }
        File[] ds = dir.listFiles();
        if (ds == null) {
            return List.of("Không thể đọc thư mục: " + duongDan);
        }
        if (ds.length == 0) {
            return List.of("Thư mục rỗng: " + dir.getAbsolutePath());
        }

        // Sap xep thu muc con truoc, tap tin sau, theo ten khong phan biet hoa thuong.
        Arrays.sort(ds, Comparator
                .comparing((File f) -> !f.isDirectory())
                .thenComparing(File::getName, String.CASE_INSENSITIVE_ORDER));

        List<String> ketQua = new ArrayList<>(ds.length + 1);
        ketQua.add("Danh sách trong " + dir.getAbsolutePath() + " (" + ds.length + " mục):");
        for (File f : ds) {
            if (f.isDirectory()) {
                ketQua.add("[DIR]  " + f.getName());
            } else {
                ketQua.add("[FILE] " + f.getName() + " (" + f.length() + " bytes)");
            }
        }
        return ketQua;
    }
}
