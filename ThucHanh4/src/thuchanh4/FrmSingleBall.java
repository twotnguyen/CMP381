package thuchanh4;

import javax.swing.SwingUtilities;

/** Bai 4.2.1: SingleThread - bam Start goi bounce() dong bo tren EDT. */
public class FrmSingleBall extends javax.swing.JInternalFrame {

    // Co canh bao dang co mot luot chay: chan bam Start them trong luc do.
    private volatile boolean dangChay;

    public FrmSingleBall() {
        initComponents();
        // Gan su kien o day (ngoai khoi NetBeans sinh) de khong bi ghi de khi luu form.
        btnStart.addActionListener(e -> batDau());
    }

    /**
     * Chong spam Start: dang chay thi bo qua click them.
     * Bat lai nut bang invokeLater de click spam trong hang doi EDT cung bi bo qua.
     */
    private void batDau() {
        if (dangChay) {
            return;
        }
        dangChay = true;
        btnStart.setEnabled(false);
        try {
            chayMotLuot();
        } finally {
            // Hoan viec bat lai nut xuong cuoi hang doi EDT (xem ghi chu o batDau()).
            SwingUtilities.invokeLater(() -> {
                dangChay = false;
                btnStart.setEnabled(true);
            });
        }
    }

    // Tach ham de TestSuite thay ban gia lap khi kiem tra.
    void chayMotLuot() {
        Ball b1 = new Ball(canvas);
        b1.bounce();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnStart;
    private javax.swing.JPanel canvas;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        canvas = new javax.swing.JPanel();
        btnStart = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 4.2.1 - SingleThread: một banh");

        canvas.setBackground(new java.awt.Color(240, 240, 240));

        btnStart.setText("Start");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(canvas, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
                    .addComponent(btnStart, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(canvas, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnStart)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
