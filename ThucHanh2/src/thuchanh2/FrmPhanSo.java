package thuchanh2;

import java.nio.file.Paths;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Bai 2.3.1: ghi phan so vao phanso.dat, doc lai va loc mau so nguyen to. */
public class FrmPhanSo extends JFrame {

    private final JTextField txtTenFile = new JTextField("phanso.dat", 14);
    private final JTextField txtN = new JTextField("20", 5);
    private final JTextArea txtNoiDung = new JTextArea(12, 40);
    private final Random random = new Random();

    public FrmPhanSo() {
        super("Bai 2.3.1 - Phan so va mau so nguyen to");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnTaoGhi = new JButton("Tao va ghi phanso.dat");
        JButton btnDocLoc = new JButton("Doc va loc mau nguyen to");
        btnTaoGhi.addActionListener(e -> {
            try {
                int n = Integer.parseInt(txtN.getText().trim());
                List<PhanSo> ds = PhanSoIO.taoVaGhi(Paths.get(txtTenFile.getText().trim()),
                        n, random);
                txtNoiDung.setText("Da ghi " + ds.size() + " phan so:\n"
                        + hienThi(ds));
            } catch (Exception ex) {
                hienLoi(ex);
            }
        });
        btnDocLoc.addActionListener(e -> {
            try {
                List<PhanSo> ds = PhanSoIO.doc(Paths.get(txtTenFile.getText().trim()));
                List<PhanSo> loc = PhanSoIO.locMauNguyenTo(ds);
                txtNoiDung.setText("Doc duoc " + ds.size() + " phan so. "
                        + "Mau so nguyen to (" + loc.size() + "):\n" + hienThi(loc));
            } catch (Exception ex) {
                hienLoi(ex);
            }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Ten file:"));
        top.add(txtTenFile);
        top.add(new JLabel("So luong:"));
        top.add(txtN);
        top.add(btnTaoGhi);
        top.add(btnDocLoc);

        txtNoiDung.setEditable(false);
        txtNoiDung.setLineWrap(true);
        setLayout(new BorderLayout(5, 5));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(txtNoiDung), BorderLayout.CENTER);
        setSize(720, 320);
        setLocationRelativeTo(null);
    }

    private String hienThi(List<PhanSo> ds) {
        return ds.stream().map(PhanSo::toString).collect(Collectors.joining("  "));
    }

    private void hienLoi(Exception e) {
        JOptionPane.showMessageDialog(this, e.toString(), "Loi",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmPhanSo().setVisible(true));
    }
}
