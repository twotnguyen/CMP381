package thuchanh5;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

/**
 * Bai 5.3.6: server FTP mo phong, lang nghe va xu ly tuan tu tung client.
 * Giao thuc theo sach: DANGNHAP -> tra thu muc goc + danh sach;
 * UPLOAD/DOWNLOAD theo ten tuong doi; THOAT dung phien.
 * Khac code mau trong sach: moi lan truyen deu gui do dai truoc
 * va doc dung so byte do dai do, khong dung available().
 */
public class FtpServer implements Closeable {

    /** Cong mac dinh theo sach (5.3.6). */
    public static final int PORT = 10000;

    private final ServerSocket serverSocket;
    private final FtpXacThuc xacThuc;
    private final Thread luong;
    private volatile boolean dangChay = true;
    private volatile boolean daDong;
    private volatile Socket khachHienTai;

    public FtpServer(int port, FtpXacThuc xacThuc) throws IOException {
        this.xacThuc = Objects.requireNonNull(xacThuc, "xacThuc");
        this.serverSocket = new ServerSocket();
        this.serverSocket.setReuseAddress(true);
        this.serverSocket.bind(new InetSocketAddress(port));
        this.luong = new Thread(this::vongLap, "FtpServer-" + serverSocket.getLocalPort());
        this.luong.setDaemon(true);
    }

    public int port() {
        return serverSocket.getLocalPort();
    }

    public synchronized void batDau() {
        if (!luong.isAlive() && dangChay) {
            luong.start();
        }
    }

    private void vongLap() {
        while (dangChay) {
            Socket khach;
            try {
                khach = serverSocket.accept();
            } catch (IOException e) {
                break;
            }
            khachHienTai = khach;
            try {
                if (!dangChay) {
                    break;
                }
                xuLyKhach(khach);
            } catch (IOException | RuntimeException e) {
                // Client loi: dong ket noi nay va tiep tuc cho client ke tiep.
            } finally {
                MultiThreadServer.dongQuiet(khach);
                khachHienTai = null;
            }
        }
    }

    private void xuLyKhach(Socket khach) throws IOException {
        InputStream in = khach.getInputStream();
        OutputStream out = khach.getOutputStream();

        String lenh = SocketIO.docDong(in);
        if (!"DANGNHAP".equals(lenh)) {
            guiLoi(out, "Lệnh không hợp lệ");
            return;
        }
        String user = SocketIO.docDong(in);
        String pass = SocketIO.docDong(in);
        if (user == null || pass == null) {
            return;
        }
        String duongDanGoc = xacThuc.xacThuc(user, pass);
        if (duongDanGoc == null) {
            guiLoi(out, "Đăng nhập không thành công");
            return;
        }
        File thuMucGoc;
        try {
            thuMucGoc = new File(duongDanGoc).getCanonicalFile();
        } catch (IOException e) {
            guiLoi(out, "Thư mục gốc không hợp lệ");
            return;
        }
        if (!thuMucGoc.isDirectory()) {
            guiLoi(out, "Thư mục gốc không tồn tại");
            return;
        }
        SocketIO.ghiDong(out, "OK");
        SocketIO.ghiDong(out, thuMucGoc.getPath());
        guiDanhSach(out, thuMucGoc);
        out.flush();

        while (dangChay) {
            String yeuCau = SocketIO.docDong(in);
            if (yeuCau == null || "THOAT".equals(yeuCau)) {
                return;
            }
            if ("TAI".equals(yeuCau) || "DOWNLOAD".equals(yeuCau)) {
                String duongDan = SocketIO.docDong(in);
                if (duongDan == null) {
                    return;
                }
                taiTapTin(thuMucGoc, duongDan, out);
            } else if ("UPLOAD".equals(yeuCau)) {
                String tenTapTin = SocketIO.docDong(in);
                if (tenTapTin == null) {
                    return;
                }
                if (!uploadTapTin(thuMucGoc, tenTapTin, in, out)) {
                    return;
                }
            } else {
                guiLoi(out, "Lệnh không hợp lệ");
            }
        }
    }

    private static void taiTapTin(File thuMucGoc, String duongDan, OutputStream out)
            throws IOException {
        File tapTin;
        try {
            tapTin = giaiQuyet(thuMucGoc, duongDan);
        } catch (FtpException e) {
            guiLoi(out, e.getMessage());
            return;
        }
        byte[] duLieu;
        try {
            duLieu = Files.readAllBytes(tapTin.toPath());
        } catch (IOException e) {
            guiLoi(out, "Không đọc được tập tin: " + duongDan);
            return;
        }
        SocketIO.ghiDong(out, "OK");
        SocketIO.ghiDong(out, String.valueOf(duLieu.length));
        out.write(duLieu);
        out.flush();
    }

    /** Tra ve false neu phien phai dong (het du lieu o muc giao thuc). */
    private static boolean uploadTapTin(File thuMucGoc, String tenTapTin,
            InputStream in, OutputStream out) throws IOException {
        String doDaiDong = SocketIO.docDong(in);
        if (doDaiDong == null) {
            return false;
        }
        long doDai;
        try {
            doDai = Long.parseLong(doDaiDong.trim());
        } catch (NumberFormatException e) {
            guiLoi(out, "Độ dài tập tin không hợp lệ");
            return true;
        }
        if (doDai < 0) {
            guiLoi(out, "Độ dài tập tin không hợp lệ");
            return true;
        }
        // Luon doc het du lieu client da gui truoc khi kiem tra ten: neu tu choi
        // truoc khi doc thi stream se lech pha cho cac lenh ke tiep.
        Path tam = Files.createTempFile(thuMucGoc.toPath(), ".ftp-upload-", ".tmp");
        boolean daChuyen = false;
        try {
            try (OutputStream fileOut = Files.newOutputStream(tam)) {
                byte[] buf = new byte[8192];
                long conLai = doDai;
                while (conLai > 0) {
                    int doc = in.read(buf, 0, (int) Math.min(buf.length, conLai));
                    if (doc == -1) {
                        throw new IOException("Thiếu dữ liệu tập tin tải lên");
                    }
                    fileOut.write(buf, 0, doc);
                    conLai -= doc;
                }
            }
            File tapTin;
            try {
                tapTin = giaiQuyetUpload(thuMucGoc, tenTapTin);
            } catch (FtpException e) {
                guiLoi(out, e.getMessage());
                return true;
            }
            try {
                Files.move(tam, tapTin.toPath(), StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tam, tapTin.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            daChuyen = true;
            SocketIO.ghiDong(out, "DANHAN");
            guiDanhSach(out, thuMucGoc);
            out.flush();
            return true;
        } finally {
            if (!daChuyen) {
                Files.deleteIfExists(tam);
            }
        }
    }

    private static void guiDanhSach(OutputStream out, File thuMucGoc) throws IOException {
        File[] ds = thuMucGoc.listFiles();
        String[] ten = ds == null ? new String[0]
                : Arrays.stream(ds).map(File::getName).sorted().toArray(String[]::new);
        SocketIO.ghiDong(out, String.valueOf(ten.length));
        for (String t : ten) {
            SocketIO.ghiDong(out, t);
        }
    }

    private static File giaiQuyet(File thuMucGoc, String duongDan) throws FtpException {
        if (duongDan == null || duongDan.isBlank()) {
            throw new FtpException("Đường dẫn không hợp lệ");
        }
        if (new File(duongDan).isAbsolute()) {
            throw new FtpException("Đường dẫn không hợp lệ");
        }
        try {
            File tapTin = new File(thuMucGoc, duongDan).getCanonicalFile();
            if (!tapTin.toPath().startsWith(thuMucGoc.toPath())) {
                throw new FtpException("Đường dẫn không hợp lệ");
            }
            if (!tapTin.exists()) {
                throw new FtpException("Không tìm thấy tập tin: " + duongDan);
            }
            if (!tapTin.isFile()) {
                throw new FtpException("Không phải tập tin: " + duongDan);
            }
            return tapTin;
        } catch (IOException e) {
            throw new FtpException("Đường dẫn không hợp lệ");
        }
    }

    private static File giaiQuyetUpload(File thuMucGoc, String tenTapTin) throws FtpException {
        if (tenTapTin == null || tenTapTin.isBlank()
                || tenTapTin.contains("/") || tenTapTin.contains("\\")
                || tenTapTin.equals(".") || tenTapTin.equals("..")) {
            throw new FtpException("Tên tập tin không hợp lệ");
        }
        try {
            File tapTin = new File(thuMucGoc, tenTapTin).getCanonicalFile();
            if (!tapTin.toPath().startsWith(thuMucGoc.toPath())) {
                throw new FtpException("Tên tập tin không hợp lệ");
            }
            if (tapTin.exists() && !tapTin.isFile()) {
                throw new FtpException("Không phải tập tin: " + tenTapTin);
            }
            return tapTin;
        } catch (IOException e) {
            throw new FtpException("Tên tập tin không hợp lệ");
        }
    }

    private static void guiLoi(OutputStream out, String thongBao) throws IOException {
        SocketIO.ghiDong(out, "LOI");
        SocketIO.ghiDong(out, thongBao);
        out.flush();
    }

    public void dong() {
        if (daDong) {
            return;
        }
        daDong = true;
        dangChay = false;
        MultiThreadServer.dongQuiet(serverSocket);
        MultiThreadServer.dongQuiet(khachHienTai);
        if (luong.isAlive() && luong != Thread.currentThread()) {
            try {
                luong.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Chay FTP server doc lap: java thuchanh5.FtpServer [cong]. */
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : PORT;
        try (FtpServer server = new FtpServer(port, new FtpAuthDatabase())) {
            server.batDau();
            System.out.println("FTP server dang chay tren cong " + server.port());
            new CountDownLatch(1).await();
        }
    }

    @Override
    public void close() {
        dong();
    }
}
