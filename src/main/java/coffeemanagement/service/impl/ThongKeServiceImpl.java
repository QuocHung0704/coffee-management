package coffeemanagement.service.impl;

import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.dto.MonBanChay;
import coffeemanagement.dto.ThongKeGio;
import coffeemanagement.dto.ThongKeNgay;
import coffeemanagement.dto.ThongKeView;
import coffeemanagement.dto.TongHopKy;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.repository.ChiTietHoaDonRepository;
import coffeemanagement.repository.ChiTieuRepository;
import coffeemanagement.repository.DonNhapRepository;
import coffeemanagement.repository.HoaDonRepository;
import coffeemanagement.service.ThongKeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ThongKeServiceImpl implements ThongKeService {

    private static final int SO_NGAY_TOI_DA = 366;
    private static final int SO_MON_BAN_CHAY = 10;

    private final HoaDonRepository hoaDonRepository;
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;
    private final ChiTieuRepository chiTieuRepository;
    private final DonNhapRepository donNhapRepository;

    @Override
    @Transactional(readOnly = true)
    public ThongKeView thongKe(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay.isAfter(denNgay)) {
            throw new BusinessException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        }
        long soNgay = ChronoUnit.DAYS.between(tuNgay, denNgay) + 1;
        if (soNgay > SO_NGAY_TOI_DA) {
            throw new BusinessException("Chỉ thống kê tối đa " + SO_NGAY_TOI_DA + " ngày mỗi lần.");
        }

        List<Object[]> hoaDon = hoaDonDaThanhToan(tuNgay, denNgay);
        List<Object[]> chiTieu = chiTieuRepository.findNgayVaSoTien(tuNgay, denNgay);
        List<Object[]> nhapHang = donNhapRepository.findNgayVaTongTien(tuNgay, denNgay);

        LocalDate tuNgayKyTruoc = tuNgay.minusDays(soNgay);
        LocalDate denNgayKyTruoc = tuNgay.minusDays(1);
        TongHopKy kyTruoc = tongHop(hoaDonDaThanhToan(tuNgayKyTruoc, denNgayKyTruoc),
                chiTieuRepository.findNgayVaSoTien(tuNgayKyTruoc, denNgayKyTruoc),
                donNhapRepository.findNgayVaTongTien(tuNgayKyTruoc, denNgayKyTruoc));

        return new ThongKeView(tuNgay, denNgay,
                tongHop(hoaDon, chiTieu, nhapHang),
                kyTruoc,
                theoNgay(tuNgay, denNgay, hoaDon, chiTieu, nhapHang),
                monBanChay(tuNgay, denNgay),
                theoGio(hoaDon));
    }

    private List<Object[]> hoaDonDaThanhToan(LocalDate tuNgay, LocalDate denNgay) {
        return hoaDonRepository.findNgayGioVaTongTien(TrangThaiHoaDon.DA_THANH_TOAN,
                tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay());
    }

    private TongHopKy tongHop(List<Object[]> hoaDon, List<Object[]> chiTieu, List<Object[]> nhapHang) {
        return new TongHopKy(tongTien(hoaDon), hoaDon.size(), tongTien(chiTieu), tongTien(nhapHang));
    }

    private BigDecimal tongTien(List<Object[]> dong) {
        return dong.stream().map(d -> (BigDecimal) d[1]).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<ThongKeNgay> theoNgay(LocalDate tuNgay, LocalDate denNgay,
                                       List<Object[]> hoaDon, List<Object[]> chiTieu, List<Object[]> nhapHang) {
        Map<LocalDate, Long> soHoaDon = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> doanhThu = new LinkedHashMap<>();
        Map<LocalDate, BigDecimal> chi = new LinkedHashMap<>();
        for (LocalDate ngay = tuNgay; !ngay.isAfter(denNgay); ngay = ngay.plusDays(1)) {
            soHoaDon.put(ngay, 0L);
            doanhThu.put(ngay, BigDecimal.ZERO);
            chi.put(ngay, BigDecimal.ZERO);
        }
        for (Object[] d : hoaDon) {
            LocalDate ngay = ((LocalDateTime) d[0]).toLocalDate();
            soHoaDon.merge(ngay, 1L, Long::sum);
            doanhThu.merge(ngay, (BigDecimal) d[1], BigDecimal::add);
        }
        for (Object[] d : chiTieu) {
            chi.merge((LocalDate) d[0], (BigDecimal) d[1], BigDecimal::add);
        }
        for (Object[] d : nhapHang) {
            chi.merge((LocalDate) d[0], (BigDecimal) d[1], BigDecimal::add);
        }
        List<ThongKeNgay> ketQua = new ArrayList<>();
        soHoaDon.forEach((ngay, so) -> ketQua.add(new ThongKeNgay(ngay, so, doanhThu.get(ngay), chi.get(ngay))));
        return ketQua;
    }

    private List<ThongKeGio> theoGio(List<Object[]> hoaDon) {
        TreeMap<Integer, Long> soHoaDon = new TreeMap<>();
        Map<Integer, BigDecimal> doanhThu = new TreeMap<>();
        for (Object[] d : hoaDon) {
            int gio = ((LocalDateTime) d[0]).getHour();
            soHoaDon.merge(gio, 1L, Long::sum);
            doanhThu.merge(gio, (BigDecimal) d[1], BigDecimal::add);
        }
        List<ThongKeGio> ketQua = new ArrayList<>();
        if (soHoaDon.isEmpty()) {
            return ketQua;
        }
        for (int gio = soHoaDon.firstKey(); gio <= soHoaDon.lastKey(); gio++) {
            ketQua.add(new ThongKeGio(gio, soHoaDon.getOrDefault(gio, 0L), doanhThu.getOrDefault(gio, BigDecimal.ZERO)));
        }
        return ketQua;
    }

    private List<MonBanChay> monBanChay(LocalDate tuNgay, LocalDate denNgay) {
        return chiTietHoaDonRepository.thongKeMonBanChay(TrangThaiHoaDon.DA_THANH_TOAN,
                        tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay(), PageRequest.of(0, SO_MON_BAN_CHAY))
                .stream()
                .map(d -> new MonBanChay((String) d[0], ((Number) d[1]).longValue(), (BigDecimal) d[2]))
                .toList();
    }
}
