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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ThietBiServiceImpl implements ThietBiService {

    private static final String TIEN_TO_MA = "TB";
    private static final int DO_DAI_MA_TOI_DA = 20;
    private static final Pattern MA_THEO_SO = Pattern.compile("^" + TIEN_TO_MA + "(\\d+)$");
    private static final Pattern DUOI_LA_SO = Pattern.compile("^(.*?)(\\d+)$");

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
    @Transactional(readOnly = true)
    public String maKeTiep() {
        long soLonNhat = thietBiRepository.findAll().stream()
                .map(thietBi -> MA_THEO_SO.matcher(thietBi.getMaThietBi()))
                .filter(Matcher::matches)
                .mapToLong(maTheoSo -> Long.parseLong(maTheoSo.group(1)))
                .max()
                .orElse(0);
        return String.format("%s%02d", TIEN_TO_MA, soLonNhat + 1);
    }

    @Override
    @Transactional
    public List<ThietBi> create(ThietBiForm form) {
        int soLuong = form.getSoLuong() == null ? 1 : form.getSoLuong();
        List<String> dsMa = dayMaLienTiep(form.getMaThietBi().trim().toUpperCase(), soLuong);
        for (String maThietBi : dsMa) {
            if (thietBiRepository.existsById(maThietBi)) {
                throw new BusinessException("Mã thiết bị " + maThietBi + " đã tồn tại.");
            }
        }
        List<ThietBi> dsThietBi = new ArrayList<>();
        for (String maThietBi : dsMa) {
            ThietBi thietBi = new ThietBi();
            thietBi.setMaThietBi(maThietBi);
            ganDuLieu(thietBi, form);
            dsThietBi.add(thietBiRepository.save(thietBi));
        }
        return dsThietBi;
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

    private List<String> dayMaLienTiep(String maDau, int soLuong) {
        if (soLuong == 1) {
            return List.of(maDau);
        }
        Matcher maCoSo = DUOI_LA_SO.matcher(maDau);
        if (!maCoSo.matches()) {
            throw new BusinessException("Thêm nhiều chiếc cùng lúc thì mã phải kết thúc bằng số, ví dụ "
                    + TIEN_TO_MA + "13.");
        }
        String tienTo = maCoSo.group(1);
        String phanSo = maCoSo.group(2);
        long soDau = Long.parseLong(phanSo);
        List<String> dsMa = new ArrayList<>();
        for (int i = 0; i < soLuong; i++) {
            String ma = tienTo + String.format("%0" + phanSo.length() + "d", soDau + i);
            if (ma.length() > DO_DAI_MA_TOI_DA) {
                throw new BusinessException("Mã " + ma + " vượt quá " + DO_DAI_MA_TOI_DA + " ký tự.");
            }
            dsMa.add(ma);
        }
        return dsMa;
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
