package thuchanh2;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.JPanel;

/** CMP381 Bai 2: menu chay demo cac bai 2.1, 2.2, 2.3.1 va 2.3.2. */
public class ThucHanh2 extends JFrame {

    public ThucHanh2() {
        super("CMP381 - Bai 2: Luong nhap xuat");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        add(new JLabel("Chon bai de chay demo:", JLabel.CENTER), BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout());
        themNut(buttons, "2.1 - Danh sach file", () -> new FrmDanhSachFile().setVisible(true));
        themNut(buttons, "2.2 - Doc ghi file", () -> new FrmFileIO().setVisible(true));
        themNut(buttons, "2.3.1 - Phan so", () -> new FrmPhanSo().setVisible(true));
        themNut(buttons, "2.3.2 - Mang.txt", () -> new FrmMang().setVisible(true));
        add(buttons, BorderLayout.CENTER);
        setSize(560, 140);
        setLocationRelativeTo(null);
    }

    private void themNut(JPanel panel, String ten, Runnable hanhDong) {
        JButton nut = new JButton(ten);
        nut.addActionListener(e -> hanhDong.run());
        panel.add(nut);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ThucHanh2().setVisible(true));
    }
}
