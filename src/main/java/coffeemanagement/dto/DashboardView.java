package coffeemanagement.dto;

import coffeemanagement.entity.HoaDon;

import java.math.BigDecimal;
import java.util.List;

public record DashboardView(
        long soBanCoKhach,
        long tongSoBan,
        BigDecimal doanhThuHomNay,
        long soHoaDonDaThanhToanHomNay,
        long soHoaDonChuaThanhToan,
        List<HoaDon> hoaDonGanNhat) {
}
