package coffeemanagement.repository;

import coffeemanagement.entity.DonNhap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DonNhapRepository extends JpaRepository<DonNhap, String> {
    boolean existsByNhanVienMaNhanVien(String maNhanVien);

    boolean existsByHangHoaMaHangHoa(String maHangHoa);

    long countByThietBiMaThietBi(String maThietBi);

    @Query("""
            select d from DonNhap d
            where (:tuNgay is null or d.ngayNhap >= :tuNgay)
              and (:denNgay is null or d.ngayNhap <= :denNgay)
              and (:maHangHoa is null or d.hangHoa.maHangHoa = :maHangHoa)
            order by d.ngayNhap desc, d.maDonNhap desc
            """)
    List<DonNhap> search(@Param("tuNgay") LocalDate tuNgay,
                         @Param("denNgay") LocalDate denNgay,
                         @Param("maHangHoa") String maHangHoa);

    @Query("select d.ngayNhap, d.tongTien from DonNhap d where d.ngayNhap >= :tuNgay and d.ngayNhap <= :denNgay")
    List<Object[]> findNgayVaTongTien(@Param("tuNgay") LocalDate tuNgay, @Param("denNgay") LocalDate denNgay);
}
