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

/** Bai 5.3.1: client gui chuoi len server TCP va hien ket qua chu in hoa. */
public class FrmUpperCase extends JFrame {

    private final JTextField txtHost = new JTextField("localhost", 14);
    private final JTextField txtPort = new JTextField("5001", 6);
    private final JTextField txtChuoi = new JTextField("xin chao", 30);
    private final JTextArea txtKetQua = new JTextArea(6, 40);
    private final JTextField txtTrangThai = new JTextField(36);

    public FrmUpperCase() {
        super("Bai 5.3.1 - TCP chu hoa");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnGui = new JButton("Gui chuoi");
        JButton btnThoat = new JButton("Thoat");
        btnGui.addActionListener(e -> guiChuoi());
        btnThoat.addActionListener(e -> dispose());

        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong1.add(new JLabel("May chu:"));
        dong1.add(txtHost);
        dong1.add(new JLabel("Cong:"));
        dong1.add(txtPort);

        JPanel dong2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong2.add(new JLabel("Chuoi:"));
        dong2.add(txtChuoi);
        dong2.add(btnGui);
        dong2.add(btnThoat);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(dong1);
        top.add(dong2);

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

    private void guiChuoi() {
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
        try {
            String ketQua = TcpUpperClient.gui(txtHost.getText().trim(), port,
                    txtChuoi.getText());
            txtKetQua.setText(ketQua == null ? "Server dong ket noi" : ketQua);
            txtTrangThai.setText("Da nhan ket qua tu server");
        } catch (IOException e) {
            txtKetQua.setText("");
            txtTrangThai.setText("Loi: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmUpperCase().setVisible(true));
    }
}
