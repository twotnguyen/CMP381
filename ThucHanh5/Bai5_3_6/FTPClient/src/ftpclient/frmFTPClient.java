package ftpclient;

import java.awt.Dimension;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.DefaultListModel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Bai 5.3.6: giao dien FTP Client (khop hinh trang 69 cua giao trinh).
 * Ket noi toi FTPServer (cong 10000), dang nhap, duyet thu muc client (Browse),
 * upload (up) va download tap tin kem hien thi noi dung va luu phia client.
 */
public class frmFTPClient extends javax.swing.JFrame {

    public static final int PORT = 10000;

    private final int port;
    private final JFileChooser fchPath = new JFileChooser();
    private final AtomicBoolean dangXuLy = new AtomicBoolean(false);
    private Socket s;
    private InputStream in;
    private OutputStream out;
    private boolean daDangNhap;
    private Path clientDir;

    public frmFTPClient() {
        this(PORT);
    }

    public frmFTPClient(int port) {
        this.port = port;
        initComponents();
        fchPath.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
    }

    @Override
    public void dispose() {
        dongKetNoi();
        super.dispose();
    }

    public void datThuMucClient(Path thuMuc) {
        if (thuMuc == null || !Files.isDirectory(thuMuc)) {
            JOptionPane.showMessageDialog(this, "Sai đường dẫn!", "Lỗi", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Đường dẫn sai!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String[] ten = Arrays.stream(dsFile).map(File::getName).sorted().toArray(String[]::new);
        DefaultListModel<String> dm = new DefaultListModel<>();
        for (String filename : ten) {
            dm.addElement(filename);
        }
        this.lstClientPath.setModel(dm);
        this.validate();
    }

    private void updateFolderServer(String[] danhSach) {
        DefaultListModel<String> dm = new DefaultListModel<>();
        for (String filename : danhSach) {
            dm.addElement(filename);
        }
        this.lstPath.setModel(dm);
        this.validate();
    }

    private void datTrangThaiNut(boolean choPhep) {
        jButton1.setEnabled(choPhep);
        jButton2.setEnabled(choPhep);
        jButton3.setEnabled(choPhep);
        jButton4.setEnabled(choPhep);
    }

    private void dongKetNoi() {
        if (s != null) {
            try {
                if (out != null) {
                    ghiDong(out, "THOAT");
                    out.flush();
                }
            } catch (IOException e) {
            }
            try {
                s.close();
            } catch (IOException e) {
            }
            s = null;
            in = null;
            out = null;
            daDangNhap = false;
        }
    }

    private String[] docDanhSachServer(InputStream is) throws IOException {
        String nStr = docDong(is);
        if (nStr == null) {
            throw new IOException("Server đóng kết nối");
        }
        int n = Integer.parseInt(nStr.trim());
        String[] ds = new String[n];
        for (int i = 0; i < n; i++) {
            String name = docDong(is);
            if (name == null) {
                throw new IOException("Thiếu danh sách tập tin từ server");
            }
            ds[i] = name;
        }
        return ds;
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

    private static String docDong(InputStream is) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        int b;
        while ((b = is.read()) != -1) {
            if (b == '\n') {
                break;
            }
            if (b != '\r') {
                bo.write(b);
            }
        }
        if (b == -1 && bo.size() == 0) {
            return null;
        }
        return bo.toString(StandardCharsets.UTF_8);
    }

    private static void ghiDong(OutputStream os, String dong) throws IOException {
        os.write(dong.getBytes(StandardCharsets.UTF_8));
        os.write('\n');
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        txtDomain = new javax.swing.JTextField();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel2 = new javax.swing.JLabel();
        txtUser = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        txtPass = new javax.swing.JPasswordField();
        jButton2 = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jSplitPane1 = new javax.swing.JSplitPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        lstClientPath = new javax.swing.JList<>();
        jScrollPane2 = new javax.swing.JScrollPane();
        lstPath = new javax.swing.JList<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FTP Client");

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        jLabel1.setText("Domain:");

        txtDomain.setColumns(16);
        txtDomain.setText("Localhost");

        jButton3.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        jButton3.setText("up");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        jButton4.setText("download");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        jLabel2.setText("user");

        txtUser.setColumns(28);

        jButton1.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        jButton1.setText("Login");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        jLabel3.setText("Pass");

        txtPass.setColumns(28);

        jButton2.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        jButton2.setText("Browse");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        jLabel4.setText("Client's Folder");

        jLabel5.setFont(new java.awt.Font("SansSerif", 1, 12)); // NOI18N
        jLabel5.setText("Server Folder");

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
                .addComponent(jLabel1)
                .addGap(28, 28, 28)
                .addComponent(txtDomain, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(24, 24, 24)
                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(74, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3))
                .addGap(28, 28, 28)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtUser)
                    .addComponent(txtPass))
                .addGap(24, 24, 24)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE)
                    .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 90, Short.MAX_VALUE))
                .addGap(16, 16, 16))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSplitPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 596, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addGap(84, 84, 84)
                        .addComponent(jLabel5)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtDomain, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton3)
                    .addComponent(jButton4))
                .addGap(10, 10, 10)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtUser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1))
                .addGap(6, 6, 6)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtPass, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel5))
                .addGap(4, 4, 4)
                .addComponent(jSplitPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // Nut Login
        if (!dangXuLy.compareAndSet(false, true)) {
            return;
        }
        String domain = this.txtDomain.getText().trim();
        String user = this.txtUser.getText().trim();
        String pass = new String(this.txtPass.getPassword());
        if (domain.isEmpty()) {
            dangXuLy.set(false);
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Domain!",
                    "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        datTrangThaiNut(false);
        dongKetNoi();
        new Thread(() -> {
            try {
                InetAddress ia = InetAddress.getByName(domain);
                Socket moi = new Socket(ia, port);
                moi.setSoTimeout(5000);
                InputStream is = moi.getInputStream();
                OutputStream os = moi.getOutputStream();
                ghiDong(os, "DANGNHAP");
                ghiDong(os, user);
                ghiDong(os, pass);
                os.flush();
                String res = docDong(is);
                if ("1".equals(res)) {
                    String[] ds = docDanhSachServer(is);
                    s = moi;
                    in = is;
                    out = os;
                    daDangNhap = true;
                    SwingUtilities.invokeLater(() -> {
                        updateFolderServer(ds);
                        dangXuLy.set(false);
                        datTrangThaiNut(true);
                        JOptionPane.showMessageDialog(this, "Đăng nhập thành công");
                    });
                } else {
                    String msg = docDong(is);
                    moi.close();
                    SwingUtilities.invokeLater(() -> {
                        dangXuLy.set(false);
                        datTrangThaiNut(true);
                        JOptionPane.showMessageDialog(this,
                                msg == null ? "Đăng nhập không thành công" : msg,
                                "Lỗi đăng nhập", JOptionPane.ERROR_MESSAGE);
                    });
                }
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    dangXuLy.set(false);
                    datTrangThaiNut(true);
                    JOptionPane.showMessageDialog(this, ex.toString(),
                            "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "FTPClient-login").start();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // Nut Browse
        fchPath.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fchPath.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                datThuMucClient(fchPath.getSelectedFile().getCanonicalFile().toPath());
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, e.toString(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // Nut up (Upload)
        if (!daDangNhap || s == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng đăng nhập FTP Server trước!",
                    "Chưa đăng nhập", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (clientDir == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng bấm Browse chọn thư mục Client trước!",
                    "Chưa chọn thư mục", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String fileName = this.lstClientPath.getSelectedValue();
        if (fileName == null || fileName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tập tin trong Client's Folder!",
                    "Chưa chọn tập tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Path nguon = clientDir.resolve(fileName);
        if (!Files.isRegularFile(nguon)) {
            JOptionPane.showMessageDialog(this, "Mục đã chọn không phải tập tin: " + fileName,
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!dangXuLy.compareAndSet(false, true)) {
            return;
        }
        datTrangThaiNut(false);
        new Thread(() -> {
            try {
                byte[] data = Files.readAllBytes(nguon);
                ghiDong(out, "UPLOAD");
                ghiDong(out, fileName);
                ghiDong(out, String.valueOf(data.length));
                out.write(data);
                out.flush();
                String status = docDong(in);
                if ("DANHAN".equals(status)) {
                    String[] dsMoi = docDanhSachServer(in);
                    SwingUtilities.invokeLater(() -> {
                        updateFolderServer(dsMoi);
                        dangXuLy.set(false);
                        datTrangThaiNut(true);
                        JOptionPane.showMessageDialog(this, "Đã gửi tập tin thành công");
                    });
                } else {
                    String err = docDong(in);
                    SwingUtilities.invokeLater(() -> {
                        dangXuLy.set(false);
                        datTrangThaiNut(true);
                        JOptionPane.showMessageDialog(this,
                                err == null ? "Gửi tập tin thất bại" : err,
                                "Lỗi", JOptionPane.ERROR_MESSAGE);
                    });
                }
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    dangXuLy.set(false);
                    datTrangThaiNut(true);
                    JOptionPane.showMessageDialog(this, "Lỗi tải lên: " + e.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "FTPClient-upload").start();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // Nut download
        if (!daDangNhap || s == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng đăng nhập FTP Server trước!",
                    "Chưa đăng nhập", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String fileName = this.lstPath.getSelectedValue();
        if (fileName == null || fileName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn tập tin trong Server Folder!",
                    "Chưa chọn tập tin", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (clientDir == null) {
            jButton2ActionPerformed(evt);
            if (clientDir == null) {
                return;
            }
        }
        if (!dangXuLy.compareAndSet(false, true)) {
            return;
        }
        datTrangThaiNut(false);
        Path dichDir = clientDir;
        new Thread(() -> {
            try {
                ghiDong(out, "DOWNLOAD");
                ghiDong(out, fileName);
                out.flush();
                String status = docDong(in);
                if ("OK".equals(status)) {
                    int len = Integer.parseInt(docDong(in).trim());
                    byte[] data = in.readNBytes(len);
                    if (data.length != len) {
                        throw new IOException("Thiếu dữ liệu tập tin tải về");
                    }
                    Path fileDich = dichDir.resolve(fileName);
                    Files.write(fileDich, data);
                    ghiDong(out, "DANHAN");
                    out.flush();
                    String noiDung = new String(data, StandardCharsets.UTF_8);
                    SwingUtilities.invokeLater(() -> {
                        capNhatClientFolder();
                        dangXuLy.set(false);
                        datTrangThaiNut(true);
                        hienThiKetQuaTai(fileName, fileDich, data.length, noiDung);
                    });
                } else {
                    String err = docDong(in);
                    SwingUtilities.invokeLater(() -> {
                        dangXuLy.set(false);
                        datTrangThaiNut(true);
                        JOptionPane.showMessageDialog(this,
                                err == null ? "Tải tập tin thất bại" : err,
                                "Lỗi", JOptionPane.ERROR_MESSAGE);
                    });
                }
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    dangXuLy.set(false);
                    datTrangThaiNut(true);
                    JOptionPane.showMessageDialog(this, "Lỗi tải tập tin: " + ex.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "FTPClient-download").start();
    }//GEN-LAST:event_jButton4ActionPerformed

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new frmFTPClient().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSplitPane jSplitPane1;
    private javax.swing.JList<String> lstClientPath;
    private javax.swing.JList<String> lstPath;
    private javax.swing.JTextField txtDomain;
    private javax.swing.JPasswordField txtPass;
    private javax.swing.JTextField txtUser;
    // End of variables declaration//GEN-END:variables
}
