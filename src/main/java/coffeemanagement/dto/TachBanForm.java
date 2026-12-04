package coffeemanagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class TachBanForm {

    @NotBlank(message = "Vui lòng chọn bàn chuyển đến")
    private String maBanDich;

    private Map<String, Integer> soLuong = new HashMap<>();
}
