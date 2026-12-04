package coffeemanagement.dto;

public record CotBaoCao(String tieuDe, String tenCot, Kieu kieu) {

    public enum Kieu { CHU, NGAY, SO, TIEN }

    public boolean laSo() {
        return kieu == Kieu.SO || kieu == Kieu.TIEN;
    }

    public static CotBaoCao chu(String tieuDe, String tenCot) {
        return new CotBaoCao(tieuDe, tenCot, Kieu.CHU);
    }

    public static CotBaoCao ngay(String tieuDe, String tenCot) {
        return new CotBaoCao(tieuDe, tenCot, Kieu.NGAY);
    }

    public static CotBaoCao so(String tieuDe, String tenCot) {
        return new CotBaoCao(tieuDe, tenCot, Kieu.SO);
    }

    public static CotBaoCao tien(String tieuDe, String tenCot) {
        return new CotBaoCao(tieuDe, tenCot, Kieu.TIEN);
    }
}
