package coffeemanagement.service;

import coffeemanagement.dto.CongThucForm;
import coffeemanagement.entity.ChiTietThucDon;
import coffeemanagement.entity.HangHoa;

import java.util.List;

public interface CongThucService {

    List<ChiTietThucDon> findByThucDon(String maThucDon);

    ChiTietThucDon findById(String maThucDon, String maHangHoa);

    List<HangHoa> findAllHangHoa();

    List<String> goiYDonViTinh();

    ChiTietThucDon create(String maThucDon, CongThucForm form);

    ChiTietThucDon update(String maThucDon, CongThucForm form);

    void delete(String maThucDon, String maHangHoa);
}
