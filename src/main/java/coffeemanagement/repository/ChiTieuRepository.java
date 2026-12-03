package coffeemanagement.repository;

import coffeemanagement.entity.ChiTieu;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChiTieuRepository extends JpaRepository<ChiTieu, String> {

    boolean existsByTaiKhoanMaTaiKhoan(String maTaiKhoan);
}
