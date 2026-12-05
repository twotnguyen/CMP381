package thuchanh7;

import java.io.Serializable;
import java.math.BigDecimal;

public record TaiKhoan(String ten, String cmnd, long soDu, BigDecimal laiSuat) implements Serializable {

    private static final long serialVersionUID = 1L;
}
