package thuchanh2;

import javax.swing.JInternalFrame;
import javax.swing.SwingUtilities;

/** CMP381 Bai 2 (Luong nhap xuat): cua so chinh, menu chay 4 bai thuc hanh. */
public class ThucHanh2 extends javax.swing.JFrame {

    public ThucHanh2() {
        initComponents();
        setJMenuBar(menuBar); // NetBeans khong sinh dong nay khi luu lai form, nen dat o day
        mnuThoat.addActionListener(e -> System.exit(0));
        mnuDanhSach.addActionListener(e -> moCua(new FrmDanhSachFile()));
        mnuFileIO.addActionListener(e -> moCua(new FrmFileIO()));
        mnuPhanSo.addActionListener(e -> moCua(new FrmPhanSo()));
        mnuMang.addActionListener(e -> moCua(new FrmMang()));
    }

    private void moCua(JInternalFrame f) {
        int n = desktop.getAllFrames().length;
        f.setLocation(20 + 25 * n, 20 + 25 * n);
        desktop.add(f);
        f.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ThucHanh2().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDesktopPane desktop;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu menuChucNang;
    private javax.swing.JMenu menuHeThong;
    private javax.swing.JMenuItem mnuDanhSach;
    private javax.swing.JMenuItem mnuFileIO;
    private javax.swing.JMenuItem mnuMang;
    private javax.swing.JMenuItem mnuPhanSo;
    private javax.swing.JMenuItem mnuThoat;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        menuBar = new javax.swing.JMenuBar();
        menuHeThong = new javax.swing.JMenu();
        mnuThoat = new javax.swing.JMenuItem();
        menuChucNang = new javax.swing.JMenu();
        mnuDanhSach = new javax.swing.JMenuItem();
        mnuFileIO = new javax.swing.JMenuItem();
        mnuPhanSo = new javax.swing.JMenuItem();
        mnuMang = new javax.swing.JMenuItem();
        desktop = new javax.swing.JDesktopPane();

        menuHeThong.setText("Hệ thống");

        mnuThoat.setText("Thoát");
        menuHeThong.add(mnuThoat);

        menuBar.add(menuHeThong);

        menuChucNang.setText("Chức năng");

        mnuDanhSach.setText("2.1 - Danh sách file");
        menuChucNang.add(mnuDanhSach);

        mnuFileIO.setText("2.2 - Đọc/ghi file");
        menuChucNang.add(mnuFileIO);

        mnuPhanSo.setText("2.3.1 - Phân số");
        menuChucNang.add(mnuPhanSo);

        mnuMang.setText("2.3.2 - Mảng");
        menuChucNang.add(mnuMang);

        menuBar.add(menuChucNang);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Thực hành 2: Luồng nhập xuất");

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
