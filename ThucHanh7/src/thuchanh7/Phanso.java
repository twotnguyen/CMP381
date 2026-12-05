package thuchanh7;

import java.io.Serializable;
import java.math.BigInteger;

public record Phanso(BigInteger tu, BigInteger mau) implements Serializable {

    private static final long serialVersionUID = 1L;

    public Phanso {
        if (mau.signum() == 0) {
            throw new IllegalArgumentException("Mau so phai khac 0.");
        }
        BigInteger uoc = tu.gcd(mau);
        if (mau.signum() < 0) {
            uoc = uoc.negate();
        }
        tu = tu.divide(uoc);
        mau = mau.divide(uoc);
    }

    public Phanso(long tu, long mau) {
        this(BigInteger.valueOf(tu), BigInteger.valueOf(mau));
    }

    @Override
    public String toString() {
        return tu + "/" + mau;
    }
}
