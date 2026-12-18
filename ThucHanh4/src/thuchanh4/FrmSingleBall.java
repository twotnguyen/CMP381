package thuchanh4;

import java.util.ArrayList;
import java.util.List;

/** Bai 4.2.1: moi lan bam Start tao them mot banh chay tren luong rieng. */
public class FrmSingleBall extends javax.swing.JInternalFrame {

    private final List<Ball> cacBanh = new ArrayList<>();

    public FrmSingleBall() {
        initComponents();
        san.setLayout(null); // canvas dung toa do tuyet doi nhu sach (Ball tu setBounds)
        btnStart.addActionListener(e -> batDau());
        btnStop.addActionListener(e -> dung());
        btnThoat.addActionListener(e -> dispose());
    }

    @Override
    public void dispose() {
        for (Ball b : cacBanh) {
            b.dung();
        }
        super.dispose();
    }

    private void batDau() {
        int chieuRong = san.getWidth() > 0 ? san.getWidth() : 400;
        int chieuCao = san.getHeight() > 0 ? san.getHeight() : 260;
        Ball b = new Ball(10, 10, 3, 2, chieuRong, chieuCao, 20);
        san.add(b);
        cacBanh.add(b);
        b.batDau();
        txtTrangThai.setText("Đã khởi động " + cacBanh.size() + " banh");
    }

    private void dung() {
        int n = cacBanh.size();
        for (Ball b : cacBanh) {
            b.dung();
        }
        cacBanh.clear();
        san.removeAll();
        san.repaint();
        txtTrangThai.setText("Đã dừng " + n + " banh");
    }

    public int soBanh() {
        return cacBanh.size();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnStart;
    private javax.swing.JButton btnStop;
    private javax.swing.JButton btnThoat;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JPanel san;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        san = new javax.swing.JPanel();
        btnStart = new javax.swing.JButton();
        btnStop = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 4.2.1 - SingleThread: một banh");

        san.setBackground(new java.awt.Color(240, 240, 240));

        btnStart.setText("Start");

        btnStop.setText("Stop");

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
                    .addComponent(san, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnStart)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnStop)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnThoat))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTrangThai)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTrangThai, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(san, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnStart)
                    .addComponent(btnStop)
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
