package coffeemanagement.service;

import coffeemanagement.constant.DinhDangFile;
import coffeemanagement.constant.MucBaoCao;
import coffeemanagement.dto.BaoCaoView;
import coffeemanagement.dto.FileBaoCao;

import java.time.LocalDate;

public interface BaoCaoService {

    BaoCaoView lapBaoCao(MucBaoCao muc, LocalDate tuNgay, LocalDate denNgay);

    FileBaoCao xuatFile(BaoCaoView baoCao, DinhDangFile dinhDang);
}
