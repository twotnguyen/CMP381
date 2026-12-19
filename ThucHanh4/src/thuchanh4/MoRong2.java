package thuchanh4;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * Bai mo rong 2: luong 1 sinh so ngau nhien 1..100; so nguyen to thi luong 2 in ra,
 * so khong nguyen to thi luong 3 kiem tra chia het cho 4 (co thi binh phuong, khong thi bao khong).
 * Moi so chi duoc dung mot trong hai luong 2/3 xu ly: thu tu luon la 1-2 hoac 1-3.
 */
public class MoRong2 {

    private static final int SO_LUONG_MAC_DINH = 20;
    private static final long NGHI_MAC_DINH_MS = 100;

    private final Random random;
    private final PrintStream out;
    private final int soLuong;
    private final long thoiGianNghiMs;
    private final Object khoa = new Object();
    private int soHienTai;
    private boolean coSoChuaXuLy;
    private boolean daKetThuc;

    public MoRong2() {
        this(new Random(),
                new PrintStream(System.out, true, StandardCharsets.UTF_8),
                SO_LUONG_MAC_DINH, NGHI_MAC_DINH_MS);
    }

    MoRong2(Random random, PrintStream out, int soLuong, long thoiGianNghiMs) {
        this.random = random;
        this.out = out;
        this.soLuong = soLuong;
        this.thoiGianNghiMs = thoiGianNghiMs;
    }

    /** Chay 3 luong va cho ca ba ket thuc. */
    public void chay() throws InterruptedException {
        Thread luong1 = new Thread(this::luongSinhSo, "Luong-1");
        Thread luong2 = new Thread(this::luongSoNguyenTo, "Luong-2");
        Thread luong3 = new Thread(this::luongChiaHetCho4, "Luong-3");
        luong1.start();
        luong2.start();
        luong3.start();
        luong1.join();
        luong2.join();
        luong3.join();
    }

    private void luongSinhSo() {
        try {
            for (int i = 0; i < soLuong; i++) {
                int so = random.nextInt(100) + 1;
                synchronized (khoa) {
                    while (coSoChuaXuLy) {
                        khoa.wait();
                    }
                    soHienTai = so;
                    out.println("Luồng 1: " + so);
                    coSoChuaXuLy = true;
                    khoa.notifyAll();
                }
                if (thoiGianNghiMs > 0) {
                    Thread.sleep(thoiGianNghiMs);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            synchronized (khoa) {
                daKetThuc = true;
                khoa.notifyAll();
            }
        }
    }

    private void luongSoNguyenTo() {
        try {
            while (true) {
                synchronized (khoa) {
                    while (!daKetThuc && !(coSoChuaXuLy && laSoNguyenTo(soHienTai))) {
                        khoa.wait();
                    }
                    if (!coSoChuaXuLy || !laSoNguyenTo(soHienTai)) {
                        return;
                    }
                    out.println("Luồng 2 - số nguyên tố : " + soHienTai);
                    coSoChuaXuLy = false;
                    khoa.notifyAll();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void luongChiaHetCho4() {
        try {
            while (true) {
                synchronized (khoa) {
                    while (!daKetThuc && !(coSoChuaXuLy && !laSoNguyenTo(soHienTai))) {
                        khoa.wait();
                    }
                    if (!coSoChuaXuLy || laSoNguyenTo(soHienTai)) {
                        return;
                    }
                    if (soHienTai % 4 == 0) {
                        out.println("Luồng 3 - chia hết cho 4: " + soHienTai * soHienTai);
                    } else {
                        out.println("Luồng 3 - không chia hết cho 4: " + soHienTai);
                    }
                    coSoChuaXuLy = false;
                    khoa.notifyAll();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static boolean laSoNguyenTo(int n) {
        if (n < 2) {
            return false;
        }
        for (int i = 2; i * i <= n; i++) {
            if (n % i == 0) {
                return false;
            }
        }
        return true;
    }

    public static void main(String[] args) throws InterruptedException {
        new MoRong2().chay();
    }
}
