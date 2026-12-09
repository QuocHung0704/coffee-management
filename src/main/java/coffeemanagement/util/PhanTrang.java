package coffeemanagement.util;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

public final class PhanTrang {

    public static final int KICH_THUOC_MAC_DINH = 10;

    private PhanTrang() {
    }

    public static <T> Page<T> cat(List<T> danhSach, int trang, int kichThuoc) {
        int tongSoTrang = Math.max(1, (danhSach.size() + kichThuoc - 1) / kichThuoc);
        int trangHopLe = Math.min(Math.max(trang, 0), tongSoTrang - 1);
        int batDau = trangHopLe * kichThuoc;
        int ketThuc = Math.min(batDau + kichThuoc, danhSach.size());
        return new PageImpl<>(danhSach.subList(batDau, ketThuc), PageRequest.of(trangHopLe, kichThuoc), danhSach.size());
    }

    public static <T> Page<T> cat(List<T> danhSach, int trang) {
        return cat(danhSach, trang, KICH_THUOC_MAC_DINH);
    }
}
