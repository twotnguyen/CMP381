package thuchanh7;

import java.math.BigDecimal;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface InterfaceAtm extends Remote {

    TaiKhoan themNguoiDung(String ten, String cmnd, String matKhau, BigDecimal laiSuat) throws RemoteException;

    TaiKhoan timNguoiDung(String ten, String matKhau) throws RemoteException;

    TaiKhoan guiTien(String ten, String matKhau, long soTien) throws RemoteException;

    TaiKhoan rutTien(String ten, String matKhau, long soTien) throws RemoteException;

    List<GiaoDich> lichSu(String ten, String matKhau) throws RemoteException;
}
