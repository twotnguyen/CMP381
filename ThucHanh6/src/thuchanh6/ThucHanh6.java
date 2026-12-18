package thuchanh6;

import javax.swing.JInternalFrame;
import javax.swing.SwingUtilities;

/** CMP381 Bai 6 (UDP Socket): cua so chinh, menu chay 6 bai thuc hanh. */
public class ThucHanh6 extends javax.swing.JFrame {

    public ThucHanh6() {
        initComponents();
        setJMenuBar(menuBar); // NetBeans khong sinh dong nay khi luu lai form, nen dat o day
        mnuThoat.addActionListener(e -> System.exit(0));
        mnuUpper.addActionListener(e -> moCua(new FrmUppercase()));
        mnuCalc.addActionListener(e -> moCua(new FrmCalculator()));
        mnuChat.addActionListener(e -> moCua(new FrmChat()));
        mnuMulticast.addActionListener(e -> moCua(new FrmMulticastChat()));
        mnuFile.addActionListener(e -> moCua(new FrmFileTransfer()));
        mnuMotTin.addActionListener(e -> moCua(new FrmMulticastOne()));
    }

    private void moCua(JInternalFrame f) {
        int n = desktop.getAllFrames().length;
        f.setLocation(20 + 25 * n, 20 + 25 * n);
        desktop.add(f);
        f.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ThucHanh6().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDesktopPane desktop;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu menuChucNang;
    private javax.swing.JMenu menuHeThong;
    private javax.swing.JMenuItem mnuCalc;
    private javax.swing.JMenuItem mnuChat;
    private javax.swing.JMenuItem mnuFile;
    private javax.swing.JMenuItem mnuMotTin;
    private javax.swing.JMenuItem mnuMulticast;
    private javax.swing.JMenuItem mnuThoat;
    private javax.swing.JMenuItem mnuUpper;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        menuBar = new javax.swing.JMenuBar();
        menuHeThong = new javax.swing.JMenu();
        mnuThoat = new javax.swing.JMenuItem();
        menuChucNang = new javax.swing.JMenu();
        mnuUpper = new javax.swing.JMenuItem();
        mnuCalc = new javax.swing.JMenuItem();
        mnuChat = new javax.swing.JMenuItem();
        mnuMulticast = new javax.swing.JMenuItem();
        mnuFile = new javax.swing.JMenuItem();
        mnuMotTin = new javax.swing.JMenuItem();
        desktop = new javax.swing.JDesktopPane();

        menuHeThong.setText("Hệ thống");

        mnuThoat.setText("Thoát");
        menuHeThong.add(mnuThoat);

        menuBar.add(menuHeThong);

        menuChucNang.setText("Chức năng");

        mnuUpper.setText("6.2.1 - UDP chữ hoa");
        menuChucNang.add(mnuUpper);

        mnuCalc.setText("6.2.2 - UDP máy tính");
        menuChucNang.add(mnuCalc);

        mnuChat.setText("6.2.3 - Chat UDP");
        menuChucNang.add(mnuChat);

        mnuMulticast.setText("6.2.4 - Chat multicast");
        menuChucNang.add(mnuMulticast);

        mnuFile.setText("6.3.1 - Truyền file UDP");
        menuChucNang.add(mnuFile);

        mnuMotTin.setText("6.3.2 - Multicast một tin");
        menuChucNang.add(mnuMotTin);

        menuBar.add(menuChucNang);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Thực hành 6: UDP Socket");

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
