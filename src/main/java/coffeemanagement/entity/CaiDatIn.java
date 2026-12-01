package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "CAIDATINAN")
@Data
@NoArgsConstructor
public class CaiDatIn {
    @Id
    @Column(name = "MaCaiDat", length = 20)
    private String maCaiDat;

    @Column(name = "KhoGiay", length = 20, nullable = false)
    private String khoGiay;

    @Nationalized
    @Column(name = "MayIn", length = 100, nullable = false)
    private String mayIn;

    @Column(name = "GioiHanIn", nullable = false)
    private Integer gioiHanIn;
}
