package coffeemanagement.repository;

import coffeemanagement.entity.ChiTietDatBan;
import coffeemanagement.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface ChiTietDatBanRepository extends JpaRepository<ChiTietDatBan, ChiTietDatBan.Id> {

    @Query("""
            select ct.hoaDon from ChiTietDatBan ct
            where ct.ban.maBan = :maBan and ct.hoaDon.trangThai = :trangThai
            order by ct.hoaDon.ngayGio desc
            """)
    List<HoaDon> findHoaDonCuaBan(@Param("maBan") String maBan, @Param("trangThai") String trangThai);

    List<ChiTietDatBan> findByHoaDonTrangThai(String trangThai);

    List<ChiTietDatBan> findByBanMaBanAndHoaDonTrangThai(String maBan, String trangThai);

    List<ChiTietDatBan> findByHoaDonMaHoaDonOrderByNgayGioDatBanAsc(String maHoaDon);

    List<ChiTietDatBan> findByBanMaBanAndHoaDonMaHoaDon(String maBan, String maHoaDon);

    List<ChiTietDatBan> findByHoaDonMaHoaDonIn(Collection<String> maHoaDon);

    boolean existsByNhanVienMaNhanVien(String maNhanVien);

    @Query("""
            select ct.nhanVien.maNhanVien, count(distinct ct.hoaDon.maHoaDon) from ChiTietDatBan ct
            where ct.hoaDon.trangThai = :trangThai and ct.hoaDon.ngayGio >= :tu and ct.hoaDon.ngayGio < :den
            group by ct.nhanVien.maNhanVien
            """)
    List<Object[]> demHoaDonTheoNhanVien(@Param("trangThai") String trangThai,
                                         @Param("tu") LocalDateTime tu,
                                         @Param("den") LocalDateTime den);

    void deleteByBanMaBan(String maBan);
}
