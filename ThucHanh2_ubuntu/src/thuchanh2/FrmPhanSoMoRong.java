package thuchanh2;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/** Bai mo rong 1: hien thi danh sach phan so va loc mau so nguyen to. */
public class FrmPhanSoMoRong extends JFrame {

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JButton btnAction;
    private JButton btnHienThi;
    private JLabel lblDanhSach;
    private JLabel lblNguyenTo;
    private JScrollPane scrollDanhSach;
    private JScrollPane scrollNguyenTo;
    private JTextArea txtDanhSach;
    private JTextArea txtNguyenTo;
    private final Random random = new Random();
    private List<PhanSo> danhSach = new ArrayList<>();
    // End of variables declaration//GEN-END:variables

    public FrmPhanSoMoRong() {
        initComponents();
        btnHienThi.addActionListener(e -> hienThiDanhSach());
        btnAction.addActionListener(e -> locMauNguyenTo());
    }

    private void hienThiDanhSach() {
        danhSach = PhanSoIO.taoNgauNhien(10, 13, random);
        txtDanhSach.setText(noiDung(danhSach));
        txtDanhSach.setCaretPosition(0);
        txtNguyenTo.setText("");
    }

    private void locMauNguyenTo() {
        if (danhSach.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hay bam Hien Thi truoc!", "Thong bao",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        txtNguyenTo.setText(noiDung(PhanSoIO.locMauNguyenTo(danhSach)));
        txtNguyenTo.setCaretPosition(0);
    }

    private String noiDung(List<PhanSo> ds) {
        return ds.stream().map(PhanSo::toString).collect(Collectors.joining("\n"));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc=" Generated Code ">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblDanhSach = new JLabel();
        lblNguyenTo = new JLabel();
        btnHienThi = new JButton();
        btnAction = new JButton();
        scrollDanhSach = new JScrollPane();
        txtDanhSach = new JTextArea();
        scrollNguyenTo = new JScrollPane();
        txtNguyenTo = new JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Bai mo rong 1 - Phan so co mau so nguyen to");

        lblDanhSach.setText("<html><b>Danh sách phân số</b></html>");

        lblNguyenTo.setText("<html><b>Phân số có mẫu số nguyên tố :</b></html>");

        btnHienThi.setText("Hiển Thị");

        btnAction.setText("Action");

        txtDanhSach.setColumns(22);
        txtDanhSach.setRows(16);
        txtDanhSach.setEditable(false);
        txtDanhSach.setLineWrap(false);
        scrollDanhSach.setViewportView(txtDanhSach);

        txtNguyenTo.setColumns(22);
        txtNguyenTo.setRows(16);
        txtNguyenTo.setEditable(false);
        txtNguyenTo.setLineWrap(false);
        scrollNguyenTo.setViewportView(txtNguyenTo);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDanhSach, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHienThi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(scrollDanhSach, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 190, 190)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNguyenTo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAction, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(scrollNguyenTo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDanhSach, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNguyenTo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHienThi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAction, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(scrollDanhSach, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                    .addComponent(scrollNguyenTo, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE))
                .addContainerGap())
        );

        pack();
        setSize(Math.max(getWidth(), 900), 620);
        setLocationRelativeTo(null);
    }
    // </editor-fold>//GEN-END:initComponents

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmPhanSoMoRong().setVisible(true));
    }
}
