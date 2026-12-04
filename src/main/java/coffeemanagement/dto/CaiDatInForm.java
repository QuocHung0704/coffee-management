package coffeemanagement.dto;

import coffeemanagement.entity.CaiDatIn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CaiDatInForm {

    @NotBlank(message = "Vui lòng chọn khổ giấy")
    private String khoGiay;

    @NotBlank(message = "Vui lòng nhập tên máy in")
    @Size(max = 100, message = "Tên máy in tối đa 100 ký tự")
    private String mayIn;

    @NotNull(message = "Vui lòng nhập giới hạn in")
    @Min(value = 1, message = "Giới hạn in tối thiểu là 1 lần")
    @Max(value = 99, message = "Giới hạn in tối đa 99 lần")
    private Integer gioiHanIn;

    public static CaiDatInForm from(CaiDatIn caiDatIn) {
        CaiDatInForm form = new CaiDatInForm();
        form.setKhoGiay(caiDatIn.getKhoGiay());
        form.setMayIn(caiDatIn.getMayIn());
        form.setGioiHanIn(caiDatIn.getGioiHanIn());
        return form;
    }
}
