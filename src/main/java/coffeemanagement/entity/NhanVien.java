package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "NHANVIEN")
@Data 
@NoArgsConstructor
public class NhanVien {
    @Id
    @Column(name = "MaNhanVien", length = 20)
    private String maNhanVien;

    @ManyToOne(optional = false)
    @JoinColumn(name = "MaChucVu", nullable = false)
    private ChucVu chucVu;

    @ManyToOne(optional = false)
    @JoinColumn(name = "MaTaiKhoan", nullable = false)
    private TaiKhoan taiKhoan;

    @Nationalized
    @Column(name = "HoVaTen", length = 100, nullable = false)
    private String hoVaTen;

    @Nationalized
    @Column(name = "DiaChi", length = 255)
    private String diaChi;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;
}
