package thuchanh1;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Form dang ky user moi (Bai 1.2.1 - buoc 5, 6). */
public class FrmDangKyUser extends JFrame {

    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JTextField txtDuongdan = new JTextField(18);
    private final JRadioButton cboRead = new JRadioButton("Read");
    private final JRadioButton cboWrite = new JRadioButton("Write");
    private final JRadioButton cboFull = new JRadioButton("Full", true);

    public FrmDangKyUser() {
        super("Dang ky tai khoan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        addRow(form, g, 0, "Username:", txtUsername);
        addRow(form, g, 1, "Password:", txtPassword);
        addRow(form, g, 2, "Duong dan:", txtDuongdan);

        JPanel quyenPanel = new JPanel();
        ButtonGroup group = new ButtonGroup();
        group.add(cboRead);
        group.add(cboWrite);
        group.add(cboFull);
        quyenPanel.add(cboRead);
        quyenPanel.add(cboWrite);
        quyenPanel.add(cboFull);
        addRow(form, g, 3, "Quyen:", quyenPanel);

        JButton btnDangKy = new JButton("Dang ky");
        JButton btnThoat = new JButton("Thoat");
        JPanel buttons = new JPanel();
        buttons.add(btnDangKy);
        buttons.add(btnThoat);
        g.gridx = 1;
        g.gridy = 4;
        form.add(buttons, g);

        btnDangKy.addActionListener(this::dangKy);
        btnThoat.addActionListener((ActionEvent e) -> dispose());

        add(form, BorderLayout.CENTER);
        pack();
    }

    private void addRow(JPanel panel, GridBagConstraints g, int row, String label, java.awt.Component field) {
        g.gridx = 0;
        g.gridy = row;
        panel.add(new JLabel(label), g);
        g.gridx = 1;
        panel.add(field, g);
    }

    private void dangKy(ActionEvent evt) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String duongdan = txtDuongdan.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nhap username va password!", "Loi",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int quyen;
        if (cboRead.isSelected()) {
            quyen = 0;
        } else if (cboWrite.isSelected()) {
            quyen = 1;
        } else {
            quyen = 2;
        }

        // Dung PreparedStatement thong qua DBAccess.Update
        DBAccess acc = new DBAccess();
        String sql = "INSERT INTO taikhoan (username, password, duongdan, quyen) VALUES ('"
                + escape(username) + "','" + escape(password) + "','" + escape(duongdan)
                + "'," + quyen + ")";
        int kq = acc.Update(sql);
        if (kq != 0) {
            JOptionPane.showMessageDialog(this, "Dang ky User thanh cong!");
            txtUsername.setText("");
            txtPassword.setText("");
            txtDuongdan.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Dang ky that bai!");
        }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("'", "''");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmDangKyUser().setVisible(true));
    }
}
