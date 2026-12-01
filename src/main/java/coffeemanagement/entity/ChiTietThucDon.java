package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.io.Serializable;

@Entity
@Table(name = "CHITIETTHUCDON")
@Data
@NoArgsConstructor
public class ChiTietThucDon {

    @EmbeddedId
    private Id id = new Id();

    @MapsId("maHangHoa")
    @ManyToOne(optional = false)
    @JoinColumn(name = "MaHangHoa")
    private HangHoa hangHoa;

    @MapsId("maThucDon")
    @ManyToOne(optional = false)
    @JoinColumn(name = "MaThucDon")
    private ThucDon thucDon;

    @Column(name = "KhoiLuong")
    private Double khoiLuong;

    @Nationalized
    @Column(name = "DonViTinh", length = 50)
    private String donViTinh;

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Id implements Serializable {
        @Column(name = "MaHangHoa", length = 20)
        private String maHangHoa;
        @Column(name = "MaThucDon", length = 20)
        private String maThucDon;
    }
}
