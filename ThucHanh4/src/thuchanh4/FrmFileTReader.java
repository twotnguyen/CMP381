package thuchanh4;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.SwingUtilities;

/** Bai 4.3.2: 3 luong FileTReader doc 3 tap tin so1.txt..so3.txt. */
public class FrmFileTReader extends javax.swing.JInternalFrame {

    private final AtomicBoolean dangChay = new AtomicBoolean(false);

    public FrmFileTReader() {
        initComponents();
        btnDoc.addActionListener(e -> doc());
        btnThoat.addActionListener(e -> dispose());
    }

    private void doc() {
        if (!dangChay.compareAndSet(false, true)) {
            txtTrangThai.setText("Đang đọc...");
            return;
        }
        // join() cac luong doc o luong canh, khong chan EDT.
        new Thread(() -> {
            try {
                List<FileTReader> readers = new ArrayList<>();
                Thread[] threads = new Thread[3];
                for (int i = 0; i < 3; i++) {
                    FileTReader reader = new FileTReader(Paths.get("so" + (i + 1) + ".txt"));
                    readers.add(reader);
                    threads[i] = new Thread(reader, "FileTReader-" + (i + 1));
                    threads[i].start();
                }
                for (Thread t : threads) {
                    t.join();
                }
                int tong = readers.stream().mapToInt(r -> r.docDuoc().size()).sum();
                SwingUtilities.invokeLater(() -> txtTrangThai.setText("Đọc được " + tong + " dòng"));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                SwingUtilities.invokeLater(() -> txtTrangThai.setText("Lỗi: đọc file bị ngắt"));
            } finally {
                dangChay.set(false);
            }
        }, "FrmFileTReader-doc").start();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnDoc;
    private javax.swing.JButton btnThoat;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnDoc = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 4.3.2 - FileTReader: 3 luồng đọc file");

        btnDoc.setText("Đọc 3 file");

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
                        .addComponent(btnDoc)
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
                    .addComponent(btnDoc)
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
