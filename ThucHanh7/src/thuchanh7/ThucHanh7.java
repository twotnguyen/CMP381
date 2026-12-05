package thuchanh7;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public final class ThucHanh7 extends JFrame {

    public ThucHanh7() {
        super("CMP381 - Bai 7: Lap trinh RMI");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel noiDung = new JPanel(new BorderLayout(0, 10));
        noiDung.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        noiDung.add(new JLabel("Chon bai thuc hanh:", JLabel.CENTER), BorderLayout.NORTH);

        JPanel cacNut = new JPanel(new GridLayout(0, 1, 0, 8));
        JButton btnTinh = new JButton("7.2.1 - Cong phan so RMI");
        btnTinh.addActionListener(e -> new FrmRmiCalc().setVisible(true));
        cacNut.add(btnTinh);
        JButton btnAtm = new JButton("7.2.2 - ATM RMI");
        btnAtm.addActionListener(e -> new FrmAtm().setVisible(true));
        cacNut.add(btnAtm);
        noiDung.add(cacNut, BorderLayout.CENTER);
        setContentPane(noiDung);
        pack();
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ThucHanh7().setVisible(true));
    }
}
