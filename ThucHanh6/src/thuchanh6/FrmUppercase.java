package thuchanh6;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 6.2.1: client UDP gui chuoi, server tra ve chu hoa. */
public class FrmUppercase extends JFrame {

    private final JTextField txtHost = new JTextField("127.0.0.1", 15);
    private final JTextField txtPort = new JTextField("1234", 6);
    private final JTextField txtChuoi = new JTextField(25);
    private final JTextField txtKetQua = new JTextField(30);
    private final JButton btnTruyen = new JButton("Truyen chuoi");
    private final JButton btnThoat = new JButton("Thoat");

    public FrmUppercase() {
        super("Bai 6.2.1 - UDP chu hoa");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel giua = new JPanel(new GridLayout(0, 2, 6, 6));
        giua.add(new JLabel("Dia chi server:"));
        giua.add(txtHost);
        giua.add(new JLabel("Port:"));
        giua.add(txtPort);
        giua.add(new JLabel("Chuoi gui:"));
        giua.add(txtChuoi);
        giua.add(new JLabel("Ket qua:"));
        giua.add(txtKetQua);
        txtKetQua.setEditable(false);

        btnTruyen.addActionListener(e -> truyen());
        btnThoat.addActionListener(e -> dispose());
        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(btnTruyen);
        duoi.add(btnThoat);

        setLayout(new BorderLayout(8, 8));
        add(giua, BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void truyen() {
        try {
            int cong = Integer.parseInt(txtPort.getText().trim());
            String ketQua = UdpClient.gui(txtHost.getText().trim(), cong,
                    txtChuoi.getText(), 3000);
            txtKetQua.setText(ketQua);
        } catch (NumberFormatException e) {
            txtKetQua.setText("Loi: port khong hop le");
        } catch (IOException e) {
            txtKetQua.setText("Loi: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmUppercase().setVisible(true));
    }
}
