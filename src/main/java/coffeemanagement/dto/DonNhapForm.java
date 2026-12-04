package coffeemanagement.dto;

import coffeemanagement.entity.DonNhap;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Data
public class DonNhapForm {

    private String maDonNhap;

    @NotBlank(message = "Vui lòng chọn hàng hóa")
    private String maHangHoa;

    @NotBlank(message = "Vui lòng chọn nơi bảo quản")
    private String maThietBi;

    @NotNull(message = "Vui lòng chọn ngày nhập")
    @PastOrPresent(message = "Ngày nhập không được sau hôm nay")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayNhap;

    @NotNull(message = "Vui lòng nhập số lượng")
    @Min(value = 1, message = "Số lượng tối thiểu là 1")
    @Max(value = 1000000, message = "Số lượng tối đa 1.000.000")
    private Integer soLuong;

    @NotNull(message = "Vui lòng nhập giá nhập")
    @DecimalMin(value = "0", inclusive = false, message = "Giá nhập phải lớn hơn 0")
    @DecimalMax(value = "1000000000", message = "Giá nhập tối đa 1.000.000.000 đ")
    @Digits(integer = 10, fraction = 0, message = "Giá nhập phải là số nguyên")
    private BigDecimal giaNhap;

    public static DonNhapForm from(DonNhap donNhap) {
        DonNhapForm form = new DonNhapForm();
        form.setMaDonNhap(donNhap.getMaDonNhap());
        form.setMaHangHoa(donNhap.getHangHoa().getMaHangHoa());
        form.setMaThietBi(donNhap.getThietBi().getMaThietBi());
        form.setNgayNhap(donNhap.getNgayNhap());
        form.setSoLuong(donNhap.getSoLuong());
        form.setGiaNhap(donNhap.getTongTien().divide(BigDecimal.valueOf(donNhap.getSoLuong()), 0, RoundingMode.HALF_UP));
        return form;
    }
}
