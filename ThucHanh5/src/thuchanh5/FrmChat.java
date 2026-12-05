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
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 5.3.3: hai peer chat voi nhau, nhan tin tren luong rieng. */
public class FrmChat extends JFrame {

    private final JTextField txtNick = new JTextField("User", 10);
    private final JTextField txtHost = new JTextField("localhost", 12);
    private final JTextField txtPort = new JTextField("5003", 6);
    private final JTextField txtTinNhan = new JTextField(32);
    private final JTextArea txtChat = new JTextArea(12, 50);
    private final JTextField txtTrangThai = new JTextField(36);
    private ChatPeer peer;

    public FrmChat() {
        super("Bai 5.3.3 - Chat TCP");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnLangNghe = new JButton("Lang nghe");
        JButton btnKetNoi = new JButton("Ket noi");
        JButton btnGui = new JButton("Gui");
        JButton btnThoat = new JButton("Thoat");
        btnLangNghe.addActionListener(e -> langNghe());
        btnKetNoi.addActionListener(e -> ketNoi());
        btnGui.addActionListener(e -> guiTin());
        btnThoat.addActionListener(e -> thoat());

        JPanel dong1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong1.add(new JLabel("Nick:"));
        dong1.add(txtNick);
        dong1.add(new JLabel("May:"));
        dong1.add(txtHost);
        dong1.add(new JLabel("Cong:"));
        dong1.add(txtPort);
        dong1.add(btnLangNghe);
        dong1.add(btnKetNoi);

        JPanel dong2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dong2.add(new JLabel("Tin nhan:"));
        dong2.add(txtTinNhan);
        dong2.add(btnGui);
        dong2.add(btnThoat);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(dong1);
        top.add(dong2);

        txtChat.setEditable(false);
        txtChat.setLineWrap(true);

        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(new JLabel("Trang thai:"));
        duoi.add(txtTrangThai);
        txtTrangThai.setEditable(false);

        setLayout(new BorderLayout(6, 6));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(txtChat), BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dongPeer();
            }
        });
    }

    private void langNghe() {
        if (peer != null) {
            txtTrangThai.setText(peer.daKetNoi() ? "Da co phien chat" : "Dang lang nghe");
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
        ChatPeer moi = new ChatPeer(nick(), this::nhanTin);
        try {
            moi.langNghe(port);
            peer = moi;
            txtTrangThai.setText("Dang lang nghe cong " + moi.port());
        } catch (IOException e) {
            moi.dong();
            txtTrangThai.setText("Loi lang nghe: " + e.getMessage());
        }
    }

    private void ketNoi() {
        if (peer != null) {
            txtTrangThai.setText(peer.daKetNoi()
                    ? "Da co phien chat" : "Dang lang nghe, hay cho peer khac ket noi");
            return;
        }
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
        ChatPeer moi = new ChatPeer(nick(), this::nhanTin);
        try {
            moi.ketNoi(txtHost.getText().trim(), port);
            peer = moi;
            txtTrangThai.setText("Da ket noi toi " + txtHost.getText().trim() + ":" + port);
        } catch (IOException e) {
            moi.dong();
            txtTrangThai.setText("Loi ket noi: " + e.getMessage());
        }
    }

    private void guiTin() {
        if (peer == null || !peer.daKetNoi()) {
            txtTrangThai.setText("Chua ket noi");
            return;
        }
        String tin = txtTinNhan.getText().trim();
        if (tin.isEmpty()) {
            return;
        }
        try {
            peer.gui(tin);
            hienThi(nick() + ": " + tin);
            txtTinNhan.setText("");
            txtTrangThai.setText("Da gui tin nhan");
        } catch (IllegalStateException e) {
            txtTrangThai.setText("Chua ket noi");
        }
    }

    private String nick() {
        String ten = txtNick.getText().trim();
        return ten.isEmpty() ? "User" : ten;
    }

    private void nhanTin(String tin) {
        SwingUtilities.invokeLater(() -> hienThi(tin));
    }

    private void hienThi(String tin) {
        txtChat.append(tin + System.lineSeparator());
    }

    public int portLangNghe() {
        return peer == null ? -1 : peer.port();
    }

    public boolean daKetNoi() {
        return peer != null && peer.daKetNoi();
    }

    private void dongPeer() {
        if (peer != null) {
            peer.dong();
            peer = null;
        }
    }

    private void thoat() {
        dongPeer();
        dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmChat().setVisible(true));
    }
}
