package remoteatm;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Bai 7.2.2: thong tin tai khoan nguoi su dung ATM tra ve cho client (khong kem mat khau). */
public class TaiKhoan implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String ten;
    private final String cmnd;
    private final long soTien;
    private final double laiSuat;
    private final List<GiaoDich> giaoDichs;

    public TaiKhoan(String ten, String cmnd, long soTien, double laiSuat, List<GiaoDich> giaoDichs) {
        this.ten = ten;
        this.cmnd = cmnd;
        this.soTien = soTien;
        this.laiSuat = laiSuat;
        this.giaoDichs = giaoDichs == null ? new ArrayList<>() : new ArrayList<>(giaoDichs);
    }

    public String getTen() {
        return ten;
    }

    public String getCmnd() {
        return cmnd;
    }

    public long getSoTien() {
        return soTien;
    }

    public double getLaiSuat() {
        return laiSuat;
    }

    public List<GiaoDich> getGiaoDichs() {
        return Collections.unmodifiableList(giaoDichs);
    }

    @Override
    public String toString() {
        return "Tên: " + ten
                + " | CMND: " + cmnd
                + " | Số tiền: " + soTien + " VND"
                + " | Lãi suất: " + laiSuat + "%"
                + " | Số giao dịch: " + giaoDichs.size();
    }
}
