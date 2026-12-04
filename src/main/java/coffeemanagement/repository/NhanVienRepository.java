package coffeemanagement.repository;

import coffeemanagement.entity.NhanVien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NhanVienRepository extends JpaRepository<NhanVien, String> {
    Optional<NhanVien> findByTaiKhoanTenDangNhap(String tenDangNhap);

    @Query("""
            select nv from NhanVien nv
            left join nv.chucVu cv
            join nv.taiKhoan tk
            where (:keyword is null
                   or nv.maNhanVien like %:keyword%
                   or nv.hoVaTen like %:keyword%
                   or nv.soDienThoai like %:keyword%
                   or tk.tenDangNhap like %:keyword%)
              and (:maChucVu is null or cv.maChucVu = :maChucVu)
              and (:trangThai is null or tk.trangThai = :trangThai)
            order by nv.maNhanVien
            """)
    List<NhanVien> search(@Param("keyword") String keyword,
                          @Param("maChucVu") String maChucVu,
                          @Param("trangThai") String trangThai);

    long countByChucVuMaChucVu(String maChucVu);

    List<NhanVien> findAllByOrderByHoVaTenAsc();
}
