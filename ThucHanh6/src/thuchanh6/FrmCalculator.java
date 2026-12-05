package thuchanh6;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 6.2.2: client UDP gui hai so nguyen va phep toan len server. */
public class FrmCalculator extends JFrame {

    private final JTextField txtHost = new JTextField("127.0.0.1", 15);
    private final JTextField txtPort = new JTextField("1235", 6);
    private final JTextField txtSo1 = new JTextField(10);
    private final JComboBox<String> cboPhepToan = new JComboBox<>(new String[]{"+", "-", "*", "/"});
    private final JTextField txtSo2 = new JTextField(10);
    private final JTextField txtKetQua = new JTextField(30);
    private final JButton btnTinh = new JButton("Tinh");
    private final JButton btnThoat = new JButton("Thoat");

    public FrmCalculator() {
        super("Bai 6.2.2 - UDP may tinh");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel giua = new JPanel(new GridLayout(0, 2, 6, 6));
        giua.add(new JLabel("Dia chi server:"));
        giua.add(txtHost);
        giua.add(new JLabel("Port:"));
        giua.add(txtPort);
        giua.add(new JLabel("So thu nhat:"));
        giua.add(txtSo1);
        giua.add(new JLabel("Phep toan:"));
        giua.add(cboPhepToan);
        giua.add(new JLabel("So thu hai:"));
        giua.add(txtSo2);
        giua.add(new JLabel("Ket qua:"));
        giua.add(txtKetQua);
        txtKetQua.setEditable(false);

        btnTinh.addActionListener(e -> tinh());
        btnThoat.addActionListener(e -> dispose());
        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(btnTinh);
        duoi.add(btnThoat);

        setLayout(new BorderLayout(8, 8));
        add(giua, BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void tinh() {
        try {
            int a = Integer.parseInt(txtSo1.getText().trim());
            int b = Integer.parseInt(txtSo2.getText().trim());
            String bieuThuc = a + " " + cboPhepToan.getSelectedItem() + " " + b;
            String ketQua = UdpClient.gui(txtHost.getText().trim(),
                    Integer.parseInt(txtPort.getText().trim()), bieuThuc, 3000);
            txtKetQua.setText(ketQua);
        } catch (NumberFormatException e) {
            txtKetQua.setText("Loi: so nguyen khong hop le");
        } catch (IOException e) {
            txtKetQua.setText("Loi: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmCalculator().setVisible(true));
    }
}
