package coffeemanagement.dto;

import coffeemanagement.constant.MucBaoCao;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record BaoCaoView(
        MucBaoCao muc,
        LocalDate tuNgay,
        LocalDate denNgay,
        List<CotBaoCao> cot,
        List<List<Object>> dong,
        List<Object> tong,
        String ghiChu) {

    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public String tieuDe() {
        return "Báo cáo " + muc.getNhan().toLowerCase();
    }

    public String khoangNgay() {
        return "Từ ngày " + tuNgay.format(NGAY) + " đến ngày " + denNgay.format(NGAY);
    }
}
