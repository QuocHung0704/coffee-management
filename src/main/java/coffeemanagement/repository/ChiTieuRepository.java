package coffeemanagement.repository;

import coffeemanagement.entity.ChiTieu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ChiTieuRepository extends JpaRepository<ChiTieu, String> {

    boolean existsByTaiKhoanMaTaiKhoan(String maTaiKhoan);

    @Query("""
            select c from ChiTieu c
            where (:keyword is null or c.khoanChi like %:keyword% or c.maChiTieu like %:keyword%)
              and (:tuNgay is null or c.ngayChi >= :tuNgay)
              and (:denNgay is null or c.ngayChi <= :denNgay)
              and (:nguonTien is null or c.taiKhoanChi = :nguonTien)
            order by c.ngayChi desc, c.maChiTieu desc
            """)
    List<ChiTieu> search(@Param("keyword") String keyword,
                         @Param("tuNgay") LocalDate tuNgay,
                         @Param("denNgay") LocalDate denNgay,
                         @Param("nguonTien") String nguonTien);

    @Query("select distinct c.taiKhoanChi from ChiTieu c where c.taiKhoanChi is not null order by c.taiKhoanChi")
    List<String> findDistinctNguonTien();

    @Query("select c.ngayChi, c.soTien from ChiTieu c where c.ngayChi >= :tuNgay and c.ngayChi <= :denNgay")
    List<Object[]> findNgayVaSoTien(@Param("tuNgay") LocalDate tuNgay, @Param("denNgay") LocalDate denNgay);
}
