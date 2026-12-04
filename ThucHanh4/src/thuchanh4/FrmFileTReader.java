package thuchanh4;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 4.3.2: 3 luong FileTReader doc 3 tap tin. */
public class FrmFileTReader extends JFrame {

    private final JTextField txtTrangThai = new JTextField(28);

    public FrmFileTReader() {
        super("Bai 4.3.2 - FileTReader: 3 luong doc file");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnDoc = new JButton("Doc 3 file");
        btnDoc.addActionListener(e -> doc());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnDoc);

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

    private void doc() {
        List<FileTReader> readers = new ArrayList<>();
        Thread[] threads = new Thread[3];
        for (int i = 0; i < 3; i++) {
            FileTReader reader = new FileTReader(Paths.get("so" + (i + 1) + ".txt"));
            readers.add(reader);
            threads[i] = new Thread(reader, "FileTReader-" + (i + 1));
            threads[i].start();
        }
        try {
            for (Thread t : threads) {
                t.join(3000);
            }
            int tong = readers.stream().mapToInt(r -> r.docDuoc().size()).sum();
            txtTrangThai.setText("Doc du " + tong + " dong");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            txtTrangThai.setText("Loi: doc file bi ngat");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmFileTReader().setVisible(true));
    }
}
