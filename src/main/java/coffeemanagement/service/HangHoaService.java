package coffeemanagement.service;

import coffeemanagement.dto.HangHoaForm;
import coffeemanagement.entity.HangHoa;

import java.util.List;

public interface HangHoaService {

    List<HangHoa> search(String keyword, String maDonViTinh, boolean chiSapHet);

    HangHoa findById(String maHangHoa);

    HangHoa create(HangHoaForm form);

    HangHoa update(HangHoaForm form);

    String delete(String maHangHoa);
}
