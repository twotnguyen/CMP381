package thuchanh7;

import java.math.BigDecimal;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Arrays;
import java.util.List;
import javax.swing.SwingUtilities;

/** Bai 7.2.2: client ATM goi doi tuong quan ly tai khoan o server qua RMI. */
public class FrmAtm extends javax.swing.JInternalFrame {

    public FrmAtm() {
        initComponents();
        btnThem.addActionListener(e -> thucHien(this::themNguoiDung));
        btnTim.addActionListener(e -> thucHien(this::timNguoiDung));
        btnGui.addActionListener(e -> thucHien(() -> giaoDich(true)));
        btnRut.addActionListener(e -> thucHien(() -> giaoDich(false)));
        btnLichSu.addActionListener(e -> thucHien(this::xemLichSu));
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

    private InterfaceAtm dichVu() throws RemoteException, NotBoundException {
        return (InterfaceAtm) boDangKy().lookup(ServerRmi.TEN_ATM);
    }

    private String themNguoiDung() throws RemoteException, NotBoundException {
        BigDecimal laiSuat;
        try {
            laiSuat = new BigDecimal(txtLaiSuat.getText().strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Nhập lãi suất, dùng dấu chấm cho phần thập phân.");
        }
        return "Đã thêm | " + thongTin(dichVu().themNguoiDung(txtTen.getText(), txtCmnd.getText(),
                matKhau(), laiSuat));
    }

    private String timNguoiDung() throws RemoteException, NotBoundException {
        return thongTin(dichVu().timNguoiDung(txtTen.getText(), matKhau()));
    }

    private String giaoDich(boolean gui) throws RemoteException, NotBoundException {
        long soTien;
        try {
            soTien = Long.parseLong(txtSoTien.getText().strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Nhập số tiền VND nguyên, lớn hơn 0.");
        }
        InterfaceAtm atm = dichVu();
        String ten = txtTen.getText();
        String matKhau = matKhau();
        TaiKhoan taiKhoan = gui ? atm.guiTien(ten, matKhau, soTien)
                : atm.rutTien(ten, matKhau, soTien);
        return (gui ? "Đã gửi tiền | " : "Đã rút tiền | ") + soDu(taiKhoan);
    }

    private String xemLichSu() throws RemoteException, NotBoundException {
        List<GiaoDich> lichSu = dichVu().lichSu(txtTen.getText(), matKhau());
        if (lichSu.isEmpty()) {
            SwingUtilities.invokeLater(() -> txtLichSu.setText(""));
            return "Chưa có giao dịch.";
        }
        StringBuilder ketQua = new StringBuilder("Ngày (UTC) | Loại | Số tiền\n");
        for (GiaoDich giaoDich : lichSu) {
            ketQua.append(giaoDich.ngay()).append(" | ")
                    .append(giaoDich.loai() == GiaoDich.Loai.GUI_TIEN ? "Gửi tiền" : "Rút tiền")
                    .append(" | ").append(giaoDich.soTien()).append(" VND\n");
        }
        String noiDung = ketQua.toString();
        SwingUtilities.invokeLater(() -> {
            txtLichSu.setText(noiDung);
            txtLichSu.setCaretPosition(0);
        });
        return "Số giao dịch: " + lichSu.size();
    }

    private String matKhau() {
        char[] matKhau = txtMatKhau.getPassword();
        try {
            return new String(matKhau);
        } finally {
            Arrays.fill(matKhau, '\0');
        }
    }

    private static String thongTin(TaiKhoan taiKhoan) {
        return taiKhoan.ten() + " | CMND: " + taiKhoan.cmnd() + " | " + soDu(taiKhoan)
                + " | Lãi suất: " + taiKhoan.laiSuat() + "%";
    }

    private static String soDu(TaiKhoan taiKhoan) {
        return "Số dư: " + taiKhoan.soDu() + " VND";
    }

    /** Goi RMI chay o luong canh de khong chan EDT. */
    private void thucHien(ThaoTac thaoTac) {
        SwingUtilities.invokeLater(() -> txtLichSu.setText(""));
        new Thread(() -> {
            String ketQua;
            try {
                ketQua = thaoTac.chay();
            } catch (IllegalArgumentException ex) {
                ketQua = ex.getMessage();
            } catch (RemoteException | NotBoundException ex) {
                ketQua = "Không kết nối được RMI. Kiểm tra địa chỉ, cổng và máy chủ.";
            }
            String cuoi = ketQua;
            SwingUtilities.invokeLater(() -> {
                txtKetQua.setText(cuoi);
                txtKetQua.setCaretPosition(0);
            });
        }, "FrmAtm-thucHien").start();
    }

    @FunctionalInterface
    private interface ThaoTac {
        String chay() throws RemoteException, NotBoundException;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGui;
    private javax.swing.JButton btnLichSu;
    private javax.swing.JButton btnRut;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnThoat;
    private javax.swing.JButton btnTim;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblCmnd;
    private javax.swing.JLabel lblCong;
    private javax.swing.JLabel lblDiaChi;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtCong;
    private javax.swing.JLabel lblKetQua;
    private javax.swing.JLabel lblLaiSuat;
    private javax.swing.JLabel lblLichSu;
    private javax.swing.JLabel lblMatKhau;
    private javax.swing.JLabel lblSoTien;
    private javax.swing.JLabel lblTen;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JTextField txtCmnd;
    private javax.swing.JTextField txtKetQua;
    private javax.swing.JTextField txtLaiSuat;
    private javax.swing.JTextArea txtLichSu;
    private javax.swing.JTextField txtSoTien;
    private javax.swing.JTextField txtTen;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblDiaChi = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        lblCong = new javax.swing.JLabel();
        txtCong = new javax.swing.JTextField();
        lblTen = new javax.swing.JLabel();
        txtTen = new javax.swing.JTextField();
        lblMatKhau = new javax.swing.JLabel();
        txtMatKhau = new javax.swing.JPasswordField();
        lblCmnd = new javax.swing.JLabel();
        txtCmnd = new javax.swing.JTextField();
        lblLaiSuat = new javax.swing.JLabel();
        txtLaiSuat = new javax.swing.JTextField();
        lblSoTien = new javax.swing.JLabel();
        txtSoTien = new javax.swing.JTextField();
        lblKetQua = new javax.swing.JLabel();
        txtKetQua = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnTim = new javax.swing.JButton();
        btnGui = new javax.swing.JButton();
        btnRut = new javax.swing.JButton();
        btnLichSu = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        lblLichSu = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtLichSu = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 7.2.2 - ATM RMI");

        lblDiaChi.setText("Địa chỉ máy chủ");

        txtDiaChi.setColumns(14);
        txtDiaChi.setText("127.0.0.1");

        lblCong.setText("Cổng RMI");

        txtCong.setColumns(6);
        txtCong.setText("1099");

        lblTen.setText("Tên");

        txtTen.setColumns(14);

        lblMatKhau.setText("Mật khẩu");

        txtMatKhau.setColumns(14);

        lblCmnd.setText("CMND (khi thêm)");

        txtCmnd.setColumns(14);

        lblLaiSuat.setText("Lãi suất (%) (khi thêm)");

        txtLaiSuat.setColumns(6);
        txtLaiSuat.setText("0");

        lblSoTien.setText("Số tiền (VND)");

        txtSoTien.setColumns(14);

        lblKetQua.setText("Kết quả");

        txtKetQua.setEditable(false);

        btnThem.setText("Thêm người dùng");

        btnTim.setText("Tìm người dùng");

        btnGui.setText("Gửi tiền");

        btnRut.setText("Rút tiền");

        btnLichSu.setText("Lịch sử");

        btnThoat.setText("Thoát");

        lblLichSu.setText("Lịch sử giao dịch");

        txtLichSu.setColumns(46);
        txtLichSu.setRows(8);
        txtLichSu.setEditable(false);
        jScrollPane1.setViewportView(txtLichSu);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDiaChi)
                            .addComponent(lblTen)
                            .addComponent(lblMatKhau)
                            .addComponent(lblCmnd)
                            .addComponent(lblLaiSuat)
                            .addComponent(lblSoTien)
                            .addComponent(lblKetQua))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblCong)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtCong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txtTen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCmnd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtLaiSuat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtSoTien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtKetQua, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnThem)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTim)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGui)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRut)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLichSu)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addComponent(lblLichSu)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 560, Short.MAX_VALUE))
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
                    .addComponent(lblTen)
                    .addComponent(txtTen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMatKhau)
                    .addComponent(txtMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCmnd)
                    .addComponent(txtCmnd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblLaiSuat)
                    .addComponent(txtLaiSuat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSoTien)
                    .addComponent(txtSoTien, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKetQua)
                    .addComponent(txtKetQua, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem)
                    .addComponent(btnTim)
                    .addComponent(btnGui)
                    .addComponent(btnRut)
                    .addComponent(btnLichSu)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblLichSu)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
