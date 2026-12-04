package thuchanh3;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 3.2.2: hien tat ca dia chi IP cua mot ten mien. */
public class FrmTimIP extends JFrame {

    private final JTextField txtHost = new JTextField(24);
    private final JTextArea txtKetQua = new JTextArea(8, 40);

    public FrmTimIP() {
        super("Bai 3.2.2 - Tim tat ca IP");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnTim = new JButton("Tim IP");
        btnTim.addActionListener(e -> tim());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Ten mien:"));
        top.add(txtHost);
        top.add(btnTim);

        txtKetQua.setEditable(false);
        txtKetQua.setLineWrap(true);
        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(txtKetQua), BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private void tim() {
        String host = txtHost.getText().trim();
        List<String> diaChi = InetAddressHelper.tatCaDiaChi(host);
        txtKetQua.setText(diaChi.isEmpty()
                ? "Khong tim thay dia chi: " + host
                : String.join(System.lineSeparator(), diaChi));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmTimIP().setVisible(true));
    }
}
