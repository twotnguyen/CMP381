package thuchanh4;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 4.2.1: button Start tao moi mot banh chay tren luong rieng. */
public class FrmSingleBall extends JFrame {

    private final JPanel san = new JPanel(null);
    private final JTextField txtTrangThai = new JTextField(24);
    private final List<Ball> cacBanh = new ArrayList<>();

    public FrmSingleBall() {
        super("Bai 4.2.1 - SingleThread: mot banh");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnStart = new JButton("Start");
        JButton btnStop = new JButton("Stop");
        btnStart.addActionListener(e -> batDau());
        btnStop.addActionListener(e -> dung());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnStart);
        top.add(btnStop);

        san.setPreferredSize(new Dimension(320, 220));

        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(new JLabel("Trang thai:"));
        duoi.add(txtTrangThai);
        txtTrangThai.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(san, BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void batDau() {
        int chieuRong = san.getWidth() > 0 ? san.getWidth() : 320;
        int chieuCao = san.getHeight() > 0 ? san.getHeight() : 220;
        Ball b = new Ball(10, 10, 3, 2, chieuRong, chieuCao, 20);
        san.add(b);
        cacBanh.add(b);
        b.batDau();
        txtTrangThai.setText("Da khoi dong " + cacBanh.size() + " banh");
    }

    private void dung() {
        for (Ball b : cacBanh) {
            b.dung();
        }
        txtTrangThai.setText("Da dung " + cacBanh.size() + " banh");
        cacBanh.clear();
    }

    public int soBanh() {
        return cacBanh.size();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmSingleBall().setVisible(true));
    }
}
