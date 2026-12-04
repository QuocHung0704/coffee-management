package coffeemanagement.repository;

import coffeemanagement.entity.DonNhap;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonNhapRepository extends JpaRepository<DonNhap, String> {

    boolean existsByNhanVienMaNhanVien(String maNhanVien);

    boolean existsByHangHoaMaHangHoa(String maHangHoa);
}
