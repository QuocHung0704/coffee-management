package coffeemanagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class InBaoCaoForm {

    @NotBlank(message = "Vui lòng chọn khổ giấy")
    private String khoGiay;

    @NotBlank(message = "Vui lòng nhập máy in")
    @Size(max = 100, message = "Tên máy in tối đa 100 ký tự")
    private String mayIn;

    @NotNull(message = "Vui lòng nhập số lượng bản in")
    @Min(value = 1, message = "Số lượng bản in tối thiểu là 1")
    @Max(value = 20, message = "Số lượng bản in tối đa là 20")
    private Integer soLuong;
}
