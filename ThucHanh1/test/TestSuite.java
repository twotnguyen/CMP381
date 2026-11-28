package thuchanh1;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import thuchanh1.DBAccess;
import thuchanh1.MyConnection;

/**
 * Test tu dong cho Bai 1 (khong can GUI).
 * Chay:  java -cp build/classes:lib/mariadb-java-client-3.5.2.jar thuchanh1.TestSuite
 * (build/classes la thu muc javac xuat ra; co the thay bang duong dan build cua ban)
 */
public class TestSuite {

    static int pass = 0, fail = 0;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS" : "FAIL") + " - " + name);
        if (ok) pass++;
        else fail++;
    }

    public static void main(String[] args) throws SQLException {
        System.out.println("=== BAI 1 TEST SUITE ===");

        Connection c = new MyConnection().getConnection();
        check("MyConnection.getConnection() khong null", c != null);
        check("Catalog = quanlytaikhoan", c != null && "quanlytaikhoan".equals(c.getCatalog()));

        DBAccess db = new DBAccess();

        // Dang ky: them 1 user test
        String u = "testuser_" + System.currentTimeMillis();
        int ins = db.Update("INSERT INTO taikhoan VALUES ('" + u + "','matkhau','/home/test',2)");
        check("Dang ky (INSERT) thanh cong", ins == 1);

        // Dang nhap dung
        ResultSet rs = db.Query("SELECT * FROM taikhoan WHERE username='" + u
                + "' AND password='matkhau'");
        check("Dang nhap dung -> co row", rs != null && rs.next());

        // Dang nhap sai
        ResultSet wrong = db.Query("SELECT * FROM taikhoan WHERE username='" + u
                + "' AND password='sai'");
        check("Dang nhap sai password -> khong co row", wrong == null || !wrong.next());

        // Du lieu mau van con
        ResultSet dup = db.Query("SELECT COUNT(*) FROM taikhoan WHERE username='nguyenvana'");
        check("Du lieu mau nguyenvana van ton tai",
                dup != null && dup.next() && dup.getInt(1) == 1);

        // Cleanup
        int del = db.Update("DELETE FROM taikhoan WHERE username='" + u + "'");
        check("Cleanup user test", del == 1);

        System.out.println("=== KET QUA: " + pass + " pass, " + fail + " fail ===");
        if (fail > 0) System.exit(1);
    }
}
