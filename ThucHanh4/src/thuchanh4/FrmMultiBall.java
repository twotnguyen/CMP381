package thuchanh4;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 4.2.2: nhap so banh roi chay nhieu luong cung luc. */
public class FrmMultiBall extends JFrame {

    private final JTextField txtSoBanh = new JTextField("3", 6);
    private final JTextField txtTrangThai = new JTextField(24);
    private final JPanel khung = new JPanel(new BorderLayout());
    private Balls balls;

    public FrmMultiBall() {
        super("Bai 4.2.2 - MultiThread: nhieu banh");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnStart = new JButton("Start");
        JButton btnStop = new JButton("Stop");
        btnStart.addActionListener(e -> batDau());
        btnStop.addActionListener(e -> dung());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("So banh:"));
        top.add(txtSoBanh);
        top.add(btnStart);
        top.add(btnStop);

        khung.setPreferredSize(new Dimension(400, 250));

        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(new JLabel("Trang thai:"));
        duoi.add(txtTrangThai);
        txtTrangThai.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(khung, BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void batDau() {
        int soBanh;
        try {
            soBanh = Integer.parseInt(txtSoBanh.getText().trim());
        } catch (NumberFormatException e) {
            txtTrangThai.setText("So banh khong hop le");
            return;
        }
        if (soBanh <= 0) {
            txtTrangThai.setText("So banh khong hop le");
            return;
        }
        if (balls != null) {
            balls.dung();
        }
        khung.removeAll();
        balls = new Balls(400, 250);
        for (int i = 0; i < soBanh; i++) {
            balls.them();
        }
        khung.add(balls, BorderLayout.CENTER);
        balls.batDau();
        revalidate();
        txtTrangThai.setText("Da khoi dong " + soBanh + " banh");
    }

    private void dung() {
        if (balls == null) {
            txtTrangThai.setText("Chua co banh");
            return;
        }
        balls.dung();
        txtTrangThai.setText("Da dung " + balls.soBanh() + " banh");
    }

    public int soBanh() {
        return balls == null ? 0 : balls.soBanh();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmMultiBall().setVisible(true));
    }
}
