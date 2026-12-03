package coffeemanagement.dto;

import coffeemanagement.entity.NhanVien;
import coffeemanagement.entity.TaiKhoan;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NhanVienForm {

    private String maNhanVien;

    @NotBlank(message = "Vui lòng nhập họ và tên")
    @Size(max = 100, message = "Họ và tên tối đa 100 ký tự")
    private String hoVaTen;

    @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
    private String diaChi;

    @NotBlank(message = "Vui lòng chọn chức vụ")
    private String maChucVu;

    @NotBlank(message = "Vui lòng nhập số điện thoại")
    @Pattern(regexp = "^$|^0\\d{9}$", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0")
    private String soDienThoai;

    @NotBlank(message = "Vui lòng nhập tên đăng nhập")
    @Pattern(regexp = "^$|^[A-Za-z0-9_.]{4,50}$",
            message = "Tên đăng nhập từ 4 đến 50 ký tự, chỉ gồm chữ không dấu, số, dấu _ và dấu .")
    private String tenDangNhap;

    @Pattern(regexp = "^$|^.{6,100}$", message = "Mật khẩu từ 6 đến 100 ký tự")
    private String matKhau;

    @NotBlank(message = "Vui lòng chọn quyền")
    private String quyenHan;

    @NotBlank(message = "Vui lòng chọn trạng thái")
    private String trangThai;

    public static NhanVienForm from(NhanVien nhanVien) {
        TaiKhoan taiKhoan = nhanVien.getTaiKhoan();
        NhanVienForm form = new NhanVienForm();
        form.setMaNhanVien(nhanVien.getMaNhanVien());
        form.setHoVaTen(nhanVien.getHoVaTen());
        form.setDiaChi(nhanVien.getDiaChi());
        form.setMaChucVu(nhanVien.getChucVu() != null ? nhanVien.getChucVu().getMaChucVu() : null);
        form.setSoDienThoai(nhanVien.getSoDienThoai());
        form.setTenDangNhap(taiKhoan.getTenDangNhap());
        form.setQuyenHan(taiKhoan.getQuyenHan());
        form.setTrangThai(taiKhoan.getTrangThai());
        return form;
    }
}
