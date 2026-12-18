package thuchanh4;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;

/** Bai 4.3.3: 3 luong ghi va 1 luong doc cung dongbo.txt, khoa theo tung dong. */
public class FrmDongBo extends javax.swing.JInternalFrame {

    private static final int SO_DONG_MOI_LUONG = 20;

    private final AtomicBoolean dangChay = new AtomicBoolean(false);

    public FrmDongBo() {
        initComponents();
        btnChay.addActionListener(e -> chay());
        btnThoat.addActionListener(e -> dispose());
    }

    private void chay() {
        if (!dangChay.compareAndSet(false, true)) {
            txtTrangThai.setText("Đang chạy đồng bộ...");
            return;
        }
        // join() o luong canh, khong chan EDT.
        new Thread(() -> {
            Path file = Paths.get("dongbo.txt");
            try {
                Files.deleteIfExists(file);
            } catch (IOException e) {
                dangChay.set(false);
                SwingUtilities.invokeLater(() -> txtTrangThai.setText("Lỗi: " + e));
                return;
            }
            FileSync sync = new FileSync();
            AtomicBoolean vietXong = new AtomicBoolean(false);
            AtomicBoolean coDongLoi = new AtomicBoolean(false);
            AtomicLong soDongDoc = new AtomicLong();
            AtomicReference<RuntimeException> loiGhi = new AtomicReference<>();
            Thread docThread = new Thread(() -> {
                while (true) {
                    // Doc co truoc snapshot: neu co da bat thi snapshot nay bat dau sau
                    // khi writer join xong nen chac chan thay du file cuoi cung.
                    boolean daVietXong = vietXong.get();
                    for (String s : sync.doc(file)) {
                        soDongDoc.incrementAndGet();
                        if (!s.matches("w[0-2]-[0-9]+")) {
                            coDongLoi.set(true);
                        }
                    }
                    if (daVietXong) {
                        break;
                    }
                    try {
                        Thread.sleep(5);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }, "SyncReader");
            docThread.start();
            try {
                Thread[] threads = new Thread[3];
                for (int i = 0; i < 3; i++) {
                    String tienTo = "w" + i;
                    threads[i] = new Thread(() -> {
                        try {
                            sync.ghi(file, tienTo, SO_DONG_MOI_LUONG);
                        } catch (RuntimeException e) {
                            loiGhi.compareAndSet(null, e);
                        }
                    }, "SyncWriter-" + tienTo);
                    threads[i].start();
                }
                for (Thread t : threads) {
                    t.join();
                }
                vietXong.set(true);
                docThread.join();
                List<String> cuoi = sync.doc(file);
                RuntimeException loi = loiGhi.get();
                String thongBao;
                if (loi != null) {
                    thongBao = "Lỗi: " + loi.getMessage();
                } else if (coDongLoi.get()) {
                    thongBao = "Lỗi: đọc trúng dòng chưa hoàn chỉnh";
                } else {
                    thongBao = "Đã ghi " + cuoi.size() + " dòng, đọc đồng bộ "
                            + soDongDoc.get() + " dòng";
                }
                SwingUtilities.invokeLater(() -> txtTrangThai.setText(thongBao));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                vietXong.set(true);
                SwingUtilities.invokeLater(() -> txtTrangThai.setText("Lỗi: đồng bộ bị ngắt"));
            } finally {
                dangChay.set(false);
            }
        }, "FrmDongBo-chay").start();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnChay;
    private javax.swing.JButton btnThoat;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnChay = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 4.3.3 - Đồng bộ đọc/ghi cùng tập tin");

        btnChay.setText("Chạy đồng bộ");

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
                        .addComponent(btnChay)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTrangThai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTrangThai, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnChay)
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
