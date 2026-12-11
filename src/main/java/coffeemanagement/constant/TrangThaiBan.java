package coffeemanagement.constant;

import java.util.List;

public final class TrangThaiBan {
    public static final String TRONG = "Trống";
    public static final String CO_KHACH = "Có khách";
    public static final String DA_DAT = "Đã đặt";

    public static final List<String> ALL = List.of(TRONG, CO_KHACH, DA_DAT);
    public static final List<String> CHON_TAY = List.of(TRONG, CO_KHACH);

    private TrangThaiBan() {}
}
