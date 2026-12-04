package coffeemanagement.service.impl;

import coffeemanagement.dto.ThietBiForm;
import coffeemanagement.entity.ThietBi;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.DonNhapRepository;
import coffeemanagement.repository.ThietBiRepository;
import coffeemanagement.service.ThietBiService;
import coffeemanagement.util.CodeGenerator;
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
    public List<ThietBi> search(String keyword) {
        return thietBiRepository.search(StringUtils.hasText(keyword) ? keyword.trim() : null);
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
        String tenThietBi = form.getTenThietBi().trim();
        kiemTraTrungTen(tenThietBi, null);
        ThietBi thietBi = new ThietBi();
        thietBi.setMaThietBi(CodeGenerator.generate("TB"));
        ganDuLieu(thietBi, form, tenThietBi);
        return thietBiRepository.save(thietBi);
    }

    @Override
    @Transactional
    public ThietBi update(ThietBiForm form) {
        ThietBi thietBi = findById(form.getMaThietBi());
        String tenThietBi = form.getTenThietBi().trim();
        kiemTraTrungTen(tenThietBi, thietBi.getMaThietBi());
        ganDuLieu(thietBi, form, tenThietBi);
        return thietBi;
    }

    @Override
    @Transactional
    public String delete(String maThietBi) {
        ThietBi thietBi = findById(maThietBi);
        long soPhieuNhap = donNhapRepository.countByThietBiMaThietBi(maThietBi);
        if (soPhieuNhap > 0) {
            throw new BusinessException("Không thể xóa " + thietBi.getTenThietBi() + " vì đang là nơi bảo quản của "
                    + soPhieuNhap + " phiếu nhập kho. Hãy đổi nơi bảo quản của các phiếu đó trước.");
        }
        thietBiRepository.delete(thietBi);
        return thietBi.getTenThietBi();
    }

    private void ganDuLieu(ThietBi thietBi, ThietBiForm form, String tenThietBi) {
        thietBi.setTenThietBi(tenThietBi);
        thietBi.setSoLuong(form.getSoLuong());
        thietBi.setNgayMua(form.getNgayMua());
        thietBi.setDonGiaMua(form.getDonGiaMua());
        thietBi.setGhiChu(StringUtils.hasText(form.getGhiChu()) ? form.getGhiChu().trim() : null);
    }

    private void kiemTraTrungTen(String tenThietBi, String boQuaMa) {
        if (thietBiRepository.existsTenThietBi(tenThietBi, boQuaMa)) {
            throw new BusinessException("Thiết bị " + tenThietBi + " đã tồn tại.");
        }
    }
}
