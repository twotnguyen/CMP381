package thuchanh4;

import javax.swing.SwingUtilities;

/** Bai 4.2.1: SingleThread - bam Start thi goi bounce() dong bo tren EDT. */
public class FrmSingleBall extends javax.swing.JInternalFrame {

    private volatile boolean dangChay;

    public FrmSingleBall() {
        initComponents();
        btnStart.addActionListener(e -> batDau());
    }

    private void batDau() {
        if (dangChay) {
            return;
        }
        dangChay = true;
        btnStart.setEnabled(false);
        try {
            chayMotLuot();
        } finally {
            // Hoan bat lai nut o cuoi hang doi EDT: cac click spam da nam trong
            // hang doi truoc runnable nay se thay co dangChay con true / nut
            // dang tat nen bi bo qua, thay vi chay them mot luot nua.
            SwingUtilities.invokeLater(() -> {
                dangChay = false;
                btnStart.setEnabled(true);
            });
        }
    }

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
