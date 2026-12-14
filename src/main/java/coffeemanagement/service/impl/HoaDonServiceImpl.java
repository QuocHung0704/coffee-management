package coffeemanagement.service.impl;

import coffeemanagement.constant.LyDoHuy;
import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.dto.HoaDonView;
import coffeemanagement.entity.ChiTietDatBan;
import coffeemanagement.entity.HoaDon;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.ChiTietDatBanRepository;
import coffeemanagement.repository.ChiTietHoaDonRepository;
import coffeemanagement.repository.HoaDonRepository;
import coffeemanagement.service.HoaDonService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HoaDonServiceImpl implements HoaDonService {

    private static final int SO_DONG_MOI_TRANG = 10;

    private final HoaDonRepository hoaDonRepository;
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;
    private final ChiTietDatBanRepository chiTietDatBanRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<HoaDon> search(String keyword, String trangThai, LocalDate tuNgay, LocalDate denNgay, int trang) {
        return hoaDonRepository.search(tuKhoa(keyword), loc(trangThai), batDau(tuNgay), ketThuc(denNgay),
                LyDoHuy.DA_PHUC_VU, PageRequest.of(Math.max(trang, 0), SO_DONG_MOI_TRANG));
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal tongDoanhThu(String keyword, String trangThai, LocalDate tuNgay, LocalDate denNgay) {
        return hoaDonRepository.sumDoanhThu(TrangThaiHoaDon.DA_THANH_TOAN, tuKhoa(keyword), loc(trangThai),
                batDau(tuNgay), ketThuc(denNgay));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, String> tenBanTheoHoaDon(List<HoaDon> dsHoaDon) {
        if (dsHoaDon.isEmpty()) {
            return Map.of();
        }
        List<String> dsMa = dsHoaDon.stream().map(HoaDon::getMaHoaDon).toList();
        return chiTietDatBanRepository.findByHoaDonMaHoaDonIn(dsMa).stream()
                .collect(Collectors.groupingBy(ct -> ct.getHoaDon().getMaHoaDon(), TreeMap::new,
                        Collectors.mapping(ct -> ct.getBan().getTenBan(),
                                Collectors.collectingAndThen(Collectors.toCollection(TreeSet::new),
                                        tenBan -> String.join(", ", tenBan)))));
    }

    @Override
    @Transactional(readOnly = true)
    public HoaDonView chiTiet(String maHoaDon) {
        HoaDon hoaDon = hoaDonRepository.findById(maHoaDon)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hóa đơn " + maHoaDon));
        List<ChiTietDatBan> dsDatBan = chiTietDatBanRepository.findByHoaDonMaHoaDonOrderByNgayGioDatBanAsc(maHoaDon);
        return HoaDonView.of(hoaDon, chiTietHoaDonRepository.findByHoaDonMaHoaDonOrderByThucDonTenMonAsc(maHoaDon),
                dsDatBan.isEmpty() ? null : dsDatBan.getFirst());
    }

    private String tuKhoa(String keyword) {
        return StringUtils.hasText(keyword) ? keyword.trim() : null;
    }

    private String loc(String trangThai) {
        return StringUtils.hasText(trangThai) ? trangThai : null;
    }

    private LocalDateTime batDau(LocalDate ngay) {
        return ngay == null ? null : ngay.atStartOfDay();
    }

    private LocalDateTime ketThuc(LocalDate ngay) {
        return ngay == null ? null : ngay.plusDays(1).atStartOfDay();
    }
}
