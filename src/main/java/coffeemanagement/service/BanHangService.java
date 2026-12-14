package coffeemanagement.service;

import coffeemanagement.dto.BanTheoNgay;
import coffeemanagement.dto.BanView;
import coffeemanagement.dto.DatBanForm;
import coffeemanagement.dto.HoaDonView;
import coffeemanagement.dto.TachBanForm;
import coffeemanagement.dto.ThemMonForm;
import coffeemanagement.entity.HoaDon;
import coffeemanagement.entity.KhuyenMai;
import coffeemanagement.entity.ThucDon;

import java.time.LocalDate;
import java.util.List;

public interface BanHangService {

    List<BanTheoNgay> danhSachBan(String keyword, String trangThai, LocalDate ngay);

    BanView xemBan(String maBan, LocalDate ngay);

    HoaDonView xemHoaDon(String maHoaDon);

    List<ThucDon> danhSachMonDangBan();

    List<KhuyenMai> danhSachKhuyenMaiHieuLuc();

    void themMon(String maBan, ThemMonForm form, String tenDangNhap);

    boolean capNhatSoLuong(String maBan, String maThucDon, int soLuong);

    void apKhuyenMai(String maBan, String maKhuyenMai);

    HoaDon thanhToan(String maBan, LocalDate ngay);

    HoaDon thanhToanHoaDonCu(String maHoaDon);

    void donBanQuaNgay();

    void huyDatBan(String maBan, String maHoaDon, String lyDo, String ghiChu);

    void datBan(String maBan, DatBanForm form, String tenDangNhap);

    void chuyenBan(String maBan, String maBanDich, String maHoaDonDat);

    void tachBan(String maBan, TachBanForm form, String tenDangNhap);

    void gopBan(String maBan, String maBanDich);
}
