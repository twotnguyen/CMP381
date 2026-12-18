package thuchanh5;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Bai 5.3.6: xac thuc FTP bang bang taikhoan cua Bai 1. */
public final class FtpAuthDatabase implements FtpXacThuc {

    public static final String URL_MAC_DINH =
            "jdbc:mariadb://127.0.0.1:3306/quanlytaikhoan"
            + "?allowPublicKeyRetrieval=true&useSSL=false";
    public static final String USER_MAC_DINH = "qltk";
    public static final String PASS_MAC_DINH = "qltk123";

    private static final String SQL =
            "SELECT duongdan FROM taikhoan WHERE username = ? AND password = ?";

    private final String url;
    private final String user;
    private final String pass;

    public FtpAuthDatabase() {
        this(System.getProperty("ftp.db.url", URL_MAC_DINH),
                System.getProperty("ftp.db.user", USER_MAC_DINH),
                System.getProperty("ftp.db.password", PASS_MAC_DINH));
    }

    public FtpAuthDatabase(String url, String user, String pass) {
        this.url = url;
        this.user = user;
        this.pass = pass;
    }

    @Override
    public String xacThuc(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        try {
            Class.forName("org.mariadb.jdbc.Driver");
            try (Connection ketNoi = DriverManager.getConnection(url, user, pass);
                    PreparedStatement lenh = ketNoi.prepareStatement(SQL)) {
                lenh.setString(1, username);
                lenh.setString(2, password);
                try (ResultSet ketQua = lenh.executeQuery()) {
                    return ketQua.next() ? ketQua.getString("duongdan") : null;
                }
            }
        } catch (ClassNotFoundException | SQLException e) {
            return null;
        }
    }
}
