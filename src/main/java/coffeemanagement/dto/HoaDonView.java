package coffeemanagement.dto;

import coffeemanagement.entity.ChiTietDatBan;
import coffeemanagement.entity.ChiTietHoaDon;
import coffeemanagement.entity.HoaDon;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record HoaDonView(
        HoaDon hoaDon,
        List<ChiTietHoaDon> chiTiet,
        ChiTietDatBan datBan,
        BigDecimal tamTinh,
        BigDecimal giam) {

    public boolean coMon() {
        return !chiTiet.isEmpty();
    }

    public int tongSoLuong() {
        return chiTiet.stream().mapToInt(ChiTietHoaDon::getSoLuong).sum();
    }

    public BigDecimal tongCong() {
        return tamTinh.subtract(giam).setScale(0, RoundingMode.HALF_UP);
    }
}
