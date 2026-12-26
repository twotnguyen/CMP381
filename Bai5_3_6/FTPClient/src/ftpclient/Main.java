package ftpclient;

import javax.swing.SwingUtilities;

/** Bai 5.3.6: diem vao chuong trinh FTP Client. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frmFTPClient().setVisible(true));
    }
}
