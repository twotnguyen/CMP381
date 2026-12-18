package thuchanh7;

import javax.swing.JInternalFrame;
import javax.swing.SwingUtilities;

/** CMP381 Bai 7 (Lap trinh RMI): cua so chinh, menu chay 2 bai thuc hanh. */
public class ThucHanh7 extends javax.swing.JFrame {

    public ThucHanh7() {
        initComponents();
        setJMenuBar(menuBar); // NetBeans khong sinh dong nay khi luu lai form, nen dat o day
        mnuThoat.addActionListener(e -> System.exit(0));
        mnuCalc.addActionListener(e -> moCua(new FrmRmiCalc()));
        mnuAtm.addActionListener(e -> moCua(new FrmAtm()));
    }

    private void moCua(JInternalFrame f) {
        int n = desktop.getAllFrames().length;
        f.setLocation(20 + 25 * n, 20 + 25 * n);
        desktop.add(f);
        f.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ThucHanh7().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDesktopPane desktop;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu menuChucNang;
    private javax.swing.JMenu menuHeThong;
    private javax.swing.JMenuItem mnuAtm;
    private javax.swing.JMenuItem mnuCalc;
    private javax.swing.JMenuItem mnuThoat;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        menuBar = new javax.swing.JMenuBar();
        menuHeThong = new javax.swing.JMenu();
        mnuThoat = new javax.swing.JMenuItem();
        menuChucNang = new javax.swing.JMenu();
        mnuCalc = new javax.swing.JMenuItem();
        mnuAtm = new javax.swing.JMenuItem();
        desktop = new javax.swing.JDesktopPane();

        menuHeThong.setText("Hệ thống");

        mnuThoat.setText("Thoát");
        menuHeThong.add(mnuThoat);

        menuBar.add(menuHeThong);

        menuChucNang.setText("Chức năng");

        mnuCalc.setText("7.2.1 - Cộng phân số RMI");
        menuChucNang.add(mnuCalc);

        mnuAtm.setText("7.2.2 - ATM RMI");
        menuChucNang.add(mnuAtm);

        menuBar.add(menuChucNang);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Thực hành 7: Lập trình RMI");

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
