package coffeemanagement.dto;

import coffeemanagement.entity.DonXuat;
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
public class DonXuatForm {

    private String maDonXuat;

    @NotBlank(message = "Vui lòng chọn hàng hóa")
    private String maHangHoa;

    @NotNull(message = "Vui lòng chọn ngày xuất")
    @PastOrPresent(message = "Ngày xuất không được sau hôm nay")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayXuat;

    @NotNull(message = "Vui lòng nhập số lượng")
    @Min(value = 1, message = "Số lượng tối thiểu là 1")
    @Max(value = 1000000, message = "Số lượng tối đa 1.000.000")
    private Integer soLuong;

    @NotNull(message = "Vui lòng nhập đơn giá xuất")
    @DecimalMin(value = "0", inclusive = false, message = "Đơn giá xuất phải lớn hơn 0")
    @DecimalMax(value = "1000000000", message = "Đơn giá xuất tối đa 1.000.000.000 đ")
    @Digits(integer = 10, fraction = 0, message = "Đơn giá xuất phải là số nguyên")
    private BigDecimal giaXuat;

    public static DonXuatForm from(DonXuat donXuat) {
        DonXuatForm form = new DonXuatForm();
        form.setMaDonXuat(donXuat.getMaDonXuat());
        form.setMaHangHoa(donXuat.getHangHoa().getMaHangHoa());
        form.setNgayXuat(donXuat.getNgayXuat());
        form.setSoLuong(donXuat.getSoLuong());
        form.setGiaXuat(donXuat.getTongTienXuat()
                .divide(BigDecimal.valueOf(donXuat.getSoLuong()), 0, RoundingMode.HALF_UP));
        return form;
    }
}
