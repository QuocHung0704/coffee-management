package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "TAIKHOAN")
@Data 
@NoArgsConstructor
public class TaiKhoan {
    @Id
    @Column(name = "MaTaiKhoan", length = 20)
    private String maTaiKhoan;

    @Column(name = "TenDangNhap", length = 50, nullable = false, unique = true)
    private String tenDangNhap;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Nationalized
    @Column(name = "QuyenHan", length = 50)
    private String quyenHan;

    @Nationalized
    @Column(name = "Anh", length = 255)
    private String anh;

    @Column(name = "MatKhau", length = 255, nullable = false)
    private String matKhau;

    @Nationalized
    @Column(name = "TrangThai", length = 50, nullable = false)
    private String trangThai;
}
