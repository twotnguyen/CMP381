package remoteatm;

import java.io.Serializable;

/** Bai 7.2.2: thong tin mot giao dich ATM (ngay giao dich, so tien, kieu giao dich). */
public class GiaoDich implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String GUI_TIEN = "Gửi tiền";
    public static final String RUT_TIEN = "Rút tiền";

    private final String ngayGiaoDich;
    private final long soTien;
    private final String kieuGiaoDich;

    public GiaoDich(String ngayGiaoDich, long soTien, String kieuGiaoDich) {
        this.ngayGiaoDich = ngayGiaoDich;
        this.soTien = soTien;
        this.kieuGiaoDich = kieuGiaoDich;
    }

    public String getNgayGiaoDich() {
        return ngayGiaoDich;
    }

    public long getSoTien() {
        return soTien;
    }

    public String getKieuGiaoDich() {
        return kieuGiaoDich;
    }

    @Override
    public String toString() {
        return ngayGiaoDich + " | " + kieuGiaoDich + " | " + soTien + " VND";
    }
}
