package thuchanh5;

import java.io.IOException;
import javax.swing.SwingUtilities;

/** Bai 5.3.5: doc thong tin socket cuc bo va socket ket noi toi host/port. */
public class FrmSocketInfo extends javax.swing.JInternalFrame {

    public FrmSocketInfo() {
        initComponents();
        btnCucBo.addActionListener(e -> thongTinCucBo());
        btnKetNoi.addActionListener(e -> thongTinKetNoi());
        btnThoat.addActionListener(e -> dispose());
    }

    private void thongTinCucBo() {
        txtKetQua.setText(SocketInfo.thongTinCucBo());
        txtTrangThai.setText("Đã đọc thông tin socket cục bộ");
    }

    private void thongTinKetNoi() {
        int port;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException e) {
            txtKetQua.setText("Cổng không hợp lệ");
            txtTrangThai.setText("Nhập số nguyên cho cổng");
            return;
        }
        if (port < 1 || port > 65535) {
            txtKetQua.setText("Cổng không hợp lệ");
            txtTrangThai.setText("Cổng phải trong khoảng 1..65535");
            return;
        }
        String host = txtHost.getText().trim();
        // Ket noi mang chay o luong canh, khong chan EDT.
        new Thread(() -> {
            try {
                String ketQua = SocketInfo.thongTinKetNoi(host, port, 2000);
                SwingUtilities.invokeLater(() -> {
                    txtKetQua.setText(ketQua);
                    txtTrangThai.setText("Đã kết nối tới " + host + ":" + port);
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    txtKetQua.setText("");
                    txtTrangThai.setText("Không kết nối được: " + e.getMessage());
                });
            }
        }, "FrmSocketInfo-ketNoi").start();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCucBo;
    private javax.swing.JButton btnKetNoi;
    private javax.swing.JButton btnThoat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCong;
    private javax.swing.JLabel lblMayChu;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextArea txtKetQua;
    private javax.swing.JTextField txtHost;
    private javax.swing.JTextField txtPort;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnCucBo = new javax.swing.JButton();
        lblMayChu = new javax.swing.JLabel();
        txtHost = new javax.swing.JTextField();
        lblCong = new javax.swing.JLabel();
        txtPort = new javax.swing.JTextField();
        btnKetNoi = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtKetQua = new javax.swing.JTextArea();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 5.3.5 - Thông tin socket");

        btnCucBo.setText("Thông tin cục bộ");

        lblMayChu.setText("Máy chủ:");

        txtHost.setColumns(16);
        txtHost.setText("localhost");

        lblCong.setText("Cổng:");

        txtPort.setColumns(6);
        txtPort.setText("80");

        btnKetNoi.setText("Kết nối");

        btnThoat.setText("Thoát");

        txtKetQua.setColumns(44);
        txtKetQua.setRows(10);
        txtKetQua.setEditable(false);
        txtKetQua.setLineWrap(true);
        jScrollPane1.setViewportView(txtKetQua);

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
                        .addComponent(btnCucBo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblMayChu)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtHost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblCong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnKetNoi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 520, Short.MAX_VALUE)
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
                    .addComponent(btnCucBo)
                    .addComponent(lblMayChu)
                    .addComponent(txtHost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCong)
                    .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnKetNoi)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 180, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTrangThai)
                    .addComponent(txtTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
