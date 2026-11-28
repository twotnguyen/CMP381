package thuchanh1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Phien ban ket noi SQL Server (Bai 1.2.2 - buoc 7, trang 25 cua PDF).
 * Muon dung: doi trong FrmDangKyUser / FrmDangNhap tu
 *   new MyConnection()  thanh  new MyConnectionSQLServer()
 * va add sqljdbc.jar vao Library cua project (thay vi MariaDB jar).
 */
public class MyConnectionSQLServer {

    private static final String DRIVER = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

    // <ten database> = quanlytaikhoan, <username>/<password> = user vua tao trong SQL Server
    private static final String URL =
            "jdbc:sqlserver://localhost\\SQLEXPRESS:1433;databaseName=quanlytaikhoan;"
            + "user=qltk;password=qltk123";

    public Connection getConnection() {
        try {
            Class.forName(DRIVER);
            Connection con = DriverManager.getConnection(URL);
            System.out.println("Ket noi SQL Server thanh cong: " + con.getCatalog());
            return con;
        } catch (ClassNotFoundException | SQLException ex) {
            JOptionPane.showMessageDialog(null, ex.toString(), "Loi ket noi SQL Server",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
