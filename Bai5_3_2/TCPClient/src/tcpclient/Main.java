package tcpclient;

import javax.swing.SwingUtilities;

/** Bai 5.3.2: diem vao chuong trinh TCPClient (May tinh TCP). */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frmClient().setVisible(true));
    }
}
