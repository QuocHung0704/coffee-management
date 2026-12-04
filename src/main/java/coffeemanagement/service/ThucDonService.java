package coffeemanagement.service;

import coffeemanagement.dto.ThucDonForm;
import coffeemanagement.entity.ThucDon;

import java.util.List;

public interface ThucDonService {

    List<ThucDon> search(String keyword, String trangThai);

    ThucDon findById(String maThucDon);

    ThucDon create(ThucDonForm form, String tenDangNhap);

    ThucDon update(ThucDonForm form);

    String delete(String maThucDon);

    ThucDon doiTrangThai(String maThucDon);
}
