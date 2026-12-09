package coffeemanagement.service.impl;

import coffeemanagement.constant.NguongTonKho;
import coffeemanagement.dto.HangHoaForm;
import coffeemanagement.entity.ChiTietThucDon;
import coffeemanagement.entity.DonViTinh;
import coffeemanagement.entity.HangHoa;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.ChiTietThucDonRepository;
import coffeemanagement.repository.DonNhapRepository;
import coffeemanagement.repository.DonViTinhRepository;
import coffeemanagement.repository.DonXuatRepository;
import coffeemanagement.repository.HangHoaRepository;
import coffeemanagement.service.HangHoaService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HangHoaServiceImpl implements HangHoaService {

    private final HangHoaRepository hangHoaRepository;
    private final DonViTinhRepository donViTinhRepository;
    private final ChiTietThucDonRepository chiTietThucDonRepository;
    private final DonNhapRepository donNhapRepository;
    private final DonXuatRepository donXuatRepository;

    @Override
    @Transactional(readOnly = true)
    public List<HangHoa> search(String keyword, String maDonViTinh, boolean chiSapHet) {
        String tuKhoa = StringUtils.hasText(keyword) ? keyword.trim() : null;
        String donVi = StringUtils.hasText(maDonViTinh) ? maDonViTinh : null;
        return hangHoaRepository.search(tuKhoa, donVi, chiSapHet, NguongTonKho.SAP_HET);
    }

    @Override
    @Transactional(readOnly = true)
    public HangHoa findById(String maHangHoa) {
        return hangHoaRepository.findById(maHangHoa)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy hàng hóa " + maHangHoa));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean trungTen(String tenHangHoa, String boQuaMa) {
        return StringUtils.hasText(tenHangHoa) && hangHoaRepository.existsTenHangHoa(tenHangHoa.trim(), boQuaMa);
    }

    @Override
    @Transactional
    public HangHoa create(HangHoaForm form) {
        String tenHangHoa = form.getTenHangHoa().trim();
        kiemTraTrungTen(tenHangHoa, null);
        HangHoa hangHoa = new HangHoa();
        hangHoa.setMaHangHoa(CodeGenerator.generate("HH"));
        hangHoa.setTenHangHoa(tenHangHoa);
        hangHoa.setDonViTinh(timDonViTinh(form.getMaDonViTinh()));
        hangHoa.setSoLuongTon(form.getSoLuongTon());
        hangHoa.setDonGia(form.getDonGia());
        return hangHoaRepository.save(hangHoa);
    }

    @Override
    @Transactional
    public HangHoa update(HangHoaForm form) {
        HangHoa hangHoa = findById(form.getMaHangHoa());
        String tenHangHoa = form.getTenHangHoa().trim();
        kiemTraTrungTen(tenHangHoa, hangHoa.getMaHangHoa());
        hangHoa.setTenHangHoa(tenHangHoa);
        hangHoa.setDonViTinh(timDonViTinh(form.getMaDonViTinh()));
        hangHoa.setDonGia(form.getDonGia());
        return hangHoa;
    }

    @Override
    @Transactional
    public String delete(String maHangHoa) {
        HangHoa hangHoa = findById(maHangHoa);
        if (donNhapRepository.existsByHangHoaMaHangHoa(maHangHoa) || donXuatRepository.existsByHangHoaMaHangHoa(maHangHoa)) {
            throw new BusinessException("Không thể xóa " + hangHoa.getTenHangHoa()
                    + " vì đã có phiếu nhập/xuất kho. Lịch sử kho cần được giữ lại.");
        }
        List<ChiTietThucDon> congThuc = chiTietThucDonRepository.findByHangHoaMaHangHoaOrderByThucDonTenMonAsc(maHangHoa);
        if (!congThuc.isEmpty()) {
            String dsMon = congThuc.stream().map(ct -> ct.getThucDon().getTenMon()).collect(Collectors.joining(", "));
            throw new BusinessException("Không thể xóa " + hangHoa.getTenHangHoa()
                    + " vì đang dùng trong công thức món: " + dsMon + ". Hãy bỏ nguyên liệu khỏi các công thức trước.");
        }
        hangHoaRepository.delete(hangHoa);
        return hangHoa.getTenHangHoa();
    }

    private void kiemTraTrungTen(String tenHangHoa, String boQuaMa) {
        if (trungTen(tenHangHoa, boQuaMa)) {
            throw new BusinessException("Hàng hóa " + tenHangHoa + " đã tồn tại.");
        }
    }

    private DonViTinh timDonViTinh(String maDonViTinh) {
        return donViTinhRepository.findById(maDonViTinh)
                .orElseThrow(() -> new BusinessException("Đơn vị tính không tồn tại."));
    }
}
