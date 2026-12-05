package thuchanh7;

import java.io.Serializable;
import java.time.Instant;

public record GiaoDich(Instant ngay, long soTien, Loai loai) implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Loai {
        GUI_TIEN, RUT_TIEN
    }
}
