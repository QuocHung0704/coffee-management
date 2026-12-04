package coffeemanagement.service;

import coffeemanagement.dto.BanView;
import coffeemanagement.dto.DatBanForm;
import coffeemanagement.dto.HoaDonView;
import coffeemanagement.dto.TachBanForm;
import coffeemanagement.dto.ThemMonForm;
import coffeemanagement.entity.Ban;
import coffeemanagement.entity.HoaDon;
import coffeemanagement.entity.KhuyenMai;
import coffeemanagement.entity.ThucDon;

import java.util.List;

public interface BanHangService {

    List<Ban> danhSachBan(String keyword, String trangThai);

    List<Ban> danhSachBanTheoTrangThai(String trangThai);

    BanView xemBan(String maBan);

    HoaDonView xemHoaDon(String maHoaDon);

    List<ThucDon> danhSachMonDangBan();

    List<KhuyenMai> danhSachKhuyenMaiHieuLuc();

    void themMon(String maBan, ThemMonForm form, String tenDangNhap);

    void capNhatSoLuong(String maBan, String maThucDon, int soLuong);

    void apKhuyenMai(String maBan, String maKhuyenMai);

    HoaDon thanhToan(String maBan);

    void huyBan(String maBan);

    void datBan(String maBan, DatBanForm form, String tenDangNhap);

    void chuyenBan(String maBan, String maBanDich);

    void tachBan(String maBan, TachBanForm form, String tenDangNhap);

    void gopBan(String maBan, String maBanDich);
}
