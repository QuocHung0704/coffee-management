package coffeemanagement.dto;

import coffeemanagement.entity.DonXuat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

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

    public static DonXuatForm from(DonXuat donXuat) {
        DonXuatForm form = new DonXuatForm();
        form.setMaDonXuat(donXuat.getMaDonXuat());
        form.setMaHangHoa(donXuat.getHangHoa().getMaHangHoa());
        form.setNgayXuat(donXuat.getNgayXuat());
        form.setSoLuong(donXuat.getSoLuong());
        return form;
    }
}
