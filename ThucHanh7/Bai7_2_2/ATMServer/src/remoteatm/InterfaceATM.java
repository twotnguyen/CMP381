package remoteatm;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/** Bai 7.2.2: Remote Interface quan ly tai khoan ATM cho phep may ATM trieu goi tu xa. */
public interface InterfaceATM extends Remote {

    TaiKhoan themNguoiDung(String ten, String cmnd, String matKhau, long soTienBanDau, double laiSuat)
            throws RemoteException;

    TaiKhoan timNguoiDung(String ten, String matKhau) throws RemoteException;

    TaiKhoan guiTien(String ten, String matKhau, long soTien) throws RemoteException;

    TaiKhoan rutTien(String ten, String matKhau, long soTien) throws RemoteException;

    TaiKhoan guiTienTheoCmnd(String cmnd, long soTien) throws RemoteException;

    TaiKhoan rutTienTheoCmnd(String cmnd, long soTien) throws RemoteException;

    List<GiaoDich> xemLichSu(String ten, String matKhau) throws RemoteException;

    List<GiaoDich> xemLichSuTheoCmnd(String cmnd) throws RemoteException;
}
