package thuchanh4;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Bai mo rong 1: hai luong in ten va dia chi xen ke theo thu tu 1-2-1-2. */
public class MoRong1 {

    static final String[] HO_TEN = {
        "Lê Đình Lâm",
        "Nguyễn Đình Cẩn",
        "Trần Lê Vân",
        "Trần Ngọc Kiến Phúc",
        "Nguyễn Văn Hiếu"
    };

    static final String[] DIA_CHI = {
        "DakLak",
        "Hà Nội",
        "Đồng Nai",
        "Bến Tre",
        "Sài Gòn"
    };

    private static final long NGHI_MAC_DINH_MS = 1000;

    private final String[] hoTen;
    private final String[] diaChi;
    private final PrintStream out;
    private final long thoiGianNghiMs;
    private final Object khoa = new Object();
    private boolean denLuotTen = true;

    public MoRong1() {
        this(HO_TEN, DIA_CHI,
                new PrintStream(System.out, true, StandardCharsets.UTF_8),
                NGHI_MAC_DINH_MS);
    }

    MoRong1(String[] hoTen, String[] diaChi, PrintStream out, long thoiGianNghiMs) {
        if (hoTen.length != diaChi.length) {
            throw new IllegalArgumentException(
                    "Hai mang ten va dia chi phai co cung so phan tu");
        }
        this.hoTen = hoTen.clone();
        this.diaChi = diaChi.clone();
        this.out = out;
        this.thoiGianNghiMs = thoiGianNghiMs;
    }

    /** Chay 2 luong va cho ca hai ket thuc: luong ten in truoc, hai luong luan phien nhau. */
    public void chay() throws InterruptedException {
        Thread luongTen = new Thread(
                () -> inXenKe(hoTen, "Họ và tên: ", true), "Luong-ten");
        Thread luongDiaChi = new Thread(
                () -> inXenKe(diaChi, "Địa Chỉ: ", false), "Luong-dia-chi");
        luongTen.start();
        luongDiaChi.start();
        luongTen.join();
        luongDiaChi.join();
    }

    private void inXenKe(String[] mang, String nhan, boolean laTen) {
        try {
            for (String muc : mang) {
                synchronized (khoa) {
                    while (denLuotTen != laTen) {
                        khoa.wait();
                    }
                    out.println(nhan + muc);
                    denLuotTen = !laTen;
                    khoa.notifyAll();
                }
                if (thoiGianNghiMs > 0) {
                    Thread.sleep(thoiGianNghiMs);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        new MoRong1().chay();
    }
}
