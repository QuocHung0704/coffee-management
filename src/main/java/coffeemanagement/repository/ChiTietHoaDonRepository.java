package coffeemanagement.repository;

import coffeemanagement.entity.ChiTietHoaDon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChiTietHoaDonRepository extends JpaRepository<ChiTietHoaDon, ChiTietHoaDon.Id> {
    List<ChiTietHoaDon> findByHoaDonMaHoaDonOrderByThucDonTenMonAsc(String maHoaDon);

    boolean existsByThucDonMaThucDon(String maThucDon);

    boolean existsByThucDonMaThucDonAndHoaDonTrangThai(String maThucDon, String trangThai);
}
