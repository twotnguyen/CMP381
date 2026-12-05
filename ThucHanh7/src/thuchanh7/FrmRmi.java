package thuchanh7;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

abstract class FrmRmi extends JFrame {

    private final JTextField txtDiaChi = new JTextField(ServerRmi.DIA_CHI_MAC_DINH, 14);
    private final JTextField txtCong = new JTextField(Integer.toString(ServerRmi.CONG_MAC_DINH), 6);
    private final JTextField txtKetQua = new JTextField(34);
    private final JPanel noiNhap = new JPanel(new GridBagLayout());
    private final JPanel noiThaoTac = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
    private int dong;

    FrmRmi(String tieuDe) {
        super(tieuDe);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel noiDung = new JPanel(new BorderLayout(0, 10));
        noiDung.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        noiDung.add(noiNhap, BorderLayout.NORTH);
        noiDung.add(noiThaoTac, BorderLayout.SOUTH);
        setContentPane(noiDung);
        themTruong("Dia chi may chu", txtDiaChi);
        themTruong("Cong RMI", txtCong);
        txtKetQua.setEditable(false);
    }

    final void themTruong(String ten, JTextField truong) {
        JLabel nhan = new JLabel(ten);
        nhan.setLabelFor(truong);
        GridBagConstraints viTri = new GridBagConstraints();
        viTri.gridy = dong++;
        viTri.anchor = GridBagConstraints.LINE_START;
        viTri.insets = new Insets(3, 3, 3, 9);
        noiNhap.add(nhan, viTri);
        viTri.gridx = 1;
        viTri.weightx = 1;
        viTri.fill = GridBagConstraints.HORIZONTAL;
        noiNhap.add(truong, viTri);
    }

    final void themNut(String ten, Runnable hanhDong) {
        JButton nut = new JButton(ten);
        nut.addActionListener(e -> hanhDong.run());
        noiThaoTac.add(nut);
    }

    final void hoanTat() {
        themTruong("Ket qua", txtKetQua);
        themNut("Thoat", this::dispose);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    final Registry boDangKy() throws RemoteException {
        String diaChi = txtDiaChi.getText().strip();
        if (diaChi.isEmpty()) {
            throw new IllegalArgumentException("Nhap dia chi may chu.");
        }
        int cong;
        try {
            cong = Integer.parseInt(txtCong.getText().strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Cong RMI phai la so tu 1 den 65535.");
        }
        if (cong < 1 || cong > 65535) {
            throw new IllegalArgumentException("Cong RMI phai la so tu 1 den 65535.");
        }
        return LocateRegistry.getRegistry(diaChi, cong);
    }

    final void thucHien(ThaoTac thaoTac) {
        try {
            txtKetQua.setText(thaoTac.chay());
        } catch (IllegalArgumentException ex) {
            txtKetQua.setText(ex.getMessage());
        } catch (ArithmeticException ex) {
            txtKetQua.setText("Ket qua vuot gioi han so nguyen.");
        } catch (RemoteException | NotBoundException ex) {
            txtKetQua.setText("Khong ket noi duoc RMI. Kiem tra dia chi, cong va may chu.");
        }
        txtKetQua.setCaretPosition(0);
    }

    @FunctionalInterface
    interface ThaoTac {
        String chay() throws RemoteException, NotBoundException;
    }
}
