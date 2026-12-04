package coffeemanagement.repository;

import coffeemanagement.entity.DonViTinh;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DonViTinhRepository extends JpaRepository<DonViTinh, String> {
    List<DonViTinh> findAllByOrderByTenDonViAsc();

    @Query("""
            select count(d) > 0 from DonViTinh d
            where lower(d.tenDonVi) = lower(:tenDonVi)
              and (:boQuaMa is null or d.maDonViTinh <> :boQuaMa)
            """)
    boolean existsTenDonVi(@Param("tenDonVi") String tenDonVi, @Param("boQuaMa") String boQuaMa);
}
