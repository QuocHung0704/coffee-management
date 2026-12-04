package coffeemanagement.service;

import coffeemanagement.dto.DonXuatForm;
import coffeemanagement.entity.DonXuat;

import java.time.LocalDate;
import java.util.List;

public interface DonXuatService {

    List<DonXuat> search(LocalDate tuNgay, LocalDate denNgay, String maHangHoa);

    DonXuat findById(String maDonXuat);

    DonXuat create(DonXuatForm form, String tenDangNhap);

    DonXuat update(DonXuatForm form);

    DonXuat delete(String maDonXuat);
}
