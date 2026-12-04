package coffeemanagement.dto;

import coffeemanagement.entity.ChiTieu;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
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
public class ChiTieuForm {

    private String maChiTieu;

    @NotBlank(message = "Nội dung chi không được để trống")
    @Size(max = 100, message = "Nội dung chi tối đa 100 ký tự")
    private String khoanChi;

    @NotNull(message = "Vui lòng nhập số tiền")
    @DecimalMin(value = "0", inclusive = false, message = "Số tiền phải lớn hơn 0")
    @DecimalMax(value = "10000000000", message = "Số tiền tối đa 10.000.000.000 đ")
    @Digits(integer = 11, fraction = 0, message = "Số tiền phải là số nguyên")
    private BigDecimal soTien;

    @NotNull(message = "Vui lòng chọn ngày chi")
    @PastOrPresent(message = "Ngày chi không được sau hôm nay")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayChi;

    @NotBlank(message = "Vui lòng nhập nguồn tiền")
    @Size(max = 100, message = "Nguồn tiền tối đa 100 ký tự")
    private String nguonTien;

    public static ChiTieuForm from(ChiTieu chiTieu) {
        ChiTieuForm form = new ChiTieuForm();
        form.setMaChiTieu(chiTieu.getMaChiTieu());
        form.setKhoanChi(chiTieu.getKhoanChi());
        form.setSoTien(chiTieu.getSoTien().setScale(0, RoundingMode.HALF_UP));
        form.setNgayChi(chiTieu.getNgayChi());
        form.setNguonTien(chiTieu.getTaiKhoanChi());
        return form;
    }
}
