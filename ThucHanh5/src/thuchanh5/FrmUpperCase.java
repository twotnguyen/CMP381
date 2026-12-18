package thuchanh5;

import java.io.IOException;
import javax.swing.SwingUtilities;

/** Bai 5.3.1: client gui chuoi len server TCP va hien ket qua chu in hoa. */
public class FrmUpperCase extends javax.swing.JInternalFrame {

    public FrmUpperCase() {
        initComponents();
        btnGui.addActionListener(e -> guiChuoi());
        btnThoat.addActionListener(e -> dispose());
    }

    private void guiChuoi() {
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
        String chuoi = txtChuoi.getText();
        // Goi mang chay o luong canh, khong chan EDT.
        new Thread(() -> {
            try {
                String ketQua = TcpUpperClient.gui(host, port, chuoi);
                SwingUtilities.invokeLater(() -> {
                    txtKetQua.setText(ketQua == null ? "Server đóng kết nối" : ketQua);
                    txtTrangThai.setText("Đã nhận kết quả từ server");
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    txtKetQua.setText("");
                    txtTrangThai.setText("Lỗi: " + e.getMessage());
                });
            }
        }, "FrmUpperCase-gui").start();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGui;
    private javax.swing.JButton btnThoat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblChuoi;
    private javax.swing.JLabel lblCong;
    private javax.swing.JLabel lblMayChu;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextField txtChuoi;
    private javax.swing.JTextField txtHost;
    private javax.swing.JTextArea txtKetQua;
    private javax.swing.JTextField txtPort;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblMayChu = new javax.swing.JLabel();
        txtHost = new javax.swing.JTextField();
        lblCong = new javax.swing.JLabel();
        txtPort = new javax.swing.JTextField();
        lblChuoi = new javax.swing.JLabel();
        txtChuoi = new javax.swing.JTextField();
        btnGui = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtKetQua = new javax.swing.JTextArea();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 5.3.1 - TCP chữ hoa");

        lblMayChu.setText("Máy chủ:");

        txtHost.setColumns(14);
        txtHost.setText("localhost");

        lblCong.setText("Cổng:");

        txtPort.setColumns(6);
        txtPort.setText("5001");

        lblChuoi.setText("Chuỗi:");

        txtChuoi.setColumns(30);
        txtChuoi.setText("xin chao");

        btnGui.setText("Gửi chuỗi");

        btnThoat.setText("Thoát");

        txtKetQua.setColumns(40);
        txtKetQua.setRows(6);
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
                        .addComponent(lblMayChu)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtHost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblCong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblChuoi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtChuoi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGui)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 480, Short.MAX_VALUE)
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
                    .addComponent(lblMayChu)
                    .addComponent(txtHost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCong)
                    .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblChuoi)
                    .addComponent(txtChuoi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGui)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTrangThai)
                    .addComponent(txtTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
