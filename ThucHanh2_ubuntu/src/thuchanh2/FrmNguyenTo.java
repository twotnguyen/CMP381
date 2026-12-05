package thuchanh2;

import java.nio.file.Paths;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai mo rong 2: liet ke day so, luu/doc cac so nguyen to ra nguyento.txt. */
public class FrmNguyenTo extends JFrame {

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JButton btnDoc;
    private JButton btnList;
    private JButton btnLuu;
    private JButton btnReset;
    private JLabel lblBatDau;
    private JLabel lblKetThuc;
    private JLabel lblTenFile;
    private JScrollPane scrollNguyenTo;
    private JScrollPane scrollSo;
    private JTextArea txtNguyenTo;
    private JTextArea txtSo;
    private JTextField txtBatDau;
    private JTextField txtKetThuc;
    private JTextField txtTenFile;
    // End of variables declaration//GEN-END:variables

    public FrmNguyenTo() {
        initComponents();
        btnList.addActionListener(e -> lietKe());
        btnReset.addActionListener(e -> reset());
        btnLuu.addActionListener(e -> luuNguyenTo());
        btnDoc.addActionListener(e -> docNguyenTo());
    }

    private void lietKe() {
        try {
            int batDau = docSo(txtBatDau);
            int ketThuc = docSo(txtKetThuc);
            List<Integer> ds = NguyenTo.trongKhoang(batDau, ketThuc);
            txtSo.setText("Số thứ tự từ " + batDau + " và " + ketThuc + " là:\n"
                    + luoi(ds, 5));
            txtSo.setCaretPosition(0);
        } catch (Exception ex) {
            hienLoi(ex);
        }
    }

    private void reset() {
        txtBatDau.setText("10");
        txtKetThuc.setText("100");
        txtTenFile.setText("nguyento.txt");
        txtSo.setText("");
        txtNguyenTo.setText("");
    }

    private void luuNguyenTo() {
        try {
            int batDau = docSo(txtBatDau);
            int ketThuc = docSo(txtKetThuc);
            List<Integer> ds = NguyenTo.trongKhoangNguyenTo(batDau, ketThuc);
            NguyenTo.ghi(Paths.get(txtTenFile.getText().trim()), ds);
            txtNguyenTo.setText(luoi(ds, 6));
            txtNguyenTo.setCaretPosition(0);
        } catch (Exception ex) {
            hienLoi(ex);
        }
    }

    private void docNguyenTo() {
        try {
            List<Integer> ds = NguyenTo.doc(Paths.get(txtTenFile.getText().trim()));
            txtNguyenTo.setText(luoi(ds, 6));
            txtNguyenTo.setCaretPosition(0);
        } catch (Exception ex) {
            hienLoi(ex);
        }
    }

    private int docSo(JTextField field) {
        String giaTri = field.getText().trim();
        if (giaTri.isEmpty()) {
            throw new IllegalArgumentException("Vui long nhap day du so bat dau va ket thuc");
        }
        return Integer.parseInt(giaTri);
    }

    private String luoi(List<Integer> ds, int soCot) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ds.size(); i++) {
            sb.append(ds.get(i));
            if ((i + 1) % soCot == 0 || i == ds.size() - 1) {
                sb.append('\n');
            } else {
                sb.append('\t');
            }
        }
        return sb.toString();
    }

    private void hienLoi(Exception e) {
        JOptionPane.showMessageDialog(this, e.toString(), "Loi",
                JOptionPane.ERROR_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc=" Generated Code ">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblBatDau = new JLabel();
        txtBatDau = new JTextField();
        btnList = new JButton();
        lblKetThuc = new JLabel();
        txtKetThuc = new JTextField();
        btnReset = new JButton();
        scrollSo = new JScrollPane();
        txtSo = new JTextArea();
        lblTenFile = new JLabel();
        txtTenFile = new JTextField();
        btnLuu = new JButton();
        btnDoc = new JButton();
        scrollNguyenTo = new JScrollPane();
        txtNguyenTo = new JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Bai mo rong 2 - So nguyen to");

        lblBatDau.setText("<html><b>Số Bắt Đầu</b></html>");

        txtBatDau.setText("10");
        txtBatDau.setColumns(14);

        btnList.setText("List");

        lblKetThuc.setText("<html><b>Số Kết Thúc</b></html>");

        txtKetThuc.setText("100");
        txtKetThuc.setColumns(14);

        btnReset.setText("Reset");

        txtSo.setColumns(50);
        txtSo.setRows(9);
        txtSo.setEditable(false);
        txtSo.setLineWrap(false);
        txtSo.setTabSize(14);
        scrollSo.setViewportView(txtSo);

        lblTenFile.setText("<html><b>Tên Tập Tin</b></html>");

        txtTenFile.setText("nguyento.txt");
        txtTenFile.setColumns(16);

        btnLuu.setText("Lưu Nguyên Tố");

        btnDoc.setText("Đọc số Nguyên Tố");

        txtNguyenTo.setColumns(50);
        txtNguyenTo.setRows(9);
        txtNguyenTo.setEditable(false);
        txtNguyenTo.setLineWrap(false);
        txtNguyenTo.setTabSize(14);
        scrollNguyenTo.setViewportView(txtNguyenTo);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblBatDau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtBatDau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblKetThuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtKetThuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnList, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(scrollSo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTenFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTenFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLuu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnDoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(scrollNguyenTo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblBatDau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBatDau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnList, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKetThuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtKetThuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReset, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollSo, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTenFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTenFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLuu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDoc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(scrollNguyenTo, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setSize(Math.max(getWidth(), 1000), 720);
        setLocationRelativeTo(null);
    }
    // </editor-fold>//GEN-END:initComponents

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmNguyenTo().setVisible(true));
    }
}
