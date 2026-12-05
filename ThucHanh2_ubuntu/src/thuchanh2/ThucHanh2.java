package thuchanh2;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** CMP381 Bai 2: menu chay demo cac bai 2.1, 2.2, 2.3.1 va 2.3.2. */
public class ThucHanh2 extends JFrame {

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JButton btn21;
    private JButton btn22;
    private JButton btn231;
    private JButton btn232;
    private JLabel jLabel1;
    // End of variables declaration//GEN-END:variables

    public ThucHanh2() {
        initComponents();
        btn21.addActionListener(e -> new FrmDanhSachFile().setVisible(true));
        btn22.addActionListener(e -> new FrmFileIO().setVisible(true));
        btn231.addActionListener(e -> new FrmPhanSo().setVisible(true));
        btn232.addActionListener(e -> new FrmMang().setVisible(true));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc=" Generated Code ">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new JLabel();
        btn21 = new JButton();
        btn22 = new JButton();
        btn231 = new JButton();
        btn232 = new JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("CMP381 - Bai 2: Luong nhap xuat");

        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setText("Chon bai de chay demo:");

        btn21.setText("2.1 - Danh sach file");

        btn22.setText("2.2 - Doc ghi file");

        btn231.setText("2.3.1 - Phan so");

        btn232.setText("2.3.2 - Mang.txt");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btn21)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn22)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn231)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn232)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn21)
                    .addComponent(btn22)
                    .addComponent(btn231)
                    .addComponent(btn232))
                .addContainerGap())
        );

        pack();
        setSize(560, 140);
        setLocationRelativeTo(null);
    }
    // </editor-fold>//GEN-END:initComponents

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ThucHanh2().setVisible(true));
    }
}
