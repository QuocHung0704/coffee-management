package coffeemanagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ThemMonForm {

    @NotBlank(message = "Vui lòng chọn món")
    private String maThucDon;

    @NotNull(message = "Vui lòng nhập số lượng")
    @Min(value = 1, message = "Số lượng phải từ 1 trở lên")
    @Max(value = 99, message = "Số lượng tối đa 99")
    private Integer soLuong;
}
