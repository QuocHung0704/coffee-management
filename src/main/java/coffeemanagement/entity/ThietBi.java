package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "THIETBI")
@Getter @Setter @NoArgsConstructor
public class ThietBi {
    @Id
    @Column(name = "MaThietBi", length = 20)
    private String maThietBi;

    @Nationalized
    @Column(name = "TenThietBi", length = 150, nullable = false)
    private String tenThietBi;

    @Column(name = "SoLuong", nullable = false)
    private Integer soLuong = 1;

    @Nationalized
    @Column(name = "TrangThai", length = 50, nullable = false)
    private String trangThai;

    @Nationalized
    @Column(name = "GhiChu", length = 255)
    private String ghiChu;

    @Column(name = "NgayMua")
    private LocalDate ngayMua;

    @Column(name = "DonGiaMua", precision = 18, scale = 2)
    private BigDecimal donGiaMua;
}
