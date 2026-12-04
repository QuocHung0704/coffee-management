package coffeemanagement.service.impl;

import coffeemanagement.constant.DinhDangFile;
import coffeemanagement.constant.MucBaoCao;
import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.constant.TrangThaiTaiKhoan;
import coffeemanagement.dto.BaoCaoView;
import coffeemanagement.dto.CotBaoCao;
import coffeemanagement.dto.FileBaoCao;
import coffeemanagement.entity.NhanVien;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.repository.ChiTietDatBanRepository;
import coffeemanagement.repository.ChiTieuRepository;
import coffeemanagement.repository.DonNhapRepository;
import coffeemanagement.repository.DonXuatRepository;
import coffeemanagement.repository.HoaDonRepository;
import coffeemanagement.repository.NhanVienRepository;
import coffeemanagement.service.BaoCaoService;
import coffeemanagement.util.GhiFileBaoCao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class BaoCaoServiceImpl implements BaoCaoService {

    private static final int SO_NGAY_TOI_DA = 366;
    private static final DateTimeFormatter NGAY_FILE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final HoaDonRepository hoaDonRepository;
    private final DonNhapRepository donNhapRepository;
    private final DonXuatRepository donXuatRepository;
    private final ChiTieuRepository chiTieuRepository;
    private final NhanVienRepository nhanVienRepository;
    private final ChiTietDatBanRepository chiTietDatBanRepository;

    @Override
    @Transactional(readOnly = true)
    public BaoCaoView lapBaoCao(MucBaoCao muc, LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay.isAfter(denNgay)) {
            throw new BusinessException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        }
        if (ChronoUnit.DAYS.between(tuNgay, denNgay) + 1 > SO_NGAY_TOI_DA) {
            throw new BusinessException("Chỉ lập báo cáo tối đa " + SO_NGAY_TOI_DA + " ngày mỗi lần.");
        }
        return switch (muc) {
            case TAT_CA -> baoCaoTatCa(tuNgay, denNgay);
            case BAN_HANG -> {
                SoLieuNgay banHang = banHang(tuNgay, denNgay);
                yield bangTheoNgay(muc, tuNgay, denNgay,
                        List.of(CotBaoCao.so("Số hóa đơn", "SoHoaDon"), CotBaoCao.tien("Thu", "Thu")),
                        ngay -> List.of(banHang.so(ngay), banHang.tien(ngay)),
                        "Thu = tổng tiền hóa đơn đã thanh toán (đã trừ khuyến mãi).");
            }
            case NHAP -> {
                SoLieuNgay nhap = gom(donNhapRepository.findNgayVaTongTien(tuNgay, denNgay));
                yield bangTheoNgay(muc, tuNgay, denNgay,
                        List.of(CotBaoCao.so("Số phiếu nhập", "SoPhieu"), CotBaoCao.tien("Chi", "Chi")),
                        ngay -> List.of(nhap.so(ngay), nhap.tien(ngay)),
                        "Chi = tổng tiền các phiếu nhập kho.");
            }
            case XUAT -> {
                SoLieuNgay xuat = gom(donXuatRepository.findNgayVaTongTien(tuNgay, denNgay));
                yield bangTheoNgay(muc, tuNgay, denNgay,
                        List.of(CotBaoCao.so("Số phiếu xuất", "SoPhieu"), CotBaoCao.tien("Chi", "Chi")),
                        ngay -> List.of(xuat.so(ngay), xuat.tien(ngay)),
                        "Chi = giá trị hàng xuất kho (không cộng vào báo cáo Tất cả).");
            }
            case NHAP_XUAT -> {
                SoLieuNgay nhap = gom(donNhapRepository.findNgayVaTongTien(tuNgay, denNgay));
                SoLieuNgay xuat = gom(donXuatRepository.findNgayVaTongTien(tuNgay, denNgay));
                yield bangTheoNgay(muc, tuNgay, denNgay,
                        List.of(CotBaoCao.tien("Chi nhập hàng", "ChiNhap"), CotBaoCao.tien("Chi xuất kho", "ChiXuat")),
                        ngay -> List.of(nhap.tien(ngay), xuat.tien(ngay)),
                        "Chi xuất kho = giá trị hàng xuất kho theo đơn giá lúc xuất.");
            }
            case LUONG -> {
                BigDecimal luongThang = tongLuongThang();
                yield bangTheoNgay(muc, tuNgay, denNgay,
                        List.of(CotBaoCao.tien("Chi lương", "ChiLuong")),
                        ngay -> List.of(luongNgay(luongThang, ngay)),
                        "Chi lương mỗi ngày = tổng lương tháng theo chức vụ của nhân viên đang hoạt động ÷ số ngày trong tháng.");
            }
            case PHI_KHAC -> {
                SoLieuNgay phiKhac = gom(chiTieuRepository.findNgayVaSoTien(tuNgay, denNgay));
                yield bangTheoNgay(muc, tuNgay, denNgay,
                        List.of(CotBaoCao.so("Số khoản chi", "SoKhoan"), CotBaoCao.tien("Chi", "Chi")),
                        ngay -> List.of(phiKhac.so(ngay), phiKhac.tien(ngay)),
                        "Chi = các khoản chi tiêu đã ghi nhận.");
            }
            case TT_NHAN_VIEN -> baoCaoNhanVien(tuNgay, denNgay);
        };
    }

    @Override
    public FileBaoCao xuatFile(BaoCaoView baoCao, DinhDangFile dinhDang) {
        byte[] noiDung = switch (dinhDang) {
            case TXT -> GhiFileBaoCao.txt(baoCao);
            case XLSX -> GhiFileBaoCao.xlsx(baoCao);
            case SQL -> GhiFileBaoCao.sql(baoCao);
        };
        String tenFile = "bao-cao-" + baoCao.muc().getMaFile() + "-" + baoCao.tuNgay().format(NGAY_FILE)
                + "-" + baoCao.denNgay().format(NGAY_FILE) + dinhDang.getDuoi();
        return new FileBaoCao(tenFile, dinhDang.getContentType(), noiDung);
    }

    private BaoCaoView baoCaoTatCa(LocalDate tuNgay, LocalDate denNgay) {
        SoLieuNgay banHang = banHang(tuNgay, denNgay);
        SoLieuNgay nhap = gom(donNhapRepository.findNgayVaTongTien(tuNgay, denNgay));
        SoLieuNgay phiKhac = gom(chiTieuRepository.findNgayVaSoTien(tuNgay, denNgay));
        BigDecimal luongThang = tongLuongThang();
        return bangTheoNgay(MucBaoCao.TAT_CA, tuNgay, denNgay,
                List.of(CotBaoCao.tien("Thu", "Thu"), CotBaoCao.tien("Chi", "Chi")),
                ngay -> List.of(banHang.tien(ngay),
                        nhap.tien(ngay).add(phiKhac.tien(ngay)).add(luongNgay(luongThang, ngay))),
                "Thu = bán hàng. Chi = nhập hàng + lương + phí khác (không gồm xuất kho để tránh tính trùng tiền nhập).");
    }

    private BaoCaoView baoCaoNhanVien(LocalDate tuNgay, LocalDate denNgay) {
        Map<String, Long> soHoaDon = new HashMap<>();
        for (Object[] d : chiTietDatBanRepository.demHoaDonTheoNhanVien(TrangThaiHoaDon.DA_THANH_TOAN,
                tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay())) {
            soHoaDon.put((String) d[0], ((Number) d[1]).longValue());
        }
        List<CotBaoCao> cot = List.of(
                CotBaoCao.so("STT", "Stt"),
                CotBaoCao.chu("Mã NV", "MaNhanVien"),
                CotBaoCao.chu("Họ và tên", "HoVaTen"),
                CotBaoCao.chu("Chức vụ", "ChucVu"),
                CotBaoCao.chu("Số điện thoại", "SoDienThoai"),
                CotBaoCao.chu("Trạng thái", "TrangThai"),
                CotBaoCao.tien("Lương tháng", "Luong"),
                CotBaoCao.so("Số HĐ đã lập", "SoHoaDonLap"));
        List<List<Object>> dong = new ArrayList<>();
        long stt = 1;
        for (NhanVien nv : nhanVienRepository.findAllByOrderByHoVaTenAsc()) {
            dong.add(List.of(stt++,
                    nv.getMaNhanVien(),
                    nv.getHoVaTen(),
                    nv.getChucVu() == null ? "Chưa phân" : nv.getChucVu().getTenChucVu(),
                    nv.getSoDienThoai() == null ? "" : nv.getSoDienThoai(),
                    nv.getTaiKhoan().getTrangThai(),
                    nv.getChucVu() == null ? BigDecimal.ZERO : nv.getChucVu().getLuong(),
                    soHoaDon.getOrDefault(nv.getMaNhanVien(), 0L)));
        }
        return new BaoCaoView(MucBaoCao.TT_NHAN_VIEN, tuNgay, denNgay, cot, dong, tongCot(cot, dong),
                "Số HĐ đã lập = số hóa đơn đã thanh toán trong khoảng ngày mà nhân viên là người mở bàn/nhận đặt.");
    }

    private BaoCaoView bangTheoNgay(MucBaoCao muc, LocalDate tuNgay, LocalDate denNgay, List<CotBaoCao> cotSoLieu,
                                    Function<LocalDate, List<Object>> giaTriNgay, String ghiChu) {
        List<CotBaoCao> cot = new ArrayList<>();
        cot.add(CotBaoCao.ngay("Ngày", "Ngay"));
        cot.addAll(cotSoLieu);
        List<List<Object>> dong = new ArrayList<>();
        for (LocalDate ngay = tuNgay; !ngay.isAfter(denNgay); ngay = ngay.plusDays(1)) {
            List<Object> hang = new ArrayList<>();
            hang.add(ngay);
            hang.addAll(giaTriNgay.apply(ngay));
            dong.add(hang);
        }
        return new BaoCaoView(muc, tuNgay, denNgay, cot, dong, tongCot(cot, dong), ghiChu);
    }

    private List<Object> tongCot(List<CotBaoCao> cot, List<List<Object>> dong) {
        List<Object> tong = new ArrayList<>();
        for (int i = 0; i < cot.size(); i++) {
            if (i == 0) {
                tong.add("Tổng");
            } else if (cot.get(i).kieu() == CotBaoCao.Kieu.TIEN) {
                int cotSo = i;
                tong.add(dong.stream().map(h -> (BigDecimal) h.get(cotSo)).reduce(BigDecimal.ZERO, BigDecimal::add));
            } else if (cot.get(i).kieu() == CotBaoCao.Kieu.SO) {
                int cotSo = i;
                tong.add(dong.stream().mapToLong(h -> ((Number) h.get(cotSo)).longValue()).sum());
            } else {
                tong.add("");
            }
        }
        return tong;
    }

    private SoLieuNgay banHang(LocalDate tuNgay, LocalDate denNgay) {
        SoLieuNgay soLieu = new SoLieuNgay();
        for (Object[] d : hoaDonRepository.findNgayGioVaTongTien(TrangThaiHoaDon.DA_THANH_TOAN,
                tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay())) {
            soLieu.cong(((LocalDateTime) d[0]).toLocalDate(), (BigDecimal) d[1]);
        }
        return soLieu;
    }

    private SoLieuNgay gom(List<Object[]> dongNgayVaTien) {
        SoLieuNgay soLieu = new SoLieuNgay();
        for (Object[] d : dongNgayVaTien) {
            soLieu.cong((LocalDate) d[0], (BigDecimal) d[1]);
        }
        return soLieu;
    }

    private BigDecimal tongLuongThang() {
        return nhanVienRepository.findAll().stream()
                .filter(nv -> nv.getChucVu() != null)
                .filter(nv -> TrangThaiTaiKhoan.HOAT_DONG.equals(nv.getTaiKhoan().getTrangThai()))
                .map(nv -> nv.getChucVu().getLuong())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal luongNgay(BigDecimal luongThang, LocalDate ngay) {
        return luongThang.divide(BigDecimal.valueOf(ngay.lengthOfMonth()), 0, RoundingMode.HALF_UP);
    }

    private static final class SoLieuNgay {
        private final Map<LocalDate, BigDecimal> tien = new HashMap<>();
        private final Map<LocalDate, Long> so = new HashMap<>();

        private void cong(LocalDate ngay, BigDecimal soTien) {
            tien.merge(ngay, soTien == null ? BigDecimal.ZERO : soTien, BigDecimal::add);
            so.merge(ngay, 1L, Long::sum);
        }

        private BigDecimal tien(LocalDate ngay) {
            return tien.getOrDefault(ngay, BigDecimal.ZERO);
        }

        private Long so(LocalDate ngay) {
            return so.getOrDefault(ngay, 0L);
        }
    }
}
