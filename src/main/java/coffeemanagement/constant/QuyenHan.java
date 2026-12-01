package coffeemanagement.constant;

import java.util.List;

public final class QuyenHan {
    public static final String QUAN_LY = "Admin";
    public static final String NHAN_VIEN = "NhanVien";

    public static final List<String> ALL = List.of(QUAN_LY, NHAN_VIEN);

    public static final String ROLE_QUAN_LY = "ADMIN";
    public static final String ROLE_NHAN_VIEN = "NHANVIEN";

    public static String toRole(String quyenHan) {
        return QUAN_LY.equalsIgnoreCase(quyenHan) ? ROLE_QUAN_LY : ROLE_NHAN_VIEN;
    }

    public static String hienThi(String quyenHan) {
        return QUAN_LY.equalsIgnoreCase(quyenHan) ? "Quản lý" : "Nhân viên";
    }

    private QuyenHan() {}
}
