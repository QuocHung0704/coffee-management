package coffeemanagement.service.impl;

import coffeemanagement.constant.LoaiKhuyenMai;
import coffeemanagement.constant.TrangThaiKhuyenMai;
import coffeemanagement.dto.KhuyenMaiForm;
import coffeemanagement.entity.KhuyenMai;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.HoaDonRepository;
import coffeemanagement.repository.KhuyenMaiRepository;
import coffeemanagement.service.KhuyenMaiService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KhuyenMaiServiceImpl implements KhuyenMaiService {

    private static final BigDecimal MOT_TRAM = BigDecimal.valueOf(100);

    private final KhuyenMaiRepository khuyenMaiRepository;
    private final HoaDonRepository hoaDonRepository;

    @Override
    @Transactional(readOnly = true)
    public List<KhuyenMai> search(String keyword, String loai, String trangThai) {
        return khuyenMaiRepository.search(
                StringUtils.hasText(keyword) ? keyword.trim() : null,
                StringUtils.hasText(loai) ? loai : null,
                StringUtils.hasText(trangThai) ? trangThai : null);
    }

    @Override
    @Transactional(readOnly = true)
    public KhuyenMai findById(String maKhuyenMai) {
        return khuyenMaiRepository.findById(maKhuyenMai)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy khuyến mãi " + maKhuyenMai));
    }

    @Override
    @Transactional
    public KhuyenMai create(KhuyenMaiForm form) {
        KhuyenMai khuyenMai = new KhuyenMai();
        khuyenMai.setMaKhuyenMai(CodeGenerator.generate("KM"));
        ganDuLieu(khuyenMai, form);
        return khuyenMaiRepository.save(khuyenMai);
    }

    @Override
    @Transactional
    public KhuyenMai update(KhuyenMaiForm form) {
        KhuyenMai khuyenMai = findById(form.getMaKhuyenMai());
        ganDuLieu(khuyenMai, form);
        return khuyenMai;
    }

    @Override
    @Transactional
    public void delete(String maKhuyenMai) {
        KhuyenMai khuyenMai = findById(maKhuyenMai);
        if (hoaDonRepository.existsByKhuyenMaiMaKhuyenMai(maKhuyenMai)) {
            throw new BusinessException("Không thể xóa khuyến mãi " + khuyenMai.getTenKhuyenMai()
                    + " vì đã được áp dụng cho hóa đơn. Hãy chuyển sang " + TrangThaiKhuyenMai.NGUNG_AP_DUNG + ".");
        }
        khuyenMaiRepository.delete(khuyenMai);
    }

    @Override
    @Transactional
    public KhuyenMai doiTrangThai(String maKhuyenMai) {
        KhuyenMai khuyenMai = findById(maKhuyenMai);
        khuyenMai.setTrangThai(TrangThaiKhuyenMai.DANG_AP_DUNG.equals(khuyenMai.getTrangThai())
                ? TrangThaiKhuyenMai.NGUNG_AP_DUNG
                : TrangThaiKhuyenMai.DANG_AP_DUNG);
        return khuyenMai;
    }

    private void ganDuLieu(KhuyenMai khuyenMai, KhuyenMaiForm form) {
        if (!LoaiKhuyenMai.ALL.contains(form.getLoaiKhuyenMai())) {
            throw new BusinessException("Loại khuyến mãi không hợp lệ.");
        }
        if (!TrangThaiKhuyenMai.ALL.contains(form.getTrangThai())) {
            throw new BusinessException("Trạng thái khuyến mãi không hợp lệ.");
        }
        if (LoaiKhuyenMai.PHAN_TRAM.equals(form.getLoaiKhuyenMai()) && form.getGiaTriGiam().compareTo(MOT_TRAM) > 0) {
            throw new BusinessException("Khuyến mãi theo phần trăm chỉ được giảm tối đa 100%.");
        }
        if (form.getNgayBatDau() != null && form.getNgayKetThuc() != null
                && form.getNgayKetThuc().isBefore(form.getNgayBatDau())) {
            throw new BusinessException("Ngày kết thúc phải từ ngày bắt đầu trở đi.");
        }
        khuyenMai.setTenKhuyenMai(form.getTenKhuyenMai().trim());
        khuyenMai.setNgayBatDau(form.getNgayBatDau());
        khuyenMai.setNgayKetThuc(form.getNgayKetThuc());
        khuyenMai.setLoaiKhuyenMai(form.getLoaiKhuyenMai());
        khuyenMai.setGiaTriGiam(form.getGiaTriGiam());
        khuyenMai.setTrangThai(form.getTrangThai());
        khuyenMai.setMoTa(StringUtils.hasText(form.getMoTa()) ? form.getMoTa().trim() : null);
    }
}
