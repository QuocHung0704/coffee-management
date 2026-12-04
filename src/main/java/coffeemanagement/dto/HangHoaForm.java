package coffeemanagement.dto;

import coffeemanagement.entity.HangHoa;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Data
public class HangHoaForm {

    private String maHangHoa;

    @NotBlank(message = "Tên hàng hóa không được để trống")
    @Size(max = 150, message = "Tên hàng hóa tối đa 150 ký tự")
    private String tenHangHoa;

    @NotBlank(message = "Vui lòng chọn đơn vị tính")
    private String maDonViTinh;

    @NotNull(message = "Vui lòng nhập số lượng tồn")
    @Min(value = 0, message = "Số lượng tồn không được âm")
    @Max(value = 1000000, message = "Số lượng tồn tối đa 1.000.000")
    private Integer soLuongTon;

    @NotNull(message = "Vui lòng nhập đơn giá")
    @DecimalMin(value = "0", inclusive = false, message = "Đơn giá phải lớn hơn 0")
    @DecimalMax(value = "1000000000", message = "Đơn giá tối đa 1.000.000.000 đ")
    @Digits(integer = 10, fraction = 0, message = "Đơn giá phải là số nguyên")
    private BigDecimal donGia;

    public static HangHoaForm from(HangHoa hangHoa) {
        HangHoaForm form = new HangHoaForm();
        form.setMaHangHoa(hangHoa.getMaHangHoa());
        form.setTenHangHoa(hangHoa.getTenHangHoa());
        form.setMaDonViTinh(hangHoa.getDonViTinh().getMaDonViTinh());
        form.setSoLuongTon(hangHoa.getSoLuongTon());
        form.setDonGia(hangHoa.getDonGia().setScale(0, RoundingMode.HALF_UP));
        return form;
    }
}
