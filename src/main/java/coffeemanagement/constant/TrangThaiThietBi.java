package coffeemanagement.constant;

import java.util.List;

public final class TrangThaiThietBi {
    public static final String DANG_SU_DUNG = "Đang sử dụng";
    public static final String DANG_SUA_CHUA = "Đang sửa chữa";
    public static final String HONG = "Hỏng";
    public static final String DA_THANH_LY = "Đã thanh lý";

    public static final List<String> ALL = List.of(DANG_SU_DUNG, DANG_SUA_CHUA, HONG, DA_THANH_LY);

    private TrangThaiThietBi() {}
}
