package coffeemanagement.dto;

import coffeemanagement.entity.DonViTinh;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DonViTinhForm {

    private String maDonViTinh;

    @NotBlank(message = "Tên đơn vị không được để trống")
    @Size(max = 50, message = "Tên đơn vị tối đa 50 ký tự")
    private String tenDonVi;

    public static DonViTinhForm from(DonViTinh donViTinh) {
        DonViTinhForm form = new DonViTinhForm();
        form.setMaDonViTinh(donViTinh.getMaDonViTinh());
        form.setTenDonVi(donViTinh.getTenDonVi());
        return form;
    }
}
