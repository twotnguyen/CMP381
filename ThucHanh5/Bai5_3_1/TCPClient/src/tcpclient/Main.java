package tcpclient;

import javax.swing.SwingUtilities;

/** Bai 5.3.1: diem vao chuong trinh TCPClient. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frmClient().setVisible(true));
    }
}
