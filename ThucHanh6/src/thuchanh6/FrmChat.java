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

/** Bai 6.2.3: hai may chat voi nhau bang UDP, moi ben vua gui vua nhan. */
public class FrmChat extends JFrame {

    private final JTextField txtHost = new JTextField("127.0.0.1", 15);
    private final JTextField txtPort = new JTextField("1234", 6);
    private final JTextField txtLocalPort = new JTextField("1235", 6);
    private final JButton btnKetNoi = new JButton("Ket noi");
    private final JTextArea txtChat = new JTextArea(10, 40);
    private final JTextField txtNoiDung = new JTextField(25);
    private final JButton btnSend = new JButton("Send");
    private final JButton btnDong = new JButton("Dong");
    private final JTextField txtTrangThai = new JTextField(30);

    private ChatPeer peer;

    public FrmChat() {
        super("Bai 6.2.3 - Chat UDP");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel nhap = new JPanel(new GridLayout(0, 2, 6, 6));
        nhap.add(new JLabel("Dia chi may ban:"));
        nhap.add(txtHost);
        nhap.add(new JLabel("Port may ban:"));
        nhap.add(txtPort);
        nhap.add(new JLabel("Port nhan cua minh:"));
        nhap.add(txtLocalPort);

        JPanel tren = new JPanel(new BorderLayout());
        tren.add(nhap, BorderLayout.CENTER);
        JPanel nutKetNoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nutKetNoi.add(btnKetNoi);
        tren.add(nutKetNoi, BorderLayout.SOUTH);

        txtChat.setEditable(false);
        JScrollPane cuon = new JScrollPane(txtChat);

        JPanel gui = new JPanel(new FlowLayout(FlowLayout.LEFT));
        gui.add(new JLabel("Noi dung:"));
        gui.add(txtNoiDung);
        gui.add(btnSend);
        gui.add(btnDong);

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
        if (peer != null) {
            ngatKetNoi();
            return;
        }
        try {
            int cong = Integer.parseInt(txtLocalPort.getText().trim());
            ChatPeer moi = new ChatPeer(cong);
            moi.start(noiDung -> SwingUtilities.invokeLater(
                    () -> txtChat.append("Nhan: " + noiDung + "\n")));
            peer = moi;
            btnKetNoi.setText("Ngat ket noi");
            txtLocalPort.setEnabled(false);
            txtTrangThai.setText("Da ket noi, nghe cong " + peer.cong());
        } catch (NumberFormatException e) {
            txtTrangThai.setText("Loi: port khong hop le");
        } catch (IOException e) {
            txtTrangThai.setText("Loi: " + e.getMessage());
        }
    }

    private void ngatKetNoi() {
        if (peer != null) {
            peer.close();
            peer = null;
        }
        btnKetNoi.setText("Ket noi");
        txtLocalPort.setEnabled(true);
        txtTrangThai.setText("Da ngat ket noi");
    }

    private void gui() {
        if (peer == null) {
            txtTrangThai.setText("Chua ket noi");
            return;
        }
        try {
            String noiDung = txtNoiDung.getText();
            peer.gui(noiDung, txtHost.getText().trim(),
                    Integer.parseInt(txtPort.getText().trim()));
            txtChat.append("Gui: " + noiDung + "\n");
            txtNoiDung.setText("");
            txtTrangThai.setText("Da gui");
        } catch (NumberFormatException e) {
            txtTrangThai.setText("Loi: port khong hop le");
        } catch (IOException e) {
            txtTrangThai.setText("Loi: " + e.getMessage());
        }
    }

    @Override
    public void dispose() {
        if (peer != null) {
            peer.close();
            peer = null;
        }
        super.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmChat().setVisible(true));
    }
}
