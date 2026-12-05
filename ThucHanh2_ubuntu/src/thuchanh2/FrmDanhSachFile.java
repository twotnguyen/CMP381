package thuchanh2;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** Bai 2.1: nhap duong dan, loc ten file va chon thu muc bang JFileChooser. */
public class FrmDanhSachFile extends JFrame {

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JButton btnChon;
    private JButton btnLietKe;
    private JFileChooser fcPath;
    private JLabel jLabel1;
    private JLabel jLabel2;
    private JList<String> jList1;
    private JScrollPane jScrollPane1;
    private JTextField txtLoc;
    private JTextField txtPath;
    private final DefaultListModel<String> model = new DefaultListModel<>();
    // End of variables declaration//GEN-END:variables

    public FrmDanhSachFile() {
        initComponents();
        jList1.setModel(model);
        btnLietKe.addActionListener(e -> lietKe());
        btnChon.addActionListener(e -> chonDuongDan());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc=" Generated Code ">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new JLabel();
        txtPath = new JTextField();
        jLabel2 = new JLabel();
        txtLoc = new JTextField();
        btnLietKe = new JButton();
        btnChon = new JButton();
        jScrollPane1 = new JScrollPane();
        jList1 = new JList<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Bai 2.1 - Liet ke danh sach file");

        jLabel1.setText("Nhap duong dan:");

        txtPath.setColumns(24);

        jLabel2.setText("Loc:");

        txtLoc.setColumns(8);

        btnLietKe.setText("Liet ke danh sach file");

        btnChon.setText("Chon duong dan");

        jList1.setModel(model);
        jScrollPane1.setViewportView(jList1);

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
                        .addComponent(txtPath, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtLoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLietKe)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnChon)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtPath, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(txtLoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLietKe)
                    .addComponent(btnChon))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setSize(Math.max(getWidth(), 640), 400);
        setLocationRelativeTo(null);
    }
    // </editor-fold>//GEN-END:initComponents

    private void lietKe() {
        String path = txtPath.getText();
        if (!FileList.laThuMuc(path)) {
            JOptionPane.showMessageDialog(this, "Duong dan khong phai thu muc!", "Loi",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        model.clear();
        for (String ten : FileList.lietKe(path, txtLoc.getText())) {
            model.addElement(ten);
        }
    }

    private void chonDuongDan() {
        fcPath.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fcPath.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                txtPath.setText(fcPath.getSelectedFile().getCanonicalPath());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, e.toString(), "Loi",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmDanhSachFile().setVisible(true));
    }
}
