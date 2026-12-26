package thuchanh5;

import java.awt.Dimension;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.DefaultListModel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Bai 5.3.6: giao dien FTP Client (khop hinh trang 69 cua giao trinh).
 * Ho tro dang nhap (Login), chon thu muc client (Browse), tai len (up),
 * tai xuong (download) kem hien thi du lieu va luu tap tin phia client.
 */
public class FrmFtpClient extends javax.swing.JInternalFrame {

    private final int congMacDinh;
    private final AtomicBoolean dangXuLy = new AtomicBoolean(false);
    private final JFileChooser fchPath = new JFileChooser();
    private FtpClient client;
    private Path clientDir;

    public FrmFtpClient() {
        this(FtpServer.PORT);
    }

    public FrmFtpClient(int congMacDinh) {
        this.congMacDinh = congMacDinh;
        initComponents();
        fchPath.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        btnLogin.addActionListener(e -> dangNhap());
        btnBrowse.addActionListener(e -> chonThuMucClient());
        btnUp.addActionListener(e -> uploadTapTin());
        btnDownload.addActionListener(e -> downloadTapTin());
    }

    @Override
    public void dispose() {
        dongClient();
        super.dispose();
    }

    /** Chon thu muc client bang duong dan (tien cho kiem thu va cap nhat danh sach). */
    public void datThuMucClient(Path thuMuc) {
        if (thuMuc == null || !Files.isDirectory(thuMuc)) {
            JOptionPane.showMessageDialog(this, "Sai đường dẫn thư mục!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        clientDir = thuMuc.toAbsolutePath().normalize();
        capNhatClientFolder();
    }

    private void capNhatClientFolder() {
        if (clientDir == null) {
            return;
        }
        File[] dsFile = clientDir.toFile().listFiles();
        if (dsFile == null) {
            JOptionPane.showMessageDialog(this, "Đường dẫn sai!",
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String[] ten = Arrays.stream(dsFile).map(File::getName).sorted().toArray(String[]::new);
        DefaultListModel<String> dm = new DefaultListModel<>();
        for (String filename : ten) {
            dm.addElement(filename);
        }
        lstClientPath.setModel(dm);
        validate();
    }

    private void capNhatServerFolder(List<String> danhSach) {
        DefaultListModel<String> dm = new DefaultListModel<>();
        for (String filename : danhSach) {
            dm.addElement(filename);
        }
        lstPath.setModel(dm);
        validate();
    }

    private void datTrangThaiNut(boolean choPhep) {
        btnLogin.setEnabled(choPhep);
        btnBrowse.setEnabled(choPhep);
        btnUp.setEnabled(choPhep);
        btnDownload.setEnabled(choPhep);
    }

    private void dangNhap() {
        if (!dangXuLy.compareAndSet(false, true)) {
            return;
        }
        String domain = txtDomain.getText().trim();
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (domain.isEmpty()) {
            dangXuLy.set(false);
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Domain!",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        datTrangThaiNut(false);
        dongClient();
        new Thread(() -> {
            FtpClient moi = null;
            try {
                TcpChatService.HostPort dich = TcpChatService.phanTichDiaChi(domain, congMacDinh);
                moi = new FtpClient(dich.host, dich.port, 5000);
                moi.dangNhap(user, pass);
                List<String> ds = moi.danhSachGoc();
                client = moi;
                SwingUtilities.invokeLater(() -> {
                    capNhatServerFolder(ds);
                    dangXuLy.set(false);
                    datTrangThaiNut(true);
                    JOptionPane.showMessageDialog(this, "Đăng nhập thành công");
                });
            } catch (FtpException e) {
                if (moi != null) {
                    moi.dong();
                }
                SwingUtilities.invokeLater(() -> {
                    dangXuLy.set(false);
                    datTrangThaiNut(true);
                    JOptionPane.showMessageDialog(this, e.getMessage(),
                            "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
                });
            } catch (IOException | IllegalArgumentException e) {
                if (moi != null) {
                    moi.dong();
                }
                SwingUtilities.invokeLater(() -> {
                    dangXuLy.set(false);
                    datTrangThaiNut(true);
                    JOptionPane.showMessageDialog(this, "Lỗi kết nối: " + e.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "FrmFtpClient-login").start();
    }

    private void chonThuMucClient() {
        fchPath.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fchPath.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                datThuMucClient(fchPath.getSelectedFile().getCanonicalFile().toPath());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void uploadTapTin() {
        if (client == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng đăng nhập FTP Server trước!",
                    "Chưa đăng nhập", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (clientDir == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn thư mục Client (Browse) trước!",
                    "Chưa chọn thư mục", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String fileName = lstClientPath.getSelectedValue();
        if (fileName == null || fileName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn một tập tin trong Client's Folder để tải lên!",
                    "Chưa chọn tập tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Path fileNguon = clientDir.resolve(fileName);
        if (!Files.isRegularFile(fileNguon)) {
            JOptionPane.showMessageDialog(this,
                    "Mục đã chọn không phải tập tin: " + fileName,
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!dangXuLy.compareAndSet(false, true)) {
            return;
        }
        datTrangThaiNut(false);
        FtpClient phien = client;
        new Thread(() -> {
            try {
                byte[] duLieu = Files.readAllBytes(fileNguon);
                List<String> dsMoi = phien.upload(fileName, duLieu);
                SwingUtilities.invokeLater(() -> {
                    capNhatServerFolder(dsMoi);
                    dangXuLy.set(false);
                    datTrangThaiNut(true);
                    JOptionPane.showMessageDialog(this, "Đã gửi tập tin thành công");
                });
            } catch (FtpException | IOException e) {
                SwingUtilities.invokeLater(() -> {
                    dangXuLy.set(false);
                    datTrangThaiNut(true);
                    JOptionPane.showMessageDialog(this, "Gửi tập tin thất bại: " + e.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "FrmFtpClient-upload").start();
    }

    private void downloadTapTin() {
        if (client == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng đăng nhập FTP Server trước!",
                    "Chưa đăng nhập", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String fileName = lstPath.getSelectedValue();
        if (fileName == null || fileName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng chọn một tập tin trong Server Folder để tải xuống!",
                    "Chưa chọn tập tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (clientDir == null) {
            chonThuMucClient();
            if (clientDir == null) {
                return;
            }
        }
        if (!dangXuLy.compareAndSet(false, true)) {
            return;
        }
        datTrangThaiNut(false);
        FtpClient phien = client;
        Path thuMucDich = clientDir;
        new Thread(() -> {
            try {
                byte[] duLieu = phien.tai(fileName);
                Path fileDich = thuMucDich.resolve(fileName);
                Files.write(fileDich, duLieu);
                String noiDung = new String(duLieu, StandardCharsets.UTF_8);
                SwingUtilities.invokeLater(() -> {
                    capNhatClientFolder();
                    dangXuLy.set(false);
                    datTrangThaiNut(true);
                    hienThiKetQuaTai(fileName, fileDich, duLieu.length, noiDung);
                });
            } catch (FtpException | IOException e) {
                SwingUtilities.invokeLater(() -> {
                    dangXuLy.set(false);
                    datTrangThaiNut(true);
                    JOptionPane.showMessageDialog(this, "Lỗi tải tập tin: " + e.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "FrmFtpClient-download").start();
    }

    private void hienThiKetQuaTai(String tenFile, Path fileDich, int soByte, String noiDung) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        String tomTat = noiDung.length() > 4000
                ? noiDung.substring(0, 4000) + "\n... (đã rút gọn hiển thị)"
                : noiDung;
        area.setText("Tập tin: " + tenFile
                + "\nKích thước: " + soByte + " byte"
                + "\nĐã lưu tại: " + fileDich.toAbsolutePath()
                + "\n\n--- Nội dung tập tin ---\n" + tomTat);
        area.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(420, 220));
        JOptionPane.showMessageDialog(this, scroll,
                "Đã tải tập tin thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    private void dongClient() {
        if (client != null) {
            client.dong();
            client = null;
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblDomain = new javax.swing.JLabel();
        txtDomain = new javax.swing.JTextField();
        btnUp = new javax.swing.JButton();
        btnDownload = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        lblUser = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        btnLogin = new javax.swing.JButton();
        lblPass = new javax.swing.JLabel();
        txtPass = new javax.swing.JPasswordField();
        btnBrowse = new javax.swing.JButton();
        lblClientFolder = new javax.swing.JLabel();
        lblServerFolder = new javax.swing.JLabel();
        jSplitPane1 = new javax.swing.JSplitPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        lstClientPath = new javax.swing.JList<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        lstPath = new javax.swing.JList<>();

        setClosable(true);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Bài 5.3.6 - FTP Client");

        lblDomain.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblDomain.setText("Domain:");

        txtDomain.setColumns(16);
        txtDomain.setText("Localhost");

        btnUp.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnUp.setText("up");

        btnDownload.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnDownload.setText("download");

        lblUser.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblUser.setText("user");

        txtUser.setColumns(28);

        btnLogin.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnLogin.setText("Login");

        lblPass.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblPass.setText("Pass");

        txtPass.setColumns(28);

        btnBrowse.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        btnBrowse.setText("Browse");

        lblClientFolder.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblClientFolder.setText("Client's Folder");

        lblServerFolder.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        lblServerFolder.setText("Server Folder");

        jSplitPane1.setDividerLocation(165);

        lstClientPath.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = {  };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane1.setViewportView(lstClientPath);

        jSplitPane1.setLeftComponent(jScrollPane1);

        lstPath.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = {  };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane2.setViewportView(lstPath);

        jSplitPane1.setRightComponent(jScrollPane2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1)
            .addGroup(layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(lblDomain)
                .addGap(28, 28, 28)
                .addComponent(txtDomain, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(btnUp, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(btnDownload, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(74, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblUser)
                    .addComponent(lblPass))
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtUser)
                    .addComponent(txtPass))
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnLogin, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE)
                    .addComponent(btnBrowse, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE))
                .addGap(16, 16, 16))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSplitPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 596, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblClientFolder)
                        .addGap(84, 84, 84)
                        .addComponent(lblServerFolder)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDomain)
                    .addComponent(txtDomain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnUp)
                    .addComponent(btnDownload))
                .addGap(10, 10, 10)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUser)
                    .addComponent(txtUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLogin))
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblPass)
                    .addComponent(txtPass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBrowse))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblClientFolder)
                    .addComponent(lblServerFolder))
                .addGap(4, 4, 4)
                .addComponent(jSplitPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBrowse;
    private javax.swing.JButton btnDownload;
    private javax.swing.JButton btnLogin;
    private javax.swing.JButton btnUp;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSplitPane jSplitPane1;
    private javax.swing.JLabel lblClientFolder;
    private javax.swing.JLabel lblDomain;
    private javax.swing.JLabel lblPass;
    private javax.swing.JLabel lblServerFolder;
    private javax.swing.JLabel lblUser;
    private javax.swing.JList<String> lstClientPath;
    private javax.swing.JList<String> lstPath;
    private javax.swing.JTextField txtDomain;
    private javax.swing.JPasswordField txtPass;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
