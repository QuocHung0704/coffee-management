package coffeemanagement.dto;

import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.entity.ChiTietDatBan;
import coffeemanagement.entity.ChiTietHoaDon;
import coffeemanagement.entity.HoaDon;
import coffeemanagement.util.TinhTien;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record HoaDonView(
        HoaDon hoaDon,
        List<ChiTietHoaDon> chiTiet,
        ChiTietDatBan datBan,
        BigDecimal tamTinh,
        BigDecimal giam) {

    public static HoaDonView of(HoaDon hoaDon, List<ChiTietHoaDon> chiTiet, ChiTietDatBan datBan) {
        BigDecimal tamTinh = TinhTien.tamTinh(chiTiet);
        BigDecimal giam = TrangThaiHoaDon.DA_THANH_TOAN.equals(hoaDon.getTrangThai())
                ? tamTinh.subtract(hoaDon.getTongGiaTien()).max(BigDecimal.ZERO)
                : TinhTien.giam(tamTinh, hoaDon.getKhuyenMai());
        return new HoaDonView(hoaDon, chiTiet, datBan, tamTinh, giam);
    }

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
