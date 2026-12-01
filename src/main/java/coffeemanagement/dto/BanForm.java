package coffeemanagement.dto;

import coffeemanagement.entity.Ban;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BanForm {

    @NotBlank(message = "Mã bàn không được để trống")
    @Size(max = 20, message = "Mã bàn tối đa 20 ký tự")
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "Mã bàn chỉ gồm chữ không dấu, số và dấu _")
    private String maBan;

    @NotBlank(message = "Tên bàn không được để trống")
    @Size(max = 100, message = "Tên bàn tối đa 100 ký tự")
    private String tenBan;

    @NotBlank(message = "Vui lòng chọn trạng thái")
    private String trangThai;

    public static BanForm from(Ban ban) {
        BanForm f = new BanForm();
        f.setMaBan(ban.getMaBan());
        f.setTenBan(ban.getTenBan());
        f.setTrangThai(ban.getTrangThai());
        return f;
    }
}
