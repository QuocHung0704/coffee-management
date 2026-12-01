package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

/** Mon trong hoa don. PK ghep (MaThucDon, MaHoaDon). */
@Entity
@Table(name = "CHITIETHOADON")
@Data
@NoArgsConstructor
public class ChiTietHoaDon {

    @EmbeddedId
    private Id id = new Id();

    @MapsId("maThucDon")
    @ManyToOne(optional = false)
    @JoinColumn(name = "MaThucDon")
    private ThucDon thucDon;

    @MapsId("maHoaDon")
    @ManyToOne(optional = false)
    @JoinColumn(name = "MaHoaDon")
    @ToString.Exclude
    private HoaDon hoaDon;

    @Column(name = "SoLuong", nullable = false)
    private Integer soLuong;

    @Column(name = "GiaTaiThoiDiemBan", precision = 18, scale = 2, nullable = false)
    private BigDecimal giaTaiThoiDiemBan;

    @Column(name = "ThanhTien", precision = 18, scale = 2, nullable = false)
    private BigDecimal thanhTien;

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Id implements Serializable {
        @Column(name = "MaThucDon", length = 20)
        private String maThucDon;
        @Column(name = "MaHoaDon", length = 20)
        private String maHoaDon;
    }
}
