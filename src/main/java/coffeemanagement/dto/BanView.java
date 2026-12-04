package coffeemanagement.dto;

import coffeemanagement.entity.Ban;

public record BanView(Ban ban, HoaDonView hoaDon) {

    public boolean coHoaDon() {
        return hoaDon != null;
    }

    public boolean coMon() {
        return hoaDon != null && hoaDon.coMon();
    }
}
