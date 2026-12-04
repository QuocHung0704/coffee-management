package coffeemanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ThongKeNgay(LocalDate ngay, long soHoaDon, BigDecimal doanhThu, BigDecimal chi) {
}
