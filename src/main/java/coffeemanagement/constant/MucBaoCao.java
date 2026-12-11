package coffeemanagement.constant;

public enum MucBaoCao {
    TAT_CA("Tất cả"),
    BAN_HANG("Bán hàng"),
    NHAP("Nhập"),
    XUAT("Xuất"),
    NHAP_XUAT("Nhập-xuất"),
    PHI_KHAC("Phí khác"),
    TT_NHAN_VIEN("TT nhân viên");

    private final String nhan;

    MucBaoCao(String nhan) {
        this.nhan = nhan;
    }

    public String getNhan() {
        return nhan;
    }

    public static MucBaoCao tuTen(String ten) {
        for (MucBaoCao muc : values()) {
            if (muc.name().equals(ten)) {
                return muc;
            }
        }
        return TAT_CA;
    }

    public String getMaFile() {
        return name().toLowerCase().replace('_', '-');
    }
}
