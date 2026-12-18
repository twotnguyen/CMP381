package thuchanh4;

import java.nio.file.Paths;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;

/** Bai 4.3.1: 3 luong FileTWrite ghi 3 tap tin so1.txt..so3.txt. */
public class FrmFileTWrite extends javax.swing.JInternalFrame {

    private final AtomicBoolean dangChay = new AtomicBoolean(false);

    public FrmFileTWrite() {
        initComponents();
        btnGhi.addActionListener(e -> ghi());
        btnThoat.addActionListener(e -> dispose());
    }

    private void ghi() {
        if (!dangChay.compareAndSet(false, true)) {
            txtTrangThai.setText("Đang ghi...");
            return;
        }
        // join() cac luong ghi o luong canh, khong chan EDT.
        new Thread(() -> {
            try {
                Thread[] threads = new Thread[3];
                AtomicReference<Throwable> loi = new AtomicReference<>();
                for (int i = 0; i < 3; i++) {
                    int so = i + 1;
                    FileTWrite viec = new FileTWrite(Paths.get("so" + so + ".txt"), 10, new Random(so));
                    threads[i] = new Thread(
                            () -> {
                                try {
                                    viec.run();
                                } catch (Throwable ex) {
                                    loi.compareAndSet(null, ex);
                                }
                            },
                            "FileTWrite-" + so);
                    threads[i].start();
                }
                for (Thread t : threads) {
                    t.join();
                }
                Throwable ex = loi.get();
                String thongBao = ex == null ? "Đã ghi 3 file"
                        : "Lỗi: " + (ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage());
                SwingUtilities.invokeLater(() -> txtTrangThai.setText(thongBao));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                SwingUtilities.invokeLater(() -> txtTrangThai.setText("Lỗi: ghi file bị ngắt"));
            } finally {
                dangChay.set(false);
            }
        }, "FrmFileTWrite-ghi").start();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGhi;
    private javax.swing.JButton btnThoat;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnGhi = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 4.3.1 - FileTWrite: 3 luồng ghi file");

        btnGhi.setText("Ghi 3 file");

        btnThoat.setText("Thoát");

        lblTrangThai.setText("Trạng thái:");

        txtTrangThai.setEditable(false);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnGhi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTrangThai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTrangThai, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGhi)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTrangThai)
                    .addComponent(txtTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
