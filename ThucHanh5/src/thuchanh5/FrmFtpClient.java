package thuchanh5;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import javax.swing.SwingUtilities;

/** Bai 5.3.6: client dang nhap FTP, tai len/tai xuong tap tin, hien va luu ra dia. */
public class FrmFtpClient extends javax.swing.JInternalFrame {

    private FtpClient client;

    public FrmFtpClient() {
        initComponents();
        btnDangNhap.addActionListener(e -> dangNhap());
        btnTai.addActionListener(e -> tai());
        btnUpload.addActionListener(e -> upload());
        btnThoat.addActionListener(e -> thoat());
    }

    @Override
    public void dispose() {
        dongClient();
        super.dispose();
    }

    private void dangNhap() {
        dongClient();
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
        String user = txtUser.getText().trim();
        String pass = txtPass.getText();
        // Dang nhap mang chay o luong canh, khong chan EDT.
        new Thread(() -> {
            FtpClient moi = null;
            try {
                moi = new FtpClient(host, port, 5000);
                String goc = moi.dangNhap(user, pass);
                client = moi;
                String thongBao = "Đăng nhập thành công: " + goc;
                SwingUtilities.invokeLater(() -> txtTrangThai.setText(thongBao));
            } catch (FtpException e) {
                if (moi != null) {
                    moi.dong();
                }
                SwingUtilities.invokeLater(() -> txtTrangThai.setText("Lỗi: " + e.getMessage()));
            } catch (IOException e) {
                if (moi != null) {
                    moi.dong();
                }
                SwingUtilities.invokeLater(() -> txtTrangThai.setText("Lỗi kết nối: " + e.getMessage()));
            }
        }, "FrmFtpClient-dangNhap").start();
    }

    private void tai() {
        if (client == null) {
            txtTrangThai.setText("Chưa đăng nhập");
            return;
        }
        String duongDan = txtDuongDan.getText().trim();
        String noiLuu = txtLuuTru.getText().trim();
        if (noiLuu.isEmpty()) {
            txtTrangThai.setText("Chưa nhập nơi lưu tập tin");
            return;
        }
        FtpClient phien = client;
        new Thread(() -> {
            try {
                byte[] duLieu = phien.tai(duongDan);
                Path dich = Paths.get(noiLuu);
                Path thuMuc = dich.toAbsolutePath().getParent();
                if (thuMuc != null) {
                    Files.createDirectories(thuMuc);
                }
                Files.write(dich, duLieu);
                String noiDung = new String(duLieu, StandardCharsets.UTF_8);
                String thongBao = "Đã tải " + duLieu.length + " byte, lưu tại "
                        + dich.toAbsolutePath();
                SwingUtilities.invokeLater(() -> {
                    txtNoiDung.setText(noiDung);
                    txtTrangThai.setText(thongBao);
                });
            } catch (FtpException | IOException e) {
                SwingUtilities.invokeLater(() -> txtTrangThai.setText("Lỗi: " + e.getMessage()));
            }
        }, "FrmFtpClient-tai").start();
    }

    private void upload() {
        if (client == null) {
            txtTrangThai.setText("Chưa đăng nhập");
            return;
        }
        Path nguon = Paths.get(txtFileUpload.getText().trim());
        String tenServer = txtTenServer.getText().trim();
        if (tenServer.isEmpty() && nguon.getFileName() != null) {
            tenServer = nguon.getFileName().toString();
        }
        if (tenServer.isEmpty()) {
            txtTrangThai.setText("Chưa nhập tên tập tin trên server");
            return;
        }
        FtpClient phien = client;
        String tenCuoi = tenServer;
        new Thread(() -> {
            try {
                if (!Files.isRegularFile(nguon)) {
                    SwingUtilities.invokeLater(() ->
                            txtTrangThai.setText("Không tìm thấy file tải lên: " + nguon));
                    return;
                }
                byte[] duLieu = Files.readAllBytes(nguon);
                List<String> danhSach = phien.upload(tenCuoi, duLieu);
                String thongBao = "Đã tải lên " + tenCuoi + " (" + duLieu.length
                        + " byte), server có " + danhSach.size() + " mục";
                SwingUtilities.invokeLater(() -> txtTrangThai.setText(thongBao));
            } catch (FtpException | IOException e) {
                SwingUtilities.invokeLater(() -> txtTrangThai.setText("Lỗi: " + e.getMessage()));
            }
        }, "FrmFtpClient-upload").start();
    }

    private void dongClient() {
        if (client != null) {
            client.dong();
            client = null;
        }
    }

    private void thoat() {
        dongClient();
        dispose();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDangNhap;
    private javax.swing.JButton btnTai;
    private javax.swing.JButton btnThoat;
    private javax.swing.JButton btnUpload;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCong;
    private javax.swing.JLabel lblDuongDan;
    private javax.swing.JLabel lblFileUpload;
    private javax.swing.JLabel lblLuuTai;
    private javax.swing.JLabel lblMayChu;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblTenServer;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JLabel lblUser;
    private javax.swing.JTextArea txtNoiDung;
    private javax.swing.JTextField txtDuongDan;
    private javax.swing.JTextField txtFileUpload;
    private javax.swing.JTextField txtHost;
    private javax.swing.JTextField txtLuuTru;
    private javax.swing.JTextField txtPass;
    private javax.swing.JTextField txtPort;
    private javax.swing.JTextField txtTenServer;
    private javax.swing.JTextField txtTrangThai;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblMayChu = new javax.swing.JLabel();
        txtHost = new javax.swing.JTextField();
        lblCong = new javax.swing.JLabel();
        txtPort = new javax.swing.JTextField();
        lblUser = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        lblPass = new javax.swing.JLabel();
        txtPass = new javax.swing.JTextField();
        btnDangNhap = new javax.swing.JButton();
        lblDuongDan = new javax.swing.JLabel();
        txtDuongDan = new javax.swing.JTextField();
        lblLuuTai = new javax.swing.JLabel();
        txtLuuTru = new javax.swing.JTextField();
        btnTai = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        lblFileUpload = new javax.swing.JLabel();
        txtFileUpload = new javax.swing.JTextField();
        lblTenServer = new javax.swing.JLabel();
        txtTenServer = new javax.swing.JTextField();
        btnUpload = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtNoiDung = new javax.swing.JTextArea();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 5.3.6 - FTP client mô phỏng");

        lblMayChu.setText("Máy chủ:");

        txtHost.setColumns(12);
        txtHost.setText("localhost");

        lblCong.setText("Cổng:");

        txtPort.setColumns(6);
        txtPort.setText("10000");

        lblUser.setText("User:");

        txtUser.setColumns(12);

        lblPass.setText("Pass:");

        txtPass.setColumns(12);

        btnDangNhap.setText("Đăng nhập");

        lblDuongDan.setText("Đường dẫn:");

        txtDuongDan.setColumns(20);
        txtDuongDan.setText("hello.txt");

        lblLuuTai.setText("Lưu tại:");

        txtLuuTru.setColumns(20);
        txtLuuTru.setText("ftp-download.txt");

        btnTai.setText("Tải file");

        btnThoat.setText("Thoát");

        lblFileUpload.setText("File tải lên:");

        txtFileUpload.setColumns(20);
        txtFileUpload.setText("upload.txt");

        lblTenServer.setText("Tên trên server:");

        txtTenServer.setColumns(14);

        btnUpload.setText("Tải lên (Upload)");

        txtNoiDung.setColumns(46);
        txtNoiDung.setRows(12);
        txtNoiDung.setEditable(false);
        txtNoiDung.setLineWrap(true);
        jScrollPane1.setViewportView(txtNoiDung);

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
                        .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblUser)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPass)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDangNhap))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblDuongDan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtDuongDan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblLuuTai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtLuuTru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblFileUpload)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtFileUpload, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblTenServer)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTenServer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUpload))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 640, Short.MAX_VALUE)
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
                    .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblUser)
                    .addComponent(txtUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPass)
                    .addComponent(txtPass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDangNhap))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDuongDan)
                    .addComponent(txtDuongDan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblLuuTai)
                    .addComponent(txtLuuTru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTai)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFileUpload)
                    .addComponent(txtFileUpload, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTenServer)
                    .addComponent(txtTenServer, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUpload))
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
