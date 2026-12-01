package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "DONXUAT")
@Getter @Setter @NoArgsConstructor
public class DonXuat {
    @Id
    @Column(name = "MaDonXuat", length = 20)
    private String maDonXuat;

    @ManyToOne(optional = false)
    @JoinColumn(name = "MaNhanVien", nullable = false)
    private NhanVien nhanVien;

    @ManyToOne(optional = false)
    @JoinColumn(name = "MaHangHoa", nullable = false)
    private HangHoa hangHoa;

    @Column(name = "TongTienXuat", precision = 18, scale = 2, nullable = false)
    private BigDecimal tongTienXuat;

    @Column(name = "NgayXuat", nullable = false)
    private LocalDate ngayXuat;

    @Column(name = "SoLuong", nullable = false)
    private Integer soLuong;
}
