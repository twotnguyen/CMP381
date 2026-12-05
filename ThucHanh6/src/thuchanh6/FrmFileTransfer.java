package thuchanh6;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Bai 6.3.1: gui va nhan tap tin qua UDP theo kieu FTP. */
public class FrmFileTransfer extends JFrame {

    private final JTextField txtHost = new JTextField("127.0.0.1", 15);
    private final JTextField txtPort = new JTextField("1236", 6);
    private final JTextField txtFile = new JTextField("tep-gui.txt", 25);
    private final JTextField txtThuMuc = new JTextField(".", 25);
    private final JTextField txtKetQua = new JTextField(36);
    private final JButton btnGui = new JButton("Gui file");
    private final JButton btnNhan = new JButton("Nhan file");
    private final JButton btnThoat = new JButton("Thoat");

    private UdpFileReceiver boNhan;
    private Thread luongNhan;

    public FrmFileTransfer() {
        super("Bai 6.3.1 - Gui file qua UDP");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel diaChi = new JPanel(new GridLayout(0, 2, 6, 6));
        diaChi.add(new JLabel("Dia chi may ban:"));
        diaChi.add(txtHost);
        diaChi.add(new JLabel("Port:"));
        diaChi.add(txtPort);

        JPanel guiPanel = new JPanel(new BorderLayout(6, 6));
        guiPanel.setBorder(BorderFactory.createTitledBorder("Gui file"));
        JPanel guiNhap = new JPanel(new GridLayout(0, 2, 6, 6));
        guiNhap.add(new JLabel("File nguon:"));
        guiNhap.add(txtFile);
        guiPanel.add(guiNhap, BorderLayout.CENTER);
        JPanel nutGui = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nutGui.add(btnGui);
        guiPanel.add(nutGui, BorderLayout.SOUTH);

        JPanel nhanPanel = new JPanel(new BorderLayout(6, 6));
        nhanPanel.setBorder(BorderFactory.createTitledBorder("Nhan file"));
        JPanel nhanNhap = new JPanel(new GridLayout(0, 2, 6, 6));
        nhanNhap.add(new JLabel("Thu muc luu:"));
        nhanNhap.add(txtThuMuc);
        nhanPanel.add(nhanNhap, BorderLayout.CENTER);
        JPanel nutNhan = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nutNhan.add(btnNhan);
        nhanPanel.add(nutNhan, BorderLayout.SOUTH);

        JPanel giua = new JPanel(new GridLayout(0, 1, 6, 6));
        giua.add(diaChi);
        giua.add(guiPanel);
        giua.add(nhanPanel);

        JPanel duoi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        duoi.add(new JLabel("Ket qua:"));
        duoi.add(txtKetQua);
        duoi.add(btnThoat);
        txtKetQua.setEditable(false);

        btnGui.addActionListener(e -> guiFile());
        btnNhan.addActionListener(e -> nhanFile());
        btnThoat.addActionListener(e -> dispose());

        setLayout(new BorderLayout(8, 8));
        add(giua, BorderLayout.CENTER);
        add(duoi, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }

    private void guiFile() {
        try {
            int cong = Integer.parseInt(txtPort.getText().trim());
            Path nguon = Paths.get(txtFile.getText().trim());
            int soByte = UdpFileSender.gui(nguon, txtHost.getText().trim(), cong, 3000);
            txtKetQua.setText("Da gui " + soByte + " byte");
        } catch (NumberFormatException e) {
            txtKetQua.setText("Loi: port khong hop le");
        } catch (InvalidPathException e) {
            txtKetQua.setText("Loi: duong dan file khong hop le");
        } catch (IOException e) {
            txtKetQua.setText("Loi: " + e.getMessage());
        }
    }

    private void nhanFile() {
        if (luongNhan != null && luongNhan.isAlive()) {
            txtKetQua.setText("Dang nhan file...");
            return;
        }
        int cong;
        Path thuMuc;
        try {
            cong = Integer.parseInt(txtPort.getText().trim());
            thuMuc = Paths.get(txtThuMuc.getText().trim());
        } catch (NumberFormatException e) {
            txtKetQua.setText("Loi: port khong hop le");
            return;
        } catch (InvalidPathException e) {
            txtKetQua.setText("Loi: duong dan thu muc khong hop le");
            return;
        }
        if (boNhan != null) {
            boNhan.close();
            boNhan = null;
        }
        UdpFileReceiver moi;
        try {
            moi = new UdpFileReceiver(cong);
        } catch (IOException e) {
            txtKetQua.setText("Loi: " + e.getMessage());
            return;
        }
        boNhan = moi;
        txtKetQua.setText("Dang cho file o cong " + moi.cong());
        Thread luong = new Thread(() -> {
            try {
                Path file = moi.nhan(thuMuc, 60_000);
                long kichThuoc = Files.size(file);
                SwingUtilities.invokeLater(() -> txtKetQua.setText(
                        "Da nhan " + file.getFileName() + " (" + kichThuoc + " byte)"));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> txtKetQua.setText("Loi: " + e.getMessage()));
            } finally {
                moi.close();
            }
        }, "nhan-file-" + cong);
        luong.setDaemon(true);
        luongNhan = luong;
        luong.start();
    }

    @Override
    public void dispose() {
        if (boNhan != null) {
            boNhan.close();
            boNhan = null;
        }
        if (luongNhan != null) {
            try {
                luongNhan.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            luongNhan = null;
        }
        super.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FrmFileTransfer().setVisible(true));
    }
}
