package coffeemanagement.repository;

import coffeemanagement.entity.ChiTietThucDon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChiTietThucDonRepository extends JpaRepository<ChiTietThucDon, ChiTietThucDon.Id> {
    List<ChiTietThucDon> findByThucDonMaThucDon(String maThucDon);

    List<ChiTietThucDon> findByThucDonMaThucDonOrderByHangHoaTenHangHoaAsc(String maThucDon);

    void deleteByThucDonMaThucDon(String maThucDon);

    List<ChiTietThucDon> findByHangHoaMaHangHoaOrderByThucDonTenMonAsc(String maHangHoa);
}
