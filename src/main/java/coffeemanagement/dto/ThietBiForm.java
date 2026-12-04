package coffeemanagement.dto;

import coffeemanagement.entity.ThietBi;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Data
public class ThietBiForm {

    private String maThietBi;

    @NotBlank(message = "Tên thiết bị không được để trống")
    @Size(max = 150, message = "Tên thiết bị tối đa 150 ký tự")
    private String tenThietBi;

    @NotNull(message = "Vui lòng nhập số lượng")
    @Min(value = 0, message = "Số lượng không được âm")
    @Max(value = 10000, message = "Số lượng tối đa 10.000")
    private Integer soLuong;

    @PastOrPresent(message = "Ngày mua không được sau hôm nay")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayMua;

    @DecimalMin(value = "0", inclusive = false, message = "Đơn giá mua phải lớn hơn 0")
    @DecimalMax(value = "10000000000", message = "Đơn giá mua tối đa 10.000.000.000 đ")
    @Digits(integer = 11, fraction = 0, message = "Đơn giá mua phải là số nguyên")
    private BigDecimal donGiaMua;

    @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
    private String ghiChu;

    public static ThietBiForm from(ThietBi thietBi) {
        ThietBiForm form = new ThietBiForm();
        form.setMaThietBi(thietBi.getMaThietBi());
        form.setTenThietBi(thietBi.getTenThietBi());
        form.setSoLuong(thietBi.getSoLuong());
        form.setNgayMua(thietBi.getNgayMua());
        form.setDonGiaMua(thietBi.getDonGiaMua() == null ? null : thietBi.getDonGiaMua().setScale(0, RoundingMode.HALF_UP));
        form.setGhiChu(thietBi.getGhiChu());
        return form;
    }
}
