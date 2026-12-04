package coffeemanagement.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

public record ThongKeView(
        LocalDate tuNgay,
        LocalDate denNgay,
        TongHopKy kyNay,
        TongHopKy kyTruoc,
        List<ThongKeNgay> theoNgay,
        List<MonBanChay> monBanChay,
        List<ThongKeGio> theoGio) {

    public BigDecimal phanTramDoanhThu() {
        return phanTramThayDoi(kyNay.doanhThu(), kyTruoc.doanhThu());
    }

    public BigDecimal phanTramSoHoaDon() {
        return phanTramThayDoi(BigDecimal.valueOf(kyNay.soHoaDon()), BigDecimal.valueOf(kyTruoc.soHoaDon()));
    }

    public BigDecimal phanTramTongChi() {
        return phanTramThayDoi(kyNay.tongChi(), kyTruoc.tongChi());
    }

    public BigDecimal chenhLechLoiNhuan() {
        return kyNay.loiNhuan().subtract(kyTruoc.loiNhuan());
    }

    public boolean coDuLieu() {
        return kyNay.soHoaDon() > 0 || kyNay.tongChi().signum() > 0;
    }

    public boolean kyTruocCoDuLieu() {
        return kyTruoc.soHoaDon() > 0 || kyTruoc.tongChi().signum() > 0;
    }

    private static BigDecimal phanTramThayDoi(BigDecimal hienTai, BigDecimal truocDo) {
        if (truocDo.signum() == 0) {
            return null;
        }
        return hienTai.subtract(truocDo).multiply(BigDecimal.valueOf(100)).divide(truocDo, 1, RoundingMode.HALF_UP);
    }
}
