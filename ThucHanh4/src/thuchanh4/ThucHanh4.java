package thuchanh4;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** CMP381 Bai 4: menu chay 5 demo xu ly tien trinh/luong. */
public class ThucHanh4 extends JFrame {

    public ThucHanh4() {
        super("CMP381 - Bai 4: Xu ly tien trinh");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(new JLabel("Chon bai de chay demo:", JLabel.CENTER), BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(3, 2, 8, 8));
        themNut(buttons, "4.2.1 - SingleThread", () -> new FrmSingleBall().setVisible(true));
        themNut(buttons, "4.2.2 - MultiThread", () -> new FrmMultiBall().setVisible(true));
        themNut(buttons, "4.3.1 - File writer", () -> new FrmFileTWrite().setVisible(true));
        themNut(buttons, "4.3.2 - File reader", () -> new FrmFileTReader().setVisible(true));
        themNut(buttons, "4.3.3 - Dong bo", () -> new FrmDongBo().setVisible(true));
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
        SwingUtilities.invokeLater(() -> new ThucHanh4().setVisible(true));
    }
}
