package thuchanh6;

import java.io.IOException;
import javax.swing.SwingUtilities;

/** Bai 6.2.3: hai may chat voi nhau bang UDP, moi ben vua gui vua nhan. */
public class FrmChat extends javax.swing.JInternalFrame {

    private ChatPeer peer;

    public FrmChat() {
        initComponents();
        btnKetNoi.addActionListener(e -> ketNoi());
        btnSend.addActionListener(e -> gui());
        btnThoat.addActionListener(e -> thoat());
    }

    @Override
    public void dispose() {
        dongPeer();
        super.dispose();
    }

    private void ketNoi() {
        if (peer != null) {
            ngatKetNoi();
            return;
        }
        int cong;
        try {
            cong = Integer.parseInt(txtLocalPort.getText().trim());
        } catch (NumberFormatException e) {
            txtTrangThai.setText("Lỗi: cổng không hợp lệ");
            return;
        }
        if (cong < 0 || cong > 65535) {
            txtTrangThai.setText("Lỗi: cổng không hợp lệ");
            return;
        }
        try {
            ChatPeer moi = new ChatPeer(cong);
            moi.start(noiDung -> SwingUtilities.invokeLater(
                    () -> txtChat.append("Nhận: " + noiDung + "\n")));
            peer = moi;
            btnKetNoi.setText("Ngắt kết nối");
            txtLocalPort.setEnabled(false);
            txtTrangThai.setText("Đã kết nối, nghe cổng " + peer.cong());
        } catch (IOException e) {
            txtTrangThai.setText("Lỗi: " + e.getMessage());
        }
    }

    private void ngatKetNoi() {
        dongPeer();
        btnKetNoi.setText("Kết nối");
        txtLocalPort.setEnabled(true);
        txtTrangThai.setText("Đã ngắt kết nối");
    }

    private void gui() {
        if (peer == null) {
            txtTrangThai.setText("Chưa kết nối");
            return;
        }
        int cong;
        try {
            cong = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException e) {
            txtTrangThai.setText("Lỗi: cổng không hợp lệ");
            return;
        }
        String noiDung = txtNoiDung.getText();
        try {
            peer.gui(noiDung, txtHost.getText().trim(), cong);
            txtChat.append("Gửi: " + noiDung + "\n");
            txtNoiDung.setText("");
            txtTrangThai.setText("Đã gửi");
        } catch (IOException e) {
            txtTrangThai.setText("Lỗi: " + e.getMessage());
        }
    }

    private void dongPeer() {
        if (peer != null) {
            peer.close();
            peer = null;
        }
    }

    private void thoat() {
        dongPeer();
        dispose();
    }

    public int congLocal() {
        return peer == null ? -1 : peer.cong();
    }

    public boolean dangKetNoi() {
        return peer != null && peer.dangChay();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnKetNoi;
    private javax.swing.JButton btnSend;
    private javax.swing.JButton btnThoat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDiaChiBan;
    private javax.swing.JLabel lblNoiDung;
    private javax.swing.JLabel lblPortBan;
    private javax.swing.JLabel lblPortNhan;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextArea txtChat;
    private javax.swing.JTextField txtHost;
    private javax.swing.JTextField txtLocalPort;
    private javax.swing.JTextField txtNoiDung;
    private javax.swing.JTextField txtPort;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblDiaChiBan = new javax.swing.JLabel();
        txtHost = new javax.swing.JTextField();
        lblPortBan = new javax.swing.JLabel();
        txtPort = new javax.swing.JTextField();
        lblPortNhan = new javax.swing.JLabel();
        txtLocalPort = new javax.swing.JTextField();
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
        setTitle("Bài 6.2.3 - Chat UDP");

        lblDiaChiBan.setText("Địa chỉ máy bạn:");

        txtHost.setColumns(15);
        txtHost.setText("127.0.0.1");

        lblPortBan.setText("Port máy bạn:");

        txtPort.setColumns(6);
        txtPort.setText("1234");

        lblPortNhan.setText("Port nhận của mình:");

        txtLocalPort.setColumns(6);
        txtLocalPort.setText("1235");

        btnKetNoi.setText("Kết nối");

        txtChat.setColumns(40);
        txtChat.setRows(10);
        txtChat.setEditable(false);
        txtChat.setLineWrap(true);
        jScrollPane1.setViewportView(txtChat);

        lblNoiDung.setText("Nội dung:");

        txtNoiDung.setColumns(25);

        btnSend.setText("Send");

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
                        .addComponent(lblDiaChiBan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtHost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPortBan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblPortNhan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtLocalPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnKetNoi))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 480, Short.MAX_VALUE)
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
                    .addComponent(lblDiaChiBan)
                    .addComponent(txtHost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPortBan)
                    .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPortNhan)
                    .addComponent(txtLocalPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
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
