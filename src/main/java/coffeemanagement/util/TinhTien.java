package coffeemanagement.util;

import coffeemanagement.constant.LoaiKhuyenMai;
import coffeemanagement.entity.ChiTietHoaDon;
import coffeemanagement.entity.KhuyenMai;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class TinhTien {

    private static final BigDecimal MOT_TRAM = BigDecimal.valueOf(100);

    private TinhTien() {}

    public static BigDecimal tamTinh(List<ChiTietHoaDon> chiTiet) {
        return chiTiet.stream()
                .map(ChiTietHoaDon::getThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static BigDecimal giam(BigDecimal tamTinh, KhuyenMai khuyenMai) {
        if (khuyenMai == null || khuyenMai.getGiaTriGiam() == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal giam = LoaiKhuyenMai.PHAN_TRAM.equals(khuyenMai.getLoaiKhuyenMai())
                ? tamTinh.multiply(khuyenMai.getGiaTriGiam()).divide(MOT_TRAM, 0, RoundingMode.HALF_UP)
                : khuyenMai.getGiaTriGiam();
        return giam.min(tamTinh);
    }

    public static BigDecimal tongCong(BigDecimal tamTinh, KhuyenMai khuyenMai) {
        return tamTinh.subtract(giam(tamTinh, khuyenMai)).setScale(0, RoundingMode.HALF_UP);
    }
}
