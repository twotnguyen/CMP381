package thuchanh6;

/** Bai 6.2.2: xu ly bieu thuc "so1 toanTu so2" cho server UDP. */
public final class PhepTinh {

    private PhepTinh() {
    }

    public static String tinh(String bieuThuc) {
        if (bieuThuc == null) {
            return "Loi: bieu thuc khong hop le";
        }
        String[] phan = bieuThuc.trim().split("\\s+");
        if (phan.length != 3) {
            return "Loi: bieu thuc khong hop le";
        }
        try {
            int a = Integer.parseInt(phan[0]);
            int b = Integer.parseInt(phan[2]);
            return switch (phan[1]) {
                case "+" -> Integer.toString(a + b);
                case "-" -> Integer.toString(a - b);
                case "*" -> Integer.toString(a * b);
                case "/" -> b == 0 ? "Loi: chia cho 0" : Integer.toString(a / b);
                default -> "Loi: phep toan khong hop le";
            };
        } catch (NumberFormatException e) {
            return "Loi: so nguyen khong hop le";
        }
    }
}
