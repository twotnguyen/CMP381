package thuchanh3;

import javax.swing.JInternalFrame;
import javax.swing.SwingUtilities;

/** CMP381 Bai 3 (INETADDRESS): cua so chinh, menu chay 6 bai thuc hanh. */
public class ThucHanh3 extends javax.swing.JFrame {

    public ThucHanh3() {
        initComponents();
        setJMenuBar(menuBar); // NetBeans khong sinh dong nay khi luu lai form, nen dat o day
        mnuThoat.addActionListener(e -> System.exit(0));
        mnuBai1.addActionListener(e -> moCua(new FrmKiemTraIP()));
        mnuBai2.addActionListener(e -> moCua(new FrmTimIPCuaTenMien()));
        mnuBai3.addActionListener(e -> moCua(new FrmTimTenMienCuaIP()));
        mnuBai4.addActionListener(e -> moCua(new FrmIPMayCucBo()));
        mnuBai5.addActionListener(e -> moCua(new FrmLoaiDiaChiIP()));
        mnuBai6.addActionListener(e -> moCua(new FrmSoSanhTenMien()));
        mnuMoRong.addActionListener(e -> moCua(new FrmTinhSubnet()));
    }

    private void moCua(JInternalFrame f) {
        int n = desktop.getAllFrames().length;
        f.setLocation(20 + 25 * n, 20 + 25 * n);
        desktop.add(f);
        f.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ThucHanh3().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDesktopPane desktop;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu menuChucNang;
    private javax.swing.JMenu menuHeThong;
    private javax.swing.JMenuItem mnuBai1;
    private javax.swing.JMenuItem mnuBai2;
    private javax.swing.JMenuItem mnuBai3;
    private javax.swing.JMenuItem mnuBai4;
    private javax.swing.JMenuItem mnuBai5;
    private javax.swing.JMenuItem mnuBai6;
    private javax.swing.JMenuItem mnuMoRong;
    private javax.swing.JMenuItem mnuThoat;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        menuBar = new javax.swing.JMenuBar();
        menuHeThong = new javax.swing.JMenu();
        mnuThoat = new javax.swing.JMenuItem();
        menuChucNang = new javax.swing.JMenu();
        mnuBai1 = new javax.swing.JMenuItem();
        mnuBai2 = new javax.swing.JMenuItem();
        mnuBai3 = new javax.swing.JMenuItem();
        mnuBai4 = new javax.swing.JMenuItem();
        mnuBai5 = new javax.swing.JMenuItem();
        mnuBai6 = new javax.swing.JMenuItem();
        mnuMoRong = new javax.swing.JMenuItem();
        desktop = new javax.swing.JDesktopPane();

        menuHeThong.setText("Hệ thống");

        mnuThoat.setText("Thoát");
        menuHeThong.add(mnuThoat);

        menuBar.add(menuHeThong);

        menuChucNang.setText("Chức năng");

        mnuBai1.setText("Kiểm tra IP");
        menuChucNang.add(mnuBai1);

        mnuBai2.setText("Tìm IP của tên miền");
        menuChucNang.add(mnuBai2);

        mnuBai3.setText("Tìm tên miền của IP");
        menuChucNang.add(mnuBai3);

        mnuBai4.setText("Tìm IP của máy cục bộ");
        menuChucNang.add(mnuBai4);

        mnuBai5.setText("Kiểm tra loại địa chỉ IP");
        menuChucNang.add(mnuBai5);

        mnuBai6.setText("Kiểm tra 2 tên miền");
        menuChucNang.add(mnuBai6);

        mnuMoRong.setText("Bài mở rộng: Tính Subnet");
        menuChucNang.add(mnuMoRong);

        menuBar.add(menuChucNang);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Thực hành lập trình mạng");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(desktop, javax.swing.GroupLayout.DEFAULT_SIZE, 714, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(desktop, javax.swing.GroupLayout.DEFAULT_SIZE, 427, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents
}
