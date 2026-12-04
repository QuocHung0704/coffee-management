package coffeemanagement.service.impl;

import coffeemanagement.dto.DonXuatForm;
import coffeemanagement.entity.DonXuat;
import coffeemanagement.entity.HangHoa;
import coffeemanagement.entity.NhanVien;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.DonXuatRepository;
import coffeemanagement.repository.HangHoaRepository;
import coffeemanagement.repository.NhanVienRepository;
import coffeemanagement.service.DonXuatService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DonXuatServiceImpl implements DonXuatService {

    private final DonXuatRepository donXuatRepository;
    private final HangHoaRepository hangHoaRepository;
    private final NhanVienRepository nhanVienRepository;

    @Override
    @Transactional(readOnly = true)
    public List<DonXuat> search(LocalDate tuNgay, LocalDate denNgay, String maHangHoa) {
        return donXuatRepository.search(tuNgay, denNgay, StringUtils.hasText(maHangHoa) ? maHangHoa : null);
    }

    @Override
    @Transactional(readOnly = true)
    public DonXuat findById(String maDonXuat) {
        return donXuatRepository.findById(maDonXuat)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy phiếu xuất " + maDonXuat));
    }

    @Override
    @Transactional
    public DonXuat create(DonXuatForm form, String tenDangNhap) {
        NhanVien nguoiXuat = nhanVienRepository.findByTaiKhoanTenDangNhap(tenDangNhap)
                .orElseThrow(() -> new BusinessException("Tài khoản chưa gắn với nhân viên nào, không thể lập phiếu xuất."));
        HangHoa hangHoa = timHangHoa(form.getMaHangHoa());
        truTon(hangHoa, form.getSoLuong());
        DonXuat donXuat = new DonXuat();
        donXuat.setMaDonXuat(CodeGenerator.generate("DX"));
        donXuat.setNhanVien(nguoiXuat);
        donXuat.setHangHoa(hangHoa);
        donXuat.setNgayXuat(form.getNgayXuat());
        donXuat.setSoLuong(form.getSoLuong());
        donXuat.setTongTienXuat(hangHoa.getDonGia().multiply(BigDecimal.valueOf(form.getSoLuong())));
        return donXuatRepository.save(donXuat);
    }

    @Override
    @Transactional
    public DonXuat update(DonXuatForm form) {
        DonXuat donXuat = findById(form.getMaDonXuat());
        HangHoa hangHoaCu = donXuat.getHangHoa();
        hangHoaCu.setSoLuongTon(hangHoaCu.getSoLuongTon() + donXuat.getSoLuong());
        HangHoa hangHoa = timHangHoa(form.getMaHangHoa());
        truTon(hangHoa, form.getSoLuong());
        BigDecimal donGiaXuat = hangHoa.getMaHangHoa().equals(hangHoaCu.getMaHangHoa())
                ? donXuat.getTongTienXuat().divide(BigDecimal.valueOf(donXuat.getSoLuong()), 2, RoundingMode.HALF_UP)
                : hangHoa.getDonGia();
        donXuat.setHangHoa(hangHoa);
        donXuat.setNgayXuat(form.getNgayXuat());
        donXuat.setSoLuong(form.getSoLuong());
        donXuat.setTongTienXuat(donGiaXuat.multiply(BigDecimal.valueOf(form.getSoLuong())));
        return donXuat;
    }

    @Override
    @Transactional
    public DonXuat delete(String maDonXuat) {
        DonXuat donXuat = findById(maDonXuat);
        HangHoa hangHoa = donXuat.getHangHoa();
        hangHoa.setSoLuongTon(hangHoa.getSoLuongTon() + donXuat.getSoLuong());
        donXuatRepository.delete(donXuat);
        return donXuat;
    }

    private void truTon(HangHoa hangHoa, int soLuong) {
        if (hangHoa.getSoLuongTon() < soLuong) {
            throw new BusinessException("Không đủ hàng để xuất: " + hangHoa.getTenHangHoa()
                    + " chỉ còn tồn " + hangHoa.getSoLuongTon() + " " + hangHoa.getDonViTinh().getTenDonVi() + ".");
        }
        hangHoa.setSoLuongTon(hangHoa.getSoLuongTon() - soLuong);
    }

    private HangHoa timHangHoa(String maHangHoa) {
        return hangHoaRepository.findById(maHangHoa)
                .orElseThrow(() -> new BusinessException("Hàng hóa không tồn tại."));
    }
}
