package remoteapp;

import java.io.Serializable;
import java.math.BigInteger;

/** Bai 7.2.1: lop PhanSo Serializable dung truyen qua RMI va cong hai phan so. */
public class PhanSo implements Serializable {

    private static final long serialVersionUID = 1L;

    int tu;
    int mau;

    public PhanSo() {
        tu = 0;
        mau = 1;
    }

    public PhanSo(int t, int m) {
        if (m == 0) {
            throw new IllegalArgumentException("Mẫu số phải khác 0!");
        }
        if (m < 0) {
            t = -t;
            m = -m;
        }
        tu = t;
        mau = m;
    }

    public PhanSo sum(PhanSo b) {
        if (b == null) {
            throw new IllegalArgumentException("Phân số không được rỗng!");
        }
        if (this.mau == 0 || b.mau == 0) {
            throw new IllegalArgumentException("Mẫu số phải khác 0!");
        }
        BigInteger tuMoi = BigInteger.valueOf(this.tu).multiply(BigInteger.valueOf(b.mau))
                .add(BigInteger.valueOf(b.tu).multiply(BigInteger.valueOf(this.mau)));
        BigInteger mauMoi = BigInteger.valueOf(this.mau).multiply(BigInteger.valueOf(b.mau));
        if (mauMoi.signum() < 0) {
            tuMoi = tuMoi.negate();
            mauMoi = mauMoi.negate();
        }
        if (tuMoi.signum() == 0) {
            return new PhanSo(0, 1);
        }
        BigInteger ucln = tuMoi.abs().gcd(mauMoi);
        tuMoi = tuMoi.divide(ucln);
        mauMoi = mauMoi.divide(ucln);
        return new PhanSo(tuMoi.intValueExact(), mauMoi.intValueExact());
    }

    public void setTu(int t) {
        tu = t;
    }

    public void setMau(int m) {
        if (m == 0) {
            throw new IllegalArgumentException("Mẫu số phải khác 0!");
        }
        if (m < 0) {
            tu = -tu;
            m = -m;
        }
        mau = m;
    }

    public int getTu() {
        return tu;
    }

    public int getMau() {
        return mau;
    }

    @Override
    public String toString() {
        return tu + "/" + mau;
    }
}
