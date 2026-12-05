package thuchanh6;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** CMP381 Bai 6: menu chay 6 demo UDP va multicast. */
public class ThucHanh6 extends JFrame {

    public ThucHanh6() {
        super("CMP381 - Bai 6: UDP Socket");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(new JLabel("Chon bai de chay demo:", JLabel.CENTER), BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(3, 2, 8, 8));
        themNut(buttons, "6.2.1 - UDP chu hoa", () -> new FrmUppercase().setVisible(true));
        themNut(buttons, "6.2.2 - UDP may tinh", () -> new FrmCalculator().setVisible(true));
        themNut(buttons, "6.2.3 - Chat UDP", () -> new FrmChat().setVisible(true));
        themNut(buttons, "6.2.4 - Chat multicast", () -> new FrmMulticastChat().setVisible(true));
        themNut(buttons, "6.3.1 - Gui file UDP", () -> new FrmFileTransfer().setVisible(true));
        themNut(buttons, "6.3.2 - Multicast mot tin", () -> new FrmMulticastOne().setVisible(true));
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
        SwingUtilities.invokeLater(() -> new ThucHanh6().setVisible(true));
    }
}
