package tcpsocketinfo;

import javax.swing.SwingUtilities;

/** Bai 5.3.5: diem vao chuong trinh doc thong tin Socket. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frmSocketInfo().setVisible(true));
    }
}
