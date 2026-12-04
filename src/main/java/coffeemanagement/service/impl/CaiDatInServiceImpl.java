package coffeemanagement.service.impl;

import coffeemanagement.constant.KhoGiay;
import coffeemanagement.dto.CaiDatInForm;
import coffeemanagement.entity.CaiDatIn;
import coffeemanagement.entity.HoaDon;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.CaiDatInRepository;
import coffeemanagement.repository.HoaDonRepository;
import coffeemanagement.service.CaiDatInService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;

@Service
@RequiredArgsConstructor
public class  CaiDatInServiceImpl implements CaiDatInService {

    private static final int GIOI_HAN_IN_MAC_DINH = 3;

    private final CaiDatInRepository caiDatInRepository;
    private final HoaDonRepository hoaDonRepository;

    @Override
    @Transactional(readOnly = true)
    public CaiDatIn layCaiDat() {
        return caiDatInRepository.findAll().stream()
                .min(Comparator.comparing(CaiDatIn::getMaCaiDat))
                .orElseGet(this::caiDatMacDinh);
    }

    @Override
    @Transactional
    public CaiDatIn luu(CaiDatInForm form) {
        if (!KhoGiay.ALL.contains(form.getKhoGiay())) {
            throw new BusinessException("Khổ giấy không hợp lệ.");
        }
        CaiDatIn caiDatIn = layCaiDat();
        if (caiDatIn.getMaCaiDat() == null) {
            caiDatIn.setMaCaiDat(CodeGenerator.generate("CD"));
        }
        caiDatIn.setKhoGiay(form.getKhoGiay());
        caiDatIn.setMayIn(form.getMayIn().trim());
        caiDatIn.setGioiHanIn(form.getGioiHanIn());
        return caiDatInRepository.save(caiDatIn);
    }

    @Override
    @Transactional
    public int ghiNhanLanIn(String maHoaDon) {
        HoaDon hoaDon = hoaDonRepository.findById(maHoaDon)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hóa đơn " + maHoaDon));
        int gioiHan = layCaiDat().getGioiHanIn();
        int daIn = hoaDon.getSoLanIn() == null ? 0 : hoaDon.getSoLanIn();
        if (daIn >= gioiHan) {
            throw new BusinessException("Hóa đơn " + maHoaDon + " đã in đủ " + gioiHan
                    + " lần theo giới hạn in. Quản lý có thể tăng giới hạn trong Cài đặt in ấn.");
        }
        hoaDon.setSoLanIn(daIn + 1);
        return daIn + 1;
    }

    private CaiDatIn caiDatMacDinh() {
        CaiDatIn caiDatIn = new CaiDatIn();
        caiDatIn.setKhoGiay(KhoGiay.K80);
        caiDatIn.setMayIn("Máy in mặc định");
        caiDatIn.setGioiHanIn(GIOI_HAN_IN_MAC_DINH);
        return caiDatIn;
    }
}
