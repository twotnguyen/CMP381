package thuchanh6;

/** Bai 6.2.2: xu ly bieu thuc "so1 toanTu so2" cho server UDP. */
public final class PhepTinh {

    private PhepTinh() {
    }

    public static String tinh(String bieuThuc) {
        if (bieuThuc == null) {
            return "Lỗi: biểu thức không hợp lệ";
        }
        String[] phan = bieuThuc.trim().split("\\s+");
        if (phan.length != 3) {
            return "Lỗi: biểu thức không hợp lệ";
        }
        try {
            int a = Integer.parseInt(phan[0]);
            int b = Integer.parseInt(phan[2]);
            return switch (phan[1]) {
                case "+" -> Integer.toString(a + b);
                case "-" -> Integer.toString(a - b);
                case "*" -> Integer.toString(a * b);
                // Giong code mau trong sach: phep chia tra ve so thuc (float).
                case "/" -> b == 0 ? "Lỗi: chia cho 0" : Float.toString((float) a / b);
                default -> "Lỗi: phép toán không hợp lệ";
            };
        } catch (NumberFormatException e) {
            return "Lỗi: số nguyên không hợp lệ";
        }
    }
}
