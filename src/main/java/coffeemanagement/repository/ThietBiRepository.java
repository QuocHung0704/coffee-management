package coffeemanagement.repository;

import coffeemanagement.entity.ThietBi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ThietBiRepository extends JpaRepository<ThietBi, String> {
    List<ThietBi> findAllByOrderByTenThietBiAsc();
}
