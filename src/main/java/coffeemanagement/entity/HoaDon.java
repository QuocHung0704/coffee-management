package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "HOADON")
@Data 
@NoArgsConstructor
public class HoaDon {
    @Id
    @Column(name = "MaHoaDon", length = 20)
    private String maHoaDon;

    @ManyToOne
    @JoinColumn(name = "MaKhuyenMai")
    private KhuyenMai khuyenMai;

    @Column(name = "TongGiaTien", precision = 18, scale = 2, nullable = false)
    private BigDecimal tongGiaTien;

    @Column(name = "NgayGio", nullable = false)
    private LocalDateTime ngayGio;

    @Nationalized
    @Column(name = "TrangThai", length = 50)
    private String trangThai;

    @Column(name = "SoLanIn", nullable = false)
    private Integer soLanIn = 0;

    @Nationalized
    @Column(name = "LyDoHuy", length = 255)
    private String lyDoHuy;
}
