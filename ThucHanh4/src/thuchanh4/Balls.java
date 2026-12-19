package thuchanh4;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Bai 4.2.2: moi Balls (1 Thread) tu cap nhat vi tri; EDT ve qua CanvasBalls. */
public class Balls extends Thread {

    private final JPanel box;
    private static final int XSIZE = 10;
    private static final int YSIZE = 10;
    // Vi tri va van toc; chi cham vao trong synchronized (luong ghi, EDT doc de ve).
    private int x = 0;
    private int y = 0;
    private int dx = 2;
    private int dy = 2;

    public Balls(JPanel p) {
        box = p;
        // Dang ky vao canvas de paintComponent() ve banh nay.
        if (box instanceof CanvasBalls canvasBalls) {
            canvasBalls.them(this);
        }
    }

    /** Khong ve thang: chi xin ve lai vung banh; EDT se goi CanvasBalls.paintComponent(). */
    public void draw() {
        box.repaint(x, y, XSIZE, YSIZE);
    }

    /** 1 buoc: cap nhat vi tri trong khoa, roi repaint vung cu va vung moi. */
    public void move() {
        int cuX;
        int cuY;
        int moiX;
        int moiY;
        synchronized (this) {
            cuX = x;
            cuY = y;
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
            moiX = x;
            moiY = y;
        }
        // repaint() chi danh dau vung can ve; EDT ve that trong paintComponent().
        box.repaint(cuX, cuY, XSIZE, YSIZE);
        box.repaint(moiX, moiY, XSIZE, YSIZE);
    }

    /** CanvasBalls goi tren EDT de ve banh tai vi tri hien tai. */
    synchronized void ve(Graphics g) {
        g.fillOval(x, y, XSIZE, YSIZE);
    }

    /** Vong doi cua mot luong banh: ve lan dau, roi lap 5000 lan { di chuyen; ngu 1ms }. */
    @Override
    public void run() {
        draw();
        try {
            for (int i = 0; i < 5000; i++) {
                move();
                try {
                    sleep(1);
            } catch (InterruptedException ex) {
                JOptionPane.showMessageDialog(null, ex.toString(), "Thong bao loi", JOptionPane.ERROR_MESSAGE);
                }
            }
        } finally {
            // Luong da chay xong thi go bo khoi canvas de paintComponent khong
            // ve lai banh da dung yen va xoa vung cuoi cua no.
            if (box instanceof CanvasBalls canvasBalls) {
                canvasBalls.xoa(this);
            }
            box.repaint();
        }
    }
}
