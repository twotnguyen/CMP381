package thuchanh4;

import javax.swing.JInternalFrame;
import javax.swing.SwingUtilities;

/** CMP381 Bai 4 (Xu ly luong): cua so chinh, menu chay 5 bai thuc hanh. */
public class ThucHanh4 extends javax.swing.JFrame {

    public ThucHanh4() {
        initComponents();
        setJMenuBar(menuBar); // NetBeans khong sinh dong nay khi luu lai form, nen dat o day
        mnuThoat.addActionListener(e -> System.exit(0));
        mnuSingle.addActionListener(e -> moCua(new FrmSingleBall()));
        mnuMulti.addActionListener(e -> moCua(new FrmMultiBall()));
        mnuFileWrite.addActionListener(e -> moCua(new FrmFileTWrite()));
        mnuFileRead.addActionListener(e -> moCua(new FrmFileTReader()));
        mnuDongBo.addActionListener(e -> moCua(new FrmDongBo()));
    }

    private void moCua(JInternalFrame f) {
        int n = desktop.getAllFrames().length;
        f.setLocation(20 + 25 * n, 20 + 25 * n);
        desktop.add(f);
        f.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ThucHanh4().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDesktopPane desktop;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu menuChucNang;
    private javax.swing.JMenu menuHeThong;
    private javax.swing.JMenuItem mnuDongBo;
    private javax.swing.JMenuItem mnuFileRead;
    private javax.swing.JMenuItem mnuFileWrite;
    private javax.swing.JMenuItem mnuMulti;
    private javax.swing.JMenuItem mnuSingle;
    private javax.swing.JMenuItem mnuThoat;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        menuBar = new javax.swing.JMenuBar();
        menuHeThong = new javax.swing.JMenu();
        mnuThoat = new javax.swing.JMenuItem();
        menuChucNang = new javax.swing.JMenu();
        mnuSingle = new javax.swing.JMenuItem();
        mnuMulti = new javax.swing.JMenuItem();
        mnuFileWrite = new javax.swing.JMenuItem();
        mnuFileRead = new javax.swing.JMenuItem();
        mnuDongBo = new javax.swing.JMenuItem();
        desktop = new javax.swing.JDesktopPane();

        menuHeThong.setText("Hệ thống");

        mnuThoat.setText("Thoát");
        menuHeThong.add(mnuThoat);

        menuBar.add(menuHeThong);

        menuChucNang.setText("Chức năng");

        mnuSingle.setText("4.2.1 - SingleThread");
        menuChucNang.add(mnuSingle);

        mnuMulti.setText("4.2.2 - MultiThread");
        menuChucNang.add(mnuMulti);

        mnuFileWrite.setText("4.3.1 - FileTWrite");
        menuChucNang.add(mnuFileWrite);

        mnuFileRead.setText("4.3.2 - FileTReader");
        menuChucNang.add(mnuFileRead);

        mnuDongBo.setText("4.3.3 - Đồng bộ hóa");
        menuChucNang.add(mnuDongBo);

        menuBar.add(menuChucNang);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Thực hành 4: Xử lý luồng");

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
