package thuchanh5;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

/** Bai 5.3.6: client dang nhap FTP mo phong, tai len/tai xuong tap tin. */
public class FtpClient implements Closeable {

    private final Socket socket;
    private final InputStream in;
    private final OutputStream out;
    private volatile boolean daDong;
    private String thuMucGoc;
    private List<String> danhSachGoc = List.of();

    public FtpClient(String host, int port, int timeoutMs) throws IOException {
        if (host == null || host.trim().isEmpty()) {
            throw new UnknownHostException("Chưa nhập địa chỉ Domain");
        }
        socket = new Socket();
        int timeout = Math.max(1000, timeoutMs);
        try {
            socket.connect(new InetSocketAddress(host.trim(), port), timeout);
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

    /** Danh sach muc trong thu muc goc cua server lan nhan duoc gan nhat. */
    public List<String> danhSachGoc() {
        return danhSachGoc;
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
            danhSachGoc = docDanhSach();
            return goc;
        }
        if ("LOI".equals(trangThai)) {
            String thongBao = SocketIO.docDong(in);
            throw new FtpException(thongBao == null ? "Đăng nhập không thành công" : thongBao);
        }
        throw new IOException("Phan hoi khong hop le: " + trangThai);
    }

    public byte[] tai(String duongDan) throws IOException, FtpException {
        if (thuMucGoc == null) {
            throw new FtpException("Chưa đăng nhập");
        }
        SocketIO.ghiDong(out, "DOWNLOAD");
        SocketIO.ghiDong(out, duongDan);
        out.flush();
        String trangThai = SocketIO.docDong(in);
        if ("LOI".equals(trangThai)) {
            String thongBao = SocketIO.docDong(in);
            throw new FtpException(thongBao == null ? "Không tải được tập tin" : thongBao);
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
            throw new IOException("Thiếu dữ liệu tập tin");
        }
        return duLieu;
    }

    /**
     * Tai mot tap tin len thu muc goc cua server.
     * Tra ve danh sach muc o server sau khi tai len (server gui DANHAN kem danh sach).
     */
    public List<String> upload(String tenTapTin, byte[] duLieu) throws IOException, FtpException {
        if (thuMucGoc == null) {
            throw new FtpException("Chưa đăng nhập");
        }
        if (tenTapTin == null || tenTapTin.isBlank()
                || tenTapTin.contains("/") || tenTapTin.contains("\\")
                || tenTapTin.equals(".") || tenTapTin.equals("..")) {
            throw new FtpException("Tên tập tin không hợp lệ");
        }
        SocketIO.ghiDong(out, "UPLOAD");
        SocketIO.ghiDong(out, tenTapTin);
        SocketIO.ghiDong(out, String.valueOf(duLieu.length));
        out.write(duLieu);
        out.flush();
        String trangThai = SocketIO.docDong(in);
        if ("LOI".equals(trangThai)) {
            String thongBao = SocketIO.docDong(in);
            throw new FtpException(thongBao == null ? "Tải lên thất bại" : thongBao);
        }
        if (!"DANHAN".equals(trangThai)) {
            throw new IOException("Phan hoi khong hop le: " + trangThai);
        }
        danhSachGoc = docDanhSach();
        return danhSachGoc;
    }

    private List<String> docDanhSach() throws IOException {
        String demDong = SocketIO.docDong(in);
        if (demDong == null) {
            throw new IOException("Server dong ket noi");
        }
        int n;
        try {
            n = Integer.parseInt(demDong.trim());
        } catch (NumberFormatException e) {
            throw new IOException("So luong muc khong hop le: " + demDong);
        }
        if (n < 0) {
            throw new IOException("So luong muc khong hop le: " + n);
        }
        List<String> ten = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            String t = SocketIO.docDong(in);
            if (t == null) {
                throw new IOException("Server dong ket noi");
            }
            ten.add(t);
        }
        return List.copyOf(ten);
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
