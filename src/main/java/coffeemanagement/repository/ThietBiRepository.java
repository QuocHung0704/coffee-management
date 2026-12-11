package coffeemanagement.repository;

import coffeemanagement.entity.ThietBi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ThietBiRepository extends JpaRepository<ThietBi, String> {
    List<ThietBi> findByTrangThaiOrderByTenThietBiAscMaThietBiAsc(String trangThai);

    @Query("""
            select t from ThietBi t
            where (:keyword is null or t.maThietBi like %:keyword% or t.tenThietBi like %:keyword% or t.ghiChu like %:keyword%)
              and (:trangThai is null or t.trangThai = :trangThai)
            order by t.tenThietBi, t.maThietBi
            """)
    List<ThietBi> search(@Param("keyword") String keyword, @Param("trangThai") String trangThai);
}
