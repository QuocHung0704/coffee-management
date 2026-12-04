package coffeemanagement.service.impl;

import coffeemanagement.constant.LoaiKhuyenMai;
import coffeemanagement.constant.TrangThaiBan;
import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.constant.TrangThaiKhuyenMai;
import coffeemanagement.constant.TrangThaiMon;
import coffeemanagement.dto.BanView;
import coffeemanagement.dto.DatBanForm;
import coffeemanagement.dto.HoaDonView;
import coffeemanagement.dto.TachBanForm;
import coffeemanagement.dto.ThemMonForm;
import coffeemanagement.entity.Ban;
import coffeemanagement.entity.ChiTietDatBan;
import coffeemanagement.entity.ChiTietHoaDon;
import coffeemanagement.entity.HoaDon;
import coffeemanagement.entity.KhuyenMai;
import coffeemanagement.entity.NhanVien;
import coffeemanagement.entity.ThucDon;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.BanRepository;
import coffeemanagement.repository.ChiTietDatBanRepository;
import coffeemanagement.repository.ChiTietHoaDonRepository;
import coffeemanagement.repository.HoaDonRepository;
import coffeemanagement.repository.KhuyenMaiRepository;
import coffeemanagement.repository.NhanVienRepository;
import coffeemanagement.repository.ThucDonRepository;
import coffeemanagement.service.BanHangService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BanHangServiceImpl implements BanHangService {

    private static final BigDecimal MOT_TRAM = BigDecimal.valueOf(100);

    private final BanRepository banRepository;
    private final HoaDonRepository hoaDonRepository;
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;
    private final ChiTietDatBanRepository chiTietDatBanRepository;
    private final ThucDonRepository thucDonRepository;
    private final KhuyenMaiRepository khuyenMaiRepository;
    private final NhanVienRepository nhanVienRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Ban> danhSachBan(String keyword, String trangThai) {
        String tuKhoa = StringUtils.hasText(keyword) ? keyword.trim() : null;
        String loc = StringUtils.hasText(trangThai) ? trangThai : null;
        return banRepository.search(tuKhoa, loc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Ban> danhSachBanTheoTrangThai(String trangThai) {
        return banRepository.search(null, trangThai);
    }

    @Override
    @Transactional(readOnly = true)
    public BanView xemBan(String maBan) {
        Ban ban = timBan(maBan);
        HoaDon hoaDon = hoaDonMo(maBan);
        return new BanView(ban, hoaDon == null ? null : taoHoaDonView(hoaDon, maBan));
    }

    @Override
    @Transactional(readOnly = true)
    public HoaDonView xemHoaDon(String maHoaDon) {
        HoaDon hoaDon = hoaDonRepository.findById(maHoaDon)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hóa đơn " + maHoaDon));
        return taoHoaDonView(hoaDon, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ThucDon> danhSachMonDangBan() {
        return thucDonRepository.findDangBan(TrangThaiMon.CON_MON);
    }

    @Override
    @Transactional(readOnly = true)
    public List<KhuyenMai> danhSachKhuyenMaiHieuLuc() {
        return khuyenMaiRepository.findHieuLuc(TrangThaiKhuyenMai.DANG_AP_DUNG, LocalDate.now());
    }

    @Override
    @Transactional
    public void themMon(String maBan, ThemMonForm form, String tenDangNhap) {
        Ban ban = timBan(maBan);
        ThucDon mon = thucDonRepository.findById(form.getMaThucDon())
                .orElseThrow(() -> new BusinessException("Món không tồn tại."));
        if (mon.getTrangThai() != null && !TrangThaiMon.CON_MON.equals(mon.getTrangThai())) {
            throw new BusinessException("Món " + mon.getTenMon() + " đã hết, không thể gọi.");
        }
        HoaDon hoaDon = hoaDonMo(maBan);
        if (hoaDon == null) {
            hoaDon = taoHoaDon(ban, timNhanVien(tenDangNhap), null, null, LocalDateTime.now());
        }
        congMon(hoaDon, mon, form.getSoLuong(), mon.getGiaTien());
        ban.setTrangThai(TrangThaiBan.CO_KHACH);
        tinhLaiTien(hoaDon);
    }

    @Override
    @Transactional
    public void capNhatSoLuong(String maBan, String maThucDon, int soLuong) {
        HoaDon hoaDon = batBuocHoaDonMo(maBan);
        ChiTietHoaDon dong = chiTietHoaDonRepository.findById(new ChiTietHoaDon.Id(maThucDon, hoaDon.getMaHoaDon()))
                .orElseThrow(() -> new BusinessException("Món không có trong hóa đơn."));
        if (soLuong > 99) {
            throw new BusinessException("Số lượng tối đa 99.");
        }
        if (soLuong <= 0) {
            chiTietHoaDonRepository.delete(dong);
        } else {
            dong.setSoLuong(soLuong);
            dong.setThanhTien(dong.getGiaTaiThoiDiemBan().multiply(BigDecimal.valueOf(soLuong)));
        }
        tinhLaiTien(hoaDon);
    }

    @Override
    @Transactional
    public void apKhuyenMai(String maBan, String maKhuyenMai) {
        HoaDon hoaDon = batBuocHoaDonMo(maBan);
        if (!StringUtils.hasText(maKhuyenMai)) {
            hoaDon.setKhuyenMai(null);
        } else {
            KhuyenMai khuyenMai = danhSachKhuyenMaiHieuLuc().stream()
                    .filter(km -> km.getMaKhuyenMai().equals(maKhuyenMai))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException("Khuyến mãi không tồn tại hoặc đã hết hiệu lực."));
            hoaDon.setKhuyenMai(khuyenMai);
        }
        tinhLaiTien(hoaDon);
    }

    @Override
    @Transactional
    public HoaDon thanhToan(String maBan) {
        Ban ban = timBan(maBan);
        HoaDon hoaDon = batBuocHoaDonMo(maBan);
        if (dsMon(hoaDon).isEmpty()) {
            throw new BusinessException("Hóa đơn chưa có món nào, không thể thanh toán.");
        }
        tinhLaiTien(hoaDon);
        hoaDon.setTrangThai(TrangThaiHoaDon.DA_THANH_TOAN);
        ban.setTrangThai(TrangThaiBan.TRONG);
        return hoaDon;
    }

    @Override
    @Transactional
    public void huyBan(String maBan) {
        Ban ban = timBan(maBan);
        HoaDon hoaDon = hoaDonMo(maBan);
        if (hoaDon == null && TrangThaiBan.TRONG.equals(ban.getTrangThai())) {
            throw new BusinessException(ban.getTenBan() + " đang trống, không có gì để hủy.");
        }
        if (hoaDon != null) {
            hoaDon.setTrangThai(TrangThaiHoaDon.DA_HUY);
        }
        ban.setTrangThai(TrangThaiBan.TRONG);
    }

    @Override
    @Transactional
    public void datBan(String maBan, DatBanForm form, String tenDangNhap) {
        Ban ban = timBan(maBan);
        if (!TrangThaiBan.TRONG.equals(ban.getTrangThai()) || hoaDonMo(maBan) != null) {
            throw new BusinessException("Chỉ đặt được bàn đang trống.");
        }
        taoHoaDon(ban, timNhanVien(tenDangNhap), form.getTenKhachHang().trim(),
                form.getSdtKhachHang().trim(), form.getGioDen());
        ban.setTrangThai(TrangThaiBan.DA_DAT);
    }

    @Override
    @Transactional
    public void chuyenBan(String maBan, String maBanDich) {
        Ban nguon = timBan(maBan);
        Ban dich = timBanDich(maBan, maBanDich);
        HoaDon hoaDon = batBuocHoaDonMo(maBan);
        if (!TrangThaiBan.TRONG.equals(dich.getTrangThai()) || hoaDonMo(maBanDich) != null) {
            throw new BusinessException("Chỉ chuyển được sang bàn đang trống.");
        }
        for (ChiTietDatBan cu : chiTietDatBanRepository.findByBanMaBanAndHoaDonMaHoaDon(maBan, hoaDon.getMaHoaDon())) {
            ChiTietDatBan moi = new ChiTietDatBan();
            moi.setId(new ChiTietDatBan.Id(dich.getMaBan(), cu.getNhanVien().getMaNhanVien(), hoaDon.getMaHoaDon()));
            moi.setBan(dich);
            moi.setNhanVien(cu.getNhanVien());
            moi.setHoaDon(hoaDon);
            moi.setTenKhachHang(cu.getTenKhachHang());
            moi.setSdtKhachHang(cu.getSdtKhachHang());
            moi.setNgayGioDatBan(cu.getNgayGioDatBan());
            chiTietDatBanRepository.delete(cu);
            chiTietDatBanRepository.save(moi);
        }
        dich.setTrangThai(nguon.getTrangThai());
        nguon.setTrangThai(TrangThaiBan.TRONG);
    }

    @Override
    @Transactional
    public void tachBan(String maBan, TachBanForm form, String tenDangNhap) {
        Ban nguon = timBan(maBan);
        Ban dich = timBanDich(maBan, form.getMaBanDich());
        HoaDon hoaDonNguon = batBuocHoaDonMo(maBan);
        if (TrangThaiBan.DA_DAT.equals(dich.getTrangThai())) {
            throw new BusinessException("Không thể tách món sang bàn đã đặt trước.");
        }
        List<ChiTietHoaDon> monNguon = dsMon(hoaDonNguon);
        Map<String, Integer> soLuongTach = form.getSoLuong();
        boolean coMonTach = false;
        for (ChiTietHoaDon dong : monNguon) {
            Integer sl = soLuongTach.get(dong.getThucDon().getMaThucDon());
            if (sl == null || sl == 0) {
                continue;
            }
            if (sl < 0 || sl > dong.getSoLuong()) {
                throw new BusinessException("Số lượng tách của " + dong.getThucDon().getTenMon()
                        + " phải từ 0 đến " + dong.getSoLuong() + ".");
            }
            coMonTach = true;
        }
        if (!coMonTach) {
            throw new BusinessException("Vui lòng nhập số lượng món cần tách.");
        }
        HoaDon hoaDonDich = hoaDonMo(dich.getMaBan());
        if (hoaDonDich == null) {
            hoaDonDich = taoHoaDon(dich, timNhanVien(tenDangNhap), null, null, LocalDateTime.now());
        }
        for (ChiTietHoaDon dong : monNguon) {
            Integer sl = soLuongTach.get(dong.getThucDon().getMaThucDon());
            if (sl == null || sl == 0) {
                continue;
            }
            congMon(hoaDonDich, dong.getThucDon(), sl, dong.getGiaTaiThoiDiemBan());
            int conLai = dong.getSoLuong() - sl;
            if (conLai == 0) {
                chiTietHoaDonRepository.delete(dong);
            } else {
                dong.setSoLuong(conLai);
                dong.setThanhTien(dong.getGiaTaiThoiDiemBan().multiply(BigDecimal.valueOf(conLai)));
            }
        }
        dich.setTrangThai(TrangThaiBan.CO_KHACH);
        tinhLaiTien(hoaDonDich);
        if (dsMon(hoaDonNguon).isEmpty()) {
            hoaDonNguon.setTongGiaTien(BigDecimal.ZERO);
            hoaDonNguon.setTrangThai(TrangThaiHoaDon.DA_HUY);
            nguon.setTrangThai(TrangThaiBan.TRONG);
        } else {
            tinhLaiTien(hoaDonNguon);
        }
    }

    @Override
    @Transactional
    public void gopBan(String maBan, String maBanDich) {
        Ban nguon = timBan(maBan);
        Ban dich = timBanDich(maBan, maBanDich);
        HoaDon hoaDonNguon = batBuocHoaDonMo(maBan);
        HoaDon hoaDonDich = hoaDonMo(maBanDich);
        if (hoaDonDich == null || !TrangThaiBan.CO_KHACH.equals(dich.getTrangThai())) {
            throw new BusinessException("Chỉ gộp được vào bàn đang có khách.");
        }
        for (ChiTietHoaDon dong : dsMon(hoaDonNguon)) {
            congMon(hoaDonDich, dong.getThucDon(), dong.getSoLuong(), dong.getGiaTaiThoiDiemBan());
            chiTietHoaDonRepository.delete(dong);
        }
        hoaDonNguon.setTongGiaTien(BigDecimal.ZERO);
        hoaDonNguon.setTrangThai(TrangThaiHoaDon.DA_HUY);
        nguon.setTrangThai(TrangThaiBan.TRONG);
        tinhLaiTien(hoaDonDich);
    }

    private Ban timBan(String maBan) {
        return banRepository.findById(maBan)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy bàn " + maBan));
    }

    private Ban timBanDich(String maBan, String maBanDich) {
        if (!StringUtils.hasText(maBanDich)) {
            throw new BusinessException("Vui lòng chọn bàn đích.");
        }
        if (maBan.equals(maBanDich)) {
            throw new BusinessException("Bàn đích phải khác bàn hiện tại.");
        }
        return banRepository.findById(maBanDich)
                .orElseThrow(() -> new BusinessException("Bàn đích không tồn tại."));
    }

    private NhanVien timNhanVien(String tenDangNhap) {
        return nhanVienRepository.findByTaiKhoanTenDangNhap(tenDangNhap)
                .orElseThrow(() -> new BusinessException("Tài khoản chưa gắn với nhân viên nào, không thể lập hóa đơn."));
    }

    private HoaDon hoaDonMo(String maBan) {
        List<HoaDon> ds = chiTietDatBanRepository.findHoaDonCuaBan(maBan, TrangThaiHoaDon.CHUA_THANH_TOAN);
        return ds.isEmpty() ? null : ds.getFirst();
    }

    private HoaDon batBuocHoaDonMo(String maBan) {
        HoaDon hoaDon = hoaDonMo(maBan);
        if (hoaDon == null) {
            throw new BusinessException("Bàn " + maBan + " chưa có hóa đơn đang mở.");
        }
        return hoaDon;
    }

    private HoaDon taoHoaDon(Ban ban, NhanVien nhanVien, String tenKhach, String sdtKhach, LocalDateTime ngayGioDat) {
        HoaDon moi = new HoaDon();
        moi.setMaHoaDon(CodeGenerator.generate("HD"));
        moi.setTongGiaTien(BigDecimal.ZERO);
        moi.setNgayGio(LocalDateTime.now());
        moi.setTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN);
        HoaDon hoaDon = hoaDonRepository.save(moi);

        ChiTietDatBan datBan = new ChiTietDatBan();
        datBan.setId(new ChiTietDatBan.Id(ban.getMaBan(), nhanVien.getMaNhanVien(), hoaDon.getMaHoaDon()));
        datBan.setBan(ban);
        datBan.setNhanVien(nhanVien);
        datBan.setHoaDon(hoaDon);
        datBan.setTenKhachHang(tenKhach);
        datBan.setSdtKhachHang(sdtKhach);
        datBan.setNgayGioDatBan(ngayGioDat);
        chiTietDatBanRepository.save(datBan);
        return hoaDon;
    }

    private void congMon(HoaDon hoaDon, ThucDon mon, int soLuong, BigDecimal gia) {
        ChiTietHoaDon.Id id = new ChiTietHoaDon.Id(mon.getMaThucDon(), hoaDon.getMaHoaDon());
        ChiTietHoaDon dong = chiTietHoaDonRepository.findById(id).orElse(null);
        if (dong == null) {
            dong = new ChiTietHoaDon();
            dong.setId(id);
            dong.setThucDon(mon);
            dong.setHoaDon(hoaDon);
            dong.setSoLuong(0);
            dong.setGiaTaiThoiDiemBan(gia);
        }
        int tong = dong.getSoLuong() + soLuong;
        if (tong > 99) {
            throw new BusinessException("Số lượng món " + mon.getTenMon() + " tối đa 99.");
        }
        dong.setSoLuong(tong);
        dong.setThanhTien(dong.getGiaTaiThoiDiemBan().multiply(BigDecimal.valueOf(tong)));
        chiTietHoaDonRepository.save(dong);
    }

    private List<ChiTietHoaDon> dsMon(HoaDon hoaDon) {
        return chiTietHoaDonRepository.findByHoaDonMaHoaDonOrderByThucDonTenMonAsc(hoaDon.getMaHoaDon());
    }

    private void tinhLaiTien(HoaDon hoaDon) {
        BigDecimal tamTinh = tinhTamTinh(dsMon(hoaDon));
        hoaDon.setTongGiaTien(tamTinh.subtract(tinhGiam(tamTinh, hoaDon.getKhuyenMai()))
                .setScale(0, RoundingMode.HALF_UP));
    }

    private BigDecimal tinhTamTinh(List<ChiTietHoaDon> chiTiet) {
        return chiTiet.stream()
                .map(ChiTietHoaDon::getThanhTien)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal tinhGiam(BigDecimal tamTinh, KhuyenMai khuyenMai) {
        if (khuyenMai == null || khuyenMai.getGiaTriGiam() == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal giam = LoaiKhuyenMai.PHAN_TRAM.equals(khuyenMai.getLoaiKhuyenMai())
                ? tamTinh.multiply(khuyenMai.getGiaTriGiam()).divide(MOT_TRAM, 0, RoundingMode.HALF_UP)
                : khuyenMai.getGiaTriGiam();
        return giam.min(tamTinh);
    }

    private HoaDonView taoHoaDonView(HoaDon hoaDon, String maBan) {
        List<ChiTietHoaDon> chiTiet = dsMon(hoaDon);
        List<ChiTietDatBan> dsDatBan = maBan == null
                ? chiTietDatBanRepository.findByHoaDonMaHoaDonOrderByNgayGioDatBanAsc(hoaDon.getMaHoaDon())
                : chiTietDatBanRepository.findByBanMaBanAndHoaDonMaHoaDon(maBan, hoaDon.getMaHoaDon());
        BigDecimal tamTinh = tinhTamTinh(chiTiet);
        return new HoaDonView(hoaDon, chiTiet, dsDatBan.isEmpty() ? null : dsDatBan.getFirst(),
                tamTinh, tinhGiam(tamTinh, hoaDon.getKhuyenMai()));
    }
}
