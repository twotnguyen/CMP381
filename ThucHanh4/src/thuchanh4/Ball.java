package thuchanh4;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JPanel;

/** Bai 4.2.1: mot banh di chuyen tren luong rieng. */
public class Ball extends JPanel implements Runnable {

    private int x;
    private int y;
    private int vx;
    private int vy;
    private final int chieuRong;
    private final int chieuCao;
    private final int duongKinh;
    private volatile boolean chay;
    private Thread thread;

    public Ball(int x, int y, int vx, int vy, int chieuRong, int chieuCao, int duongKinh) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.chieuRong = chieuRong;
        this.chieuCao = chieuCao;
        this.duongKinh = duongKinh;
        setLayout(null);
        setSize(duongKinh, duongKinh);
        setLocation(x, y);
    }

    /** Tinh vi tri tiep theo, doi huong khi cham bien. */
    public void buoc() {
        x += vx;
        y += vy;
        if (x < 0) {
            x = -x;
            vx = -vx;
        }
        if (x + duongKinh > chieuRong) {
            x = 2 * (chieuRong - duongKinh) - x;
            vx = -vx;
        }
        if (y < 0) {
            y = -y;
            vy = -vy;
        }
        if (y + duongKinh > chieuCao) {
            y = 2 * (chieuCao - duongKinh) - y;
            vy = -vy;
        }
        setBounds(x, y, duongKinh, duongKinh);
    }

    public int viTriX() {
        return x;
    }

    public int viTriY() {
        return y;
    }

    public int vanTocX() {
        return vx;
    }

    public int vanTocY() {
        return vy;
    }

    public void batDau() {
        if (thread != null && thread.isAlive()) {
            return;
        }
        chay = true;
        thread = new Thread(this, "Ball");
        thread.start();
    }

    public void dung() {
        chay = false;
        if (thread != null) {
            thread.interrupt();
            thread = null;
        }
    }

    @Override
    public void run() {
        while (chay) {
            buoc();
            repaint();
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.fillOval(0, 0, duongKinh, duongKinh);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(duongKinh, duongKinh);
    }
}
