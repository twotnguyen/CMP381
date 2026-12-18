package thuchanh5;

import java.io.IOException;
import javax.swing.SwingUtilities;

/** Bai 5.3.3: hai peer chat voi nhau, nhan tin tren luong rieng. */
public class FrmChat extends javax.swing.JInternalFrame {

    private ChatPeer peer;

    public FrmChat() {
        initComponents();
        btnLangNghe.addActionListener(e -> langNghe());
        btnKetNoi.addActionListener(e -> ketNoi());
        btnGui.addActionListener(e -> guiTin());
        btnThoat.addActionListener(e -> thoat());
    }

    @Override
    public void dispose() {
        dongPeer();
        super.dispose();
    }

    private void langNghe() {
        if (peer != null) {
            txtTrangThai.setText(peer.daKetNoi() ? "Đã có phiên chat" : "Đang lắng nghe");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException e) {
            txtTrangThai.setText("Cổng không hợp lệ");
            return;
        }
        if (port < 0 || port > 65535) {
            txtTrangThai.setText("Cổng không hợp lệ");
            return;
        }
        ChatPeer moi = new ChatPeer(nick(), this::nhanTin);
        try {
            moi.langNghe(port);
            peer = moi;
            txtTrangThai.setText("Đang lắng nghe cổng " + moi.port());
        } catch (IOException e) {
            moi.dong();
            txtTrangThai.setText("Lỗi lắng nghe: " + e.getMessage());
        }
    }

    private void ketNoi() {
        if (peer != null) {
            txtTrangThai.setText(peer.daKetNoi()
                    ? "Đã có phiên chat" : "Đang lắng nghe, hãy chờ peer khác kết nối");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException e) {
            txtTrangThai.setText("Cổng không hợp lệ");
            return;
        }
        if (port < 1 || port > 65535) {
            txtTrangThai.setText("Cổng không hợp lệ");
            return;
        }
        String host = txtHost.getText().trim();
        ChatPeer moi = new ChatPeer(nick(), this::nhanTin);
        // Ket noi mang chay o luong canh, khong chan EDT.
        new Thread(() -> {
            try {
                moi.ketNoi(host, port);
                peer = moi;
                SwingUtilities.invokeLater(() ->
                        txtTrangThai.setText("Đã kết nối tới " + host + ":" + port));
            } catch (IOException e) {
                moi.dong();
                SwingUtilities.invokeLater(() ->
                        txtTrangThai.setText("Lỗi kết nối: " + e.getMessage()));
            }
        }, "FrmChat-ketNoi").start();
    }

    private void guiTin() {
        if (peer == null || !peer.daKetNoi()) {
            txtTrangThai.setText("Chưa kết nối");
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
            txtTrangThai.setText("Đã gửi tin nhắn");
        } catch (IllegalStateException e) {
            txtTrangThai.setText("Chưa kết nối");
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGui;
    private javax.swing.JButton btnKetNoi;
    private javax.swing.JButton btnLangNghe;
    private javax.swing.JButton btnThoat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCong;
    private javax.swing.JLabel lblMay;
    private javax.swing.JLabel lblNick;
    private javax.swing.JLabel lblTinNhan;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextArea txtChat;
    private javax.swing.JTextField txtHost;
    private javax.swing.JTextField txtNick;
    private javax.swing.JTextField txtPort;
    private javax.swing.JTextField txtTinNhan;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblNick = new javax.swing.JLabel();
        txtNick = new javax.swing.JTextField();
        lblMay = new javax.swing.JLabel();
        txtHost = new javax.swing.JTextField();
        lblCong = new javax.swing.JLabel();
        txtPort = new javax.swing.JTextField();
        btnLangNghe = new javax.swing.JButton();
        btnKetNoi = new javax.swing.JButton();
        lblTinNhan = new javax.swing.JLabel();
        txtTinNhan = new javax.swing.JTextField();
        btnGui = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtChat = new javax.swing.JTextArea();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 5.3.3 - Chat TCP");

        lblNick.setText("Nick:");

        txtNick.setColumns(10);
        txtNick.setText("User");

        lblMay.setText("Máy:");

        txtHost.setColumns(12);
        txtHost.setText("localhost");

        lblCong.setText("Cổng:");

        txtPort.setColumns(6);
        txtPort.setText("5003");

        btnLangNghe.setText("Lắng nghe");

        btnKetNoi.setText("Kết nối");

        lblTinNhan.setText("Tin nhắn:");

        txtTinNhan.setColumns(32);

        btnGui.setText("Gửi");

        btnThoat.setText("Thoát");

        txtChat.setColumns(50);
        txtChat.setRows(12);
        txtChat.setEditable(false);
        txtChat.setLineWrap(true);
        jScrollPane1.setViewportView(txtChat);

        lblTrangThai.setText("Trạng thái:");

        txtTrangThai.setEditable(false);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNick)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNick, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblMay)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtHost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblCong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLangNghe)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnKetNoi))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTinNhan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTinNhan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGui)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 560, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTrangThai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTrangThai, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNick)
                    .addComponent(txtNick, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMay)
                    .addComponent(txtHost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCong)
                    .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLangNghe)
                    .addComponent(btnKetNoi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTinNhan)
                    .addComponent(txtTinNhan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGui)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTrangThai)
                    .addComponent(txtTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
