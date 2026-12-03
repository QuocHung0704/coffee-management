package coffeemanagement.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DangKyForm {

    @NotBlank(message = "Vui lòng nhập họ và tên")
    @Size(max = 100, message = "Họ và tên tối đa 100 ký tự")
    private String hoVaTen;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^(0\\d{9})?$", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0")
    private String soDienThoai;

    @NotBlank(message = "Vui lòng nhập tên đăng nhập")
    @Pattern(regexp = "^$|^[A-Za-z0-9_.]{4,50}$",
            message = "Tên đăng nhập từ 4 đến 50 ký tự, chỉ gồm chữ không dấu, số, dấu _ và dấu .")
    private String tenDangNhap;

    @NotBlank(message = "Vui lòng nhập mật khẩu")
    @Pattern(regexp = "^$|^.{6,100}$", message = "Mật khẩu từ 6 đến 100 ký tự")
    private String matKhau;

    @NotBlank(message = "Vui lòng nhập lại mật khẩu")
    private String xacNhanMatKhau;

    @AssertTrue(message = "Mật khẩu nhập lại không khớp")
    public boolean isMatKhauKhop() {
        if (matKhau == null || xacNhanMatKhau == null || xacNhanMatKhau.isEmpty()) {
            return true;
        }
        return matKhau.equals(xacNhanMatKhau);
    }
}
