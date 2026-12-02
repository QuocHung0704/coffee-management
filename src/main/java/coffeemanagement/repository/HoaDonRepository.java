package coffeemanagement.repository;

import coffeemanagement.entity.HoaDon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface HoaDonRepository extends JpaRepository<HoaDon, String> {

    long countByTrangThai(String trangThai);

    List<HoaDon> findTop10ByOrderByNgayGioDesc();

    @Query("""
            select h from HoaDon h
            where (:trangThai is null or h.trangThai = :trangThai)
              and h.ngayGio >= :tu and h.ngayGio < :den
            order by h.ngayGio desc
            """)
    Page<HoaDon> search(@Param("trangThai") String trangThai,
                        @Param("tu") LocalDateTime tu,
                        @Param("den") LocalDateTime den,
                        Pageable pageable);

    @Query("""
            select coalesce(sum(h.tongGiaTien), 0) from HoaDon h
            where h.trangThai = :trangThai and h.ngayGio >= :tu and h.ngayGio < :den
            """)
    BigDecimal sumTongGiaTien(@Param("trangThai") String trangThai,
                              @Param("tu") LocalDateTime tu,
                              @Param("den") LocalDateTime den);

    @Query("""
            select count(h) from HoaDon h
            where h.trangThai = :trangThai and h.ngayGio >= :tu and h.ngayGio < :den
            """)
    long countByTrangThaiTrongKhoang(@Param("trangThai") String trangThai,
                                     @Param("tu") LocalDateTime tu,
                                     @Param("den") LocalDateTime den);
}
