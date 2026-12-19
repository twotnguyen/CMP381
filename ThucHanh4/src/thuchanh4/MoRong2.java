package thuchanh4;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * Bai mo rong 2: luong 1 random 1..100; nguyen to qua luong 2, con lai qua luong 3.
 * Moi so chi xu ly boi dung 1 trong 2 luong - thu tu luon la 1-2 hoac 1-3.
 */
public class MoRong2 {

    private static final int SO_LUONG_MAC_DINH = 20;
    private static final long NGHI_MAC_DINH_MS = 100;

    private final Random random;
    private final PrintStream out;
    private final int soLuong;
    private final long thoiGianNghiMs;
    // Khoa dung chung quanh soHienTai:
    // coSoChuaXuLy=true = so do chua ai xu ly; daKetThuc = luong 1 da sinh xong.
    private final Object khoa = new Object();
    private int soHienTai;
    private boolean coSoChuaXuLy;
    private boolean daKetThuc;

    public MoRong2() {
        this(new Random(),
                new PrintStream(System.out, true, StandardCharsets.UTF_8),
                SO_LUONG_MAC_DINH, NGHI_MAC_DINH_MS);
    }

    // Ban dung cho TestSuite: truyen Random gia lap va doi muc nghi.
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
        // Cho ca ba luong xong roi moi ket thuc.
        luong1.join();
        luong2.join();
        luong3.join();
    }

    /** Luong 1: sinh tung so, in ra, doi luong 2/3 xu ly xong moi sinh tiep. */
    private void luongSinhSo() {
        try {
            for (int i = 0; i < soLuong; i++) {
                int so = random.nextInt(100) + 1;
                synchronized (khoa) {
                    // So truoc chua xu ly xong thi cho (dam bao khong bao gio co 1-2-3).
                    while (coSoChuaXuLy) {
                        khoa.wait();
                    }
                    soHienTai = so;
                    out.println("Luồng 1: " + so);
                    // Giao so moi cho hai luong con (chi dung 1 luong nhan).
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
            // Sinh xong: bao hai luong con thoat (hoac xu ly not so cuoi).
            synchronized (khoa) {
                daKetThuc = true;
                khoa.notifyAll();
            }
        }
    }

    /** Luong 2: chi xu ly so nguyen to; so khac thi khong dung toi. */
    private void luongSoNguyenTo() {
        try {
            while (true) {
                synchronized (khoa) {
                    // Cho den khi co so nguyen to chua xu ly (hoac da ket thuc).
                    while (!daKetThuc && !(coSoChuaXuLy && laSoNguyenTo(soHienTai))) {
                        khoa.wait();
                    }
                    // Khong phai viec cua minh (het so hoac so nay khong nguyen to) thi thoat.
                    if (!coSoChuaXuLy || !laSoNguyenTo(soHienTai)) {
                        return;
                    }
                    out.println("Luồng 2 - số nguyên tố : " + soHienTai);
                    // Xu ly xong: xoa co va bao luong 1 sinh so tiep.
                    coSoChuaXuLy = false;
                    khoa.notifyAll();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Luong 3: chi xu ly so khong nguyen to - chia het cho 4 thi binh phuong, khong thi bao khong. */
    private void luongChiaHetCho4() {
        try {
            while (true) {
                synchronized (khoa) {
                    // Cho den khi co so khong nguyen to chua xu ly (hoac da ket thuc).
                    while (!daKetThuc && !(coSoChuaXuLy && !laSoNguyenTo(soHienTai))) {
                        khoa.wait();
                    }
                    // Khong phai viec cua minh (het so hoac so nay la so nguyen to) thi thoat.
                    if (!coSoChuaXuLy || laSoNguyenTo(soHienTai)) {
                        return;
                    }
                    // Kiem tra chia het cho 4.
                    if (soHienTai % 4 == 0) {
                        out.println("Luồng 3 - chia hết cho 4: " + soHienTai * soHienTai);
                    } else {
                        out.println("Luồng 3 - không chia hết cho 4: " + soHienTai);
                    }
                    // Xu ly xong: xoa co va bao luong 1 sinh so tiep.
                    coSoChuaXuLy = false;
                    khoa.notifyAll();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** n nguyen to khi n>=2 va khong chia het cho so nao tu 2 den sqrt(n). */
    static boolean laSoNguyenTo(int n) {
        if (n < 2) {
            return false;
        }
        // Chi can thu den sqrt(n): qua do cac cap uoc da duoc xet.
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
