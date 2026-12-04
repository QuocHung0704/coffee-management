package coffeemanagement.dto;

import coffeemanagement.entity.ChucVu;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Data
public class ChucVuForm {

    private String maChucVu;

    @NotBlank(message = "Tên chức vụ không được để trống")
    @Size(max = 100, message = "Tên chức vụ tối đa 100 ký tự")
    private String tenChucVu;

    @NotNull(message = "Vui lòng nhập lương")
    @DecimalMin(value = "0", inclusive = false, message = "Lương phải lớn hơn 0")
    @DecimalMax(value = "1000000000", message = "Lương tối đa 1.000.000.000 đ")
    @Digits(integer = 10, fraction = 0, message = "Lương phải là số nguyên")
    private BigDecimal luong;

    public static ChucVuForm from(ChucVu chucVu) {
        ChucVuForm form = new ChucVuForm();
        form.setMaChucVu(chucVu.getMaChucVu());
        form.setTenChucVu(chucVu.getTenChucVu());
        form.setLuong(chucVu.getLuong().setScale(0, RoundingMode.HALF_UP));
        return form;
    }
}
