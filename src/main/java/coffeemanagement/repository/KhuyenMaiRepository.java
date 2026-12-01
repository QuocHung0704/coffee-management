package coffeemanagement.repository;

import coffeemanagement.entity.KhuyenMai;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface KhuyenMaiRepository extends JpaRepository<KhuyenMai, String> {

    @Query("""
            select k from KhuyenMai k
            where k.trangThai = :dangApDung
              and (k.ngayBatDau is null or k.ngayBatDau <= :ngay)
              and (k.ngayKetThuc is null or k.ngayKetThuc >= :ngay)
            order by k.tenKhuyenMai
            """)
    List<KhuyenMai> findHieuLuc(@Param("dangApDung") String dangApDung, @Param("ngay") LocalDate ngay);
}
