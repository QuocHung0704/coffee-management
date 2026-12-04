package coffeemanagement.repository;

import coffeemanagement.entity.ThietBi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ThietBiRepository extends JpaRepository<ThietBi, String> {
    List<ThietBi> findAllByOrderByTenThietBiAsc();

    @Query("""
            select t from ThietBi t
            where (:keyword is null or t.maThietBi like %:keyword% or t.tenThietBi like %:keyword% or t.ghiChu like %:keyword%)
            order by t.tenThietBi
            """)
    List<ThietBi> search(@Param("keyword") String keyword);

    @Query("""
            select count(t) > 0 from ThietBi t
            where lower(t.tenThietBi) = lower(:tenThietBi)
              and (:boQuaMa is null or t.maThietBi <> :boQuaMa)
            """)
    boolean existsTenThietBi(@Param("tenThietBi") String tenThietBi, @Param("boQuaMa") String boQuaMa);
}
