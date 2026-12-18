package thuchanh5;

/**
 * Bai 5.3.6: xac thuc demo trong bo nho (user "tu"/"tu") cho phep chay FTP
 * khi khong co MariaDB va jar JDBC cua Bai 1. Ban that dung FtpAuthDatabase.
 */
public final class FtpAuthDemo implements FtpXacThuc {

    public static final String USER_DEMO = "tu";
    public static final String PASS_DEMO = "tu";

    private final String thuMucGoc;

    public FtpAuthDemo(String thuMucGoc) {
        this.thuMucGoc = thuMucGoc;
    }

    @Override
    public String xacThuc(String user, String pass) {
        return USER_DEMO.equals(user) && PASS_DEMO.equals(pass) ? thuMucGoc : null;
    }
}
