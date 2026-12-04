package thuchanh3;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** CMP381 Bai 3: menu chay 6 demo InetAddress. */
public class ThucHanh3 extends JFrame {

    public ThucHanh3() {
        super("CMP381 - Bai 3: InetAddress");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(new JLabel("Chon bai de chay demo:", JLabel.CENTER), BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(3, 2, 8, 8));
        themNut(buttons, "3.2.1 - Kiem tra IP", () -> new FrmKiemTraIP().setVisible(true));
        themNut(buttons, "3.2.2 - Tim IP", () -> new FrmTimIP().setVisible(true));
        themNut(buttons, "3.2.3 - Tim ten mien", () -> new FrmTimTenMien().setVisible(true));
        themNut(buttons, "3.2.4 - IP may cuc bo", () -> new FrmIPMayCucBo().setVisible(true));
        themNut(buttons, "3.2.5 - Dac diem IP", () -> new FrmDacDiemIP().setVisible(true));
        themNut(buttons, "3.2.6 - So sanh", () -> new FrmSoSanh().setVisible(true));
        add(buttons, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private void themNut(JPanel panel, String ten, Runnable hanhDong) {
        JButton nut = new JButton(ten);
        nut.addActionListener(e -> hanhDong.run());
        panel.add(nut);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ThucHanh3().setVisible(true));
    }
}
