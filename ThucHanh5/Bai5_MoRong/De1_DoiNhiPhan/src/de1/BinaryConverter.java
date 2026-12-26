package de1;

import java.math.BigInteger;

/** De 1: chuyen chuoi so nguyen sang chuoi nhi phan va kiem tra lenh thoat. */
public final class BinaryConverter {

    public static final String THONG_BAO_LOI = "không phải là số nguyên";

    private BinaryConverter() {
    }

    /** Tra ve true neu nguoi dung nhap "exit" (khong phan biet hoa thuong). */
    public static boolean laLenhThoat(String chuoi) {
        return chuoi != null && "exit".equalsIgnoreCase(chuoi.trim());
    }

    /**
     * Doi chuoi so nguyen sang chuoi nhi phan.
     * Neu khong phai so nguyen hop le thi tra ve "không phải là số nguyên".
     */
    public static String doiSangNhiPhan(String chuoi) {
        if (chuoi == null) {
            return THONG_BAO_LOI;
        }
        String s = chuoi.trim();
        if (s.isEmpty()) {
            return THONG_BAO_LOI;
        }
        try {
            BigInteger so = new BigInteger(s);
            return so.toString(2);
        } catch (NumberFormatException e) {
            return THONG_BAO_LOI;
        }
    }
}
