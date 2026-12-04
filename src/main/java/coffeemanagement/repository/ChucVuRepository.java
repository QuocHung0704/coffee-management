package coffeemanagement.repository;

import coffeemanagement.entity.ChucVu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChucVuRepository extends JpaRepository<ChucVu, String> {

    List<ChucVu> findAllByOrderByTenChucVuAsc();

    @Query("""
            select count(c) > 0 from ChucVu c
            where lower(c.tenChucVu) = lower(:tenChucVu)
              and (:boQuaMa is null or c.maChucVu <> :boQuaMa)
            """)
    boolean existsTenChucVu(@Param("tenChucVu") String tenChucVu, @Param("boQuaMa") String boQuaMa);
}
