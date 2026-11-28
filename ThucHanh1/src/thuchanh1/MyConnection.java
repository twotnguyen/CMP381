package thuchanh1;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Lop chua ket noi toi CSDL quanlytaikhoan.
 * Dung MariaDB JDBC Driver (tuong thich giao thuc MySQL).
 */
public class MyConnection {

    // MariaDB 3.x: org.mariadb.jdbc.Driver
    // MySQL Connector 5.x (neu co jar): com.mysql.jdbc.Driver
    private static final String DRIVER = "org.mariadb.jdbc.Driver";
    private static final String URL =
            "jdbc:mariadb://localhost:3306/quanlytaikhoan?user=qltk&password=qltk123&useUnicode=true&characterEncoding=utf8";

    public Connection getConnection() {
        try {
            Class.forName(DRIVER);
            Connection con = DriverManager.getConnection(URL);
            System.out.println("Ket noi CSDL thanh cong: " + con.getCatalog());
            return con;
        } catch (ClassNotFoundException | SQLException ex) {
            JOptionPane.showMessageDialog(null, ex.toString(), "Loi ket noi CSDL",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
