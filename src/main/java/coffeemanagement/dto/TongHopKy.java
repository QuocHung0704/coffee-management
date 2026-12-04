package coffeemanagement.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record TongHopKy(BigDecimal doanhThu, long soHoaDon, BigDecimal chiTieu, BigDecimal nhapHang) {

    public BigDecimal tongChi() {
        return chiTieu.add(nhapHang);
    }

    public BigDecimal loiNhuan() {
        return doanhThu.subtract(tongChi());
    }

    public BigDecimal giaTriTrungBinh() {
        return soHoaDon == 0 ? BigDecimal.ZERO : doanhThu.divide(BigDecimal.valueOf(soHoaDon), 0, RoundingMode.HALF_UP);
    }
}
