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
import javax.swing.SwingUtilities;

/** Bai 2.1: nhap duong dan, loc ten file va chon thu muc bang JFileChooser. */
public class FrmDanhSachFile extends JFrame {

    private final JTextField txtPath = new JTextField(24);
    private final JTextField txtLoc = new JTextField(8);
    private final DefaultListModel<String> model = new DefaultListModel<>();
    private final JFileChooser fcPath = new JFileChooser();

    public FrmDanhSachFile() {
        super("Bai 2.1 - Liet ke danh sach file");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JButton btnLietKe = new JButton("Liet ke danh sach file");
        JButton btnChon = new JButton("Chon duong dan");
        btnLietKe.addActionListener(e -> lietKe());
        btnChon.addActionListener(e -> chonDuongDan());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Nhap duong dan:"));
        top.add(txtPath);
        top.add(new JLabel("Loc:"));
        top.add(txtLoc);
        top.add(btnLietKe);
        top.add(btnChon);

        setLayout(new BorderLayout(5, 5));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(new JList<>(model)), BorderLayout.CENTER);
        setSize(640, 380);
        setLocationRelativeTo(null);
    }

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
