package coffeemanagement.service;

import coffeemanagement.dto.NhanVienForm;
import coffeemanagement.entity.ChucVu;
import coffeemanagement.entity.NhanVien;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface NhanVienService {

    List<NhanVien> search(String keyword, String maChucVu, String trangThai);

    NhanVien findById(String maNhanVien);

    List<ChucVu> danhSachChucVu();

    NhanVien create(NhanVienForm form, MultipartFile anh);

    NhanVien update(NhanVienForm form, MultipartFile anh, String nguoiThucHien);

    String delete(String maNhanVien, String nguoiThucHien);

    NhanVien doiTrangThai(String maNhanVien, String nguoiThucHien);
}
