package thuchanh4;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Bai mo rong 1: hai luong in ten va dia chi xen ke theo thu tu 1-2-1-2. */
public class MoRong1 {

    // Du lieu mau trong anh mo-rong-1: ten o mang nay, dia chi o mang kia.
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
    // Khoa + co luot: dung de 2 luong doi phien nhau in ten/dia chi.
    private final Object khoa = new Object();
    private boolean denLuotTen = true;

    public MoRong1() {
        this(HO_TEN, DIA_CHI,
                new PrintStream(System.out, true, StandardCharsets.UTF_8),
                NGHI_MAC_DINH_MS);
    }

    // Ban dung cho TestSuite: truyen du lieu va muc nghi tuy y (0 = in lien tuc).
    MoRong1(String[] hoTen, String[] diaChi, PrintStream out, long thoiGianNghiMs) {
        // Hai mang phai cung do dai: moi ten co dung 1 dia chi tuong ung.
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
        // Cho ca hai luong in xong roi moi ket thuc.
        luongTen.join();
        luongDiaChi.join();
    }

    /** Moi luong in o mang cua minh, doi den luot roi moi in 1 phan tu. */
    private void inXenKe(String[] mang, String nhan, boolean laTen) {
        try {
            for (String muc : mang) {
                synchronized (khoa) {
                    // Chua den luot cua minh thi cho.
                    while (denLuotTen != laTen) {
                        khoa.wait();
                    }
                    out.println(nhan + muc);
                    // In xong thi trao luot cho luong kia va danh thuc no.
                    denLuotTen = !laTen;
                    khoa.notifyAll();
                }
                // Nghi giua moi lan in (chi co o ban chay that).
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
