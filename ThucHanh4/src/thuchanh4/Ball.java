package thuchanh4;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Bai 4.2.1: 1 banh, SingleThread - bounce() chay dong bo, khong tao Thread. */
public class Ball {

    private final JPanel box;
    private static final int XSIZE = 10;
    private static final int YSIZE = 10;
    // Vi tri va van toc cua banh; dx/dy doi dau khi cham tuong.
    private int x = 0;
    private int y = 0;
    private int dx = 2;
    private int dy = 2;
    // Bo nho dem: ve ca frame vao day roi day len man hinh (double-buffer).
    private BufferedImage boDem;

    public Ball(JPanel p) {
        box = p;
    }

    /** Ve banh tai vi tri hien tai kem ca nen (xoa banh cu). */
    public void draw() {
        // Moi lan bat dau thi ve lai ca nen de tren canvas chi con mot banh cua lan chay nay.
        veMotFrame();
    }

    /** Di chuyen 1 buoc: doi vi tri, nay tuong neu cham canh, roi ve lai. */
    public void move() {
        x += dx;
        y += dy;
        Dimension d = box.getSize();
        // Bon canh: dua banh ve trong va dao huong.
        if (x < 0) { // Tuong trai.
            x = 0;
            dx = -dx;
        }
        if (x + XSIZE >= d.getWidth()) { // Tuong phai.
            x = d.width - XSIZE;
            dx = -dx;
        }
        if (y < 0) { // Tuong tren.
            y = 0;
            dy = -dy;
        }
        if (y + YSIZE >= d.getHeight()) { // Tuong duoi.
            y = d.height - YSIZE;
            dy = -dy;
        }
        veMotFrame();
    }

    /** Ve ca frame vao bo nho dem roi day len man hinh 1 lan - tranh nhap nhay kieu xoa roi ve truc tiep. */
    private void veMotFrame() {
        int rong = box.getWidth();
        int cao = box.getHeight();
        // Canvas chua hien thi (size 0) thi thoi.
        if (rong <= 0 || cao <= 0) {
            return;
        }
        // Bo dem chua dung size thi tao lai.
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
        // Day nguyen frame len man hinh.
        manHinh.drawImage(boDem, 0, 0, null);
        manHinh.dispose();
    }

    /** 1 luot chay: ve lan dau, lap 1000 lan { move(); sleep(5); }. */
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
