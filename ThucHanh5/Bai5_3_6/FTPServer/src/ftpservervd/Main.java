package ftpservervd;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

/**
 * Bai 5.3.6: FTP Server tuan tu (xu ly tung client mot thoi diem theo giao trinh).
 * Cong mac dinh: 10000; tai khoan mau: tu / tu; thu muc mac dinh: ~/cmp381-ftp
 * (tu dong tao thu muc va tap tin mau hello.txt neu chua co).
 */
public class Main {

    // Khai bao cac hang trong giao thuc giao tiep (theo giao trinh trang 66-78)
    public static final int DANGNHAP = 1;
    public static final int KHONGLALENH = 0;
    public static final int DANGNHAPKHONGTHANHCONG = 0;
    public static final int DANGNHAPTHANHCONG = 1;
    public static final int THOAT = 2;
    public static final int UPLOAD = 3;
    public static final int DOWNLOAD = 4;

    public static final int PORT = 10000;

    public static int laLenh(String cmd) {
        if ("DANGNHAP".equals(cmd)) {
            return DANGNHAP;
        }
        if ("UPLOAD".equals(cmd)) {
            return UPLOAD;
        }
        if ("DOWNLOAD".equals(cmd)) {
            return DOWNLOAD;
        }
        if ("THOAT".equals(cmd)) {
            return THOAT;
        }
        return KHONGLALENH;
    }

    public static void main(String[] args) {
        String userA = "tu";
        String passA = "tu";
        Path rootPath = args.length > 0
                ? Paths.get(args[0])
                : Paths.get(System.getProperty("user.home"), "cmp381-ftp");
        int port = args.length > 1 ? Integer.parseInt(args[1]) : PORT;

        try {
            Files.createDirectories(rootPath);
            Path sample = rootPath.resolve("hello.txt");
            if (!Files.exists(sample)) {
                Files.writeString(sample, "Xin chào từ FTP Server (Bài 5.3.6)!\n",
                        StandardCharsets.UTF_8);
            }
            chayServer(port, userA, passA, rootPath.toFile().getCanonicalFile());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void chayServer(int port, String userA, String passA, File rootDir)
            throws IOException {
        try (ServerSocket s = new ServerSocket(port)) {
            System.out.println("FTP Server dang lang nghe cong " + s.getLocalPort()
                    + " | Thu muc goc: " + rootDir.getAbsolutePath());
            while (true) {
                try (Socket newS = s.accept()) {
                    xuLyClient(newS, userA, passA, rootDir);
                } catch (IOException e) {
                    System.out.println("Client ngat ket noi: " + e.getMessage());
                }
            }
        }
    }

    static void xuLyClient(Socket newS, String userA, String passA, File rootDir)
            throws IOException {
        InputStream in = newS.getInputStream();
        OutputStream out = newS.getOutputStream();
        boolean daDangNhap = false;
        boolean lap = true;

        while (lap) {
            String cmd = docDong(in);
            if (cmd == null) {
                break;
            }
            switch (laLenh(cmd)) {
                case DANGNHAP: {
                    String user = docDong(in);
                    String pass = docDong(in);
                    if (user == null || pass == null) {
                        lap = false;
                        break;
                    }
                    if (user.equals(userA) && pass.equals(passA)) {
                        daDangNhap = true;
                        ghiDong(out, String.valueOf(DANGNHAPTHANHCONG));
                        traThuMucClient(rootDir, out);
                    } else {
                        daDangNhap = false;
                        ghiDong(out, String.valueOf(DANGNHAPKHONGTHANHCONG));
                        ghiDong(out, "Đăng nhập không thành công");
                        out.flush();
                    }
                    break;
                }
                case UPLOAD: {
                    if (!daDangNhap) {
                        ghiDong(out, "LOI");
                        ghiDong(out, "Chưa đăng nhập");
                        out.flush();
                        break;
                    }
                    String fileName = docDong(in);
                    String doDaiStr = docDong(in);
                    if (fileName == null || doDaiStr == null) {
                        lap = false;
                        break;
                    }
                    long doDai;
                    try {
                        doDai = Long.parseLong(doDaiStr.trim());
                    } catch (NumberFormatException e) {
                        ghiDong(out, "LOI");
                        ghiDong(out, "Độ dài tập tin không hợp lệ");
                        out.flush();
                        break;
                    }
                    if (doDai < 0) {
                        ghiDong(out, "LOI");
                        ghiDong(out, "Độ dài tập tin không hợp lệ");
                        out.flush();
                        break;
                    }
                    // Luon doc het payload vao file tam truoc khi kiem tra ten de giu dong bo stream.
                    Path tam = Files.createTempFile(rootDir.toPath(), ".ftp-up-", ".tmp");
                    boolean daLuu = false;
                    try {
                        try (OutputStream fos = Files.newOutputStream(tam)) {
                            byte[] buf = new byte[8192];
                            long conLai = doDai;
                            while (conLai > 0) {
                                int n = in.read(buf, 0, (int) Math.min(buf.length, conLai));
                                if (n == -1) {
                                    throw new IOException("Thiếu dữ liệu tập tin tải lên");
                                }
                                fos.write(buf, 0, n);
                                conLai -= n;
                            }
                        }
                        File target = giaiQuyetTenUpload(rootDir, fileName);
                        if (target == null) {
                            ghiDong(out, "LOI");
                            ghiDong(out, "Tên tập tin không hợp lệ: " + fileName);
                            out.flush();
                            break;
                        }
                        try {
                            Files.move(tam, target.toPath(), StandardCopyOption.REPLACE_EXISTING,
                                    StandardCopyOption.ATOMIC_MOVE);
                        } catch (AtomicMoveNotSupportedException e) {
                            Files.move(tam, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        }
                        daLuu = true;
                        ghiDong(out, "DANHAN");
                        traThuMucClient(rootDir, out);
                    } finally {
                        if (!daLuu) {
                            Files.deleteIfExists(tam);
                        }
                    }
                    break;
                }
                case DOWNLOAD: {
                    if (!daDangNhap) {
                        ghiDong(out, "LOI");
                        ghiDong(out, "Chưa đăng nhập");
                        out.flush();
                        break;
                    }
                    String fileNameD = docDong(in);
                    if (fileNameD == null) {
                        lap = false;
                        break;
                    }
                    File target = giaiQuyetTenDownload(rootDir, fileNameD);
                    if (target == null || !target.isFile()) {
                        ghiDong(out, "LOI");
                        ghiDong(out, "Không tìm thấy tập tin: " + fileNameD);
                        out.flush();
                        break;
                    }
                    byte[] data = Files.readAllBytes(target.toPath());
                    ghiDong(out, "OK");
                    ghiDong(out, String.valueOf(data.length));
                    out.write(data);
                    out.flush();
                    String ack = docDong(in);
                    if ("DANHAN".equals(ack)) {
                        System.out.println("Da gui tap tin thanh cong: " + fileNameD);
                    }
                    break;
                }
                case THOAT:
                    lap = false;
                    break;
                default:
                    ghiDong(out, "LOI");
                    ghiDong(out, "Lệnh không hợp lệ");
                    out.flush();
                    break;
            }
        }
    }

    static void traThuMucClient(File dir, OutputStream out) throws IOException {
        File[] dsFile = dir.listFiles();
        String[] ten = dsFile == null ? new String[0]
                : Arrays.stream(dsFile).map(File::getName).sorted().toArray(String[]::new);
        ghiDong(out, String.valueOf(ten.length));
        for (String name : ten) {
            ghiDong(out, name);
        }
        out.flush();
    }

    private static File giaiQuyetTenUpload(File rootDir, String fileName) throws IOException {
        if (fileName == null || fileName.isBlank()
                || fileName.contains("/") || fileName.contains("\\")
                || fileName.equals(".") || fileName.equals("..")) {
            return null;
        }
        File f = new File(rootDir, fileName).getCanonicalFile();
        if (!f.toPath().startsWith(rootDir.toPath())) {
            return null;
        }
        if (f.exists() && !f.isFile()) {
            return null;
        }
        return f;
    }

    private static File giaiQuyetTenDownload(File rootDir, String fileName) throws IOException {
        if (fileName == null || fileName.isBlank() || new File(fileName).isAbsolute()) {
            return null;
        }
        File f = new File(rootDir, fileName).getCanonicalFile();
        if (!f.toPath().startsWith(rootDir.toPath())) {
            return null;
        }
        return f;
    }

    static String docDong(InputStream in) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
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

    static void ghiDong(OutputStream out, String dong) throws IOException {
        out.write(dong.getBytes(StandardCharsets.UTF_8));
        out.write('\n');
    }
}
