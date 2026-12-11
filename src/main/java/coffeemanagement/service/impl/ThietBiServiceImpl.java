package coffeemanagement.service.impl;

import coffeemanagement.constant.TrangThaiThietBi;
import coffeemanagement.dto.ThietBiForm;
import coffeemanagement.entity.ThietBi;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.DonNhapRepository;
import coffeemanagement.repository.ThietBiRepository;
import coffeemanagement.service.ThietBiService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ThietBiServiceImpl implements ThietBiService {

    private final ThietBiRepository thietBiRepository;
    private final DonNhapRepository donNhapRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ThietBi> search(String keyword, String trangThai) {
        return thietBiRepository.search(StringUtils.hasText(keyword) ? keyword.trim() : null,
                StringUtils.hasText(trangThai) ? trangThai : null);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> demPhieuNhapTheoThietBi(List<ThietBi> dsThietBi) {
        return dsThietBi.stream().collect(Collectors.toMap(ThietBi::getMaThietBi,
                thietBi -> donNhapRepository.countByThietBiMaThietBi(thietBi.getMaThietBi())));
    }

    @Override
    @Transactional(readOnly = true)
    public ThietBi findById(String maThietBi) {
        return thietBiRepository.findById(maThietBi)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy thiết bị " + maThietBi));
    }

    @Override
    @Transactional
    public ThietBi create(ThietBiForm form) {
        String maThietBi = form.getMaThietBi().trim().toUpperCase();
        if (thietBiRepository.existsById(maThietBi)) {
            throw new BusinessException("Mã thiết bị " + maThietBi + " đã tồn tại.");
        }
        ThietBi thietBi = new ThietBi();
        thietBi.setMaThietBi(maThietBi);
        ganDuLieu(thietBi, form);
        return thietBiRepository.save(thietBi);
    }

    @Override
    @Transactional
    public ThietBi update(ThietBiForm form) {
        ThietBi thietBi = findById(form.getMaThietBi());
        ganDuLieu(thietBi, form);
        return thietBi;
    }

    @Override
    @Transactional
    public String delete(String maThietBi) {
        ThietBi thietBi = findById(maThietBi);
        long soPhieuNhap = donNhapRepository.countByThietBiMaThietBi(maThietBi);
        if (soPhieuNhap > 0) {
            throw new BusinessException("Không thể xóa " + thietBi.getTenThietBi() + " (" + maThietBi
                    + ") vì đang là nơi bảo quản của " + soPhieuNhap
                    + " phiếu nhập kho. Hãy chuyển trạng thái sang " + TrangThaiThietBi.DA_THANH_LY + " thay vì xóa.");
        }
        thietBiRepository.delete(thietBi);
        return thietBi.getTenThietBi();
    }

    private void ganDuLieu(ThietBi thietBi, ThietBiForm form) {
        if (!TrangThaiThietBi.ALL.contains(form.getTrangThai())) {
            throw new BusinessException("Trạng thái thiết bị không hợp lệ.");
        }
        thietBi.setTenThietBi(form.getTenThietBi().trim());
        thietBi.setTrangThai(form.getTrangThai());
        thietBi.setNgayMua(form.getNgayMua());
        thietBi.setDonGiaMua(form.getDonGiaMua());
        thietBi.setGhiChu(StringUtils.hasText(form.getGhiChu()) ? form.getGhiChu().trim() : null);
    }
}
