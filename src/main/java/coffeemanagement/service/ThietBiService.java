package coffeemanagement.service;

import coffeemanagement.dto.ThietBiForm;
import coffeemanagement.entity.ThietBi;

import java.util.List;
import java.util.Map;

public interface ThietBiService {

    List<ThietBi> search(String keyword, String trangThai);

    Map<String, Long> demPhieuNhapTheoThietBi(List<ThietBi> dsThietBi);

    ThietBi findById(String maThietBi);

    String maKeTiep();

    List<ThietBi> create(ThietBiForm form);

    ThietBi update(ThietBiForm form);

    String delete(String maThietBi);
}
