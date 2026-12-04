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
              and coalesce(t.trangThai, :conMon) <> :daXoa
            order by t.tenMon
            """)
    List<ThucDon> search(@Param("keyword") String keyword,
                         @Param("trangThai") String trangThai,
                         @Param("conMon") String conMon,
                         @Param("daXoa") String daXoa);

    @Query("""
            select count(t) > 0 from ThucDon t
            where lower(t.tenMon) = lower(:tenMon)
              and (t.trangThai is null or t.trangThai <> :daXoa)
              and (:boQuaMa is null or t.maThucDon <> :boQuaMa)
            """)
    boolean existsTenMonChuaXoa(@Param("tenMon") String tenMon,
                                @Param("boQuaMa") String boQuaMa,
                                @Param("daXoa") String daXoa);

    boolean existsByNhanVienMaNhanVien(String maNhanVien);
}
