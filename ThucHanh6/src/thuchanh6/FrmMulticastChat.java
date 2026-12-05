package thuchanh6;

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

/** Bai 6.2.4: chat nhom multicast, nut Ket noi/Ngat ket noi doi trang thai. */
public class FrmMulticastChat extends JFrame {

    private final JTextField txtGroup = new JTextField(MulticastChat.NHOM_MAC_DINH, 15);
    private final JTextField txtPort = new JTextField("1234", 6);
    private final JTextField txtNick = new JTextField("An", 10);
    private final JButton btnKetNoi = new JButton("Ket noi");
    private final JTextArea txtChat = new JTextArea(10, 40);
    private final JTextField txtNoiDung = new JTextField(25);
    private final JButton btnSend = new JButton("Send");
    private final JButton btnDong = new JButton("Dong");
    private final JTextField txtTrangThai = new JTextField(32);

    private MulticastChat chat;

    public FrmMulticastChat() {
        super("Bai 6.2.4 - Chat multicast");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel nhap = new JPanel(new GridLayout(0, 2, 6, 6));
        nhap.add(new JLabel("Dia chi nhom multicast:"));
        nhap.add(txtGroup);
        nhap.add(new JLabel("Port:"));
        nhap.add(txtPort);
        nhap.add(new JLabel("Nick:"));
        nhap.add(txtNick);

        JPanel tren = new JPanel(new BorderLayout());
        tren.add(nhap, BorderLayout.CENTER);
        JPanel nutKetNoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nutKetNoi.add(btnKetNoi);
        tren.add(nutKetNoi, BorderLayout.SOUTH);

        txtChat.setEditable(false);
        txtChat.setEnabled(false);
        JScrollPane cuon = new JScrollPane(txtChat);

        JPanel gui = new JPanel(new FlowLayout(FlowLayout.LEFT));
        gui.add(new JLabel("Noi dung:"));
        gui.add(txtNoiDung);
        gui.add(btnSend);
        gui.add(btnDong);
        txtNoiDung.setEnabled(false);
        btnSend.setEnabled(false);

        JPanel duoi = new JPanel(new BorderLayout());
        duoi.add(gui, BorderLayout.NORTH);
        duoi.add(txtTrangThai, BorderLayout.SOUTH);
        txtTrangThai.setEditable(false);

        btnKetNoi.addActionListener(e -> ketNoi());
        btnSend.addActionListener(e -> gui());
        btnDong.addActionListener(e -> dispose());

        setLayout(new BorderLayout(8, 8));
        add(tren, BorderLayout.NORTH);
        add(cuon, BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void ketNoi() {
        if (chat != null) {
            ngatKetNoi();
            return;
        }
        String nhom = txtGroup.getText().trim();
        if (!MulticastChat.laMulticast(nhom)) {
            txtTrangThai.setText("Dia chi khong phai multicast");
            return;
        }
        try {
            int cong = Integer.parseInt(txtPort.getText().trim());
            MulticastChat moi = new MulticastChat(nhom, cong, txtNick.getText());
            moi.start(noiDung -> SwingUtilities.invokeLater(
                    () -> txtChat.append(noiDung + "\n")));
            chat = moi;
            btnKetNoi.setText("Ngat ket noi");
            txtGroup.setEnabled(false);
            txtPort.setEnabled(false);
            txtNick.setEnabled(false);
            txtChat.setEnabled(true);
            txtNoiDung.setEnabled(true);
            btnSend.setEnabled(true);
            txtTrangThai.setText("Da tham gia nhom " + nhom + ":" + cong);
        } catch (NumberFormatException e) {
            txtTrangThai.setText("Loi: port khong hop le");
        } catch (IllegalArgumentException e) {
            txtTrangThai.setText(e.getMessage());
        } catch (IOException e) {
            txtTrangThai.setText("Loi: " + e.getMessage());
        }
    }

    private void ngatKetNoi() {
        if (chat != null) {
            chat.ngatKetNoi();
            chat = null;
        }
        btnKetNoi.setText("Ket noi");
        txtGroup.setEnabled(true);
        txtPort.setEnabled(true);
        txtNick.setEnabled(true);
        txtChat.setEnabled(false);
        txtNoiDung.setEnabled(false);
        btnSend.setEnabled(false);
        txtTrangThai.setText("Da ngat ket noi");
    }

    private void gui() {
        if (chat == null) {
            txtTrangThai.setText("Chua ket noi");
            return;
        }
        try {
            chat.gui(txtNoiDung.getText());
            txtNoiDung.setText("");
            txtTrangThai.setText("Da gui");
        } catch (IOException e) {
            txtTrangThai.setText("Loi: " + e.getMessage());
        }
    }

    @Override
    public void dispose() {
        if (chat != null) {
            chat.ngatKetNoi();
            chat = null;
        }
        super.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmMulticastChat().setVisible(true));
    }
}
