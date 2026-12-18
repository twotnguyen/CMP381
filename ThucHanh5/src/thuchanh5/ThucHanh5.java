package thuchanh5;

import javax.swing.JInternalFrame;
import javax.swing.SwingUtilities;

/** CMP381 Bai 5 (TCP Socket, FTP): cua so chinh, menu chay 6 bai thuc hanh. */
public class ThucHanh5 extends javax.swing.JFrame {

    public ThucHanh5() {
        initComponents();
        setJMenuBar(menuBar); // NetBeans khong sinh dong nay khi luu lai form, nen dat o day
        setSize(1000, 680); // du rong cho form FTP (~950 px) khong bi cat ben phai
        setLocationRelativeTo(null);
        mnuThoat.addActionListener(e -> System.exit(0));
        mnuUpper.addActionListener(e -> moCua(new FrmUpperCase()));
        mnuCalc.addActionListener(e -> moCua(new FrmCalculator()));
        mnuChat.addActionListener(e -> moCua(new FrmChat()));
        mnuPortScan.addActionListener(e -> moCua(new FrmPortScanner()));
        mnuSocketInfo.addActionListener(e -> moCua(new FrmSocketInfo()));
        mnuFtp.addActionListener(e -> {
            moCua(new FrmFtpServer());
            moCua(new FrmFtpClient());
        });
    }

    private void moCua(JInternalFrame f) {
        int n = desktop.getAllFrames().length;
        f.setLocation(20 + 25 * n, 20 + 25 * n);
        desktop.add(f);
        f.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ThucHanh5().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDesktopPane desktop;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu menuChucNang;
    private javax.swing.JMenu menuHeThong;
    private javax.swing.JMenuItem mnuCalc;
    private javax.swing.JMenuItem mnuChat;
    private javax.swing.JMenuItem mnuFtp;
    private javax.swing.JMenuItem mnuPortScan;
    private javax.swing.JMenuItem mnuSocketInfo;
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
        mnuPortScan = new javax.swing.JMenuItem();
        mnuSocketInfo = new javax.swing.JMenuItem();
        mnuFtp = new javax.swing.JMenuItem();
        desktop = new javax.swing.JDesktopPane();

        menuHeThong.setText("Hệ thống");

        mnuThoat.setText("Thoát");
        menuHeThong.add(mnuThoat);

        menuBar.add(menuHeThong);

        menuChucNang.setText("Chức năng");

        mnuUpper.setText("5.3.1 - TCP chữ hoa");
        menuChucNang.add(mnuUpper);

        mnuCalc.setText("5.3.2 - Máy tính TCP");
        menuChucNang.add(mnuCalc);

        mnuChat.setText("5.3.3 - Chat TCP");
        menuChucNang.add(mnuChat);

        mnuPortScan.setText("5.3.4 - Quét cổng");
        menuChucNang.add(mnuPortScan);

        mnuSocketInfo.setText("5.3.5 - Thông tin socket");
        menuChucNang.add(mnuSocketInfo);

        mnuFtp.setText("5.3.6 - FTP mô phỏng");
        menuChucNang.add(mnuFtp);

        menuBar.add(menuChucNang);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Thực hành 5: TCP Socket, FTP");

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
