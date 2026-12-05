package thuchanh7;

import java.math.BigInteger;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public final class FrmRmiCalc extends FrmRmi {

    private final JTextField txtSo1 = new JTextField(12);
    private final JTextField txtSo2 = new JTextField(12);
    private final JTextField txtTuA = new JTextField(12);
    private final JTextField txtMauA = new JTextField(12);
    private final JTextField txtTuB = new JTextField(12);
    private final JTextField txtMauB = new JTextField(12);

    public FrmRmiCalc() {
        super("7.2.1 - Cong phan so RMI");
        themTruong("So nguyen 1", txtSo1);
        themTruong("So nguyen 2", txtSo2);
        themTruong("Tu so A", txtTuA);
        themTruong("Mau so A", txtMauA);
        themTruong("Tu so B", txtTuB);
        themTruong("Mau so B", txtMauB);
        themNut("Cong so nguyen", () -> thucHien(this::congSoNguyen));
        themNut("Cong phan so", () -> thucHien(this::congPhanSo));
        hoanTat();
    }

    private InterfaceCalc dichVu() throws RemoteException, NotBoundException {
        return (InterfaceCalc) boDangKy().lookup(ServerRmi.TEN_CALC);
    }

    private String congSoNguyen() throws RemoteException, NotBoundException {
        int so1;
        int so2;
        try {
            so1 = Integer.parseInt(txtSo1.getText().strip());
            so2 = Integer.parseInt(txtSo2.getText().strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Nhap hai so nguyen 32 bit.");
        }
        return Integer.toString(dichVu().cong(so1, so2));
    }

    private String congPhanSo() throws RemoteException, NotBoundException {
        Phanso phanSoA = docPhanSo(txtTuA, txtMauA);
        Phanso phanSoB = docPhanSo(txtTuB, txtMauB);
        return dichVu().cong(phanSoA, phanSoB).toString();
    }

    private static Phanso docPhanSo(JTextField txtTu, JTextField txtMau) {
        try {
            return new Phanso(new BigInteger(txtTu.getText().strip()), new BigInteger(txtMau.getText().strip()));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Tu so va mau so phai la so nguyen.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmRmiCalc().setVisible(true));
    }
}
