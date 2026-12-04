package coffeemanagement.dto;

import coffeemanagement.entity.ChiTietThucDon;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CongThucForm {

    @NotBlank(message = "Vui lòng chọn nguyên liệu")
    private String maHangHoa;

    @NotNull(message = "Vui lòng nhập khối lượng")
    @DecimalMin(value = "0", inclusive = false, message = "Khối lượng phải lớn hơn 0")
    @DecimalMax(value = "100000", message = "Khối lượng tối đa 100.000")
    private Double khoiLuong;

    @NotBlank(message = "Vui lòng nhập đơn vị tính")
    @Size(max = 50, message = "Đơn vị tính tối đa 50 ký tự")
    private String donViTinh;

    public static CongThucForm from(ChiTietThucDon chiTiet) {
        CongThucForm form = new CongThucForm();
        form.setMaHangHoa(chiTiet.getHangHoa().getMaHangHoa());
        form.setKhoiLuong(chiTiet.getKhoiLuong());
        form.setDonViTinh(chiTiet.getDonViTinh());
        return form;
    }
}
