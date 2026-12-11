package coffeemanagement.service;

import coffeemanagement.dto.DonNhapForm;
import coffeemanagement.entity.DonNhap;
import coffeemanagement.entity.ThietBi;

import java.time.LocalDate;
import java.util.List;

public interface DonNhapService {

    List<DonNhap> search(LocalDate tuNgay, LocalDate denNgay, String maHangHoa);

    DonNhap findById(String maDonNhap);

    List<ThietBi> dsNoiBaoQuan(String maThietBiDangChon);

    DonNhap create(DonNhapForm form, String tenDangNhap);

    DonNhap update(DonNhapForm form);

    DonNhap delete(String maDonNhap);
}
