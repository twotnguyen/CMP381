package thuchanh1;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

/**
 * Lop truy xuat CSDL dung chung cho cac form.
 */
public class DBAccess {

    private final Connection con;

    public DBAccess() {
        con = new MyConnection().getConnection();
    }

    public Connection getConnection() {
        return con;
    }

    /** Thuc thi INSERT/UPDATE/DELETE. Tra ve so dong bi anh huong. */
    public int Update(String sql) {
        int ketqua = 0;
        if (con == null) {
            return ketqua;
        }
        try (Statement st = con.createStatement()) {
            ketqua = st.executeUpdate(sql);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.toString(), "Loi", JOptionPane.ERROR_MESSAGE);
        }
        return ketqua;
    }

    /** Thuc thi SELECT. Tra ve ResultSet, null neu loi. */
    public ResultSet Query(String sql) {
        if (con == null) {
            return null;
        }
        try {
            Statement st = con.createStatement();
            return st.executeQuery(sql);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, e.toString(), "Loi", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
