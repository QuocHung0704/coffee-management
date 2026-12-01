package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "KHUYENMAI")
@Data 
@NoArgsConstructor
public class KhuyenMai {
    @Id
    @Column(name = "MaKhuyenMai", length = 20)
    private String maKhuyenMai;

    @Nationalized
    @Column(name = "TenKhuyenMai", length = 150, nullable = false)
    private String tenKhuyenMai;

    @Column(name = "NgayBatDau")
    private LocalDate ngayBatDau;

    @Column(name = "NgayKetThuc")
    private LocalDate ngayKetThuc;

    @Nationalized
    @Column(name = "LoaiKhuyenMai", length = 50)
    private String loaiKhuyenMai;

    @Column(name = "GiaTriGiam", precision = 18, scale = 2)
    private BigDecimal giaTriGiam;

    @Nationalized
    @Column(name = "TrangThai", length = 50)
    private String trangThai;

    @Nationalized
    @Column(name = "MoTa", length = 255)
    private String moTa;
}
