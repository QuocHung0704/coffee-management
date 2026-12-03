package coffeemanagement.repository;

import coffeemanagement.entity.NhanVien;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NhanVienRepository extends JpaRepository<NhanVien, String> {
    Optional<NhanVien> findByTaiKhoanTenDangNhap(String tenDangNhap);

    Optional<NhanVien> findByTaiKhoanMaTaiKhoan(String maTaiKhoan);

    List<NhanVien> findByTaiKhoanTrangThaiOrderByMaNhanVienAsc(String trangThai);
}
