package coffeemanagement.repository;

import coffeemanagement.entity.DonXuat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DonXuatRepository extends JpaRepository<DonXuat, String> {
    boolean existsByNhanVienMaNhanVien(String maNhanVien);

    boolean existsByHangHoaMaHangHoa(String maHangHoa);

    @Query("""
            select d from DonXuat d
            where (:tuNgay is null or d.ngayXuat >= :tuNgay)
              and (:denNgay is null or d.ngayXuat <= :denNgay)
              and (:maHangHoa is null or d.hangHoa.maHangHoa = :maHangHoa)
            order by d.ngayXuat desc, d.maDonXuat desc
            """)
    List<DonXuat> search(@Param("tuNgay") LocalDate tuNgay,
                         @Param("denNgay") LocalDate denNgay,
                         @Param("maHangHoa") String maHangHoa);

    @Query("select d.ngayXuat, d.tongTienXuat from DonXuat d where d.ngayXuat >= :tuNgay and d.ngayXuat <= :denNgay")
    List<Object[]> findNgayVaTongTien(@Param("tuNgay") LocalDate tuNgay, @Param("denNgay") LocalDate denNgay);
}
