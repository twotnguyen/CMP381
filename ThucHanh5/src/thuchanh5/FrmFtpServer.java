package thuchanh5;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 5.3.6: form bat/tat FTP server, xac thuc bang CSDL Bai 1. */
public class FrmFtpServer extends JFrame {

    private final JTextField txtPort = new JTextField("10000", 8);
    private final JTextField txtTrangThai = new JTextField(40);
    private FtpServer server;

    public FrmFtpServer() {
        super("Bai 5.3.6 - FTP server mo phong");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnBatDau = new JButton("Bat dau");
        JButton btnDung = new JButton("Dung");
        JButton btnThoat = new JButton("Thoat");
        btnBatDau.addActionListener(e -> batDau());
        btnDung.addActionListener(e -> dung());
        btnThoat.addActionListener(e -> thoat());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Cong:"));
        top.add(txtPort);
        top.add(btnBatDau);
        top.add(btnDung);
        top.add(btnThoat);

        JPanel duoi = new JPanel(new GridLayout(2, 1));
        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong1.add(new JLabel("Trang thai:"));
        dong1.add(txtTrangThai);
        txtTrangThai.setEditable(false);
        JPanel dong2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong2.add(new JLabel("Xac thuc: bang taikhoan trong CSDL quanlytaikhoan"));
        duoi.add(dong1);
        duoi.add(dong2);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dung();
            }
        });
    }

    private void batDau() {
        if (server != null) {
            txtTrangThai.setText("FTP server dang chay tren cong " + server.port());
            return;
        }
        int port;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException e) {
            txtTrangThai.setText("Cong khong hop le");
            return;
        }
        if (port < 0 || port > 65535) {
            txtTrangThai.setText("Cong khong hop le");
            return;
        }
        try {
            FtpServer moi = new FtpServer(port, new FtpAuthDatabase());
            moi.batDau();
            server = moi;
            txtTrangThai.setText("FTP server dang chay tren cong " + moi.port());
        } catch (IOException e) {
            txtTrangThai.setText("Khong mo duoc cong: " + e.getMessage());
        }
    }

    private void dung() {
        if (server == null) {
            txtTrangThai.setText("FTP server chua chay");
            return;
        }
        server.dong();
        server = null;
        txtTrangThai.setText("Da dung FTP server");
    }

    private void thoat() {
        dung();
        dispose();
    }

    public int port() {
        return server == null ? -1 : server.port();
    }

    public boolean dangChay() {
        return server != null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmFtpServer().setVisible(true));
    }
}
