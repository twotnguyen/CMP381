package thuchanh2;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 2.3.2: tach file so nguyen thanh cac mang toi da 100, ghi Mang.txt. */
public class FrmMang extends JFrame {

    private final JTextField txtTenFile = new JTextField("so.txt", 18);
    private final JTextArea txtNoiDung = new JTextArea(12, 50);

    public FrmMang() {
        super("Bai 2.3.2 - Tach file thanh cac mang so nguyen");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnTach = new JButton("Tach va ghi Mang.txt");
        btnTach.addActionListener(e -> {
            try {
                List<int[]> cacMang = MangIO.tach(Paths.get(txtTenFile.getText().trim()));
                MangIO.ghi(Paths.get("Mang.txt"), cacMang);
                txtNoiDung.setText("So mang: " + cacMang.size() + "\n"
                        + Files.readString(Paths.get("Mang.txt"), StandardCharsets.UTF_8));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.toString(), "Loi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Ten file can tach:"));
        top.add(txtTenFile);
        top.add(btnTach);

        txtNoiDung.setEditable(false);
        txtNoiDung.setLineWrap(true);
        setLayout(new BorderLayout(5, 5));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(txtNoiDung), BorderLayout.CENTER);
        setSize(720, 320);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmMang().setVisible(true));
    }
}
