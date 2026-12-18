package thuchanh5;

import java.io.IOException;
import javax.swing.SwingUtilities;

/** Bai 5.3.2: client gui hai so nguyen va phep toan, hien ket qua tu server. */
public class FrmCalculator extends javax.swing.JInternalFrame {

    public FrmCalculator() {
        initComponents();
        btnTinh.addActionListener(e -> tinh());
        btnThoat.addActionListener(e -> dispose());
    }

    private void tinh() {
        int port;
        int a;
        int b;
        try {
            port = Integer.parseInt(txtPort.getText().trim());
            a = Integer.parseInt(txtSoA.getText().trim());
            b = Integer.parseInt(txtSoB.getText().trim());
        } catch (NumberFormatException e) {
            txtKetQua.setText("Số nguyên không hợp lệ");
            txtTrangThai.setText("Kiểm tra lại cổng và hai số nguyên");
            return;
        }
        if (port < 1 || port > 65535) {
            txtKetQua.setText("Cổng không hợp lệ");
            txtTrangThai.setText("Kiểm tra lại cổng và hai số nguyên");
            return;
        }
        String host = txtHost.getText().trim();
        String phepToan = (String) cboPhepToan.getSelectedItem();
        // Goi mang chay o luong canh, khong chan EDT.
        new Thread(() -> {
            try {
                String ketQua = TcpCalculatorClient.tinh(host, port, a, b, phepToan);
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
        }, "FrmCalculator-tinh").start();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnThoat;
    private javax.swing.JButton btnTinh;
    private javax.swing.JComboBox<String> cboPhepToan;
    private javax.swing.JLabel lblCong;
    private javax.swing.JLabel lblKetQua;
    private javax.swing.JLabel lblMayChu;
    private javax.swing.JLabel lblPhepToan;
    private javax.swing.JLabel lblSoA;
    private javax.swing.JLabel lblSoB;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextField txtHost;
    private javax.swing.JTextField txtKetQua;
    private javax.swing.JTextField txtPort;
    private javax.swing.JTextField txtSoA;
    private javax.swing.JTextField txtSoB;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblMayChu = new javax.swing.JLabel();
        txtHost = new javax.swing.JTextField();
        lblCong = new javax.swing.JLabel();
        txtPort = new javax.swing.JTextField();
        lblSoA = new javax.swing.JLabel();
        txtSoA = new javax.swing.JTextField();
        lblSoB = new javax.swing.JLabel();
        txtSoB = new javax.swing.JTextField();
        lblPhepToan = new javax.swing.JLabel();
        cboPhepToan = new javax.swing.JComboBox<>();
        btnTinh = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        lblKetQua = new javax.swing.JLabel();
        txtKetQua = new javax.swing.JTextField();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 5.3.2 - Máy tính TCP");

        lblMayChu.setText("Máy chủ:");

        txtHost.setColumns(14);
        txtHost.setText("localhost");

        lblCong.setText("Cổng:");

        txtPort.setColumns(6);
        txtPort.setText("5002");

        lblSoA.setText("Số a:");

        txtSoA.setColumns(8);
        txtSoA.setText("7");

        lblSoB.setText("Số b:");

        txtSoB.setColumns(8);
        txtSoB.setText("5");

        lblPhepToan.setText("Phép toán:");

        cboPhepToan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "+", "-", "*", "/" }));

        btnTinh.setText("Tính");

        btnThoat.setText("Thoát");

        lblKetQua.setText("Kết quả:");

        txtKetQua.setEditable(false);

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
                        .addComponent(lblSoA)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSoA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSoB)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSoB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPhepToan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboPhepToan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTinh)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblKetQua)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtKetQua, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE))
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
                    .addComponent(lblSoA)
                    .addComponent(txtSoA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSoB)
                    .addComponent(txtSoB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPhepToan)
                    .addComponent(cboPhepToan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTinh)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKetQua)
                    .addComponent(txtKetQua, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTrangThai)
                    .addComponent(txtTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
