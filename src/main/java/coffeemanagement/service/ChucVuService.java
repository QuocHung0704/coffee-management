package coffeemanagement.service;

import coffeemanagement.dto.ChucVuForm;
import coffeemanagement.entity.ChucVu;

import java.util.List;
import java.util.Map;

public interface ChucVuService {

    List<ChucVu> findAll();

    Map<String, Long> demNhanVienTheoChucVu(List<ChucVu> dsChucVu);

    ChucVu findById(String maChucVu);

    ChucVu create(ChucVuForm form);

    ChucVu update(ChucVuForm form);

    String delete(String maChucVu);
}
