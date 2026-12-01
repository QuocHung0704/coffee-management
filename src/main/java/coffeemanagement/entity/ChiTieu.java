package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "CHITIEU")
@Data 
@NoArgsConstructor
public class ChiTieu {
    @Id
    @Column(name = "MaChiTieu", length = 20)
    private String maChiTieu;

    @ManyToOne(optional = false)
    @JoinColumn(name = "MaTaiKhoan", nullable = false)
    private TaiKhoan taiKhoan;

    @Column(name = "SoTien", precision = 18, scale = 2, nullable = false)
    private BigDecimal soTien;

    @Nationalized
    @Column(name = "TaiKhoanChi", length = 100)
    private String taiKhoanChi;

    @Column(name = "NgayChi")
    private LocalDate ngayChi;

    @Nationalized
    @Column(name = "KhoanChi", length = 100)
    private String khoanChi;
}
