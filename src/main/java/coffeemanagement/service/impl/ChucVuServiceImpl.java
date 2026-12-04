package coffeemanagement.service.impl;

import coffeemanagement.dto.ChucVuForm;
import coffeemanagement.entity.ChucVu;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.ChucVuRepository;
import coffeemanagement.repository.NhanVienRepository;
import coffeemanagement.service.ChucVuService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChucVuServiceImpl implements ChucVuService {

    private final ChucVuRepository chucVuRepository;
    private final NhanVienRepository nhanVienRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ChucVu> findAll() {
        return chucVuRepository.findAllByOrderByTenChucVuAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> demNhanVienTheoChucVu(List<ChucVu> dsChucVu) {
        return dsChucVu.stream().collect(Collectors.toMap(ChucVu::getMaChucVu,
                chucVu -> nhanVienRepository.countByChucVuMaChucVu(chucVu.getMaChucVu())));
    }

    @Override
    @Transactional(readOnly = true)
    public ChucVu findById(String maChucVu) {
        return chucVuRepository.findById(maChucVu)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy chức vụ " + maChucVu));
    }

    @Override
    @Transactional
    public ChucVu create(ChucVuForm form) {
        String tenChucVu = form.getTenChucVu().trim();
        kiemTraTrungTen(tenChucVu, null);
        ChucVu chucVu = new ChucVu();
        chucVu.setMaChucVu(CodeGenerator.generate("CV"));
        chucVu.setTenChucVu(tenChucVu);
        chucVu.setLuong(form.getLuong());
        return chucVuRepository.save(chucVu);
    }

    @Override
    @Transactional
    public ChucVu update(ChucVuForm form) {
        ChucVu chucVu = findById(form.getMaChucVu());
        String tenChucVu = form.getTenChucVu().trim();
        kiemTraTrungTen(tenChucVu, chucVu.getMaChucVu());
        chucVu.setTenChucVu(tenChucVu);
        chucVu.setLuong(form.getLuong());
        return chucVu;
    }

    @Override
    @Transactional
    public String delete(String maChucVu) {
        ChucVu chucVu = findById(maChucVu);
        long soNhanVien = nhanVienRepository.countByChucVuMaChucVu(maChucVu);
        if (soNhanVien > 0) {
            throw new BusinessException("Không thể xóa chức vụ " + chucVu.getTenChucVu() + " vì đang có "
                    + soNhanVien + " nhân viên giữ chức vụ này. Hãy chuyển họ sang chức vụ khác trước.");
        }
        chucVuRepository.delete(chucVu);
        return chucVu.getTenChucVu();
    }

    private void kiemTraTrungTen(String tenChucVu, String boQuaMa) {
        if (chucVuRepository.existsTenChucVu(tenChucVu, boQuaMa)) {
            throw new BusinessException("Chức vụ " + tenChucVu + " đã tồn tại.");
        }
    }
}
