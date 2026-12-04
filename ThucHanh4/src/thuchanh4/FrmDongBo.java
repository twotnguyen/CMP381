package thuchanh4;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 4.3.3: 3 luong ghi va 3 luong doc cung mot tap tin co dong bo. */
public class FrmDongBo extends JFrame {

    private static final int SO_DONG_MOI_LUONG = 20;

    private final JTextField txtTrangThai = new JTextField(32);

    public FrmDongBo() {
        super("Bai 4.3.3 - Dong bo doc/ghi cung tap tin");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnChay = new JButton("Chay dong bo");
        btnChay.addActionListener(e -> chay());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnChay);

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

    private void chay() {
        var file = Paths.get("dongbo.txt");
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            txtTrangThai.setText("Loi: " + e);
            return;
        }
        FileSync sync = new FileSync();
        Thread[] threads = new Thread[3];
        for (int i = 0; i < 3; i++) {
            String tienTo = "w" + i;
            threads[i] = new Thread(() -> sync.ghi(file, tienTo, SO_DONG_MOI_LUONG), "SyncWriter-" + tienTo);
            threads[i].start();
        }
        try {
            for (Thread t : threads) {
                t.join(3000);
            }
            int docDu = sync.doc(file).size();
            txtTrangThai.setText("Da ghi 60 dong, doc du " + docDu + " dong");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            txtTrangThai.setText("Loi: dong bo bi ngat");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmDongBo().setVisible(true));
    }
}
