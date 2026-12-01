package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;

@Entity
@Table(name = "CHUCVU")
@Data
@NoArgsConstructor
public class ChucVu {
    @Id
    @Column(name = "MaChucVu", length = 20)
    private String maChucVu;

    @Nationalized
    @Column(name = "TenChucVu", length = 100, nullable = false)
    private String tenChucVu;

    @Column(name = "Luong", precision = 18, scale = 2, nullable = false)
    private BigDecimal luong;
}
