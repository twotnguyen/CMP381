package thuchanh5;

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

/** Bai 5.3.2: client gui hai so nguyen va phep toan, hien ket qua tu server. */
public class FrmCalculator extends JFrame {

    private final JTextField txtHost = new JTextField("localhost", 14);
    private final JTextField txtPort = new JTextField("5002", 6);
    private final JTextField txtSoA = new JTextField("7", 8);
    private final JTextField txtSoB = new JTextField("5", 8);
    private final JComboBox<String> cboPhepToan =
            new JComboBox<>(new String[] {"+", "-", "*", "/"});
    private final JTextField txtKetQua = new JTextField(20);
    private final JTextField txtTrangThai = new JTextField(36);

    public FrmCalculator() {
        super("Bai 5.3.2 - May tinh TCP");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnTinh = new JButton("Tinh");
        JButton btnThoat = new JButton("Thoat");
        btnTinh.addActionListener(e -> tinh());
        btnThoat.addActionListener(e -> dispose());

        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong1.add(new JLabel("May chu:"));
        dong1.add(txtHost);
        dong1.add(new JLabel("Cong:"));
        dong1.add(txtPort);

        JPanel dong2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong2.add(new JLabel("So a:"));
        dong2.add(txtSoA);
        dong2.add(new JLabel("So b:"));
        dong2.add(txtSoB);
        dong2.add(new JLabel("Phep toan:"));
        dong2.add(cboPhepToan);
        dong2.add(btnTinh);
        dong2.add(btnThoat);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(dong1);
        top.add(dong2);

        JPanel giua = new JPanel(new FlowLayout(FlowLayout.LEFT));
        giua.add(new JLabel("Ket qua:"));
        giua.add(txtKetQua);
        txtKetQua.setEditable(false);

        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(new JLabel("Trang thai:"));
        duoi.add(txtTrangThai);
        txtTrangThai.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(giua, BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void tinh() {
        int port;
        int a;
        int b;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
            a = Integer.parseInt(txtSoA.getText().trim());
            b = Integer.parseInt(txtSoB.getText().trim());
        } catch (NumberFormatException e) {
            txtKetQua.setText("So nguyen khong hop le");
            txtTrangThai.setText("Kiem tra lai cong va hai so nguyen");
            return;
        }
        if (port < 1 || port > 65535) {
            txtKetQua.setText("Cong khong hop le");
            return;
        }
        String phepToan = (String) cboPhepToan.getSelectedItem();
        try {
            String ketQua = TcpCalculatorClient.tinh(txtHost.getText().trim(), port,
                    a, b, phepToan);
            txtKetQua.setText(ketQua == null ? "Server dong ket noi" : ketQua);
            txtTrangThai.setText("Da nhan ket qua tu server");
        } catch (IOException e) {
            txtKetQua.setText("");
            txtTrangThai.setText("Loi: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmCalculator().setVisible(true));
    }
}
