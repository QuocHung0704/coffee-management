package coffeemanagement.dto;

import coffeemanagement.entity.Ban;
import coffeemanagement.entity.ChiTietDatBan;

import java.util.List;

public record BanTheoNgay(Ban ban, String trangThai, List<ChiTietDatBan> dsLuotDat, boolean dangPhucVu) {

    public ChiTietDatBan luotDatDauTien() {
        return dsLuotDat.isEmpty() ? null : dsLuotDat.getFirst();
    }

    public int soLuotDatThem() {
        return Math.max(dsLuotDat.size() - 1, 0);
    }
}
