package coffeemanagement.constant;

import java.util.List;

public final class LoaiKhuyenMai {
    public static final String PHAN_TRAM = "Phần trăm";
    
    public static final String TIEN_MAT = "Tiền mặt";

    public static final List<String> ALL = List.of(PHAN_TRAM, TIEN_MAT);

    private LoaiKhuyenMai() {}
}
