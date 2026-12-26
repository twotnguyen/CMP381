package atmserver;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import remoteatm.GiaoDich;
import remoteatm.InterfaceATM;
import remoteatm.TaiKhoan;

/** Kiem thu headless cho Bai 7.2.2 (RMI Server quan ly tai khoan ATM). */
public class TestBai7_2_2 {

    private static int pass = 0;
    private static int fail = 0;

    private static void check(String name, boolean ok) {
        if (ok) {
            System.out.println("PASS - " + name);
            pass++;
        } else {
            System.out.println("FAIL - " + name);
            fail++;
        }
    }

    private static void checkThrows(String name, ThrowingRunnable r) {
        try {
            r.run();
            check(name, false);
        } catch (Exception e) {
            check(name, true);
        }
    }

    @FunctionalInterface
    private interface ThrowingRunnable {
        void run() throws Exception;
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== TEST BAI 7.2.2 (RMI ATM) ===");

        int port;
        try (ServerATM.ServerHandle server = ServerATM.startServer(0)) {
            port = server.getPort();
            Registry reg = LocateRegistry.getRegistry("127.0.0.1", port);
            InterfaceATM atm = (InterfaceATM) reg.lookup(ServerATM.SERVICE_NAME);

            // 1. Them nguoi dung
            TaiKhoan an = atm.themNguoiDung("Nguyễn Văn An", "079200001111", "123456", 100000, 5.5);
            check("them nguoi dung thanh cong",
                    "Nguyễn Văn An".equals(an.getTen())
                            && "079200001111".equals(an.getCmnd())
                            && an.getSoTien() == 100000
                            && an.getLaiSuat() == 5.5);

            // 2. Chan trung ten, trung CMND, thieu du lieu, lai suat/so tien am
            checkThrows("chan trung ten", () -> atm.themNguoiDung("Nguyễn Văn An", "079200002222", "abc", 0, 5));
            checkThrows("chan trung CMND", () -> atm.themNguoiDung("Trần Bình", "079200001111", "abc", 0, 5));
            checkThrows("chan thieu mat khau", () -> atm.themNguoiDung("Trần Bình", "079200002222", "  ", 0, 5));
            checkThrows("chan lai suat > 100", () -> atm.themNguoiDung("Trần Bình", "079200002222", "abc", 0, 120));
            checkThrows("chan so tien ban dau am", () -> atm.themNguoiDung("Trần Bình", "079200002222", "abc", -1, 5));

            // 3. Tim theo ten + mat khau
            TaiKhoan found = atm.timNguoiDung("Nguyễn Văn An", "123456");
            check("tim nguoi dung dung ten va mat khau", found.getSoTien() == 100000);
            checkThrows("tim sai mat khau bao loi", () -> atm.timNguoiDung("Nguyễn Văn An", "sai"));
            checkThrows("tim ten khong ton tai bao loi", () -> atm.timNguoiDung("KhongCo", "123456"));

            // 4. Gui/rut tien bang Ten + Mat khau
            TaiKhoan sauGui = atm.guiTien("Nguyễn Văn An", "123456", 50000);
            check("gui tien bang Ten + MK (100000 + 50000 = 150000)", sauGui.getSoTien() == 150000);

            TaiKhoan sauRut = atm.rutTien("Nguyễn Văn An", "123456", 30000);
            check("rut tien bang Ten + MK (150000 - 30000 = 120000)", sauRut.getSoTien() == 120000);

            // 5. Gui/rut tien bang CMND (theo dung de bai)
            TaiKhoan sauGuiCmnd = atm.guiTienTheoCmnd("079200001111", 80000);
            check("gui tien bang CMND (120000 + 80000 = 200000)", sauGuiCmnd.getSoTien() == 200000);

            TaiKhoan sauRutCmnd = atm.rutTienTheoCmnd("079200001111", 40000);
            check("rut tien bang CMND (200000 - 40000 = 160000)", sauRutCmnd.getSoTien() == 160000);

            // 6. Chan gui/rut <= 0, rut vuot so du, CMND khong ton tai
            checkThrows("chan gui tien <= 0", () -> atm.guiTien("Nguyễn Văn An", "123456", 0));
            checkThrows("chan rut tien vuot so du", () -> atm.rutTien("Nguyễn Văn An", "123456", 999999));
            checkThrows("chan rut tien CMND la", () -> atm.rutTienTheoCmnd("999999999999", 1000));

            // 7. Kiem tra lich su giao dich (4 giao dich dung thu tu va kieu)
            List<GiaoDich> ds = atm.xemLichSu("Nguyễn Văn An", "123456");
            List<GiaoDich> dsCmnd = atm.xemLichSuTheoCmnd("079200001111");
            check("lich su co du 4 giao dich (khong bi doi khi rut loi)",
                    ds.size() == 4 && dsCmnd.size() == 4);
            check("thu tu kieu giao dich va so tien khop",
                    GiaoDich.GUI_TIEN.equals(ds.get(0).getKieuGiaoDich()) && ds.get(0).getSoTien() == 50000
                            && GiaoDich.RUT_TIEN.equals(ds.get(1).getKieuGiaoDich()) && ds.get(1).getSoTien() == 30000
                            && GiaoDich.GUI_TIEN.equals(ds.get(2).getKieuGiaoDich()) && ds.get(2).getSoTien() == 80000
                            && GiaoDich.RUT_TIEN.equals(ds.get(3).getKieuGiaoDich()) && ds.get(3).getSoTien() == 40000);
        }

        // 8. Dong server ngung registry sach
        try {
            LocateRegistry.getRegistry("127.0.0.1", port).lookup(ServerATM.SERVICE_NAME);
            check("dong server ATM ngung registry sach", false);
        } catch (Exception e) {
            check("dong server ATM ngung registry sach", true);
        }

        System.out.println("=== KET QUA BAI 7.2.2: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) {
            System.exit(1);
        }
    }
}
