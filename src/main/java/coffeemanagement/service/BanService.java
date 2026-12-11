package coffeemanagement.service;

import coffeemanagement.dto.BanForm;
import coffeemanagement.entity.Ban;

import java.util.List;

public interface BanService {

    List<Ban> search(String keyword, String trangThai);

    Ban findById(String maBan);

    Ban create(BanForm form);

    Ban update(String maBan, BanForm form, boolean laQuanLy);

    void delete(String maBan);
}
