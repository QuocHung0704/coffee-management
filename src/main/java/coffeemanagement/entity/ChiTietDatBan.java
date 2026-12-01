package coffeemanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Nationalized;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Lien ket Ban - HoaDon - NhanVien (ai mo ban, cho khach nao). PK ghep (MaBan, MaNhanVien, MaHoaDon). */
@Entity
@Table(name = "CHITIETDATBAN")
@Data
@NoArgsConstructor
public class ChiTietDatBan {

    @EmbeddedId
    private Id id = new Id();

    @MapsId("maBan")
    @ManyToOne(optional = false)
    @JoinColumn(name = "MaBan")
    private Ban ban;

    @MapsId("maNhanVien")
    @ManyToOne(optional = false)
    @JoinColumn(name = "MaNhanVien")
    private NhanVien nhanVien;

    @MapsId("maHoaDon")
    @ManyToOne(optional = false)
    @JoinColumn(name = "MaHoaDon")
    private HoaDon hoaDon;

    @Nationalized
    @Column(name = "TenKhachHang", length = 100)
    private String tenKhachHang;

    @Column(name = "SdtKhachHang", length = 15)
    private String sdtKhachHang;

    @Column(name = "NgayGioDatBan", nullable = false)
    private LocalDateTime ngayGioDatBan;

    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Id implements Serializable {
        @Column(name = "MaBan", length = 20)
        private String maBan;
        @Column(name = "MaNhanVien", length = 20)
        private String maNhanVien;
        @Column(name = "MaHoaDon", length = 20)
        private String maHoaDon;
    }
}
