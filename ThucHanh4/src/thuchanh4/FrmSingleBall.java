package thuchanh4;

/** Bai 4.2.1: SingleThread - chi mot banh va mot luong chay tai mot thoi diem. */
public class FrmSingleBall extends javax.swing.JInternalFrame {

    private Ball banh;

    public FrmSingleBall() {
        initComponents();
        san.setLayout(null); // canvas dung toa do tuyet doi nhu sach (Ball tu setBounds)
        btnStart.addActionListener(e -> batDau());
        btnStop.addActionListener(e -> dung());
        btnThoat.addActionListener(e -> dispose());
    }

    @Override
    public void dispose() {
        if (banh != null) {
            banh.dung();
        }
        super.dispose();
    }

    private void batDau() {
        if (banh != null) {
            // Dang co banh: bam Start lai khong tao them banh/luong thu hai.
            txtTrangThai.setText("Đã khởi động 1 banh");
            return;
        }
        int chieuRong = san.getWidth() > 0 ? san.getWidth() : 400;
        int chieuCao = san.getHeight() > 0 ? san.getHeight() : 260;
        banh = new Ball(10, 10, 3, 2, chieuRong, chieuCao, 20);
        san.add(banh);
        banh.batDau();
        txtTrangThai.setText("Đã khởi động 1 banh");
    }

    private void dung() {
        if (banh == null) {
            txtTrangThai.setText("Đã dừng 0 banh");
            return;
        }
        banh.dung();
        san.remove(banh);
        banh = null;
        san.repaint();
        txtTrangThai.setText("Đã dừng 1 banh");
    }

    public int soBanh() {
        return banh == null ? 0 : 1;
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
