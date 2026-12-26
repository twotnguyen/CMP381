package tcpclient;

import javax.swing.SwingUtilities;

/** Bai 5.3.3: diem vao chuong trinh TCPChat. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frmClient().setVisible(true));
    }
}
