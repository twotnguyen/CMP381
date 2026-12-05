package thuchanh7;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class QuanLyAtm implements InterfaceAtm {

    private final Clock dongHo;
    private final Map<String, NguoiDung> danhSach = new HashMap<>();
    private final Set<String> danhSachCmnd = new HashSet<>();

    public QuanLyAtm(Clock dongHo) {
        this.dongHo = dongHo;
    }

    @Override
    public synchronized TaiKhoan themNguoiDung(String ten, String cmnd, String matKhau, BigDecimal laiSuat) {
        if (ten == null || ten.isBlank() || cmnd == null || cmnd.isBlank()
                || matKhau == null || matKhau.isBlank()) {
            throw new IllegalArgumentException("Nhap ten, CMND va mat khau.");
        }
        if (laiSuat == null || laiSuat.signum() < 0 || laiSuat.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Lai suat phai tu 0 den 100%.");
        }
        ten = ten.strip();
        cmnd = cmnd.strip();
        if (danhSach.containsKey(ten)) {
            throw new IllegalArgumentException("Ten da ton tai.");
        }
        if (!danhSachCmnd.add(cmnd)) {
            throw new IllegalArgumentException("CMND da ton tai.");
        }
        NguoiDung nguoiDung = new NguoiDung(new TaiKhoan(ten, cmnd, 0, laiSuat), matKhau);
        danhSach.put(ten, nguoiDung);
        return nguoiDung.taiKhoan;
    }

    @Override
    public synchronized TaiKhoan timNguoiDung(String ten, String matKhau) {
        return xacThuc(ten, matKhau).taiKhoan;
    }

    @Override
    public synchronized TaiKhoan guiTien(String ten, String matKhau, long soTien) {
        NguoiDung nguoiDung = xacThuc(ten, matKhau);
        kiemTraSoTien(soTien);
        if (soTien > Long.MAX_VALUE - nguoiDung.taiKhoan.soDu()) {
            throw new IllegalArgumentException("So du vuot gioi han.");
        }
        return ghiGiaoDich(nguoiDung, nguoiDung.taiKhoan.soDu() + soTien, soTien, GiaoDich.Loai.GUI_TIEN);
    }

    @Override
    public synchronized TaiKhoan rutTien(String ten, String matKhau, long soTien) {
        NguoiDung nguoiDung = xacThuc(ten, matKhau);
        kiemTraSoTien(soTien);
        if (soTien > nguoiDung.taiKhoan.soDu()) {
            throw new IllegalArgumentException("So du khong du.");
        }
        return ghiGiaoDich(nguoiDung, nguoiDung.taiKhoan.soDu() - soTien, soTien, GiaoDich.Loai.RUT_TIEN);
    }

    @Override
    public synchronized List<GiaoDich> lichSu(String ten, String matKhau) {
        return List.copyOf(xacThuc(ten, matKhau).lichSu);
    }

    private NguoiDung xacThuc(String ten, String matKhau) {
        NguoiDung nguoiDung = ten == null ? null : danhSach.get(ten.strip());
        if (nguoiDung == null || !nguoiDung.matKhau.equals(matKhau)) {
            throw new IllegalArgumentException("Ten hoac mat khau khong dung.");
        }
        return nguoiDung;
    }

    private static void kiemTraSoTien(long soTien) {
        if (soTien <= 0) {
            throw new IllegalArgumentException("So tien phai lon hon 0.");
        }
    }

    private TaiKhoan ghiGiaoDich(NguoiDung nguoiDung, long soDu, long soTien, GiaoDich.Loai loai) {
        TaiKhoan taiKhoan = nguoiDung.taiKhoan;
        nguoiDung.lichSu.add(new GiaoDich(dongHo.instant(), soTien, loai));
        nguoiDung.taiKhoan = new TaiKhoan(taiKhoan.ten(), taiKhoan.cmnd(), soDu, taiKhoan.laiSuat());
        return nguoiDung.taiKhoan;
    }

    private static final class NguoiDung {
        private TaiKhoan taiKhoan;
        private final String matKhau;
        private final List<GiaoDich> lichSu = new ArrayList<>();

        private NguoiDung(TaiKhoan taiKhoan, String matKhau) {
            this.taiKhoan = taiKhoan;
            this.matKhau = matKhau;
        }
    }
}
