package thuchanh3;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 3.2.1: kiem tra ten mien/IP la IPv4 hay IPv6. */
public class FrmKiemTraIP extends JFrame {

    private final JTextField txtHost = new JTextField(24);
    private final JTextField txtKetQua = new JTextField(24);

    public FrmKiemTraIP() {
        super("Bai 3.2.1 - Kiem tra phien ban IP");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnKiemTra = new JButton("Kiem tra");
        btnKiemTra.addActionListener(e -> kiemTra());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Ten mien hoac IP:"));
        top.add(txtHost);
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
        txtKetQua.setText(InetAddressHelper.phanLoaiIp(txtHost.getText()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmKiemTraIP().setVisible(true));
    }
}
