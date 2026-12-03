package coffeemanagement.repository;

import coffeemanagement.entity.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, String> {
    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);

    boolean existsByTenDangNhap(String tenDangNhap);

    boolean existsByTenDangNhapAndMaTaiKhoanNot(String tenDangNhap, String maTaiKhoan);
}
