package thuchanh5;

/**
 * Bai 5.3.6: kiem tra dang nhap FTP.
 * Tra ve thu muc goc cua user neu hop le, null neu sai.
 */
@FunctionalInterface
public interface FtpXacThuc {

    String xacThuc(String user, String pass);
}
