package thuchanh5;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** Doc/ghi tung dong UTF-8 tren socket ma khong doc lan sang du lieu nhi phan. */
final class SocketIO {

    private static final int DAI_TOI_DA = 1_000_000;

    private SocketIO() {
    }

    /** Tra ve null khi het dong; bo ky tu CR de tuong thich ca Windows va Linux. */
    static String docDong(InputStream in) throws IOException {
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        int kyTu;
        while ((kyTu = in.read()) != -1) {
            if (kyTu == '\n') {
                break;
            }
            if (kyTu != '\r') {
                bo.write(kyTu);
            }
            if (bo.size() > DAI_TOI_DA) {
                throw new IOException("Dong qua dai");
            }
        }
        if (kyTu == -1 && bo.size() == 0) {
            return null;
        }
        return bo.toString(StandardCharsets.UTF_8);
    }

    static void ghiDong(OutputStream out, String dong) throws IOException {
        out.write(dong.getBytes(StandardCharsets.UTF_8));
        out.write('\n');
    }
}
