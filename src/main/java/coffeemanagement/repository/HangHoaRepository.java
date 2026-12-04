package coffeemanagement.repository;

import coffeemanagement.entity.HangHoa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface HangHoaRepository extends JpaRepository<HangHoa, String> {
    List<HangHoa> findAllByOrderByTenHangHoaAsc();

    @Query("""
            select h from HangHoa h
            where (:keyword is null or h.maHangHoa like %:keyword% or h.tenHangHoa like %:keyword%)
              and (:maDonViTinh is null or h.donViTinh.maDonViTinh = :maDonViTinh)
              and (:chiSapHet = false or h.soLuongTon <= :nguongSapHet)
            order by h.tenHangHoa
            """)
    List<HangHoa> search(@Param("keyword") String keyword,
                         @Param("maDonViTinh") String maDonViTinh,
                         @Param("chiSapHet") boolean chiSapHet,
                         @Param("nguongSapHet") int nguongSapHet);

    @Query("""
            select count(h) > 0 from HangHoa h
            where lower(h.tenHangHoa) = lower(:tenHangHoa)
              and (:boQuaMa is null or h.maHangHoa <> :boQuaMa)
            """)
    boolean existsTenHangHoa(@Param("tenHangHoa") String tenHangHoa, @Param("boQuaMa") String boQuaMa);

    long countByDonViTinhMaDonViTinh(String maDonViTinh);
}
