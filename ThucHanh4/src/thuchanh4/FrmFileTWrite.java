package thuchanh4;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Paths;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 4.3.1: 3 luong FileTWrite ghi 3 tap tin. */
public class FrmFileTWrite extends JFrame {

    private final JTextField txtTrangThai = new JTextField(28);

    public FrmFileTWrite() {
        super("Bai 4.3.1 - FileTWrite: 3 luong ghi file");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnGhi = new JButton("Ghi 3 file");
        btnGhi.addActionListener(e -> ghi());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnGhi);

        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(new JLabel("Trang thai:"));
        duoi.add(txtTrangThai);
        txtTrangThai.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void ghi() {
        Thread[] threads = new Thread[3];
        for (int i = 0; i < 3; i++) {
            int so = i + 1;
            threads[i] = new Thread(
                    new FileTWrite(Paths.get("so" + so + ".txt"), 10, new Random(so)),
                    "FileTWrite-" + so);
            threads[i].start();
        }
        try {
            for (Thread t : threads) {
                t.join(3000);
            }
            txtTrangThai.setText("Da ghi 3 file");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            txtTrangThai.setText("Loi: ghi file bi ngat");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmFileTWrite().setVisible(true));
    }
}
