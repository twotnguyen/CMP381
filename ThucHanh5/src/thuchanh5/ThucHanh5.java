package thuchanh5;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** CMP381 Bai 5: menu chay 6 demo TCP socket, quet cong, thong tin socket va FTP. */
public class ThucHanh5 extends JFrame {

    public ThucHanh5() {
        super("CMP381 - Bai 5: TCP Socket, FTP");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(new JLabel("Chon bai de chay demo:", JLabel.CENTER), BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(3, 2, 8, 8));
        themNut(buttons, "5.3.1 - TCP chu hoa", () -> new FrmUpperCase().setVisible(true));
        themNut(buttons, "5.3.2 - May tinh TCP", () -> new FrmCalculator().setVisible(true));
        themNut(buttons, "5.3.3 - Chat TCP", () -> new FrmChat().setVisible(true));
        themNut(buttons, "5.3.4 - Quet cong", () -> new FrmPortScanner().setVisible(true));
        themNut(buttons, "5.3.5 - Thong tin socket", () -> new FrmSocketInfo().setVisible(true));
        themNut(buttons, "5.3.6 - FTP mo phong", () -> {
            new FrmFtpServer().setVisible(true);
            new FrmFtpClient().setVisible(true);
        });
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
        SwingUtilities.invokeLater(() -> new ThucHanh5().setVisible(true));
    }
}
