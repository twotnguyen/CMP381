package thuchanh5;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 5.3.5: doc thong tin socket cuc bo va socket ket noi toi host/port. */
public class FrmSocketInfo extends JFrame {

    private final JTextField txtHost = new JTextField("localhost", 16);
    private final JTextField txtPort = new JTextField("80", 6);
    private final JTextArea txtKetQua = new JTextArea(10, 44);
    private final JTextField txtTrangThai = new JTextField(36);

    public FrmSocketInfo() {
        super("Bai 5.3.5 - Thong tin socket");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnCucBo = new JButton("Thong tin cuc bo");
        JButton btnKetNoi = new JButton("Ket noi");
        JButton btnThoat = new JButton("Thoat");
        btnCucBo.addActionListener(e -> thongTinCucBo());
        btnKetNoi.addActionListener(e -> thongTinKetNoi());
        btnThoat.addActionListener(e -> dispose());

        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong1.add(btnCucBo);
        dong1.add(new JLabel("May chu:"));
        dong1.add(txtHost);
        dong1.add(new JLabel("Cong:"));
        dong1.add(txtPort);
        dong1.add(btnKetNoi);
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

    private void thongTinCucBo() {
        txtKetQua.setText(SocketInfo.thongTinCucBo());
        txtTrangThai.setText("Da doc thong tin socket cuc bo");
    }

    private void thongTinKetNoi() {
        int port;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException e) {
            txtKetQua.setText("Cong khong hop le");
            txtTrangThai.setText("Nhap so nguyen cho cong");
            return;
        }
        if (port < 1 || port > 65535) {
            txtKetQua.setText("Cong khong hop le");
            txtTrangThai.setText("Cong phai trong khoang 1..65535");
            return;
        }
        String host = txtHost.getText().trim();
        try {
            txtKetQua.setText(SocketInfo.thongTinKetNoi(host, port, 2000));
            txtTrangThai.setText("Da ket noi toi " + host + ":" + port);
        } catch (IOException e) {
            txtKetQua.setText("");
            txtTrangThai.setText("Khong ket noi duoc: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmSocketInfo().setVisible(true));
    }
}
