package coffeemanagement.repository;

import coffeemanagement.entity.ChucVu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChucVuRepository extends JpaRepository<ChucVu, String> {

    List<ChucVu> findAllByOrderByTenChucVuAsc();
}
