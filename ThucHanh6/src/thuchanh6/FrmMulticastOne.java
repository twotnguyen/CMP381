package thuchanh6;

import java.io.IOException;
import javax.swing.SwingUtilities;

/** Bai 6.3.2: gia nhap nhom multicast, gui mot thong diep va nhan lai. */
public class FrmMulticastOne extends javax.swing.JInternalFrame {

    public FrmMulticastOne() {
        initComponents();
        btnGuiNhan.addActionListener(e -> guiVaNhan());
        btnThoat.addActionListener(e -> dispose());
    }

    private void guiVaNhan() {
        int cong;
        try {
            cong = Integer.parseInt(txtPort.getText().trim());
        } catch (NumberFormatException e) {
            txtKetQua.setText("Lỗi: cổng không hợp lệ");
            return;
        }
        String nhom = txtGroup.getText().trim();
        String noiDung = txtNoiDung.getText();
        // Gui/nhan multicast chay o luong canh (cho toi 3 giay), khong chan EDT.
        new Thread(() -> {
            try {
                String ketQua = MulticastMotTin.guiVaNhan(nhom, cong, noiDung, 3000);
                SwingUtilities.invokeLater(() -> txtKetQua.setText(ketQua));
            } catch (IllegalArgumentException e) {
                SwingUtilities.invokeLater(() ->
                        txtKetQua.setText("Lỗi: " + e.getMessage()));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() ->
                        txtKetQua.setText("Lỗi: " + e.getMessage()));
            }
        }, "FrmMulticastOne-guiVaNhan").start();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGuiNhan;
    private javax.swing.JButton btnThoat;
    private javax.swing.JLabel lblDiaChiNhom;
    private javax.swing.JLabel lblKetQua;
    private javax.swing.JLabel lblNoiDung;
    private javax.swing.JLabel lblPort;
    private javax.swing.JTextField txtGroup;
    private javax.swing.JTextField txtKetQua;
    private javax.swing.JTextField txtNoiDung;
    private javax.swing.JTextField txtPort;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblDiaChiNhom = new javax.swing.JLabel();
        txtGroup = new javax.swing.JTextField();
        lblPort = new javax.swing.JLabel();
        txtPort = new javax.swing.JTextField();
        lblNoiDung = new javax.swing.JLabel();
        txtNoiDung = new javax.swing.JTextField();
        lblKetQua = new javax.swing.JLabel();
        txtKetQua = new javax.swing.JTextField();
        btnGuiNhan = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 6.3.2 - Multicast một tin");

        lblDiaChiNhom.setText("Địa chỉ nhóm:");

        txtGroup.setColumns(15);
        txtGroup.setText("239.0.0.36");

        lblPort.setText("Port:");

        txtPort.setColumns(6);
        txtPort.setText("1237");

        lblNoiDung.setText("Nội dung:");

        txtNoiDung.setColumns(25);

        lblKetQua.setText("Kết quả:");

        txtKetQua.setColumns(30);
        txtKetQua.setEditable(false);

        btnGuiNhan.setText("Gửi và nhận");

        btnThoat.setText("Thoát");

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
                        .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNoiDung)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNoiDung, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblKetQua)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtKetQua, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnGuiNhan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat)))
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
                    .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNoiDung)
                    .addComponent(txtNoiDung, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKetQua)
                    .addComponent(txtKetQua, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuiNhan)
                    .addComponent(btnThoat))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
