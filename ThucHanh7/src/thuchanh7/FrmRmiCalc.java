package thuchanh7;

import java.math.BigInteger;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 7.2.1: client RMI goi doi tuong thu vien o server de cong so nguyen / phan so. */
public class FrmRmiCalc extends javax.swing.JInternalFrame {

    public FrmRmiCalc() {
        initComponents();
        btnCongSo.addActionListener(e -> thucHien(this::congSoNguyen));
        btnCongPhanSo.addActionListener(e -> thucHien(this::congPhanSo));
        btnThoat.addActionListener(e -> dispose());
    }

    private Registry boDangKy() throws RemoteException {
        String diaChi = txtDiaChi.getText().strip();
        if (diaChi.isEmpty()) {
            throw new IllegalArgumentException("Nhập địa chỉ máy chủ.");
        }
        int cong;
        try {
            cong = Integer.parseInt(txtCong.getText().strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Cổng RMI phải là số từ 1 đến 65535.");
        }
        if (cong < 1 || cong > 65535) {
            throw new IllegalArgumentException("Cổng RMI phải là số từ 1 đến 65535.");
        }
        return LocateRegistry.getRegistry(diaChi, cong);
    }

    private InterfaceCalc dichVu() throws RemoteException, NotBoundException {
        return (InterfaceCalc) boDangKy().lookup(ServerRmi.TEN_CALC);
    }

    private String congSoNguyen() throws RemoteException, NotBoundException {
        int so1;
        int so2;
        try {
            so1 = Integer.parseInt(txtSo1.getText().strip());
            so2 = Integer.parseInt(txtSo2.getText().strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Nhập hai số nguyên 32 bit.");
        }
        return Integer.toString(dichVu().cong(so1, so2));
    }

    private String congPhanSo() throws RemoteException, NotBoundException {
        Phanso phanSoA = docPhanSo(txtTuA, txtMauA);
        Phanso phanSoB = docPhanSo(txtTuB, txtMauB);
        return dichVu().cong(phanSoA, phanSoB).toString();
    }

    private static Phanso docPhanSo(JTextField txtTu, JTextField txtMau) {
        try {
            return new Phanso(new BigInteger(txtTu.getText().strip()),
                    new BigInteger(txtMau.getText().strip()));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Tử số và mẫu số phải là số nguyên.");
        }
    }

    /** Goi RMI chay o luong canh de khong chan EDT. */
    private void thucHien(ThaoTac thaoTac) {
        new Thread(() -> {
            String ketQua;
            try {
                ketQua = thaoTac.chay();
            } catch (IllegalArgumentException ex) {
                ketQua = ex.getMessage();
            } catch (ArithmeticException ex) {
                ketQua = "Kết quả vượt giới hạn số nguyên.";
            } catch (RemoteException | NotBoundException ex) {
                ketQua = "Không kết nối được RMI. Kiểm tra địa chỉ, cổng và máy chủ.";
            }
            String cuoi = ketQua;
            SwingUtilities.invokeLater(() -> {
                txtKetQua.setText(cuoi);
                txtKetQua.setCaretPosition(0);
            });
        }, "FrmRmiCalc-thucHien").start();
    }

    @FunctionalInterface
    private interface ThaoTac {
        String chay() throws RemoteException, NotBoundException;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCongPhanSo;
    private javax.swing.JButton btnCongSo;
    private javax.swing.JButton btnThoat;
    private javax.swing.JLabel lblCong;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JLabel lblKetQua;
    private javax.swing.JLabel lblMauA;
    private javax.swing.JLabel lblMauB;
    private javax.swing.JLabel lblSo1;
    private javax.swing.JLabel lblSo2;
    private javax.swing.JLabel lblTuA;
    private javax.swing.JLabel lblTuB;
    private javax.swing.JTextField txtCong;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtKetQua;
    private javax.swing.JTextField txtMauA;
    private javax.swing.JTextField txtMauB;
    private javax.swing.JTextField txtSo1;
    private javax.swing.JTextField txtSo2;
    private javax.swing.JTextField txtTuA;
    private javax.swing.JTextField txtTuB;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        lblCong = new javax.swing.JLabel();
        txtCong = new javax.swing.JTextField();
        lblSo1 = new javax.swing.JLabel();
        txtSo1 = new javax.swing.JTextField();
        lblSo2 = new javax.swing.JLabel();
        txtSo2 = new javax.swing.JTextField();
        lblTuA = new javax.swing.JLabel();
        txtTuA = new javax.swing.JTextField();
        lblMauA = new javax.swing.JLabel();
        txtMauA = new javax.swing.JTextField();
        lblTuB = new javax.swing.JLabel();
        txtTuB = new javax.swing.JTextField();
        lblMauB = new javax.swing.JLabel();
        txtMauB = new javax.swing.JTextField();
        lblKetQua = new javax.swing.JLabel();
        txtKetQua = new javax.swing.JTextField();
        btnCongSo = new javax.swing.JButton();
        btnCongPhanSo = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 7.2.1 - Cộng phân số RMI");

        lblDiaChi.setText("Địa chỉ máy chủ");

        txtDiaChi.setColumns(14);
        txtDiaChi.setText("127.0.0.1");

        lblCong.setText("Cổng RMI");

        txtCong.setColumns(6);
        txtCong.setText("1099");

        lblSo1.setText("Số nguyên 1");

        txtSo1.setColumns(12);

        lblSo2.setText("Số nguyên 2");

        txtSo2.setColumns(12);

        lblTuA.setText("Tử số A");

        txtTuA.setColumns(12);

        lblMauA.setText("Mẫu số A");

        txtMauA.setColumns(12);

        lblTuB.setText("Tử số B");

        txtTuB.setColumns(12);

        lblMauB.setText("Mẫu số B");

        txtMauB.setColumns(12);

        lblKetQua.setText("Kết quả");

        txtKetQua.setEditable(false);

        btnCongSo.setText("Cộng số nguyên");

        btnCongPhanSo.setText("Cộng phân số");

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
                        .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblCong)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblSo1)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtSo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(lblSo2)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(txtSo2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblTuA)
                            .addComponent(lblMauA)
                            .addComponent(lblTuB)
                            .addComponent(lblMauB))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTuA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtMauA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTuB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtMauB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblKetQua)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtKetQua, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnCongSo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnCongPhanSo)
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
                    .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCong)
                    .addComponent(txtCong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSo1)
                    .addComponent(txtSo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSo2)
                    .addComponent(txtSo2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTuA)
                    .addComponent(txtTuA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMauA)
                    .addComponent(txtMauA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTuB)
                    .addComponent(txtTuB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMauB)
                    .addComponent(txtMauB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKetQua)
                    .addComponent(txtKetQua, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCongSo)
                    .addComponent(btnCongPhanSo)
                    .addComponent(btnThoat))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
