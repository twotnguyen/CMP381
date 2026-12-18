package thuchanh7;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

public class TestSuite {

    private static final BigDecimal LAI_SUAT = new BigDecimal("2.5");
    private static int soPass;
    private static int soFail;

    public static void main(String[] args) {
        System.setProperty("java.rmi.server.hostname", "127.0.0.1");
        kiemTra("Phan so doi dau va rut gon", () -> new Phanso(6, -8).toString().equals("-3/4"));
        kiemTra("Phan so khong chuan hoa ve 0/1", () -> new Phanso(0, -3).toString().equals("0/1"));
        kiemTra("Tu choi mau so bang 0", () -> biTuChoi(() -> new Phanso(3, 0)));
        Calc tinh = new Calc();
        kiemTra("Cong truc tiep so nguyen am", () -> tinh.cong(-5, 8) == 3);
        kiemTra("Cong phan so khong tran voi tich mau vuot long",
                () -> tinh.cong(new Phanso(1, Long.MAX_VALUE), new Phanso(1, Long.MAX_VALUE - 1))
                        .toString().equals("18446744073709551613/85070591730234615838173535747377725442"));
        Instant ngay = Instant.parse("2025-01-02T03:04:05Z");
        QuanLyAtm atmNoiBo = new QuanLyAtm(Clock.fixed(ngay, ZoneOffset.UTC));
        atmNoiBo.themNguoiDung("An", "001", "mat-khau", LAI_SUAT);
        atmNoiBo.guiTien("An", "mat-khau", Long.MAX_VALUE);
        kiemTra("Giao dich truc tiep luu dung ngay va so tien", () ->
                atmNoiBo.lichSu("An", "mat-khau").equals(List.of(
                        new GiaoDich(ngay, Long.MAX_VALUE, GiaoDich.Loai.GUI_TIEN))));
        kiemTra("Tran so du khong doi so du hoac lich su", () ->
                biTuChoi(() -> atmNoiBo.guiTien("An", "mat-khau", 1))
                        && atmNoiBo.timNguoiDung("An", "mat-khau").soDu() == Long.MAX_VALUE
                        && atmNoiBo.lichSu("An", "mat-khau").size() == 1);

        QuanLyAtm atmThu = new QuanLyAtm(Clock.fixed(ngay, ZoneOffset.UTC));
        atmThu.themNguoiDung("Binh", "002", "pw", BigDecimal.ZERO);
        kiemTra("Tu choi thieu ten/CMND/mat khau",
                () -> biTuChoi(() -> atmThu.themNguoiDung(" ", "1", "x", LAI_SUAT))
                        && biTuChoi(() -> atmThu.themNguoiDung("B", " ", "x", LAI_SUAT))
                        && biTuChoi(() -> atmThu.themNguoiDung("C", "2", " ", LAI_SUAT)));
        kiemTra("Tu choi lai suat ngoai 0..100",
                () -> biTuChoi(() -> atmThu.themNguoiDung("D", "3", "x", new BigDecimal("-0.1")))
                        && biTuChoi(() -> atmThu.themNguoiDung("E", "4", "x",
                                new BigDecimal("100.1"))));
        kiemTra("Chap nhan lai suat bien 0 va 100", () ->
                atmThu.themNguoiDung("F", "005", "x", BigDecimal.ZERO).laiSuat().signum() == 0
                        && atmThu.themNguoiDung("G", "006", "x", new BigDecimal("100"))
                                .laiSuat().compareTo(new BigDecimal("100")) == 0);
        kiemTra("Tu choi gui tien 0 hoac am",
                () -> biTuChoi(() -> atmThu.guiTien("Binh", "pw", 0))
                        && biTuChoi(() -> atmThu.guiTien("Binh", "pw", -5)));
        kiemTra("Tu choi rut tien 0 hoac am",
                () -> biTuChoi(() -> atmThu.rutTien("Binh", "pw", 0))
                        && biTuChoi(() -> atmThu.rutTien("Binh", "pw", -5)));
        atmThu.guiTien("Binh", "pw", 100);
        kiemTra("Rut vuot so du khong doi so du hoac lich su", () ->
                biTuChoi(() -> atmThu.rutTien("Binh", "pw", 150))
                        && atmThu.timNguoiDung("Binh", "pw").soDu() == 100
                        && atmThu.lichSu("Binh", "pw").size() == 1);

        try {
            kiemTraQuaMang();
        } catch (Exception ex) {
            ghiKetQua("Khoi dong, tra cuu va dong may chu RMI (" + ex + ")", false);
        }
        kiemTra("form 7.2.1 RmiCalc khoi tao", () -> khoiTao(FrmRmiCalc::new));
        kiemTra("form 7.2.2 Atm khoi tao", () -> khoiTao(FrmAtm::new));
        System.out.println("=== KET QUA: " + soPass + " pass, " + soFail + " fail ===");
        if (soFail > 0) {
            System.exit(1);
        }
    }

    private static void kiemTraQuaMang() throws Exception {
        Registry boDangKy;
        InterfaceCalc tinh;
        InterfaceAtm atm;
        ServerRmi mayChu = ServerRmi.khoiDong(0);
        try {
            boDangKy = LocateRegistry.getRegistry("127.0.0.1", mayChu.cong());
            tinh = (InterfaceCalc) boDangKy.lookup("rmiCalc");
            atm = (InterfaceAtm) boDangKy.lookup("rmiAtm");
            kiemTra("RMI cong so nguyen", () -> tinh.cong(37, -4) == 33);
            kiemTra("RMI bao tran so nguyen", () -> {
                try {
                    tinh.cong(Integer.MAX_VALUE, 1);
                    return false;
                } catch (ArithmeticException ex) {
                    return true;
                }
            });
            kiemTra("RMI gui va nhan phan so toi gian",
                    () -> tinh.cong(new Phanso(1, 6), new Phanso(3, 4)).toString().equals("11/12"));
            kiemTra("RMI them tai khoan voi CMND va lai suat", () ->
                    atm.themNguoiDung("Lan", "012345678", "abc", LAI_SUAT)
                            .equals(new TaiKhoan("Lan", "012345678", 0, LAI_SUAT)));
            kiemTra("RMI tim tai khoan bang ten va mat khau", () ->
                    atm.timNguoiDung("Lan", "abc").equals(new TaiKhoan("Lan", "012345678", 0, LAI_SUAT)));
            kiemTra("RMI tu choi mat khau sai", () -> biTuChoi(() -> atm.timNguoiDung("Lan", "sai")));
            kiemTra("RMI tu choi ten trung",
                    () -> biTuChoi(() -> atm.themNguoiDung("Lan", "987654321", "abc", LAI_SUAT)));
            kiemTra("RMI tu choi CMND trung",
                    () -> biTuChoi(() -> atm.themNguoiDung("Mai", "012345678", "abc", LAI_SUAT)));
            kiemTra("RMI gui tien tang so du", () -> atm.guiTien("Lan", "abc", 150).soDu() == 150);
            kiemTra("RMI rut tien giam so du", () -> atm.rutTien("Lan", "abc", 40).soDu() == 110);
            kiemTra("RMI rut vuot so du bi tu choi", () -> biTuChoi(() -> atm.rutTien("Lan", "abc", 111)));
            kiemTra("RMI gui so tien am bi tu choi", () -> biTuChoi(() -> atm.guiTien("Lan", "abc", -1)));
            kiemTra("RMI khong cho giao dich hoac xem lich su neu sai mat khau", () ->
                    biTuChoi(() -> atm.guiTien("Lan", "sai", 15))
                            && biTuChoi(() -> atm.rutTien("Lan", "sai", 15))
                            && biTuChoi(() -> atm.lichSu("Lan", "sai")));
            kiemTra("RMI lich su chi co giao dich thanh cong, theo thu tu", () -> {
                List<GiaoDich> lichSu = atm.lichSu("Lan", "abc");
                return lichSu.size() == 2 && atm.timNguoiDung("Lan", "abc").soDu() == 110
                        && lichSu.get(0).ngay() != null && lichSu.get(1).ngay() != null
                        && lichSu.get(0).soTien() == 150 && lichSu.get(0).loai() == GiaoDich.Loai.GUI_TIEN
                        && lichSu.get(1).soTien() == 40 && lichSu.get(1).loai() == GiaoDich.Loai.RUT_TIEN;
            });
        } finally {
            mayChu.close();
        }
        kiemTra("Dong may chu ngung registry va ca hai dich vu", () ->
                daNgat(boDangKy::list) && daNgat(() -> tinh.cong(15, 2))
                        && daNgat(() -> atm.lichSu("Lan", "abc")));
    }

    private static boolean khoiTao(java.util.concurrent.Callable<Object> tao) throws Exception {
        try {
            return tao.call() != null;
        } catch (Throwable t) {
            System.out.println("   loi: " + t);
            return false;
        }
    }

    private static boolean daNgat(HanhDong hanhDong) throws Exception {
        try {
            hanhDong.chay();
            return false;
        } catch (RemoteException ex) {
            return true;
        }
    }

    private static boolean biTuChoi(HanhDong hanhDong) throws Exception {
        try {
            hanhDong.chay();
            return false;
        } catch (IllegalArgumentException ex) {
            return true;
        }
    }

    private static void kiemTra(String ten, DieuKien dieuKien) {
        try {
            ghiKetQua(ten, dieuKien.dung());
        } catch (Exception ex) {
            ghiKetQua(ten + " (" + ex + ")", false);
        }
    }

    private static void ghiKetQua(String ten, boolean dung) {
        System.out.println((dung ? "PASS - " : "FAIL - ") + ten);
        if (dung) {
            soPass++;
        } else {
            soFail++;
        }
    }

    @FunctionalInterface
    private interface DieuKien {
        boolean dung() throws Exception;
    }

    @FunctionalInterface
    private interface HanhDong {
        void chay() throws Exception;
    }
}
