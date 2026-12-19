package thuchanh4;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/**
 * Canvas cua Bai 4.2.2: ve tap trung moi banh trong paintComponent().
 * Cac luong Balls chi cap nhat vi tri roi goi repaint(), nen mot frame
 * duoc ve nguyen ven tren EDT (Swing tu double-buffer) thay vi moi luong
 * tu ve/xoa bang getGraphics() len cung mot cua so.
 */
public class CanvasBalls extends JPanel {

    // Cac banh dang chay tren canvas, theo thu tu dang ky.
    private final List<Balls> danhSach = new ArrayList<>();

    public CanvasBalls() {
        setBackground(new Color(240, 240, 240));
    }

    /** Dang ky mot banh de paintComponent() ve no tu lan repaint ke tiep. */
    public synchronized void them(Balls b) {
        if (!danhSach.contains(b)) {
            danhSach.add(b);
        }
    }

    /** Go mot banh da chay xong khoi danh sach de khong ve lai nua. */
    public synchronized void xoa(Balls b) {
        danhSach.remove(b);
    }

    public synchronized int soBanh() {
        return danhSach.size();
    }

    @Override
    protected void paintComponent(Graphics g) {
        // Ve lai nen truoc.
        super.paintComponent(g);
        // Chup danh sach ra mang roi ve ngoai khoa (khong giu khoa luc dang ve).
        Balls[] banSao;
        synchronized (this) {
            banSao = danhSach.toArray(new Balls[0]);
        }
        g.setColor(Color.BLACK);
        for (Balls b : banSao) {
            b.ve(g);
        }
    }
}
