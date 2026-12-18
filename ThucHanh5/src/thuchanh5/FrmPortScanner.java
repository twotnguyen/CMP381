package thuchanh5;

import java.io.IOException;
import java.net.UnknownHostException;
import java.util.List;
import javax.swing.SwingUtilities;

/** Bai 5.3.4: nhap host va khoang cong, hien cac cong dang mo. */
public class FrmPortScanner extends javax.swing.JInternalFrame {

    public FrmPortScanner() {
        initComponents();
        btnQuet.addActionListener(e -> quet());
        btnThoat.addActionListener(e -> dispose());
    }

    private void quet() {
        int tu;
        int den;
        try {
            tu = Integer.parseInt(txtTuPort.getText().trim());
            den = Integer.parseInt(txtDenPort.getText().trim());
        } catch (NumberFormatException e) {
            txtKetQua.setText("Khoảng cổng không hợp lệ");
            txtTrangThai.setText("Nhập số nguyên cho khoảng cổng");
            return;
        }
        String host = txtHost.getText().trim();
        // Quet cong chay o luong canh, khong chan EDT.
        new Thread(() -> {
            try {
                List<Integer> congMo = PortScanner.quet(host, tu, den);
                StringBuilder noiDung = new StringBuilder();
                for (Integer cong : congMo) {
                    noiDung.append(cong).append('\n');
                }
                String ketQua = congMo.isEmpty() ? "Không tìm thấy cổng mở" : noiDung.toString();
                String trangThai = "Tìm thấy " + congMo.size() + " cổng mở";
                SwingUtilities.invokeLater(() -> {
                    txtKetQua.setText(ketQua);
                    txtTrangThai.setText(trangThai);
                });
            } catch (IllegalArgumentException e) {
                SwingUtilities.invokeLater(() -> {
                    txtKetQua.setText("Khoảng cổng không hợp lệ");
                    txtTrangThai.setText(e.getMessage());
                });
            } catch (UnknownHostException e) {
                SwingUtilities.invokeLater(() -> {
                    txtKetQua.setText("Không tìm thấy máy: " + host);
                    txtTrangThai.setText("Kiểm tra lại tên miền hoặc địa chỉ IP");
                });
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> {
                    txtKetQua.setText("Lỗi quét cổng: " + e.getMessage());
                    txtTrangThai.setText("Lỗi kết nối");
                });
            }
        }, "FrmPortScanner-quet").start();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnQuet;
    private javax.swing.JButton btnThoat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblDenPort;
    private javax.swing.JLabel lblMayChu;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JLabel lblTuPort;
    private javax.swing.JTextField txtDenPort;
    private javax.swing.JTextField txtHost;
    private javax.swing.JTextArea txtKetQua;
    private javax.swing.JTextField txtTrangThai;
    private javax.swing.JTextField txtTuPort;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblMayChu = new javax.swing.JLabel();
        txtHost = new javax.swing.JTextField();
        lblTuPort = new javax.swing.JLabel();
        txtTuPort = new javax.swing.JTextField();
        lblDenPort = new javax.swing.JLabel();
        txtDenPort = new javax.swing.JTextField();
        btnQuet = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtKetQua = new javax.swing.JTextArea();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 5.3.4 - Quét cổng");

        lblMayChu.setText("Máy chủ:");

        txtHost.setColumns(16);
        txtHost.setText("localhost");

        lblTuPort.setText("Từ cổng:");

        txtTuPort.setColumns(6);
        txtTuPort.setText("1024");

        lblDenPort.setText("Đến cổng:");

        txtDenPort.setColumns(6);
        txtDenPort.setText("1100");

        btnQuet.setText("Quét");

        btnThoat.setText("Thoát");

        txtKetQua.setColumns(40);
        txtKetQua.setRows(12);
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
                        .addComponent(lblTuPort)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTuPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblDenPort)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtDenPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnQuet)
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
                    .addComponent(lblTuPort)
                    .addComponent(txtTuPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblDenPort)
                    .addComponent(txtDenPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnQuet)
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
