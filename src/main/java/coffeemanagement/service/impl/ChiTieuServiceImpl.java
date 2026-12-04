package coffeemanagement.service.impl;

import coffeemanagement.dto.ChiTieuForm;
import coffeemanagement.entity.ChiTieu;
import coffeemanagement.entity.TaiKhoan;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.ChiTieuRepository;
import coffeemanagement.repository.TaiKhoanRepository;
import coffeemanagement.service.ChiTieuService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ChiTieuServiceImpl implements ChiTieuService {

    private static final List<String> NGUON_TIEN_MAC_DINH = List.of("Tiền mặt", "Chuyển khoản");

    private final ChiTieuRepository chiTieuRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ChiTieu> search(String keyword, LocalDate tuNgay, LocalDate denNgay, String nguonTien) {
        return chiTieuRepository.search(
                StringUtils.hasText(keyword) ? keyword.trim() : null,
                tuNgay, denNgay,
                StringUtils.hasText(nguonTien) ? nguonTien : null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> goiYNguonTien() {
        Set<String> goiY = new LinkedHashSet<>(NGUON_TIEN_MAC_DINH);
        goiY.addAll(chiTieuRepository.findDistinctNguonTien());
        return List.copyOf(goiY);
    }

    @Override
    @Transactional(readOnly = true)
    public ChiTieu findById(String maChiTieu) {
        return chiTieuRepository.findById(maChiTieu)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy khoản chi " + maChiTieu));
    }

    @Override
    @Transactional
    public ChiTieu create(ChiTieuForm form, String tenDangNhap) {
        TaiKhoan nguoiChi = taiKhoanRepository.findByTenDangNhap(tenDangNhap)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản đang đăng nhập."));
        ChiTieu chiTieu = new ChiTieu();
        chiTieu.setMaChiTieu(CodeGenerator.generate("CT"));
        chiTieu.setTaiKhoan(nguoiChi);
        ganDuLieu(chiTieu, form);
        return chiTieuRepository.save(chiTieu);
    }

    @Override
    @Transactional
    public ChiTieu update(ChiTieuForm form) {
        ChiTieu chiTieu = findById(form.getMaChiTieu());
        ganDuLieu(chiTieu, form);
        return chiTieu;
    }

    @Override
    @Transactional
    public ChiTieu delete(String maChiTieu) {
        ChiTieu chiTieu = findById(maChiTieu);
        chiTieuRepository.delete(chiTieu);
        return chiTieu;
    }

    private void ganDuLieu(ChiTieu chiTieu, ChiTieuForm form) {
        chiTieu.setKhoanChi(form.getKhoanChi().trim());
        chiTieu.setSoTien(form.getSoTien());
        chiTieu.setNgayChi(form.getNgayChi());
        chiTieu.setTaiKhoanChi(form.getNguonTien().trim());
    }
}
