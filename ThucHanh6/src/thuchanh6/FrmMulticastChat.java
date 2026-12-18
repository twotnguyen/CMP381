package thuchanh6;

import java.io.IOException;
import javax.swing.SwingUtilities;

/** Bai 6.2.4: chat nhom multicast, nut Ket noi/Ngat ket noi doi trang thai. */
public class FrmMulticastChat extends javax.swing.JInternalFrame {

    private MulticastChat chat;

    public FrmMulticastChat() {
        initComponents();
        btnKetNoi.addActionListener(e -> ketNoi());
        btnSend.addActionListener(e -> gui());
        btnThoat.addActionListener(e -> thoat());
    }

    @Override
    public void dispose() {
        dongChat();
        super.dispose();
    }

    private void ketNoi() {
        if (chat != null) {
            ngatKetNoi();
            return;
        }
        String nhom = txtGroup.getText().trim();
        if (!MulticastChat.laMulticast(nhom)) {
            txtTrangThai.setText("Địa chỉ không phải multicast");
            return;
        }
        // Tham gia nhom o luong canh de khong chan EDT khi join/bind.
        new Thread(() -> {
            try {
                int cong = Integer.parseInt(txtPort.getText().trim());
                MulticastChat moi = new MulticastChat(nhom, cong, txtNick.getText());
                moi.start(noiDung -> SwingUtilities.invokeLater(
                        () -> txtChat.append(noiDung + "\n")));
                chat = moi;
                SwingUtilities.invokeLater(() -> {
                    btnKetNoi.setText("Ngắt kết nối");
                    txtGroup.setEnabled(false);
                    txtPort.setEnabled(false);
                    txtNick.setEnabled(false);
                    txtChat.setEnabled(true);
                    txtNoiDung.setEnabled(true);
                    btnSend.setEnabled(true);
                    txtTrangThai.setText("Đã tham gia nhóm " + nhom + ":" + cong);
                });
            } catch (NumberFormatException e) {
                SwingUtilities.invokeLater(() ->
                        txtTrangThai.setText("Lỗi: cổng không hợp lệ"));
            } catch (IllegalArgumentException e) {
                SwingUtilities.invokeLater(() -> txtTrangThai.setText(e.getMessage()));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() ->
                        txtTrangThai.setText("Lỗi: " + e.getMessage()));
            }
        }, "FrmMulticastChat-ketNoi").start();
    }

    private void ngatKetNoi() {
        dongChat();
        btnKetNoi.setText("Kết nối");
        txtGroup.setEnabled(true);
        txtPort.setEnabled(true);
        txtNick.setEnabled(true);
        txtChat.setEnabled(false);
        txtNoiDung.setEnabled(false);
        btnSend.setEnabled(false);
        txtTrangThai.setText("Đã ngắt kết nối");
    }

    private void gui() {
        if (chat == null) {
            txtTrangThai.setText("Chưa kết nối");
            return;
        }
        try {
            chat.gui(txtNoiDung.getText());
            txtNoiDung.setText("");
            txtTrangThai.setText("Đã gửi");
        } catch (IOException e) {
            txtTrangThai.setText("Lỗi: " + e.getMessage());
        }
    }

    private void dongChat() {
        if (chat != null) {
            chat.ngatKetNoi();
            chat = null;
        }
    }

    private void thoat() {
        dongChat();
        dispose();
    }

    public boolean dangKetNoi() {
        return chat != null && chat.dangChay();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKetNoi;
    private javax.swing.JButton btnSend;
    private javax.swing.JButton btnThoat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDiaChiNhom;
    private javax.swing.JLabel lblNick;
    private javax.swing.JLabel lblNoiDung;
    private javax.swing.JLabel lblPort;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextArea txtChat;
    private javax.swing.JTextField txtGroup;
    private javax.swing.JTextField txtNick;
    private javax.swing.JTextField txtNoiDung;
    private javax.swing.JTextField txtPort;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblDiaChiNhom = new javax.swing.JLabel();
        txtGroup = new javax.swing.JTextField();
        lblPort = new javax.swing.JLabel();
        txtPort = new javax.swing.JTextField();
        lblNick = new javax.swing.JLabel();
        txtNick = new javax.swing.JTextField();
        btnKetNoi = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtChat = new javax.swing.JTextArea();
        lblNoiDung = new javax.swing.JLabel();
        txtNoiDung = new javax.swing.JTextField();
        btnSend = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 6.2.4 - Chat multicast");

        lblDiaChiNhom.setText("Địa chỉ nhóm multicast:");

        txtGroup.setColumns(15);
        txtGroup.setText("239.0.0.36");

        lblPort.setText("Port:");

        txtPort.setColumns(6);
        txtPort.setText("1234");

        lblNick.setText("Nick:");

        txtNick.setColumns(10);
        txtNick.setText("An");

        btnKetNoi.setText("Kết nối");

        txtChat.setColumns(40);
        txtChat.setRows(10);
        txtChat.setEditable(false);
        txtChat.setEnabled(false);
        txtChat.setLineWrap(true);
        jScrollPane1.setViewportView(txtChat);

        lblNoiDung.setText("Nội dung:");

        txtNoiDung.setColumns(25);
        txtNoiDung.setEnabled(false);

        btnSend.setText("Send");
        btnSend.setEnabled(false);

        btnThoat.setText("Thoát");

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
                        .addComponent(lblDiaChiNhom)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtGroup, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPort)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblNick)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNick, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnKetNoi))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 540, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNoiDung)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNoiDung, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSend)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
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
                    .addComponent(lblDiaChiNhom)
                    .addComponent(txtGroup, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPort)
                    .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNick)
                    .addComponent(txtNick, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnKetNoi))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNoiDung)
                    .addComponent(txtNoiDung, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSend)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTrangThai)
                    .addComponent(txtTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
