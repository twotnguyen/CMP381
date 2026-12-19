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

    private final List<Balls> danhSach = new ArrayList<>();

    public CanvasBalls() {
        setBackground(new Color(240, 240, 240));
    }

    public synchronized void them(Balls b) {
        if (!danhSach.contains(b)) {
            danhSach.add(b);
        }
    }

    public synchronized void xoa(Balls b) {
        danhSach.remove(b);
    }

    public synchronized int soBanh() {
        return danhSach.size();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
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
