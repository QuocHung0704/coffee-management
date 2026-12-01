package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "BAN")
@Data
@NoArgsConstructor 
@AllArgsConstructor
public class Ban {
    @Id
    @Column(name = "MaBan", length = 20)
    private String maBan;

    @Nationalized
    @Column(name = "TenBan", length = 100, nullable = false)
    private String tenBan;

    @Nationalized
    @Column(name = "TrangThai", length = 50)
    private String trangThai;
}
