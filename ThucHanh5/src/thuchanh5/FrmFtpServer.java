package thuchanh5;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Bai 5.3.6: form bat/tat FTP server (demo tu/tu hoac CSDL Bai 1). */
public class FrmFtpServer extends javax.swing.JInternalFrame {

    private FtpServer server;

    public FrmFtpServer() {
        initComponents();
        txtThuMucGoc.setText(Paths.get(System.getProperty("user.home"), "cmp381-ftp").toString());
        btnBatDau.addActionListener(e -> batDau());
        btnDung.addActionListener(e -> dung());
        btnThoat.addActionListener(e -> thoat());
    }

    @Override
    public void dispose() {
        dungThuc();
        super.dispose();
    }

    private void batDau() {
        if (server != null) {
            txtTrangThai.setText("FTP server đang chạy trên cổng " + server.port());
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
        FtpXacThuc xacThuc;
        if (chkDungDemo.isSelected()) {
            Path goc = Paths.get(txtThuMucGoc.getText().trim());
            try {
                Files.createDirectories(goc);
            } catch (IOException e) {
                txtTrangThai.setText("Thư mục gốc không hợp lệ: " + e.getMessage());
                return;
            }
            xacThuc = new FtpAuthDemo(goc.toString());
        } else {
            xacThuc = new FtpAuthDatabase();
        }
        try {
            FtpServer moi = new FtpServer(port, xacThuc);
            moi.batDau();
            server = moi;
            txtTrangThai.setText("FTP server đang chạy trên cổng " + moi.port());
        } catch (IOException e) {
            txtTrangThai.setText("Không mở được cổng: " + e.getMessage());
        }
    }

    private void dungThuc() {
        if (server != null) {
            server.dong();
            server = null;
        }
    }

    private void dung() {
        if (server == null) {
            txtTrangThai.setText("FTP server chưa chạy");
            return;
        }
        dungThuc();
        txtTrangThai.setText("Đã dừng FTP server");
    }

    private void thoat() {
        dungThuc();
        dispose();
    }

    public int port() {
        return server == null ? -1 : server.port();
    }

    public boolean dangChay() {
        return server != null;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatDau;
    private javax.swing.JButton btnDung;
    private javax.swing.JButton btnThoat;
    private javax.swing.JCheckBox chkDungDemo;
    private javax.swing.JLabel lblCong;
    private javax.swing.JLabel lblPhuongThuc;
    private javax.swing.JLabel lblThuMucGoc;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextField txtPort;
    private javax.swing.JTextField txtThuMucGoc;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblCong = new javax.swing.JLabel();
        txtPort = new javax.swing.JTextField();
        lblThuMucGoc = new javax.swing.JLabel();
        txtThuMucGoc = new javax.swing.JTextField();
        chkDungDemo = new javax.swing.JCheckBox();
        btnBatDau = new javax.swing.JButton();
        btnDung = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();
        lblPhuongThuc = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 5.3.6 - FTP server mô phỏng");

        lblCong.setText("Cổng:");

        txtPort.setColumns(8);
        txtPort.setText("10000");

        lblThuMucGoc.setText("Thư mục gốc:");

        txtThuMucGoc.setColumns(24);

        chkDungDemo.setSelected(true);
        chkDungDemo.setText("Tài khoản demo tu/tu");

        btnBatDau.setText("Bắt đầu");

        btnDung.setText("Dừng");

        btnThoat.setText("Thoát");

        lblTrangThai.setText("Trạng thái:");

        txtTrangThai.setEditable(false);

        lblPhuongThuc.setText("Xác thực: demo tu/tu hoặc bảng taikhoan trong CSDL Bài 1 (bỏ chọn ô demo)");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblCong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblThuMucGoc)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtThuMucGoc, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(chkDungDemo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnBatDau)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDung)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTrangThai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTrangThai, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE))
                    .addComponent(lblPhuongThuc))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCong)
                    .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblThuMucGoc)
                    .addComponent(txtThuMucGoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(chkDungDemo)
                    .addComponent(btnBatDau)
                    .addComponent(btnDung)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTrangThai)
                    .addComponent(txtTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPhuongThuc)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
