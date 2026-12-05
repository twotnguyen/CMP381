package thuchanh5;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

/** Bai 5.3.6: client dang nhap FTP mo phong, yeu cau va nhan du lieu tap tin. */
public class FtpClient implements Closeable {

    private final Socket socket;
    private final InputStream in;
    private final OutputStream out;
    private volatile boolean daDong;
    private String thuMucGoc;

    public FtpClient(String host, int port, int timeoutMs) throws IOException {
        socket = new Socket();
        int timeout = Math.max(1000, timeoutMs);
        try {
            socket.connect(new InetSocketAddress(host, port), timeout);
            socket.setSoTimeout(timeout);
            in = socket.getInputStream();
            out = socket.getOutputStream();
        } catch (IOException | IllegalArgumentException e) {
            MultiThreadServer.dongQuiet(socket);
            throw e;
        }
    }

    public String thuMucGoc() {
        return thuMucGoc;
    }

    public String dangNhap(String user, String pass) throws IOException, FtpException {
        SocketIO.ghiDong(out, "DANGNHAP");
        SocketIO.ghiDong(out, user);
        SocketIO.ghiDong(out, pass);
        out.flush();
        String trangThai = SocketIO.docDong(in);
        if ("OK".equals(trangThai)) {
            String goc = SocketIO.docDong(in);
            if (goc == null) {
                throw new IOException("Server dong ket noi");
            }
            thuMucGoc = goc;
            return goc;
        }
        if ("LOI".equals(trangThai)) {
            String thongBao = SocketIO.docDong(in);
            throw new FtpException(thongBao == null ? "Dang nhap khong thanh cong" : thongBao);
        }
        throw new IOException("Phan hoi khong hop le: " + trangThai);
    }

    public byte[] tai(String duongDan) throws IOException, FtpException {
        if (thuMucGoc == null) {
            throw new FtpException("Chua dang nhap");
        }
        SocketIO.ghiDong(out, "TAI");
        SocketIO.ghiDong(out, duongDan);
        out.flush();
        String trangThai = SocketIO.docDong(in);
        if ("LOI".equals(trangThai)) {
            String thongBao = SocketIO.docDong(in);
            throw new FtpException(thongBao == null ? "Khong tai duoc tap tin" : thongBao);
        }
        if (!"OK".equals(trangThai)) {
            throw new IOException("Phan hoi khong hop le: " + trangThai);
        }
        String doDai = SocketIO.docDong(in);
        if (doDai == null) {
            throw new IOException("Server dong ket noi");
        }
        int soByte;
        try {
            soByte = Integer.parseInt(doDai.trim());
        } catch (NumberFormatException e) {
            throw new IOException("Do dai tap tin khong hop le: " + doDai);
        }
        if (soByte < 0) {
            throw new IOException("Do dai tap tin khong hop le: " + soByte);
        }
        byte[] duLieu = in.readNBytes(soByte);
        if (duLieu.length != soByte) {
            throw new IOException("Thieu du lieu tap tin");
        }
        return duLieu;
    }

    public void dong() {
        if (daDong) {
            return;
        }
        daDong = true;
        try {
            SocketIO.ghiDong(out, "THOAT");
            out.flush();
        } catch (IOException e) {
            // Server da dong truoc: bo qua.
        }
        MultiThreadServer.dongQuiet(socket);
    }

    @Override
    public void close() {
        dong();
    }
}
