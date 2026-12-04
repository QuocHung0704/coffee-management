package coffeemanagement.dto;

import coffeemanagement.constant.TrangThaiMon;
import coffeemanagement.entity.ThucDon;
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
public class ThucDonForm {

    private String maThucDon;

    @NotBlank(message = "Tên món không được để trống")
    @Size(max = 150, message = "Tên món tối đa 150 ký tự")
    private String tenMon;

    @NotNull(message = "Vui lòng nhập giá tiền")
    @DecimalMin(value = "1000", message = "Giá tối thiểu 1.000 đ")
    @DecimalMax(value = "10000000", message = "Giá tối đa 10.000.000 đ")
    @Digits(integer = 8, fraction = 0, message = "Giá tiền phải là số nguyên")
    private BigDecimal giaTien;

    @NotBlank(message = "Vui lòng chọn trạng thái")
    private String trangThai;

    public static ThucDonForm from(ThucDon thucDon) {
        ThucDonForm form = new ThucDonForm();
        form.setMaThucDon(thucDon.getMaThucDon());
        form.setTenMon(thucDon.getTenMon());
        form.setGiaTien(thucDon.getGiaTien().setScale(0, RoundingMode.HALF_UP));
        form.setTrangThai(thucDon.getTrangThai() == null ? TrangThaiMon.CON_MON : thucDon.getTrangThai());
        return form;
    }
}
