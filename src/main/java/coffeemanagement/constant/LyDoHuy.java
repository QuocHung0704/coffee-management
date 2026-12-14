package coffeemanagement.constant;

import java.util.List;

public final class LyDoHuy {
    public static final String TACH_BAN = "Tách bàn";
    public static final String GOP_BAN = "Gộp bàn";
    public static final String BO_HET_MON = "Bỏ hết món";
    public static final String KHACH_KHONG_DEN = "Khách không đến";
    public static final String KHACH_DOI_Y = "Khách đổi ý";
    public static final String NHAP_NHAM = "Nhập nhầm";
    public static final String KHAC = "Khác";

    public static final List<String> CHON_TAY = List.of(KHACH_KHONG_DEN, KHACH_DOI_Y, NHAP_NHAM, KHAC);
    public static final List<String> DA_PHUC_VU = List.of(TACH_BAN, GOP_BAN, BO_HET_MON);

    private LyDoHuy() {}
}
