package coffeemanagement.repository;

import coffeemanagement.entity.Ban;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BanRepository extends JpaRepository<Ban, String> {

    @Query("""
            select b from Ban b
            where (:keyword is null or b.maBan like %:keyword% or b.tenBan like %:keyword%)
              and (:trangThai is null or b.trangThai = :trangThai)
            order by b.maBan
            """)
    List<Ban> search(@Param("keyword") String keyword, @Param("trangThai") String trangThai);

    List<Ban> findAllByOrderByMaBanAsc();

    long countByTrangThai(String trangThai);
}
