package thuchanh4;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Bai 4.2.2: qua banh MultiThread (extends Thread) theo mau trong giao trinh. */
public class Balls extends Thread {

    private final JPanel box;
    private static final int XSIZE = 10;
    private static final int YSIZE = 10;
    private int x = 0;
    private int y = 0;
    private int dx = 2;
    private int dy = 2;

    public Balls(JPanel p) {
        box = p;
        if (box instanceof CanvasBalls canvasBalls) {
            canvasBalls.them(this);
        }
    }

    public void draw() {
        box.repaint(x, y, XSIZE, YSIZE);
    }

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
            moiX = x;
            moiY = y;
        }
        // Chi bao ve lai hai vung vua doi vi tri; CanvasBalls ve lai tat ca
        // banh trong cac vung do nen khong banh nao bi xoa mat mot phan.
        box.repaint(cuX, cuY, XSIZE, YSIZE);
        box.repaint(moiX, moiY, XSIZE, YSIZE);
    }

    /** Ve banh tai vi tri hien tai; duoc CanvasBalls goi trong paintComponent(). */
    synchronized void ve(Graphics g) {
        g.fillOval(x, y, XSIZE, YSIZE);
    }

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
