package thuchanh2;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Paths;
import java.util.Random;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** Bai 2.2: ghi/doc day so ngau nhien o hai che do, hien thi ket qua. */
public class FrmFileIO extends JFrame {

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JButton btnDocNhiPhan;
    private JButton btnDocVanBan;
    private JButton btnGhiNhiPhan;
    private JButton btnGhiVanBan;
    private JLabel jLabel1;
    private JLabel jLabel2;
    private JScrollPane jScrollPane1;
    private JTextArea txtNoiDung;
    private JTextField txtFileName;
    private JTextField txtN;
    private final Random random = new Random();
    // End of variables declaration//GEN-END:variables

    public FrmFileIO() {
        initComponents();
        btnGhiNhiPhan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.ghiNhiPhan(Paths.get(txtFileName.getText().trim()),
                        soLuong(), random))));
        btnDocNhiPhan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.docNhiPhan(Paths.get(txtFileName.getText().trim())))));
        btnGhiVanBan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.ghiVanBan(Paths.get(txtFileName.getText().trim()),
                        soLuong(), random))));
        btnDocVanBan.addActionListener(e -> thucThi(() -> SoNgauNhienIO.hienThi(
                SoNgauNhienIO.docVanBan(Paths.get(txtFileName.getText().trim())))));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc=" Generated Code ">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new JLabel();
        txtFileName = new JTextField();
        jLabel2 = new JLabel();
        txtN = new JTextField();
        btnGhiNhiPhan = new JButton();
        btnDocNhiPhan = new JButton();
        btnGhiVanBan = new JButton();
        btnDocVanBan = new JButton();
        jScrollPane1 = new JScrollPane();
        txtNoiDung = new JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Bai 2.2 - Thao tac voi file");

        jLabel1.setText("Ten file:");

        txtFileName.setText("so.dat");
        txtFileName.setColumns(16);

        jLabel2.setText("So luong n:");

        txtN.setText("20");
        txtN.setColumns(5);

        btnGhiNhiPhan.setText("Ghi file nhi phan");

        btnDocNhiPhan.setText("Doc file nhi phan");

        btnGhiVanBan.setText("Ghi file van ban");

        btnDocVanBan.setText("Doc file van ban");

        txtNoiDung.setColumns(20);
        txtNoiDung.setRows(12);
        txtNoiDung.setEditable(false);
        txtNoiDung.setLineWrap(true);
        jScrollPane1.setViewportView(txtNoiDung);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtFileName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGhiNhiPhan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDocNhiPhan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnGhiVanBan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDocVanBan)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtFileName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(txtN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnGhiNhiPhan)
                    .addComponent(btnDocNhiPhan)
                    .addComponent(btnGhiVanBan)
                    .addComponent(btnDocVanBan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setSize(Math.max(getWidth(), 760), 340);
        setLocationRelativeTo(null);
    }
    // </editor-fold>//GEN-END:initComponents

    private int soLuong() {
        return Integer.parseInt(txtN.getText().trim());
    }

    private void thucThi(HanhDong hanhDong) {
        try {
            txtNoiDung.setText(hanhDong.chay());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.toString(), "Loi",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private interface HanhDong {
        String chay() throws Exception;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmFileIO().setVisible(true));
    }
}
