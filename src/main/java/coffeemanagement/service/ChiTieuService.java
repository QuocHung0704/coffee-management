package coffeemanagement.service;

import coffeemanagement.dto.ChiTieuForm;
import coffeemanagement.entity.ChiTieu;

import java.time.LocalDate;
import java.util.List;

public interface ChiTieuService {

    List<ChiTieu> search(String keyword, LocalDate tuNgay, LocalDate denNgay, String nguonTien);

    List<String> goiYNguonTien();

    ChiTieu findById(String maChiTieu);

    ChiTieu create(ChiTieuForm form, String tenDangNhap);

    ChiTieu update(ChiTieuForm form);

    ChiTieu delete(String maChiTieu);
}
