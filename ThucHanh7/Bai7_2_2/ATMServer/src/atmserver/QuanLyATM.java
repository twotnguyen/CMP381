package atmserver;

import java.rmi.RemoteException;
import java.rmi.server.RMIClientSocketFactory;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import remoteatm.GiaoDich;
import remoteatm.InterfaceATM;
import remoteatm.TaiKhoan;

/** Bai 7.2.2: doi tuong quan ly danh sach tai khoan nguoi dung ATM phia RMI Server. */
public class QuanLyATM extends UnicastRemoteObject implements InterfaceATM {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DINH_DANG_NGAY =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Map<String, HoSoNguoiDung> theoTen = new HashMap<>();
    private final Map<String, HoSoNguoiDung> theoCmnd = new HashMap<>();

    public QuanLyATM() throws RemoteException {
        super();
    }

    public QuanLyATM(int port, RMIClientSocketFactory csf, RMIServerSocketFactory ssf)
            throws RemoteException {
        super(port, csf, ssf);
    }

    @Override
    public synchronized TaiKhoan themNguoiDung(
            String ten, String cmnd, String matKhau, long soTienBanDau, double laiSuat)
            throws RemoteException {
        if (ten == null || ten.isBlank() || cmnd == null || cmnd.isBlank()
                || matKhau == null || matKhau.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ Tên, CMND và Mật khẩu!");
        }
        if (soTienBanDau < 0) {
            throw new IllegalArgumentException("Số tiền ban đầu không được âm!");
        }
        if (Double.isNaN(laiSuat) || Double.isInfinite(laiSuat) || laiSuat < 0 || laiSuat > 100) {
            throw new IllegalArgumentException("Lãi suất phải nằm trong khoảng 0 đến 100%!");
        }
        String tenSach = ten.trim();
        String cmndSach = cmnd.trim();
        if (theoTen.containsKey(tenSach)) {
            throw new IllegalArgumentException("Tên người dùng đã tồn tại: " + tenSach);
        }
        if (theoCmnd.containsKey(cmndSach)) {
            throw new IllegalArgumentException("Số CMND đã tồn tại: " + cmndSach);
        }
        HoSoNguoiDung hoSo = new HoSoNguoiDung(tenSach, cmndSach, matKhau, soTienBanDau, laiSuat);
        theoTen.put(tenSach, hoSo);
        theoCmnd.put(cmndSach, hoSo);
        return hoSo.taoBanSaoTaiKhoan();
    }

    @Override
    public synchronized TaiKhoan timNguoiDung(String ten, String matKhau) throws RemoteException {
        return xacThucTheoTen(ten, matKhau).taoBanSaoTaiKhoan();
    }

    @Override
    public synchronized TaiKhoan guiTien(String ten, String matKhau, long soTien)
            throws RemoteException {
        HoSoNguoiDung hoSo = xacThucTheoTen(ten, matKhau);
        return thucHienGuiTien(hoSo, soTien);
    }

    @Override
    public synchronized TaiKhoan rutTien(String ten, String matKhau, long soTien)
            throws RemoteException {
        HoSoNguoiDung hoSo = xacThucTheoTen(ten, matKhau);
        return thucHienRutTien(hoSo, soTien);
    }

    @Override
    public synchronized TaiKhoan guiTienTheoCmnd(String cmnd, long soTien) throws RemoteException {
        HoSoNguoiDung hoSo = timTheoCmnd(cmnd);
        return thucHienGuiTien(hoSo, soTien);
    }

    @Override
    public synchronized TaiKhoan rutTienTheoCmnd(String cmnd, long soTien) throws RemoteException {
        HoSoNguoiDung hoSo = timTheoCmnd(cmnd);
        return thucHienRutTien(hoSo, soTien);
    }

    @Override
    public synchronized List<GiaoDich> xemLichSu(String ten, String matKhau) throws RemoteException {
        return new ArrayList<>(xacThucTheoTen(ten, matKhau).giaoDichs);
    }

    @Override
    public synchronized List<GiaoDich> xemLichSuTheoCmnd(String cmnd) throws RemoteException {
        return new ArrayList<>(timTheoCmnd(cmnd).giaoDichs);
    }

    private HoSoNguoiDung xacThucTheoTen(String ten, String matKhau) {
        if (ten == null || ten.isBlank() || matKhau == null || matKhau.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập Tên và Mật khẩu!");
        }
        HoSoNguoiDung hoSo = theoTen.get(ten.trim());
        if (hoSo == null || !hoSo.matKhau.equals(matKhau)) {
            throw new IllegalArgumentException("Tên hoặc mật khẩu không đúng!");
        }
        return hoSo;
    }

    private HoSoNguoiDung timTheoCmnd(String cmnd) {
        if (cmnd == null || cmnd.isBlank()) {
            throw new IllegalArgumentException("Vui lòng nhập số CMND!");
        }
        HoSoNguoiDung hoSo = theoCmnd.get(cmnd.trim());
        if (hoSo == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản với CMND: " + cmnd.trim());
        }
        return hoSo;
    }

    private TaiKhoan thucHienGuiTien(HoSoNguoiDung hoSo, long soTien) {
        if (soTien <= 0) {
            throw new IllegalArgumentException("Số tiền gửi phải lớn hơn 0!");
        }
        if (soTien > Long.MAX_VALUE - hoSo.soTien) {
            throw new IllegalArgumentException("Số dư vượt quá giới hạn!");
        }
        hoSo.soTien += soTien;
        hoSo.giaoDichs.add(new GiaoDich(
                LocalDateTime.now().format(DINH_DANG_NGAY), soTien, GiaoDich.GUI_TIEN));
        return hoSo.taoBanSaoTaiKhoan();
    }

    private TaiKhoan thucHienRutTien(HoSoNguoiDung hoSo, long soTien) {
        if (soTien <= 0) {
            throw new IllegalArgumentException("Số tiền rút phải lớn hơn 0!");
        }
        if (soTien > hoSo.soTien) {
            throw new IllegalArgumentException("Số dư không đủ để rút!");
        }
        hoSo.soTien -= soTien;
        hoSo.giaoDichs.add(new GiaoDich(
                LocalDateTime.now().format(DINH_DANG_NGAY), soTien, GiaoDich.RUT_TIEN));
        return hoSo.taoBanSaoTaiKhoan();
    }

    private static final class HoSoNguoiDung {
        private final String ten;
        private final String cmnd;
        private final String matKhau;
        private long soTien;
        private final double laiSuat;
        private final List<GiaoDich> giaoDichs = new ArrayList<>();

        private HoSoNguoiDung(String ten, String cmnd, String matKhau, long soTien, double laiSuat) {
            this.ten = ten;
            this.cmnd = cmnd;
            this.matKhau = matKhau;
            this.soTien = soTien;
            this.laiSuat = laiSuat;
        }

        private TaiKhoan taoBanSaoTaiKhoan() {
            return new TaiKhoan(ten, cmnd, soTien, laiSuat, giaoDichs);
        }
    }
}
