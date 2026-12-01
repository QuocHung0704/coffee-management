package coffeemanagement.constant;

import java.util.List;

public final class TrangThaiHoaDon {
    public static final String CHUA_THANH_TOAN = "Chưa thanh toán";
    public static final String DA_THANH_TOAN = "Đã thanh toán";
    public static final String DA_HUY = "Đã hủy";

    public static final List<String> ALL = List.of(CHUA_THANH_TOAN, DA_THANH_TOAN, DA_HUY);

    private TrangThaiHoaDon() {}
}
