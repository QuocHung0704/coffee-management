package coffeemanagement.constant;

public enum MucBaoCao {
    TAT_CA("Tất cả"),
    NHAP_XUAT("Nhập-xuất"),
    NHAP("Nhập"),
    BAN_HANG("Bán hàng"),
    LUONG("Lương"),
    TT_NHAN_VIEN("TT nhân viên"),
    XUAT("Xuất"),
    PHI_KHAC("Phí khác");

    private final String nhan;

    MucBaoCao(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    public String getMaFile() {
        return name().toLowerCase().replace('_', '-');
    }
}
