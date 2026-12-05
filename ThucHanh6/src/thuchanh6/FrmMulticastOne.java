package thuchanh6;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 6.3.2: gia nhap nhom multicast, gui mot thong diep va nhan lai. */
public class FrmMulticastOne extends JFrame {

    private final JTextField txtGroup = new JTextField(MulticastChat.NHOM_MAC_DINH, 15);
    private final JTextField txtPort = new JTextField("1237", 6);
    private final JTextField txtNoiDung = new JTextField(25);
    private final JTextField txtKetQua = new JTextField(30);
    private final JButton btnGuiNhan = new JButton("Gui va nhan");
    private final JButton btnThoat = new JButton("Thoat");

    public FrmMulticastOne() {
        super("Bai 6.3.2 - Multicast mot tin");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel giua = new JPanel(new GridLayout(0, 2, 6, 6));
        giua.add(new JLabel("Dia chi nhom:"));
        giua.add(txtGroup);
        giua.add(new JLabel("Port:"));
        giua.add(txtPort);
        giua.add(new JLabel("Noi dung:"));
        giua.add(txtNoiDung);
        giua.add(new JLabel("Ket qua:"));
        giua.add(txtKetQua);
        txtKetQua.setEditable(false);

        btnGuiNhan.addActionListener(e -> guiVaNhan());
        btnThoat.addActionListener(e -> dispose());
        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(btnGuiNhan);
        duoi.add(btnThoat);

        setLayout(new BorderLayout(8, 8));
        add(giua, BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void guiVaNhan() {
        try {
            int cong = Integer.parseInt(txtPort.getText().trim());
            String ketQua = MulticastMotTin.guiVaNhan(txtGroup.getText().trim(), cong,
                    txtNoiDung.getText(), 3000);
            txtKetQua.setText(ketQua);
        } catch (NumberFormatException e) {
            txtKetQua.setText("Loi: port khong hop le");
        } catch (IllegalArgumentException e) {
            txtKetQua.setText("Loi: " + e.getMessage());
        } catch (IOException e) {
            txtKetQua.setText("Loi: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmMulticastOne().setVisible(true));
    }
}
