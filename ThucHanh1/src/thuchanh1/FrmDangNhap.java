package thuchanh1;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Form dang nhap (Bai 1.2.1 - buoc 7, 8). */
public class FrmDangNhap extends JFrame {

    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);

    public FrmDangNhap() {
        super("Dang nhap");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        g.gridy = 0;
        form.add(new JLabel("Username:"), g);
        g.gridx = 1;
        form.add(txtUsername, g);

        g.gridx = 0;
        g.gridy = 1;
        form.add(new JLabel("Password:"), g);
        g.gridx = 1;
        form.add(txtPassword, g);

        JButton btnDangNhap = new JButton("Dang nhap");
        JButton btnThoat = new JButton("Thoat");
        JPanel buttons = new JPanel();
        buttons.add(btnDangNhap);
        buttons.add(btnThoat);
        g.gridx = 1;
        g.gridy = 2;
        form.add(buttons, g);

        btnDangNhap.addActionListener(this::dangNhap);
        btnThoat.addActionListener((ActionEvent e) -> dispose());

        add(form, BorderLayout.CENTER);
        pack();
    }

    private void dangNhap(ActionEvent evt) {
        try {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());

            DBAccess acc = new DBAccess();
            String sql = "SELECT * FROM taikhoan WHERE username='" + escape(username)
                    + "' AND password='" + escape(password) + "'";
            ResultSet rs = acc.Query(sql);
            if (rs != null && rs.next()) {
                int quyen = rs.getInt("quyen");
                JOptionPane.showMessageDialog(this,
                        "Dang nhap thanh cong!\nQuyen: " + tenQuyen(quyen));
            } else {
                JOptionPane.showMessageDialog(this, "Dang nhap that bai!");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, e.toString(), "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String tenQuyen(int quyen) {
        return switch (quyen) {
            case 0 -> "Read";
            case 1 -> "Write";
            case 2 -> "Full";
            default -> "Khong xac dinh";
        };
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("'", "''");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmDangNhap().setVisible(true));
    }
}
