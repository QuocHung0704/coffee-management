package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;

@Entity
@Table(name = "HANGHOA")
@Data 
@NoArgsConstructor
public class HangHoa {
    @Id
    @Column(name = "MaHangHoa", length = 20)
    private String maHangHoa;

    @ManyToOne(optional = false)
    @JoinColumn(name = "MaDonViTinh", nullable = false)
    private DonViTinh donViTinh;

    @Nationalized
    @Column(name = "TenHangHoa", length = 150, nullable = false)
    private String tenHangHoa;

    @Column(name = "SoLuongTon", nullable = false)
    private Integer soLuongTon;

    @Column(name = "DonGia", precision = 18, scale = 2, nullable = false)
    private BigDecimal donGia;
}
