package coffeemanagement.service;

import coffeemanagement.dto.KhuyenMaiForm;
import coffeemanagement.entity.KhuyenMai;

import java.util.List;

public interface KhuyenMaiService {

    List<KhuyenMai> search(String keyword, String loai, String trangThai);

    KhuyenMai findById(String maKhuyenMai);

    KhuyenMai create(KhuyenMaiForm form);

    KhuyenMai update(KhuyenMaiForm form);

    void delete(String maKhuyenMai);

    KhuyenMai doiTrangThai(String maKhuyenMai);
}
