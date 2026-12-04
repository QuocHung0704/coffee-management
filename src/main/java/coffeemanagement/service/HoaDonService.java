package coffeemanagement.service;

import coffeemanagement.dto.HoaDonView;
import coffeemanagement.entity.HoaDon;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface HoaDonService {

    Page<HoaDon> search(String keyword, String trangThai, LocalDate tuNgay, LocalDate denNgay, int trang);

    BigDecimal tongDoanhThu(String keyword, String trangThai, LocalDate tuNgay, LocalDate denNgay);

    Map<String, String> tenBanTheoHoaDon(List<HoaDon> dsHoaDon);

    HoaDonView chiTiet(String maHoaDon);
}
