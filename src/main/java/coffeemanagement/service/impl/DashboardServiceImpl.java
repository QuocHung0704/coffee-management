package coffeemanagement.service.impl;

import coffeemanagement.constant.TrangThaiBan;
import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.dto.DashboardView;
import coffeemanagement.repository.BanRepository;
import coffeemanagement.repository.HoaDonRepository;
import coffeemanagement.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final BanRepository banRepository;
    private final HoaDonRepository hoaDonRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardView tongQuan() {
        LocalDateTime dauNgay = LocalDate.now().atStartOfDay();
        LocalDateTime dauNgayMai = dauNgay.plusDays(1);
        return new DashboardView(
                banRepository.countByTrangThai(TrangThaiBan.CO_KHACH),
                banRepository.count(),
                hoaDonRepository.sumTongGiaTien(TrangThaiHoaDon.DA_THANH_TOAN, dauNgay, dauNgayMai),
                hoaDonRepository.countByTrangThaiTrongKhoang(TrangThaiHoaDon.DA_THANH_TOAN, dauNgay, dauNgayMai),
                hoaDonRepository.countByTrangThai(TrangThaiHoaDon.CHUA_THANH_TOAN),
                hoaDonRepository.findTop10ByOrderByNgayGioDesc());
    }
}
