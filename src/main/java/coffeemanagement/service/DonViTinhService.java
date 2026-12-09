package coffeemanagement.service;

import coffeemanagement.dto.DonViTinhForm;
import coffeemanagement.entity.DonViTinh;

import java.util.List;
import java.util.Map;

public interface DonViTinhService {

    List<DonViTinh> findAll();

    Map<String, Long> demHangHoaTheoDonVi();

    DonViTinh findById(String maDonViTinh);

    boolean trungTen(String tenDonVi, String boQuaMa);

    DonViTinh create(DonViTinhForm form);

    DonViTinh update(DonViTinhForm form);

    String delete(String maDonViTinh);
}
