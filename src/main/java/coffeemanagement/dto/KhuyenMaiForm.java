package coffeemanagement.dto;

import coffeemanagement.entity.KhuyenMai;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Data
public class KhuyenMaiForm {

    private String maKhuyenMai;

    @NotBlank(message = "Tên khuyến mãi không được để trống")
    @Size(max = 150, message = "Tên khuyến mãi tối đa 150 ký tự")
    private String tenKhuyenMai;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayBatDau;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayKetThuc;

    @NotBlank(message = "Vui lòng chọn loại khuyến mãi")
    private String loaiKhuyenMai;

    @NotNull(message = "Vui lòng nhập giá trị giảm")
    @Positive(message = "Giá trị giảm phải lớn hơn 0")
    @DecimalMax(value = "10000000", message = "Giá trị giảm tối đa 10.000.000")
    @Digits(integer = 8, fraction = 0, message = "Giá trị giảm phải là số nguyên")
    private BigDecimal giaTriGiam;

    @NotBlank(message = "Vui lòng chọn trạng thái")
    private String trangThai;

    @Size(max = 255, message = "Mô tả tối đa 255 ký tự")
    private String moTa;

    public static KhuyenMaiForm from(KhuyenMai khuyenMai) {
        KhuyenMaiForm form = new KhuyenMaiForm();
        form.setMaKhuyenMai(khuyenMai.getMaKhuyenMai());
        form.setTenKhuyenMai(khuyenMai.getTenKhuyenMai());
        form.setNgayBatDau(khuyenMai.getNgayBatDau());
        form.setNgayKetThuc(khuyenMai.getNgayKetThuc());
        form.setLoaiKhuyenMai(khuyenMai.getLoaiKhuyenMai());
        form.setGiaTriGiam(khuyenMai.getGiaTriGiam() == null ? null
                : khuyenMai.getGiaTriGiam().setScale(0, RoundingMode.HALF_UP));
        form.setTrangThai(khuyenMai.getTrangThai());
        form.setMoTa(khuyenMai.getMoTa());
        return form;
    }
}
