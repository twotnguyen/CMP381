package thuchanh4;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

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
    private final Object khoa = new Object();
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
    public synchronized void buoc() {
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
    }

    public synchronized int viTriX() {
        return x;
    }

    public synchronized int viTriY() {
        return y;
    }

    public synchronized int vanTocX() {
        return vx;
    }

    public synchronized int vanTocY() {
        return vy;
    }

    public void batDau() {
        while (true) {
            Thread cu;
            synchronized (khoa) {
                if (chay && thread != null && thread.isAlive()) {
                    return;
                }
                cu = thread;
                if (cu == null || !cu.isAlive()) {
                    chay = true;
                    thread = new Thread(this, "Ball");
                    thread.start();
                    return;
                }
            }
            // Luong cu dang dung: doi no thoat han roi moi tao luong moi.
            try {
                cu.join(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    public void dung() {
        Thread t;
        synchronized (khoa) {
            chay = false;
            t = thread;
        }
        if (t != null) {
            t.interrupt();
            if (t != Thread.currentThread()) {
                try {
                    t.join(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            synchronized (khoa) {
                if (thread == t && !t.isAlive()) {
                    thread = null;
                }
            }
        }
    }

    @Override
    public void run() {
        while (chay) {
            buoc();
            // Di chuyen model o luong rieng, chi cap nhat Swing tren EDT.
            SwingUtilities.invokeLater(() -> {
                synchronized (this) {
                    setBounds(x, y, duongKinh, duongKinh);
                }
                repaint();
            });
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
