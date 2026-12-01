package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "DONVITINH")
@Data 
@NoArgsConstructor
public class DonViTinh {
    @Id
    @Column(name = "MaDonViTinh", length = 20)
    private String maDonViTinh;

    @Nationalized
    @Column(name = "TenDonVi", length = 50, nullable = false)
    private String tenDonVi;
}
