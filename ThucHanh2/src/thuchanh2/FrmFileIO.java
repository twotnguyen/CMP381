package thuchanh2;

import java.nio.file.Paths;
import java.util.Random;
import javax.swing.JOptionPane;

/** Bai 2.2: ghi/doc day so ngau nhien o hai che do, hien thi ket qua. */
public class FrmFileIO extends javax.swing.JInternalFrame {

    private final Random random = new Random();

    public FrmFileIO() {
        initComponents();
        btnGhiNhiPhan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.ghiNhiPhan(Paths.get(txtFileName.getText().trim()),
                        soLuong(), random))));
        btnDocNhiPhan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.docNhiPhan(Paths.get(txtFileName.getText().trim())))));
        btnGhiVanBan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.ghiVanBan(Paths.get(txtFileName.getText().trim()),
                        soLuong(), random))));
        btnDocVanBan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.docVanBan(Paths.get(txtFileName.getText().trim())))));
        btnThoat.addActionListener(e -> dispose());
    }

    private int soLuong() {
        return Integer.parseInt(txtN.getText().trim());
    }

    private void thucThi(HanhDong hanhDong) {
        try {
            txtNoiDung.setText(hanhDong.chay());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.toString(), "Lỗi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private interface HanhDong {
        String chay() throws Exception;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDocNhiPhan;
    private javax.swing.JButton btnDocVanBan;
    private javax.swing.JButton btnGhiNhiPhan;
    private javax.swing.JButton btnGhiVanBan;
    private javax.swing.JButton btnThoat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblN;
    private javax.swing.JLabel lblTenFile;
    private javax.swing.JTextField txtFileName;
    private javax.swing.JTextField txtN;
    private javax.swing.JTextArea txtNoiDung;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTenFile = new javax.swing.JLabel();
        txtFileName = new javax.swing.JTextField();
        lblN = new javax.swing.JLabel();
        txtN = new javax.swing.JTextField();
        btnGhiNhiPhan = new javax.swing.JButton();
        btnDocNhiPhan = new javax.swing.JButton();
        btnGhiVanBan = new javax.swing.JButton();
        btnDocVanBan = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtNoiDung = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 2.2 - Thao tác với file");

        lblTenFile.setText("Tên tập tin:");

        txtFileName.setColumns(16);
        txtFileName.setText("so.dat");

        lblN.setText("Số lượng n:");

        txtN.setColumns(5);
        txtN.setText("20");

        btnGhiNhiPhan.setText("Ghi File nhị phân");

        btnDocNhiPhan.setText("Đọc File nhị phân");

        btnGhiVanBan.setText("Ghi File văn bản");

        btnDocVanBan.setText("Đọc File văn bản");

        btnThoat.setText("Thoát");

        txtNoiDung.setColumns(50);
        txtNoiDung.setRows(12);
        txtNoiDung.setEditable(false);
        txtNoiDung.setLineWrap(true);
        jScrollPane1.setViewportView(txtNoiDung);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTenFile)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtFileName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblN)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnGhiNhiPhan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDocNhiPhan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGhiVanBan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDocVanBan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 560, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTenFile)
                    .addComponent(txtFileName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblN)
                    .addComponent(txtN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGhiNhiPhan)
                    .addComponent(btnDocNhiPhan)
                    .addComponent(btnGhiVanBan)
                    .addComponent(btnDocVanBan)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
