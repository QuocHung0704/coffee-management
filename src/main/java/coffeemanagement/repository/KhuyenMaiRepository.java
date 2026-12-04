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

    @Query("""
            select k from KhuyenMai k
            where (:keyword is null or k.maKhuyenMai like %:keyword% or k.tenKhuyenMai like %:keyword%)
              and (:loai is null or k.loaiKhuyenMai = :loai)
              and (:trangThai is null or k.trangThai = :trangThai)
            order by k.ngayBatDau desc, k.tenKhuyenMai
            """)
    List<KhuyenMai> search(@Param("keyword") String keyword,
                           @Param("loai") String loai,
                           @Param("trangThai") String trangThai);
}
