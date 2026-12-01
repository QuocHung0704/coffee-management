package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;

@Entity
@Table(name = "THUCDON")
@Getter @Setter @NoArgsConstructor
public class ThucDon {
    @Id
    @Column(name = "MaThucDon", length = 20)
    private String maThucDon;

    /** Nhan vien tao mon */
    @ManyToOne(optional = false)
    @JoinColumn(name = "MaNhanVien", nullable = false)
    private NhanVien nhanVien;

    @Nationalized
    @Column(name = "TenMon", length = 150, nullable = false)
    private String tenMon;

    @Column(name = "GiaTien", precision = 18, scale = 2, nullable = false)
    private BigDecimal giaTien;

    /** Gia tri: xem {@link coffeemanagement.constant.TrangThaiMon} */
    @Nationalized
    @Column(name = "TrangThai", length = 50)
    private String trangThai;
}
