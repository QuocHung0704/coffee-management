package coffeemanagement.repository;

import coffeemanagement.entity.ThucDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ThucDonRepository extends JpaRepository<ThucDon, String> {

    @Query("select t from ThucDon t where t.trangThai is null or t.trangThai = :conMon order by t.tenMon")
    List<ThucDon> findDangBan(@Param("conMon") String conMon);

    boolean existsByNhanVienMaNhanVien(String maNhanVien);
}
