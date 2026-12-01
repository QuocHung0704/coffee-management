package coffeemanagement.dto;

import coffeemanagement.entity.Ban;
import coffeemanagement.entity.HoaDon;

public record BanView(Ban ban, HoaDon hoaDonDangMo) {
}
