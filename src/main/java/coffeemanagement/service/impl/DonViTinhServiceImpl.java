package coffeemanagement.service.impl;

import coffeemanagement.dto.DonViTinhForm;
import coffeemanagement.entity.DonViTinh;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.DonViTinhRepository;
import coffeemanagement.repository.HangHoaRepository;
import coffeemanagement.service.DonViTinhService;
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
public class DonViTinhServiceImpl implements DonViTinhService {

    private final DonViTinhRepository donViTinhRepository;
    private final HangHoaRepository hangHoaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<DonViTinh> findAll() {
        return donViTinhRepository.findAllByOrderByTenDonViAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> demHangHoaTheoDonVi() {
        return findAll().stream().collect(Collectors.toMap(DonViTinh::getMaDonViTinh,
                donVi -> hangHoaRepository.countByDonViTinhMaDonViTinh(donVi.getMaDonViTinh())));
    }

    @Override
    @Transactional(readOnly = true)
    public DonViTinh findById(String maDonViTinh) {
        return donViTinhRepository.findById(maDonViTinh)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy đơn vị tính " + maDonViTinh));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean trungTen(String tenDonVi, String boQuaMa) {
        return StringUtils.hasText(tenDonVi) && donViTinhRepository.existsTenDonVi(tenDonVi.trim(), boQuaMa);
    }

    @Override
    @Transactional
    public DonViTinh create(DonViTinhForm form) {
        String tenDonVi = form.getTenDonVi().trim();
        kiemTraTrungTen(tenDonVi, null);
        DonViTinh donViTinh = new DonViTinh();
        donViTinh.setMaDonViTinh(CodeGenerator.generate("DVT"));
        donViTinh.setTenDonVi(tenDonVi);
        return donViTinhRepository.save(donViTinh);
    }

    @Override
    @Transactional
    public DonViTinh update(DonViTinhForm form) {
        DonViTinh donViTinh = findById(form.getMaDonViTinh());
        String tenDonVi = form.getTenDonVi().trim();
        kiemTraTrungTen(tenDonVi, donViTinh.getMaDonViTinh());
        donViTinh.setTenDonVi(tenDonVi);
        return donViTinh;
    }

    @Override
    @Transactional
    public String delete(String maDonViTinh) {
        DonViTinh donViTinh = findById(maDonViTinh);
        long soHangHoa = hangHoaRepository.countByDonViTinhMaDonViTinh(maDonViTinh);
        if (soHangHoa > 0) {
            throw new BusinessException("Không thể xóa đơn vị " + donViTinh.getTenDonVi()
                    + " vì đang có " + soHangHoa + " hàng hóa sử dụng. Hãy đổi đơn vị của các hàng hóa đó trước.");
        }
        donViTinhRepository.delete(donViTinh);
        return donViTinh.getTenDonVi();
    }

    private void kiemTraTrungTen(String tenDonVi, String boQuaMa) {
        if (trungTen(tenDonVi, boQuaMa)) {
            throw new BusinessException("Đơn vị " + tenDonVi + " đã tồn tại.");
        }
    }
}
