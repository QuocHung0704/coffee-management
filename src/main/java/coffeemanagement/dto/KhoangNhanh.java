package coffeemanagement.dto;

import java.time.LocalDate;
import java.util.List;

public record KhoangNhanh(String nhan, LocalDate tuNgay, LocalDate denNgay) {

    public static final int HOM_NAY = 0;
    public static final int BAY_NGAY_QUA = 1;
    public static final int BA_MUOI_NGAY_QUA = 2;

    public static List<KhoangNhanh> danhSach(LocalDate homNay) {
        return List.of(
                new KhoangNhanh("Hôm nay", homNay, homNay),
                new KhoangNhanh("7 ngày qua", homNay.minusDays(6), homNay),
                new KhoangNhanh("30 ngày qua", homNay.minusDays(29), homNay),
                new KhoangNhanh("Tháng này", homNay.withDayOfMonth(1), homNay),
                new KhoangNhanh("Tháng trước", homNay.minusMonths(1).withDayOfMonth(1), homNay.withDayOfMonth(1).minusDays(1)));
    }
}
