package coffeemanagement.dto;

import coffeemanagement.entity.CaiDatIn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CaiDatInForm {

    @NotNull(message = "Vui lòng nhập giới hạn in")
    @Min(value = 1, message = "Giới hạn in tối thiểu là 1 lần")
    @Max(value = 99, message = "Giới hạn in tối đa 99 lần")
    private Integer gioiHanIn;

    public static CaiDatInForm from(CaiDatIn caiDatIn) {
        CaiDatInForm form = new CaiDatInForm();
        form.setGioiHanIn(caiDatIn.getGioiHanIn());
        return form;
    }
}
