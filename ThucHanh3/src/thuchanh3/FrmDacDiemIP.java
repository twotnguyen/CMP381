package thuchanh3;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 3.2.5: kiem tra dac diem loopback/multicast/cuc bo cua IP. */
public class FrmDacDiemIP extends JFrame {

    private final JTextField txtIP = new JTextField(24);
    private final JTextField txtKetQua = new JTextField(30);

    public FrmDacDiemIP() {
        super("Bai 3.2.5 - Dac diem dia chi IP");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnKiemTra = new JButton("Kiem tra");
        btnKiemTra.addActionListener(e -> txtKetQua.setText(InetAddressHelper.dacDiem(txtIP.getText())));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Dia chi IP:"));
        top.add(txtIP);
        top.add(btnKiemTra);

        JPanel ketQua = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ketQua.add(new JLabel("Dac diem:"));
        ketQua.add(txtKetQua);
        txtKetQua.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(ketQua, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmDacDiemIP().setVisible(true));
    }
}
