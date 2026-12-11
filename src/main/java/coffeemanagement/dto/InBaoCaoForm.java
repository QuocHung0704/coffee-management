package coffeemanagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InBaoCaoForm {

    @NotNull(message = "Vui lòng nhập số lượng bản in")
    @Min(value = 1, message = "Số lượng bản in tối thiểu là 1")
    @Max(value = 20, message = "Số lượng bản in tối đa là 20")
    private Integer soLuong;
}
