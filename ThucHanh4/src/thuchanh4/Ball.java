package thuchanh4;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Bai 4.2.1: qua banh SingleThread theo mau trong giao trinh. */
public class Ball {

    private final JPanel box;
    private static final int XSIZE = 10;
    private static final int YSIZE = 10;
    private int x = 0;
    private int y = 0;
    private int dx = 2;
    private int dy = 2;

    public Ball(JPanel p) {
        box = p;
    }

    public void draw() {
        Graphics g = box.getGraphics();
        // Moi lan bat dau thi xoa san de tren canvas chi con mot banh cua lan chay nay.
        g.setColor(box.getBackground());
        g.fillRect(0, 0, box.getWidth(), box.getHeight());
        g.setColor(Color.BLACK);
        g.fillOval(x, y, XSIZE, YSIZE);
        g.dispose();
    }

    public void move() {
        // Xoa hinh cu bang mau nen (XOR cua sach de lai vet tren macOS).
        Graphics g = box.getGraphics();
        g.setColor(box.getBackground());
        g.fillOval(x, y, XSIZE, YSIZE);
        x += dx;
        y += dy;
        Dimension d = box.getSize();
        // Kiem tra co dung cac canh.
        if (x < 0) {
            x = 0;
            dx = -dx;
        }
        if (x + XSIZE >= d.getWidth()) {
            x = d.width - XSIZE;
            dx = -dx;
        }
        if (y < 0) {
            y = 0;
            dy = -dy;
        }
        if (y + YSIZE >= d.getHeight()) {
            y = d.height - YSIZE;
            dy = -dy;
        }
        g.setColor(Color.BLACK);
        g.fillOval(x, y, XSIZE, YSIZE);
        g.dispose();
    }

    public void bounce() {
        draw();
        for (int i = 0; i < 1000; i++) {
            move();
            try {
                Thread.sleep(5);
            } catch (InterruptedException ex) {
                JOptionPane.showMessageDialog(null, ex.toString(), "Thong bao loi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
