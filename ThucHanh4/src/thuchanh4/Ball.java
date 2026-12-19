package thuchanh4;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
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
    private BufferedImage boDem;

    public Ball(JPanel p) {
        box = p;
    }

    public void draw() {
        // Moi lan bat dau thi ve lai ca nen de tren canvas chi con mot banh cua lan chay nay.
        veMotFrame();
    }

    public void move() {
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
        veMotFrame();
    }

    /**
     * Ve tron frame (nen + banh) vao bo nho dem roi day nguyen frame len man hinh
     * trong mot lan: khong con buoc xoa hinh cu truoc khi ve hinh moi tren cua so
     * nen banh chay muot nhu cach repaint/paintComponent cua 4.2.2, du bounce()
     * van chay dong bo tren EDT.
     */
    private void veMotFrame() {
        int rong = box.getWidth();
        int cao = box.getHeight();
        if (rong <= 0 || cao <= 0) {
            return;
        }
        if (boDem == null || boDem.getWidth() != rong || boDem.getHeight() != cao) {
            boDem = new BufferedImage(rong, cao, BufferedImage.TYPE_INT_RGB);
        }
        Graphics g = boDem.createGraphics();
        g.setColor(box.getBackground());
        g.fillRect(0, 0, rong, cao);
        g.setColor(Color.BLACK);
        g.fillOval(x, y, XSIZE, YSIZE);
        g.dispose();
        Graphics manHinh = box.getGraphics();
        manHinh.drawImage(boDem, 0, 0, null);
        manHinh.dispose();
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
