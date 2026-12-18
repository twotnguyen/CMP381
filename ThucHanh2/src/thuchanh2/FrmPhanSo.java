package thuchanh2;

import java.nio.file.Paths;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;

/** Bai 2.3.1: ghi phan so vao phanso.dat, doc lai va loc mau so nguyen to. */
public class FrmPhanSo extends javax.swing.JInternalFrame {

    private final Random random = new Random();

    public FrmPhanSo() {
        initComponents();
        btnTaoGhi.addActionListener(e -> {
            try {
                int n = Integer.parseInt(txtN.getText().trim());
                List<PhanSo> ds = PhanSoIO.taoVaGhi(Paths.get(txtTenFile.getText().trim()),
                        n, random);
                txtNoiDung.setText("Đã ghi " + ds.size() + " phân số:\n"
                        + hienThi(ds));
            } catch (Exception ex) {
                hienLoi(ex);
            }
        });
        btnDocLoc.addActionListener(e -> {
            try {
                List<PhanSo> ds = PhanSoIO.doc(Paths.get(txtTenFile.getText().trim()));
                List<PhanSo> loc = PhanSoIO.locMauNguyenTo(ds);
                txtNoiDung.setText("Đọc được " + ds.size() + " phân số. "
                        + "Mẫu số nguyên tố (" + loc.size() + "):\n" + hienThi(loc));
            } catch (Exception ex) {
                hienLoi(ex);
            }
        });
        btnThoat.addActionListener(e -> dispose());
    }

    private String hienThi(List<PhanSo> ds) {
        return ds.stream().map(PhanSo::toString).collect(Collectors.joining("  "));
    }

    private void hienLoi(Exception e) {
        JOptionPane.showMessageDialog(this, e.toString(), "Lỗi",
                JOptionPane.ERROR_MESSAGE);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDocLoc;
    private javax.swing.JButton btnTaoGhi;
    private javax.swing.JButton btnThoat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSoLuong;
    private javax.swing.JLabel lblTenFile;
    private javax.swing.JTextField txtN;
    private javax.swing.JTextArea txtNoiDung;
    private javax.swing.JTextField txtTenFile;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTenFile = new javax.swing.JLabel();
        txtTenFile = new javax.swing.JTextField();
        lblSoLuong = new javax.swing.JLabel();
        txtN = new javax.swing.JTextField();
        btnTaoGhi = new javax.swing.JButton();
        btnDocLoc = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtNoiDung = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 2.3.1 - Phân số và mẫu số nguyên tố");

        lblTenFile.setText("Tên tập tin:");

        txtTenFile.setColumns(14);
        txtTenFile.setText("phanso.dat");

        lblSoLuong.setText("Số lượng:");

        txtN.setColumns(5);
        txtN.setText("20");

        btnTaoGhi.setText("Tạo và ghi phanso.dat");

        btnDocLoc.setText("Đọc và lọc mẫu nguyên tố");

        btnThoat.setText("Thoát");

        txtNoiDung.setColumns(40);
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
                        .addComponent(txtTenFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblSoLuong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnTaoGhi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDocLoc)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 520, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTenFile)
                    .addComponent(txtTenFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblSoLuong)
                    .addComponent(txtN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTaoGhi)
                    .addComponent(btnDocLoc)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
