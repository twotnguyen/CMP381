package thuchanh3;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 3.2.4: hien dia chi IP cua may cuc bo. */
public class FrmIPMayCucBo extends JFrame {

    private final JTextField txtKetQua = new JTextField(24);

    public FrmIPMayCucBo() {
        super("Bai 3.2.4 - IP may cuc bo");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnTim = new JButton("Tim IP");
        btnTim.addActionListener(e -> txtKetQua.setText(InetAddressHelper.ipMayCucBo()));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnTim);

        JPanel ketQua = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ketQua.add(new JLabel("IP cua ban:"));
        ketQua.add(txtKetQua);
        txtKetQua.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(ketQua, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmIPMayCucBo().setVisible(true));
    }
}
