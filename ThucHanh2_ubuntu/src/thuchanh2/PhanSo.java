package thuchanh2;

import java.io.Serializable;

/** Phan so dung de ghi ra phanso.dat bang luong doi tuong. */
public final class PhanSo implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int tu;
    private final int mau;

    public PhanSo(int tu, int mau) {
        if (mau == 0) {
            throw new IllegalArgumentException("Mau so khong the bang 0");
        }
        this.tu = tu;
        this.mau = mau;
    }

    public int tu() {
        return tu;
    }

    public int mau() {
        return mau;
    }

    public boolean coMauNguyenTo() {
        return laNguyenTo(Math.abs(mau));
    }

    public static boolean laNguyenTo(int n) {
        return NguyenTo.laNguyenTo(n);
    }

    @Override
    public String toString() {
        return tu + "/" + mau;
    }
}
