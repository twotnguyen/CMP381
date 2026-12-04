package thuchanh3;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 3.2.3: tim ten mien tu dia chi IP. */
public class FrmTimTenMien extends JFrame {

    private final JTextField txtIP = new JTextField(24);
    private final JTextField txtKetQua = new JTextField(24);

    public FrmTimTenMien() {
        super("Bai 3.2.3 - Tim ten mien tu IP");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnTim = new JButton("Tim ten mien");
        btnTim.addActionListener(e -> tim());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Dia chi IP:"));
        top.add(txtIP);
        top.add(btnTim);

        JPanel ketQua = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ketQua.add(new JLabel("Ten mien:"));
        ketQua.add(txtKetQua);
        txtKetQua.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(ketQua, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private void tim() {
        txtKetQua.setText(InetAddressHelper.tenMien(txtIP.getText()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmTimTenMien().setVisible(true));
    }
}
