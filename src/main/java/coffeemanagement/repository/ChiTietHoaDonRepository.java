package coffeemanagement.repository;

import coffeemanagement.entity.ChiTietHoaDon;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ChiTietHoaDonRepository extends JpaRepository<ChiTietHoaDon, ChiTietHoaDon.Id> {
    List<ChiTietHoaDon> findByHoaDonMaHoaDonOrderByThucDonTenMonAsc(String maHoaDon);

    boolean existsByThucDonMaThucDon(String maThucDon);

    boolean existsByHoaDonMaHoaDon(String maHoaDon);

    @Query("select distinct ct.hoaDon.maHoaDon from ChiTietHoaDon ct where ct.hoaDon.trangThai = :trangThai")
    List<String> findMaHoaDonCoMon(@Param("trangThai") String trangThai);

    boolean existsByThucDonMaThucDonAndHoaDonTrangThai(String maThucDon, String trangThai);

    @Query("""
            select ct.thucDon.tenMon, sum(ct.soLuong), sum(ct.thanhTien) from ChiTietHoaDon ct
            where ct.hoaDon.trangThai = :trangThai and ct.hoaDon.ngayGio >= :tu and ct.hoaDon.ngayGio < :den
            group by ct.thucDon.maThucDon, ct.thucDon.tenMon
            order by sum(ct.soLuong) desc, sum(ct.thanhTien) desc
            """)
    List<Object[]> thongKeMonBanChay(@Param("trangThai") String trangThai,
                                     @Param("tu") LocalDateTime tu,
                                     @Param("den") LocalDateTime den,
                                     Pageable pageable);
}
