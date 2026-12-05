package thuchanh7;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.rmi.NoSuchObjectException;
import java.rmi.NotBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;
import java.time.Clock;

public final class ServerRmi implements AutoCloseable {

    public static final int CONG_MAC_DINH = 1099;
    public static final String DIA_CHI_MAC_DINH = "127.0.0.1";
    public static final String TEN_CALC = "rmiCalc";
    public static final String TEN_ATM = "rmiAtm";

    private final Registry boDangKy;
    private final Calc tinh = new Calc();
    private final QuanLyAtm atm = new QuanLyAtm(Clock.systemUTC());
    private final int cong;

    private ServerRmi(Registry boDangKy, int cong) {
        this.boDangKy = boDangKy;
        this.cong = cong;
    }

    public static ServerRmi khoiDong(int cong) throws IOException {
        if (cong < 0 || cong > 65535) {
            throw new IllegalArgumentException("Cong phai tu 0 den 65535.");
        }
        String diaChi = System.getProperty("java.rmi.server.hostname");
        if (diaChi == null) {
            diaChi = DIA_CHI_MAC_DINH;
            System.setProperty("java.rmi.server.hostname", diaChi);
        }
        TaoSocket taoSocket = new TaoSocket(InetAddress.getByName(diaChi));
        Registry boDangKy = LocateRegistry.createRegistry(cong, null, taoSocket);
        ServerRmi mayChu = new ServerRmi(boDangKy, taoSocket.cong);
        try {
            // Dung chung socket TCP voi registry, ke ca khi he dieu hanh chon cong.
            boDangKy.rebind(TEN_CALC, UnicastRemoteObject.exportObject(mayChu.tinh, cong, null, taoSocket));
            boDangKy.rebind(TEN_ATM, UnicastRemoteObject.exportObject(mayChu.atm, cong, null, taoSocket));
            return mayChu;
        } catch (RemoteException | RuntimeException ex) {
            try {
                mayChu.close();
            } catch (RemoteException loiDong) {
                ex.addSuppressed(loiDong);
            }
            throw ex;
        }
    }

    public int cong() {
        return cong;
    }

    @Override
    public void close() throws RemoteException {
        try {
            try {
                huyDangKy(TEN_CALC);
            } finally {
                huyDangKy(TEN_ATM);
            }
        } finally {
            huyXuat(tinh);
            huyXuat(atm);
            huyXuat(boDangKy);
        }
    }

    private void huyDangKy(String ten) throws RemoteException {
        try {
            boDangKy.unbind(ten);
        } catch (NotBoundException ex) {
            // Dich vu chua dang ky hoac da bi huy dang ky.
        }
    }

    private static void huyXuat(Remote dichVu) {
        try {
            UnicastRemoteObject.unexportObject(dichVu, true);
        } catch (NoSuchObjectException ex) {
            // Dich vu chua xuat hoac da bi huy xuat.
        }
    }

    public static void main(String[] args) throws IOException {
        int cong = args.length == 0 ? CONG_MAC_DINH : Integer.parseInt(args[0]);
        ServerRmi mayChu = khoiDong(cong);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                mayChu.close();
            } catch (RemoteException ex) {
                System.err.println("Loi dong may chu RMI: " + ex.getMessage());
            }
        }, "dong-may-chu-rmi"));
        System.out.println("Da dang ky " + TEN_CALC + " va " + TEN_ATM + " tai "
                + System.getProperty("java.rmi.server.hostname") + ":" + mayChu.cong());
    }

    private static final class TaoSocket implements RMIServerSocketFactory {
        private final InetAddress diaChi;
        private int cong;

        private TaoSocket(InetAddress diaChi) {
            this.diaChi = diaChi;
        }

        @Override
        public ServerSocket createServerSocket(int congYeuCau) throws IOException {
            ServerSocket socket = new ServerSocket(congYeuCau, 0, diaChi);
            cong = socket.getLocalPort();
            return socket;
        }
    }
}
