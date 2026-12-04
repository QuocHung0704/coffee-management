package coffeemanagement.service;

import coffeemanagement.dto.CaiDatInForm;
import coffeemanagement.entity.CaiDatIn;

public interface CaiDatInService {

    CaiDatIn layCaiDat();

    CaiDatIn luu(CaiDatInForm form);

    int ghiNhanLanIn(String maHoaDon);
}
