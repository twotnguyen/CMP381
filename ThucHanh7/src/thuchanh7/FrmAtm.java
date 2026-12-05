package thuchanh7;

import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public final class FrmAtm extends FrmRmi {

    private final JTextField txtTen = new JTextField(14);
    private final JPasswordField txtMatKhau = new JPasswordField(14);
    private final JTextField txtCmnd = new JTextField(14);
    private final JTextField txtLaiSuat = new JTextField("0", 6);
    private final JTextField txtSoTien = new JTextField(14);
    private final JTextArea txtLichSu = new JTextArea(8, 46);

    public FrmAtm() {
        super("7.2.2 - ATM RMI");
        themTruong("Ten", txtTen);
        themTruong("Mat khau", txtMatKhau);
        themTruong("CMND (khi them)", txtCmnd);
        themTruong("Lai suat (%) (khi them)", txtLaiSuat);
        themTruong("So tien (VND)", txtSoTien);

        txtLichSu.setEditable(false);
        txtLichSu.getAccessibleContext().setAccessibleName("Lich su giao dich");
        JScrollPane lichSu = new JScrollPane(txtLichSu);
        lichSu.setBorder(BorderFactory.createTitledBorder("Lich su giao dich"));
        add(lichSu, BorderLayout.CENTER);
        themNutAtm("Them nguoi dung", this::themNguoiDung);
        themNutAtm("Tim nguoi dung", this::timNguoiDung);
        themNutAtm("Gui tien", () -> giaoDich(true));
        themNutAtm("Rut tien", () -> giaoDich(false));
        themNutAtm("Lich su", this::xemLichSu);
        hoanTat();
    }

    private void themNutAtm(String ten, ThaoTac thaoTac) {
        themNut(ten, () -> {
            txtLichSu.setText("");
            thucHien(thaoTac);
        });
    }

    private InterfaceAtm dichVu() throws RemoteException, NotBoundException {
        return (InterfaceAtm) boDangKy().lookup(ServerRmi.TEN_ATM);
    }

    private String themNguoiDung() throws RemoteException, NotBoundException {
        BigDecimal laiSuat;
        try {
            laiSuat = new BigDecimal(txtLaiSuat.getText().strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Nhap lai suat, dung dau cham cho phan thap phan.");
        }
        return "Da them | " + thongTin(dichVu().themNguoiDung(txtTen.getText(), txtCmnd.getText(), matKhau(), laiSuat));
    }

    private String timNguoiDung() throws RemoteException, NotBoundException {
        return thongTin(dichVu().timNguoiDung(txtTen.getText(), matKhau()));
    }

    private String giaoDich(boolean gui) throws RemoteException, NotBoundException {
        long soTien;
        try {
            soTien = Long.parseLong(txtSoTien.getText().strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Nhap so tien VND nguyen, lon hon 0.");
        }
        InterfaceAtm atm = dichVu();
        String ten = txtTen.getText();
        String matKhau = matKhau();
        TaiKhoan taiKhoan = gui ? atm.guiTien(ten, matKhau, soTien) : atm.rutTien(ten, matKhau, soTien);
        return (gui ? "Da gui tien | " : "Da rut tien | ") + soDu(taiKhoan);
    }

    private String xemLichSu() throws RemoteException, NotBoundException {
        List<GiaoDich> lichSu = dichVu().lichSu(txtTen.getText(), matKhau());
        if (lichSu.isEmpty()) {
            return "Chua co giao dich.";
        }
        StringBuilder ketQua = new StringBuilder("Ngay (UTC) | Loai | So tien\n");
        for (GiaoDich giaoDich : lichSu) {
            ketQua.append(giaoDich.ngay()).append(" | ")
                    .append(giaoDich.loai() == GiaoDich.Loai.GUI_TIEN ? "Gui tien" : "Rut tien")
                    .append(" | ").append(giaoDich.soTien()).append(" VND\n");
        }
        txtLichSu.setText(ketQua.toString());
        txtLichSu.setCaretPosition(0);
        return "So giao dich: " + lichSu.size();
    }

    private String matKhau() {
        char[] matKhau = txtMatKhau.getPassword();
        try {
            return new String(matKhau);
        } finally {
            Arrays.fill(matKhau, '\0');
        }
    }

    private static String thongTin(TaiKhoan taiKhoan) {
        return taiKhoan.ten() + " | CMND: " + taiKhoan.cmnd() + " | " + soDu(taiKhoan)
                + " | Lai suat: " + taiKhoan.laiSuat() + "%";
    }

    private static String soDu(TaiKhoan taiKhoan) {
        return "So du: " + taiKhoan.soDu() + " VND";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmAtm().setVisible(true));
    }
}
