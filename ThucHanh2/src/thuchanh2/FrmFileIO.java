package thuchanh2;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Paths;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 2.2: ghi/doc day so ngau nhien o hai che do, hien thi ket qua. */
public class FrmFileIO extends JFrame {

    private final JTextField txtFileName = new JTextField("so.dat", 16);
    private final JTextField txtN = new JTextField("20", 5);
    private final JTextArea txtNoiDung = new JTextArea(12, 50);
    private final Random random = new Random();

    public FrmFileIO() {
        super("Bai 2.2 - Thao tac voi file");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnGhiNhiPhan = new JButton("Ghi file nhi phan");
        JButton btnDocNhiPhan = new JButton("Doc file nhi phan");
        JButton btnGhiVanBan = new JButton("Ghi file van ban");
        JButton btnDocVanBan = new JButton("Doc file van ban");
        btnGhiNhiPhan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.ghiNhiPhan(Paths.get(txtFileName.getText().trim()),
                        soLuong(), random))));
        btnDocNhiPhan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.docNhiPhan(Paths.get(txtFileName.getText().trim())))));
        btnGhiVanBan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.ghiVanBan(Paths.get(txtFileName.getText().trim()),
                        soLuong(), random))));
        btnDocVanBan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.docVanBan(Paths.get(txtFileName.getText().trim())))));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Ten file:"));
        top.add(txtFileName);
        top.add(new JLabel("So luong n:"));
        top.add(txtN);
        top.add(btnGhiNhiPhan);
        top.add(btnDocNhiPhan);
        top.add(btnGhiVanBan);
        top.add(btnDocVanBan);

        txtNoiDung.setEditable(false);
        txtNoiDung.setLineWrap(true);
        setLayout(new BorderLayout(5, 5));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(txtNoiDung), BorderLayout.CENTER);
        setSize(760, 320);
        setLocationRelativeTo(null);
    }

    private int soLuong() {
        return Integer.parseInt(txtN.getText().trim());
    }

    private void thucThi(HanhDong hanhDong) {
        try {
            txtNoiDung.setText(hanhDong.chay());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.toString(), "Loi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private interface HanhDong {
        String chay() throws Exception;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmFileIO().setVisible(true));
    }
}
