package thuchanh5;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.net.UnknownHostException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 5.3.4: nhap host va khoang cong, hien cac cong dang mo. */
public class FrmPortScanner extends JFrame {

    private final JTextField txtHost = new JTextField("localhost", 16);
    private final JTextField txtTuPort = new JTextField("1024", 6);
    private final JTextField txtDenPort = new JTextField("1100", 6);
    private final JTextArea txtKetQua = new JTextArea(12, 40);
    private final JTextField txtTrangThai = new JTextField(36);

    public FrmPortScanner() {
        super("Bai 5.3.4 - Quet cong");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnQuet = new JButton("Quet");
        JButton btnThoat = new JButton("Thoat");
        btnQuet.addActionListener(e -> quet());
        btnThoat.addActionListener(e -> dispose());

        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong1.add(new JLabel("May chu:"));
        dong1.add(txtHost);
        dong1.add(new JLabel("Tu cong:"));
        dong1.add(txtTuPort);
        dong1.add(new JLabel("Den cong:"));
        dong1.add(txtDenPort);
        dong1.add(btnQuet);
        dong1.add(btnThoat);

        JPanel top = new JPanel(new GridLayout(1, 1));
        top.add(dong1);

        txtKetQua.setEditable(false);
        txtKetQua.setLineWrap(true);

        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(new JLabel("Trang thai:"));
        duoi.add(txtTrangThai);
        txtTrangThai.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(txtKetQua), BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void quet() {
        int tu;
        int den;
        try {
            tu = Integer.parseInt(txtTuPort.getText().trim());
            den = Integer.parseInt(txtDenPort.getText().trim());
        } catch (NumberFormatException e) {
            txtKetQua.setText("Khoang cong khong hop le");
            txtTrangThai.setText("Nhap so nguyen cho khoang cong");
            return;
        }
        String host = txtHost.getText().trim();
        try {
            List<Integer> congMo = PortScanner.quet(host, tu, den);
            if (congMo.isEmpty()) {
                txtKetQua.setText("Khong tim thay cong mo");
            } else {
                StringBuilder noiDung = new StringBuilder();
                for (Integer cong : congMo) {
                    noiDung.append(cong).append('\n');
                }
                txtKetQua.setText(noiDung.toString());
            }
            txtTrangThai.setText("Tim thay " + congMo.size() + " cong mo");
        } catch (IllegalArgumentException e) {
            txtKetQua.setText("Khoang cong khong hop le");
            txtTrangThai.setText(e.getMessage());
        } catch (UnknownHostException e) {
            txtKetQua.setText("Khong tim thay may: " + host);
            txtTrangThai.setText("Kiem tra lai ten mien hoac dia chi IP");
        } catch (IOException e) {
            txtKetQua.setText("Loi quet cong: " + e.getMessage());
            txtTrangThai.setText("Loi ket noi");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmPortScanner().setVisible(true));
    }
}
