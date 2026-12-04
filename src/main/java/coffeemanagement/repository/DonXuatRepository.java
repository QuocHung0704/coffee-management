package coffeemanagement.repository;

import coffeemanagement.entity.DonXuat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonXuatRepository extends JpaRepository<DonXuat, String> {

    boolean existsByNhanVienMaNhanVien(String maNhanVien);

    boolean existsByHangHoaMaHangHoa(String maHangHoa);
}
