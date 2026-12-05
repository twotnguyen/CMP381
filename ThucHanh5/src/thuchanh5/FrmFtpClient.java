package thuchanh5;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 5.3.6: client dang nhap FTP, tai tap tin, hien noi dung va luu ra dia. */
public class FrmFtpClient extends JFrame {

    private final JTextField txtHost = new JTextField("localhost", 12);
    private final JTextField txtPort = new JTextField("10000", 6);
    private final JTextField txtUser = new JTextField(12);
    private final JTextField txtPass = new JTextField(12);
    private final JTextField txtDuongDan = new JTextField("hello.txt", 20);
    private final JTextField txtLuuTru = new JTextField("ftp-download.txt", 20);
    private final JTextArea txtNoiDung = new JTextArea(12, 46);
    private final JTextField txtTrangThai = new JTextField(40);
    private FtpClient client;

    public FrmFtpClient() {
        super("Bai 5.3.6 - FTP client mo phong");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnDangNhap = new JButton("Dang nhap");
        JButton btnTai = new JButton("Tai file");
        JButton btnThoat = new JButton("Thoat");
        btnDangNhap.addActionListener(e -> dangNhap());
        btnTai.addActionListener(e -> tai());
        btnThoat.addActionListener(e -> thoat());

        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong1.add(new JLabel("May chu:"));
        dong1.add(txtHost);
        dong1.add(new JLabel("Cong:"));
        dong1.add(txtPort);
        dong1.add(new JLabel("User:"));
        dong1.add(txtUser);
        dong1.add(new JLabel("Pass:"));
        dong1.add(txtPass);
        dong1.add(btnDangNhap);

        JPanel dong2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong2.add(new JLabel("Duong dan:"));
        dong2.add(txtDuongDan);
        dong2.add(new JLabel("Luu tai:"));
        dong2.add(txtLuuTru);
        dong2.add(btnTai);
        dong2.add(btnThoat);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(dong1);
        top.add(dong2);

        txtNoiDung.setEditable(false);
        txtNoiDung.setLineWrap(true);

        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(new JLabel("Trang thai:"));
        duoi.add(txtTrangThai);
        txtTrangThai.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(txtNoiDung), BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dongClient();
            }
        });
    }

    private void dangNhap() {
        dongClient();
        int port;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException e) {
            txtTrangThai.setText("Cong khong hop le");
            return;
        }
        if (port < 1 || port > 65535) {
            txtTrangThai.setText("Cong khong hop le");
            return;
        }
        FtpClient moi = null;
        try {
            moi = new FtpClient(txtHost.getText().trim(), port, 5000);
            String goc = moi.dangNhap(txtUser.getText().trim(), txtPass.getText());
            client = moi;
            txtTrangThai.setText("Dang nhap thanh cong: " + goc);
        } catch (FtpException e) {
            if (moi != null) {
                moi.dong();
            }
            txtTrangThai.setText("Loi: " + e.getMessage());
        } catch (IOException e) {
            if (moi != null) {
                moi.dong();
            }
            txtTrangThai.setText("Loi ket noi: " + e.getMessage());
        }
    }

    private void tai() {
        if (client == null) {
            txtTrangThai.setText("Chua dang nhap");
            return;
        }
        String duongDan = txtDuongDan.getText().trim();
        String noiLuu = txtLuuTru.getText().trim();
        if (noiLuu.isEmpty()) {
            txtTrangThai.setText("Chua nhap noi luu tap tin");
            return;
        }
        try {
            byte[] duLieu = client.tai(duongDan);
            Path dich = Paths.get(noiLuu);
            Path thuMuc = dich.toAbsolutePath().getParent();
            if (thuMuc != null) {
                Files.createDirectories(thuMuc);
            }
            Files.write(dich, duLieu);
            txtNoiDung.setText(new String(duLieu, StandardCharsets.UTF_8));
            txtTrangThai.setText("Da tai " + duLieu.length + " byte, luu tai "
                    + dich.toAbsolutePath());
        } catch (FtpException e) {
            txtTrangThai.setText("Loi: " + e.getMessage());
        } catch (IOException e) {
            txtTrangThai.setText("Loi: " + e.getMessage());
        }
    }

    private void dongClient() {
        if (client != null) {
            client.dong();
            client = null;
        }
    }

    private void thoat() {
        dongClient();
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmFtpClient().setVisible(true));
    }
}
