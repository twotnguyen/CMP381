package thuchanh3;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 3.2.6: so sanh dia chi IP cua hai ten mien. */
public class FrmSoSanh extends JFrame {

    private final JTextField txtHost1 = new JTextField(18);
    private final JTextField txtHost2 = new JTextField(18);
    private final JTextField txtKetQua = new JTextField(24);

    public FrmSoSanh() {
        super("Bai 3.2.6 - So sanh hai ten mien");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnKiemTra = new JButton("Kiem tra");
        btnKiemTra.addActionListener(e -> kiemTra());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Ten mien 1:"));
        top.add(txtHost1);
        top.add(new JLabel("Ten mien 2:"));
        top.add(txtHost2);
        top.add(btnKiemTra);

        JPanel ketQua = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ketQua.add(new JLabel("Ket qua:"));
        ketQua.add(txtKetQua);
        txtKetQua.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(ketQua, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private void kiemTra() {
        boolean giong = InetAddressHelper.cungDiaChi(txtHost1.getText(), txtHost2.getText());
        txtKetQua.setText(giong ? "Cung dia chi" : "Khac dia chi");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmSoSanh().setVisible(true));
    }
}
