package thuchanh5;

import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

/**
 * Bai 5.3.6: server FTP mo phong, lang nghe va xu ly tuan tu tung client.
 * Giao thuc: DANGNHAP/user/pass, sau do TAI/duongdan hoac THOAT.
 */
public class FtpServer implements Closeable {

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
            guiLoi(out, "Lenh khong hop le");
            return;
        }
        String user = SocketIO.docDong(in);
        String pass = SocketIO.docDong(in);
        if (user == null || pass == null) {
            return;
        }
        String duongDanGoc = xacThuc.xacThuc(user, pass);
        if (duongDanGoc == null) {
            guiLoi(out, "Dang nhap khong thanh cong");
            return;
        }
        File thuMucGoc;
        try {
            thuMucGoc = new File(duongDanGoc).getCanonicalFile();
        } catch (IOException e) {
            guiLoi(out, "Thu muc goc khong hop le");
            return;
        }
        if (!thuMucGoc.isDirectory()) {
            guiLoi(out, "Thu muc goc khong ton tai");
            return;
        }
        SocketIO.ghiDong(out, "OK");
        SocketIO.ghiDong(out, thuMucGoc.getPath());
        out.flush();

        while (dangChay) {
            String yeuCau = SocketIO.docDong(in);
            if (yeuCau == null || "THOAT".equals(yeuCau)) {
                return;
            }
            if (!"TAI".equals(yeuCau)) {
                guiLoi(out, "Lenh khong hop le");
                continue;
            }
            String duongDan = SocketIO.docDong(in);
            if (duongDan == null) {
                return;
            }
            taiTapTin(thuMucGoc, duongDan, out);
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
            guiLoi(out, "Khong doc duoc tap tin: " + duongDan);
            return;
        }
        SocketIO.ghiDong(out, "OK");
        SocketIO.ghiDong(out, String.valueOf(duLieu.length));
        out.write(duLieu);
        out.flush();
    }

    private static File giaiQuyet(File thuMucGoc, String duongDan) throws FtpException {
        if (duongDan == null || duongDan.isBlank()) {
            throw new FtpException("Duong dan khong hop le");
        }
        if (new File(duongDan).isAbsolute()) {
            throw new FtpException("Duong dan khong hop le");
        }
        try {
            File tapTin = new File(thuMucGoc, duongDan).getCanonicalFile();
            if (!tapTin.toPath().startsWith(thuMucGoc.toPath())) {
                throw new FtpException("Duong dan khong hop le");
            }
            if (!tapTin.exists()) {
                throw new FtpException("Khong tim thay tap tin: " + duongDan);
            }
            if (!tapTin.isFile()) {
                throw new FtpException("Khong phai tap tin: " + duongDan);
            }
            return tapTin;
        } catch (IOException e) {
            throw new FtpException("Duong dan khong hop le");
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
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 10000;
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
