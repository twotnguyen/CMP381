package thuchanh4;

import java.awt.BorderLayout;
import java.awt.Color;

/** Bai 4.2.2: nhap so banh roi chay nhieu luong cung luc. */
public class FrmMultiBall extends javax.swing.JInternalFrame {

    private Balls balls;

    public FrmMultiBall() {
        initComponents();
        khung.setLayout(new BorderLayout()); // chua panel Balls (400x250) o giua
        btnStart.addActionListener(e -> batDau());
        btnStop.addActionListener(e -> dung());
        btnThoat.addActionListener(e -> dispose());
    }

    @Override
    public void dispose() {
        if (balls != null) {
            balls.dung();
        }
        super.dispose();
    }

    private void batDau() {
        int soBanh;
        try {
            soBanh = Integer.parseInt(txtSoBanh.getText().trim());
        } catch (NumberFormatException e) {
            txtTrangThai.setText("Số banh không hợp lệ");
            return;
        }
        if (soBanh <= 0) {
            txtTrangThai.setText("Số banh không hợp lệ");
            return;
        }
        // Moi lan bam Start la them soBanh banh moi, cac banh dang chay van chay tiep.
        if (balls == null) {
            balls = new Balls(400, 250);
            balls.setBackground(new Color(240, 240, 240));
            khung.add(balls, BorderLayout.CENTER);
        }
        for (int i = 0; i < soBanh; i++) {
            balls.them();
        }
        balls.batDau();
        khung.revalidate();
        khung.repaint();
        txtTrangThai.setText("Đã khởi động " + balls.soBanh() + " banh");
    }

    private void dung() {
        if (balls == null) {
            txtTrangThai.setText("Chưa có banh");
            return;
        }
        balls.dung();
        txtTrangThai.setText("Đã dừng " + balls.soBanh() + " banh");
    }

    public int soBanh() {
        return balls == null ? 0 : balls.soBanh();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnStart;
    private javax.swing.JButton btnStop;
    private javax.swing.JButton btnThoat;
    private javax.swing.JPanel khung;
    private javax.swing.JLabel lblSoBanh;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTextField txtSoBanh;
    private javax.swing.JTextField txtTrangThai;
    // End of variables declaration//GEN-END:variables

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblSoBanh = new javax.swing.JLabel();
        txtSoBanh = new javax.swing.JTextField();
        btnStart = new javax.swing.JButton();
        btnStop = new javax.swing.JButton();
        btnThoat = new javax.swing.JButton();
        khung = new javax.swing.JPanel();
        lblTrangThai = new javax.swing.JLabel();
        txtTrangThai = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setClosable(true);
        setTitle("Bài 4.2.2 - MultiThread: nhiều banh");

        lblSoBanh.setText("Số banh:");

        txtSoBanh.setColumns(6);
        txtSoBanh.setText("3");

        btnStart.setText("Start");

        btnStop.setText("Stop");

        btnThoat.setText("Thoát");

        khung.setBackground(new java.awt.Color(240, 240, 240));

        lblTrangThai.setText("Trạng thái:");

        txtTrangThai.setEditable(false);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(khung, javax.swing.GroupLayout.DEFAULT_SIZE, 400, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblSoBanh)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtSoBanh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSoBanh)
                    .addComponent(txtSoBanh, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnStart)
                    .addComponent(btnStop)
                    .addComponent(btnThoat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(khung, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTrangThai)
                    .addComponent(txtTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
}
