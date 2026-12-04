package coffeemanagement.repository;

import coffeemanagement.entity.ThucDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ThucDonRepository extends JpaRepository<ThucDon, String> {

    @Query("select t from ThucDon t where t.trangThai is null or t.trangThai = :conMon order by t.tenMon")
    List<ThucDon> findDangBan(@Param("conMon") String conMon);

    @Query("""
            select t from ThucDon t
            where (:keyword is null or t.maThucDon like %:keyword% or t.tenMon like %:keyword%)
              and (:trangThai is null or coalesce(t.trangThai, :conMon) = :trangThai)
            order by t.tenMon
            """)
    List<ThucDon> search(@Param("keyword") String keyword,
                         @Param("trangThai") String trangThai,
                         @Param("conMon") String conMon);

    boolean existsByTenMonIgnoreCase(String tenMon);

    boolean existsByTenMonIgnoreCaseAndMaThucDonNot(String tenMon, String maThucDon);

    boolean existsByNhanVienMaNhanVien(String maNhanVien);
}
