package coffeemanagement.repository;

import coffeemanagement.entity.HangHoa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HangHoaRepository extends JpaRepository<HangHoa, String> {
    List<HangHoa> findAllByOrderByTenHangHoaAsc();
}
