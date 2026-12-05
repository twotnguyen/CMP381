package thuchanh7;

public final class Calc implements InterfaceCalc {

    @Override
    public int cong(int so1, int so2) {
        return Math.addExact(so1, so2);
    }

    @Override
    public Phanso cong(Phanso phanSoA, Phanso phanSoB) {
        var mauA = phanSoA.mau();
        var mauB = phanSoB.mau();
        var uoc = mauA.gcd(mauB);
        var heSoA = mauB.divide(uoc);
        var heSoB = mauA.divide(uoc);
        return new Phanso(phanSoA.tu().multiply(heSoA).add(phanSoB.tu().multiply(heSoB)),
                mauA.multiply(heSoA));
    }
}
