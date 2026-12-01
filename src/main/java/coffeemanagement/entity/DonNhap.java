package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "DONNHAP")
@Data 
@NoArgsConstructor
public class DonNhap {
    @Id
    @Column(name = "MaDonNhap", length = 20)
    private String maDonNhap;

    @ManyToOne(optional = false)
    @JoinColumn(name = "MaThietBi", nullable = false)
    private ThietBi thietBi;

    @ManyToOne(optional = false)
    @JoinColumn(name = "MaNhanVien", nullable = false)
    private NhanVien nhanVien;

    @ManyToOne(optional = false)
    @JoinColumn(name = "MaHangHoa", nullable = false)
    private HangHoa hangHoa;

    @Column(name = "NgayNhap", nullable = false)
    private LocalDate ngayNhap;

    @Column(name = "TongTien", precision = 18, scale = 2, nullable = false)
    private BigDecimal tongTien;

    @Column(name = "SoLuong", nullable = false)
    private Integer soLuong;
}
