package thuchanh4;

import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;

/** Bai 4.2.2: quan ly nhieu banh, moi banh mot luong. */
public class Balls extends JPanel {

    private static final int DUONG_KINH = 20;

    private final List<Ball> danhSach = new ArrayList<>();
    private final int chieuRong;
    private final int chieuCao;
    private final Random random = new Random();
    private volatile boolean dangChay;

    public Balls(int chieuRong, int chieuCao) {
        this.chieuRong = chieuRong;
        this.chieuCao = chieuCao;
        setLayout(null);
        setPreferredSize(new Dimension(chieuRong, chieuCao));
    }

    public int them() {
        int x = random.nextInt(Math.max(1, chieuRong - DUONG_KINH));
        int y = random.nextInt(Math.max(1, chieuCao - DUONG_KINH));
        int vx = 1 + random.nextInt(4);
        int vy = 1 + random.nextInt(4);
        Ball b = new Ball(x, y, vx, vy, chieuRong, chieuCao, DUONG_KINH);
        add(b);
        danhSach.add(b);
        repaint();
        return danhSach.size();
    }

    public int soBanh() {
        return danhSach.size();
    }

    public void batDau() {
        dangChay = true;
        for (Ball b : danhSach) {
            b.batDau();
        }
    }

    public void dung() {
        dangChay = false;
        for (Ball b : danhSach) {
            b.dung();
        }
    }

    public boolean dangChay() {
        return dangChay;
    }

    public void xoaTat() {
        dung();
        removeAll();
        danhSach.clear();
        repaint();
    }
}
