package thuchanh2;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Paths;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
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

/** Bai 2.3.1: ghi phan so vao phanso.dat, doc lai va loc mau so nguyen to. */
public class FrmPhanSo extends JFrame {

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JButton btnDocLoc;
    private JButton btnTaoGhi;
    private JLabel jLabel1;
    private JLabel jLabel2;
    private JScrollPane jScrollPane1;
    private JTextArea txtNoiDung;
    private JTextField txtN;
    private JTextField txtTenFile;
    private final Random random = new Random();
    // End of variables declaration//GEN-END:variables

    public FrmPhanSo() {
        initComponents();
        btnTaoGhi.addActionListener(e -> {
            try {
                int n = Integer.parseInt(txtN.getText().trim());
                List<PhanSo> ds = PhanSoIO.taoVaGhi(Paths.get(txtTenFile.getText().trim()),
                        n, random);
                txtNoiDung.setText("Da ghi " + ds.size() + " phan so:\n" + hienThi(ds));
            } catch (Exception ex) {
                hienLoi(ex);
            }
        });
        btnDocLoc.addActionListener(e -> {
            try {
                List<PhanSo> ds = PhanSoIO.doc(Paths.get(txtTenFile.getText().trim()));
                List<PhanSo> loc = PhanSoIO.locMauNguyenTo(ds);
                txtNoiDung.setText("Doc duoc " + ds.size() + " phan so. "
                        + "Mau so nguyen to (" + loc.size() + "):\n" + hienThi(loc));
            } catch (Exception ex) {
                hienLoi(ex);
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc=" Generated Code ">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new JLabel();
        txtTenFile = new JTextField();
        jLabel2 = new JLabel();
        txtN = new JTextField();
        btnTaoGhi = new JButton();
        btnDocLoc = new JButton();
        jScrollPane1 = new JScrollPane();
        txtNoiDung = new JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Bai 2.3.1 - Phan so va mau so nguyen to");

        jLabel1.setText("Ten file:");

        txtTenFile.setText("phanso.dat");
        txtTenFile.setColumns(14);

        jLabel2.setText("So luong:");

        txtN.setText("20");
        txtN.setColumns(5);

        btnTaoGhi.setText("Tao va ghi phanso.dat");

        btnDocLoc.setText("Doc va loc mau nguyen to");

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
                        .addComponent(txtTenFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTaoGhi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDocLoc)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtTenFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(txtN, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTaoGhi)
                    .addComponent(btnDocLoc))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setSize(Math.max(getWidth(), 720), 340);
        setLocationRelativeTo(null);
    }
    // </editor-fold>//GEN-END:initComponents

    private String hienThi(List<PhanSo> ds) {
        return ds.stream().map(PhanSo::toString).collect(Collectors.joining("  "));
    }

    private void hienLoi(Exception e) {
        JOptionPane.showMessageDialog(this, e.toString(), "Loi",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmPhanSo().setVisible(true));
    }
}
