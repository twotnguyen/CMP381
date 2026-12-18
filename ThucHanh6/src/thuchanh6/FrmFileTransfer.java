package thuchanh6;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.SwingUtilities;

/** Bai 6.3.1: gui va nhan tap tin qua UDP theo kieu FTP (stop-and-wait). */
public class FrmFileTransfer extends javax.swing.JInternalFrame {

    private UdpFileReceiver boNhan;
    private Thread luongNhan;

    public FrmFileTransfer() {
        initComponents();
        btnGui.addActionListener(e -> guiFile());
        btnNhan.addActionListener(e -> nhanFile());
        btnThoat.addActionListener(e -> dispose());
    }

    @Override
    public void dispose() {
        if (boNhan != null) {
            boNhan.close();
            boNhan = null;
        }
        if (luongNhan != null) {
            try {
                luongNhan.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            luongNhan = null;
        }
        super.dispose();
    }

    private void guiFile() {
        int cong;
        Path nguon;
        try {
            cong = Integer.parseInt(txtPort.getText().trim());
            nguon = Paths.get(txtFile.getText().trim());
        } catch (NumberFormatException e) {
            txtKetQua.setText("Lỗi: cổng không hợp lệ");
            return;
        } catch (InvalidPathException e) {
            txtKetQua.setText("Lỗi: đường dẫn file không hợp lệ");
            return;
        }
        if (cong < 1 || cong > 65535) {
            txtKetQua.setText("Lỗi: cổng không hợp lệ");
            return;
        }
        String host = txtHost.getText().trim();
        // Gui file chay o luong canh (co retry), khong chan EDT.
        new Thread(() -> {
            try {
                int soByte = UdpFileSender.gui(nguon, host, cong, 3000);
                SwingUtilities.invokeLater(() ->
                        txtKetQua.setText("Đã gửi " + soByte + " byte"));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() ->
                        txtKetQua.setText("Lỗi: " + e.getMessage()));
            }
        }, "FrmFileTransfer-gui").start();
    }

    private void nhanFile() {
        if (luongNhan != null && luongNhan.isAlive()) {
            txtKetQua.setText("Đang nhận file...");
            return;
        }
        int cong;
        Path thuMuc;
        try {
            cong = Integer.parseInt(txtPort.getText().trim());
            thuMuc = Paths.get(txtThuMuc.getText().trim());
        } catch (NumberFormatException e) {
            txtKetQua.setText("Lỗi: cổng không hợp lệ");
            return;
        } catch (InvalidPathException e) {
            txtKetQua.setText("Lỗi: đường dẫn thư mục không hợp lệ");
            return;
        }
        if (cong < 0 || cong > 65535) {
            txtKetQua.setText("Lỗi: cổng không hợp lệ");
            return;
        }
        if (boNhan != null) {
            boNhan.close();
            boNhan = null;
        }
        UdpFileReceiver moi;
        try {
            moi = new UdpFileReceiver(cong);
        } catch (IOException e) {
            txtKetQua.setText("Lỗi: " + e.getMessage());
            return;
        }
        boNhan = moi;
        txtKetQua.setText("Đang chờ file ở cổng " + moi.cong());
        Thread luong = new Thread(() -> {
            try {
                Path file = moi.nhan(thuMuc, 60_000);
                long kichThuoc = Files.size(file);
                SwingUtilities.invokeLater(() -> txtKetQua.setText(
                        "Đã nhận " + file.getFileName() + " (" + kichThuoc + " byte)"));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() ->
                        txtKetQua.setText("Lỗi: " + e.getMessage()));
            } finally {
                moi.close();
            }
        }, "nhan-file-" + cong);
        luong.setDaemon(true);
        luongNhan = luong;
        luong.start();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGui;
    private javax.swing.JButton btnNhan;
    private javax.swing.JButton btnThoat;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JLabel lblFileNguon;
    private javax.swing.JLabel lblGhiFile;
    private javax.swing.JLabel lblKetQua;
    private javax.swing.JLabel lblNhanFile;
    private javax.swing.JLabel lblPort;
    private javax.swing.JLabel lblThuMuc;
    private javax.swing.JTextField txtFile;
    private javax.swing.JTextField txtHost;
    private javax.swing.JTextField txtKetQua;
    private javax.swing.JTextField txtPort;
    private javax.swing.JTextField txtThuMuc;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblDiaChi = new javax.swing.JLabel();
        txtHost = new javax.swing.JTextField();
        lblPort = new javax.swing.JLabel();
        txtPort = new javax.swing.JTextField();
        lblGhiFile = new javax.swing.JLabel();
        lblFileNguon = new javax.swing.JLabel();
        txtFile = new javax.swing.JTextField();
        btnGui = new javax.swing.JButton();
        lblNhanFile = new javax.swing.JLabel();
        lblThuMuc = new javax.swing.JLabel();
        txtThuMuc = new javax.swing.JTextField();
        btnNhan = new javax.swing.JButton();
        lblKetQua = new javax.swing.JLabel();
        txtKetQua = new javax.swing.JTextField();
        btnThoat = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 6.3.1 - Gửi file qua UDP");

        lblDiaChi.setText("Địa chỉ máy bạn:");

        txtHost.setColumns(15);
        txtHost.setText("127.0.0.1");

        lblPort.setText("Port:");

        txtPort.setColumns(6);
        txtPort.setText("1236");

        lblGhiFile.setText("Gửi file:");

        lblFileNguon.setText("File nguồn:");

        txtFile.setColumns(25);
        txtFile.setText("tep-gui.txt");

        btnGui.setText("Gửi file");

        lblNhanFile.setText("Nhận file:");

        lblThuMuc.setText("Thư mục lưu:");

        txtThuMuc.setColumns(25);
        txtThuMuc.setText(".");

        btnNhan.setText("Nhận file");

        lblKetQua.setText("Kết quả:");

        txtKetQua.setColumns(36);
        txtKetQua.setEditable(false);

        btnThoat.setText("Thoát");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblDiaChi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtHost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblPort)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblGhiFile)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblFileNguon)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGui))
                    .addComponent(lblNhanFile)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblThuMuc)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtThuMuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnNhan))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblKetQua)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtKetQua, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDiaChi)
                    .addComponent(txtHost, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPort)
                    .addComponent(txtPort, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblGhiFile)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFileNguon)
                    .addComponent(txtFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGui))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblNhanFile)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblThuMuc)
                    .addComponent(txtThuMuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNhan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKetQua)
                    .addComponent(txtKetQua, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnThoat))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
