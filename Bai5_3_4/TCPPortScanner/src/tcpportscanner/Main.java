package tcpportscanner;

import javax.swing.SwingUtilities;

/** Bai 5.3.4: diem vao chuong trinh kiem tra port hoat dong. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frmKiemTraPort().setVisible(true));
    }
}
