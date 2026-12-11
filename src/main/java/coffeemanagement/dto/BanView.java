package coffeemanagement.dto;

import coffeemanagement.entity.Ban;
import coffeemanagement.entity.ChiTietDatBan;

import java.time.LocalDateTime;
import java.util.List;

public record BanView(Ban ban, String trangThai, HoaDonView hoaDon, List<ChiTietDatBan> dsLuotDat,
                      ChiTietDatBan luotDatDangGiu, LocalDateTime nhanKhachVangLaiDen,
                      boolean choDonBan) {

    public boolean coHoaDon() {
        return hoaDon != null;
    }

    public boolean coMon() {
        return hoaDon != null && hoaDon.coMon();
    }

    public boolean coDat() {
        return !dsLuotDat.isEmpty();
    }
}
