package thuchanh2;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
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

/** Bai 2.3.2: tach file so nguyen thanh cac mang toi da 100, ghi Mang.txt. */
public class FrmMang extends JFrame {

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JButton btnTach;
    private JLabel jLabel1;
    private JScrollPane jScrollPane1;
    private JTextArea txtNoiDung;
    private JTextField txtTenFile;
    // End of variables declaration//GEN-END:variables

    public FrmMang() {
        initComponents();
        btnTach.addActionListener(e -> {
            try {
                List<int[]> cacMang = MangIO.tach(Paths.get(txtTenFile.getText().trim()));
                MangIO.ghi(Paths.get("Mang.txt"), cacMang);
                txtNoiDung.setText("So mang: " + cacMang.size() + "\n"
                        + Files.readString(Paths.get("Mang.txt"), StandardCharsets.UTF_8));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.toString(), "Loi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc=" Generated Code ">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new JLabel();
        txtTenFile = new JTextField();
        btnTach = new JButton();
        jScrollPane1 = new JScrollPane();
        txtNoiDung = new JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Bai 2.3.2 - Tach file thanh cac mang so nguyen");

        jLabel1.setText("Ten file can tach:");

        txtTenFile.setText("so.txt");
        txtTenFile.setColumns(18);

        btnTach.setText("Tach va ghi Mang.txt");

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
                        .addComponent(btnTach)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtTenFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTach))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setSize(Math.max(getWidth(), 720), 340);
        setLocationRelativeTo(null);
    }
    // </editor-fold>//GEN-END:initComponents

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmMang().setVisible(true));
    }
}
