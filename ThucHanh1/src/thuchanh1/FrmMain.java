package thuchanh1;

import java.awt.event.ActionEvent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.SwingUtilities;

/** Form chinh co menu He thong (Bai 1.2.1 - buoc 9, 10). */
public class FrmMain extends JFrame {

    public FrmMain() {
        super("Quan ly tai khoan - CMP381 Bai 1");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 220);
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        JMenu heThong = new JMenu("He thong");

        JMenuItem itemDangKy = new JMenuItem("Dang ky");
        JMenuItem itemDangNhap = new JMenuItem("Dang nhap");
        JMenuItem itemThoat = new JMenuItem("Thoat");

        itemDangKy.addActionListener((ActionEvent e) -> new FrmDangKyUser().setVisible(true));
        itemDangNhap.addActionListener((ActionEvent e) -> new FrmDangNhap().setVisible(true));
        itemThoat.addActionListener((ActionEvent e) -> System.exit(0));

        heThong.add(itemDangKy);
        heThong.add(itemDangNhap);
        heThong.addSeparator();
        heThong.add(itemThoat);
        menuBar.add(heThong);
        setJMenuBar(menuBar);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmMain().setVisible(true));
    }
}
