package coffeemanagement.service.impl;

import coffeemanagement.constant.QuyDinhDatBan;
import coffeemanagement.constant.LyDoHuy;
import coffeemanagement.constant.TrangThaiBan;
import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.constant.TrangThaiKhuyenMai;
import coffeemanagement.constant.TrangThaiMon;
import coffeemanagement.dto.BanTheoNgay;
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
import coffeemanagement.util.TinhTien;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BanHangServiceImpl implements BanHangService {

    private final BanRepository banRepository;
    private final HoaDonRepository hoaDonRepository;
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;
    private final ChiTietDatBanRepository chiTietDatBanRepository;
    private final ThucDonRepository thucDonRepository;
    private final KhuyenMaiRepository khuyenMaiRepository;
    private final NhanVienRepository nhanVienRepository;

    @Override
    @Transactional(readOnly = true)
    public List<BanTheoNgay> danhSachBan(String keyword, String trangThai, LocalDate ngay) {
        String tuKhoa = StringUtils.hasText(keyword) ? keyword.trim() : null;
        Map<String, LichBan> lich = lichTatCaBan();
        return banRepository.search(tuKhoa, null).stream()
                .map(ban -> {
                    LichBan lichBan = lich.getOrDefault(ban.getMaBan(), new LichBan());
                    return new BanTheoNgay(ban, trangThaiTheoNgay(ban, lichBan, ngay), lichBan.dsLuotDatNgay(ngay),
                            laHomNay(ngay) && lichBan.phien(ngay) != null);
                })
                .filter(b -> !StringUtils.hasText(trangThai) || b.trangThai().equals(trangThai))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BanView xemBan(String maBan, LocalDate ngay) {
        Ban ban = timBan(maBan);
        LichBan lich = lichCuaBan(maBan);
        boolean homNay = laHomNay(ngay);
        ChiTietDatBan phienNgay = lich.phien(ngay);
        HoaDonView phien = phienNgay != null ? taoHoaDonView(phienNgay.getHoaDon(), maBan) : null;
        boolean choDonBan = homNay && phien == null && TrangThaiBan.CO_KHACH.equals(ban.getTrangThai());
        return new BanView(ban, trangThaiTheoNgay(ban, lich, ngay), phien, lich.dsLuotDatNgay(ngay),
                homNay ? luotDatDangGiu(lich) : null, homNay ? gioBatDauGiuBanTiepTheo(lich) : null, choDonBan);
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
        HoaDon hoaDon = hoaDonPhucVuHoacMoMoi(ban, timNhanVien(tenDangNhap));
        congMon(hoaDon, mon, form.getSoLuong(), mon.getGiaTien());
        ban.setTrangThai(TrangThaiBan.CO_KHACH);
        tinhLaiTien(hoaDon);
    }

    @Override
    @Transactional
    public boolean capNhatSoLuong(String maBan, String maThucDon, int soLuong) {
        ChiTietDatBan phien = batBuocPhienPhucVu(maBan);
        HoaDon hoaDon = phien.getHoaDon();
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
        boolean huyHoaDonTrong = phien.getTenKhachHang() == null && dsMon(hoaDon).isEmpty();
        if (huyHoaDonTrong) {
            huyHoaDon(hoaDon, LyDoHuy.BO_HET_MON);
        } else if (dsMon(hoaDon).isEmpty()) {
            hoaDon.setNgayGio(phien.getNgayGioDatBan());
        }
        dongBoTrangThai(timBan(maBan));
        return huyHoaDonTrong;
    }

    @Override
    @Transactional
    public void apKhuyenMai(String maBan, String maKhuyenMai) {
        HoaDon hoaDon = batBuocHoaDonPhucVu(maBan);
        boolean giuKhuyenMaiDangChon = hoaDon.getKhuyenMai() != null
                && hoaDon.getKhuyenMai().getMaKhuyenMai().equals(maKhuyenMai);
        if (!StringUtils.hasText(maKhuyenMai)) {
            hoaDon.setKhuyenMai(null);
        } else if (!giuKhuyenMaiDangChon) {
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
    public HoaDon thanhToan(String maBan, LocalDate ngay) {
        Ban ban = timBan(maBan);
        HoaDon hoaDon = chotThanhToan(batBuocPhienPhucVu(maBan, ngay).getHoaDon());
        if (laHomNay(ngay)) {
            ban.setTrangThai(TrangThaiBan.CO_KHACH);
        }
        return hoaDon;
    }

    @Override
    @Transactional
    public HoaDon thanhToanHoaDonCu(String maHoaDon) {
        HoaDon hoaDon = hoaDonRepository.findById(maHoaDon)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hóa đơn " + maHoaDon));
        if (!TrangThaiHoaDon.CHUA_THANH_TOAN.equals(hoaDon.getTrangThai())) {
            throw new BusinessException("Hóa đơn " + maHoaDon + " không còn chờ thanh toán.");
        }
        boolean laHoaDonHomNay = chiTietDatBanRepository.findByHoaDonMaHoaDonOrderByNgayGioDatBanAsc(maHoaDon).stream()
                .anyMatch(dong -> !dong.getNgayGioDatBan().toLocalDate().isBefore(LocalDate.now()));
        if (laHoaDonHomNay) {
            throw new BusinessException("Hóa đơn của hôm nay, vui lòng thanh toán ở màn Bán hàng.");
        }
        return chotThanhToan(hoaDon);
    }

    @Override
    @Transactional
    public void huyDatBan(String maBan, String maHoaDon, String lyDo, String ghiChu) {
        huyHoaDon(timLuotDat(lichCuaBan(maBan), maHoaDon).getHoaDon(), lyDoHuyChonTay(lyDo, ghiChu));
    }

    @Override
    @Transactional
    public void datBan(String maBan, DatBanForm form, String tenDangNhap) {
        Ban ban = timBan(maBan);
        if (!form.getGioDen().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Giờ khách đến phải sau thời điểm hiện tại.");
        }
        taoHoaDon(ban, timNhanVien(tenDangNhap), form.getTenKhachHang().trim(),
                form.getSdtKhachHang().trim(), form.getGioDen());
    }

    @Override
    @Transactional
    public void chuyenBan(String maBan, String maBanDich, String maHoaDonDat) {
        Ban nguon = timBan(maBan);
        Ban dich = timBanDich(maBan, maBanDich);
        LichBan lichNguon = lichCuaBan(maBan);
        HoaDon hoaDon;
        if (StringUtils.hasText(maHoaDonDat)) {
            hoaDon = timLuotDat(lichNguon, maHoaDonDat).getHoaDon();
        } else {
            if (lichNguon.phienHomNay() == null) {
                throw new BusinessException(nguon.getTenBan() + " chưa có hóa đơn đang phục vụ để chuyển.");
            }
            LichBan lichDich = lichCuaBan(maBanDich);
            if (lichDich.phienHomNay() != null || luotDatDangGiu(lichDich) != null
                    || TrangThaiBan.CO_KHACH.equals(dich.getTrangThai())) {
                throw new BusinessException("Chỉ chuyển được sang bàn đang trống.");
            }
            hoaDon = lichNguon.phienHomNay().getHoaDon();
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
        dongBoTrangThai(nguon);
        dongBoTrangThai(dich);
    }

    @Override
    @Transactional
    public void tachBan(String maBan, TachBanForm form, String tenDangNhap) {
        Ban nguon = timBan(maBan);
        Ban dich = timBanDich(maBan, form.getMaBanDich());
        HoaDon hoaDonNguon = batBuocHoaDonPhucVu(maBan);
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
        HoaDon hoaDonDich = hoaDonPhucVuHoacMoMoi(dich, timNhanVien(tenDangNhap));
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
            huyHoaDon(hoaDonNguon, LyDoHuy.TACH_BAN);
            dongBoTrangThai(nguon);
        } else {
            tinhLaiTien(hoaDonNguon);
        }
    }

    @Override
    @Transactional
    public void gopBan(String maBan, String maBanDich) {
        Ban nguon = timBan(maBan);
        Ban dich = timBanDich(maBan, maBanDich);
        HoaDon hoaDonNguon = batBuocHoaDonPhucVu(maBan);
        LichBan lichDich = lichCuaBan(maBanDich);
        if (lichDich.phienHomNay() == null) {
            throw new BusinessException("Chỉ gộp được vào bàn đang có khách.");
        }
        HoaDon hoaDonDich = lichDich.phienHomNay().getHoaDon();
        for (ChiTietHoaDon dong : dsMon(hoaDonNguon)) {
            congMon(hoaDonDich, dong.getThucDon(), dong.getSoLuong(), dong.getGiaTaiThoiDiemBan());
            chiTietHoaDonRepository.delete(dong);
        }
        hoaDonNguon.setTongGiaTien(BigDecimal.ZERO);
        huyHoaDon(hoaDonNguon, LyDoHuy.GOP_BAN);
        tinhLaiTien(hoaDonDich);
        dongBoTrangThai(nguon);
        dich.setTrangThai(TrangThaiBan.CO_KHACH);
    }

    @Override
    @Transactional
    public void donBanQuaNgay() {
        LocalDateTime dauNgay = LocalDate.now().atStartOfDay();
        Map<String, LichBan> lich = lichTatCaBan();
        for (Ban ban : banRepository.findAll()) {
            boolean coPhienHomNay = lich.containsKey(ban.getMaBan()) && lich.get(ban.getMaBan()).phienHomNay() != null;
            if (TrangThaiBan.CO_KHACH.equals(ban.getTrangThai()) && !coPhienHomNay
                    && !chiTietDatBanRepository.existsByBanMaBanAndHoaDonTrangThaiAndHoaDonNgayGioGreaterThanEqual(
                    ban.getMaBan(), TrangThaiHoaDon.DA_THANH_TOAN, dauNgay)) {
                ban.setTrangThai(TrangThaiBan.TRONG);
            }
        }
    }

    private static final class LichBan {
        private final Map<LocalDate, ChiTietDatBan> phienTheoNgay = new HashMap<>();
        private final List<ChiTietDatBan> dsLuotDat = new ArrayList<>();

        private ChiTietDatBan phien(LocalDate ngay) {
            return phienTheoNgay.get(ngay);
        }

        private ChiTietDatBan phienHomNay() {
            return phien(LocalDate.now());
        }

        private List<ChiTietDatBan> dsLuotDatNgay(LocalDate ngay) {
            return dsLuotDat.stream()
                    .filter(dat -> dat.getNgayGioDatBan().toLocalDate().equals(ngay))
                    .sorted(Comparator.comparing(ChiTietDatBan::getNgayGioDatBan))
                    .toList();
        }

        private void them(ChiTietDatBan dong, boolean coMon) {
            if (!coMon && dong.getTenKhachHang() != null) {
                dsLuotDat.add(dong);
            } else {
                phienTheoNgay.putIfAbsent(dong.getNgayGioDatBan().toLocalDate(), dong);
            }
        }
    }

    private Map<String, LichBan> lichTatCaBan() {
        Set<String> hoaDonCoMon = new HashSet<>(chiTietHoaDonRepository.findMaHoaDonCoMon(TrangThaiHoaDon.CHUA_THANH_TOAN));
        Map<String, LichBan> lich = new HashMap<>();
        for (ChiTietDatBan dong : chiTietDatBanRepository.findByHoaDonTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN)) {
            lich.computeIfAbsent(dong.getBan().getMaBan(), ma -> new LichBan())
                    .them(dong, hoaDonCoMon.contains(dong.getHoaDon().getMaHoaDon()));
        }
        return lich;
    }

    private LichBan lichCuaBan(String maBan) {
        LichBan lich = new LichBan();
        for (ChiTietDatBan dong : chiTietDatBanRepository.findByBanMaBanAndHoaDonTrangThai(maBan, TrangThaiHoaDon.CHUA_THANH_TOAN)) {
            lich.them(dong, chiTietHoaDonRepository.existsByHoaDonMaHoaDon(dong.getHoaDon().getMaHoaDon()));
        }
        return lich;
    }

    private boolean laHomNay(LocalDate ngay) {
        return LocalDate.now().equals(ngay);
    }

    private String trangThaiTheoNgay(Ban ban, LichBan lich, LocalDate ngay) {
        if (lich.phien(ngay) != null || (laHomNay(ngay) && TrangThaiBan.CO_KHACH.equals(ban.getTrangThai()))) {
            return TrangThaiBan.CO_KHACH;
        }
        return lich.dsLuotDatNgay(ngay).isEmpty() ? TrangThaiBan.TRONG : TrangThaiBan.DA_DAT;
    }

    private ChiTietDatBan luotDatDangGiu(LichBan lich) {
        LocalDateTime bayGio = LocalDateTime.now();
        return lich.dsLuotDatNgay(bayGio.toLocalDate()).stream()
                .filter(dat -> !bayGio.isBefore(batDauGiuBan(dat)))
                .findFirst()
                .orElse(null);
    }

    private LocalDateTime gioBatDauGiuBanTiepTheo(LichBan lich) {
        LocalDateTime bayGio = LocalDateTime.now();
        return lich.dsLuotDatNgay(bayGio.toLocalDate()).stream()
                .map(this::batDauGiuBan)
                .filter(bayGio::isBefore)
                .findFirst()
                .orElse(null);
    }

    private LocalDateTime batDauGiuBan(ChiTietDatBan luotDat) {
        return luotDat.getNgayGioDatBan().minusHours(QuyDinhDatBan.SO_GIO_GIU_BAN);
    }

    private ChiTietDatBan timLuotDat(LichBan lich, String maHoaDon) {
        return lich.dsLuotDat.stream()
                .filter(dat -> dat.getHoaDon().getMaHoaDon().equals(maHoaDon))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Không tìm thấy lượt đặt " + maHoaDon + " của bàn này."));
    }

    private HoaDon hoaDonPhucVuHoacMoMoi(Ban ban, NhanVien nhanVien) {
        LichBan lich = lichCuaBan(ban.getMaBan());
        if (lich.phienHomNay() != null) {
            return lich.phienHomNay().getHoaDon();
        }
        ChiTietDatBan dangGiu = luotDatDangGiu(lich);
        if (dangGiu != null) {
            dangGiu.getHoaDon().setNgayGio(LocalDateTime.now());
            return dangGiu.getHoaDon();
        }
        return taoHoaDon(ban, nhanVien, null, null, LocalDateTime.now());
    }

    private ChiTietDatBan batBuocPhienPhucVu(String maBan) {
        return batBuocPhienPhucVu(maBan, LocalDate.now());
    }

    private ChiTietDatBan batBuocPhienPhucVu(String maBan, LocalDate ngay) {
        ChiTietDatBan phien = lichCuaBan(maBan).phien(ngay);
        if (phien == null) {
            throw new BusinessException("Bàn " + maBan + " chưa có hóa đơn đang phục vụ.");
        }
        return phien;
    }

    private HoaDon batBuocHoaDonPhucVu(String maBan) {
        return batBuocPhienPhucVu(maBan).getHoaDon();
    }

    private HoaDon chotThanhToan(HoaDon hoaDon) {
        if (dsMon(hoaDon).isEmpty()) {
            throw new BusinessException("Hóa đơn chưa có món nào, không thể thanh toán.");
        }
        tinhLaiTien(hoaDon);
        hoaDon.setTrangThai(TrangThaiHoaDon.DA_THANH_TOAN);
        hoaDon.setNgayGio(LocalDateTime.now());
        return hoaDon;
    }

    private void huyHoaDon(HoaDon hoaDon, String lyDo) {
        hoaDon.setTrangThai(TrangThaiHoaDon.DA_HUY);
        hoaDon.setLyDoHuy(lyDo);
    }

    private String lyDoHuyChonTay(String lyDo, String ghiChu) {
        if (!StringUtils.hasText(lyDo)) {
            throw new BusinessException("Vui lòng chọn lý do hủy.");
        }
        if (!LyDoHuy.CHON_TAY.contains(lyDo)) {
            throw new BusinessException("Lý do hủy không hợp lệ.");
        }
        if (!LyDoHuy.KHAC.equals(lyDo)) {
            return lyDo;
        }
        if (!StringUtils.hasText(ghiChu)) {
            throw new BusinessException("Vui lòng nhập lý do hủy cụ thể.");
        }
        String chiTiet = ghiChu.trim();
        if (chiTiet.length() > 200) {
            throw new BusinessException("Lý do hủy tối đa 200 ký tự.");
        }
        return LyDoHuy.KHAC + ": " + chiTiet;
    }

    private void dongBoTrangThai(Ban ban) {
        ban.setTrangThai(lichCuaBan(ban.getMaBan()).phienHomNay() != null ? TrangThaiBan.CO_KHACH : TrangThaiBan.TRONG);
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

    private HoaDon taoHoaDon(Ban ban, NhanVien nhanVien, String tenKhach, String sdtKhach, LocalDateTime ngayGioDat) {
        HoaDon moi = new HoaDon();
        moi.setMaHoaDon(CodeGenerator.generate("HD"));
        moi.setTongGiaTien(BigDecimal.ZERO);
        moi.setNgayGio(ngayGioDat);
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
        hoaDon.setTongGiaTien(TinhTien.tongCong(TinhTien.tamTinh(dsMon(hoaDon)), hoaDon.getKhuyenMai()));
    }

    private HoaDonView taoHoaDonView(HoaDon hoaDon, String maBan) {
        List<ChiTietDatBan> dsDatBan = maBan == null
                ? chiTietDatBanRepository.findByHoaDonMaHoaDonOrderByNgayGioDatBanAsc(hoaDon.getMaHoaDon())
                : chiTietDatBanRepository.findByBanMaBanAndHoaDonMaHoaDon(maBan, hoaDon.getMaHoaDon());
        return HoaDonView.of(hoaDon, dsMon(hoaDon), dsDatBan.isEmpty() ? null : dsDatBan.getFirst());
    }
}
