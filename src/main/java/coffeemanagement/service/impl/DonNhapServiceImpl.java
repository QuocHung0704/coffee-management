package coffeemanagement.service.impl;

import coffeemanagement.dto.DonNhapForm;
import coffeemanagement.entity.DonNhap;
import coffeemanagement.entity.HangHoa;
import coffeemanagement.entity.NhanVien;
import coffeemanagement.entity.ThietBi;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.DonNhapRepository;
import coffeemanagement.repository.HangHoaRepository;
import coffeemanagement.repository.NhanVienRepository;
import coffeemanagement.repository.ThietBiRepository;
import coffeemanagement.service.DonNhapService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DonNhapServiceImpl implements DonNhapService {

    private final DonNhapRepository donNhapRepository;
    private final HangHoaRepository hangHoaRepository;
    private final ThietBiRepository thietBiRepository;
    private final NhanVienRepository nhanVienRepository;

    @Override
    @Transactional(readOnly = true)
    public List<DonNhap> search(LocalDate tuNgay, LocalDate denNgay, String maHangHoa) {
        return donNhapRepository.search(tuNgay, denNgay, StringUtils.hasText(maHangHoa) ? maHangHoa : null);
    }

    @Override
    @Transactional(readOnly = true)
    public DonNhap findById(String maDonNhap) {
        return donNhapRepository.findById(maDonNhap)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy phiếu nhập " + maDonNhap));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ThietBi> findAllThietBi() {
        return thietBiRepository.findAllByOrderByTenThietBiAsc();
    }

    @Override
    @Transactional
    public DonNhap create(DonNhapForm form, String tenDangNhap) {
        NhanVien nguoiNhap = nhanVienRepository.findByTaiKhoanTenDangNhap(tenDangNhap)
                .orElseThrow(() -> new BusinessException("Tài khoản chưa gắn với nhân viên nào, không thể lập phiếu nhập."));
        HangHoa hangHoa = timHangHoa(form.getMaHangHoa());
        DonNhap donNhap = new DonNhap();
        donNhap.setMaDonNhap(CodeGenerator.generate("DN"));
        donNhap.setNhanVien(nguoiNhap);
        ganDuLieu(donNhap, form, hangHoa);
        hangHoa.setSoLuongTon(hangHoa.getSoLuongTon() + form.getSoLuong());
        return donNhapRepository.save(donNhap);
    }

    @Override
    @Transactional
    public DonNhap update(DonNhapForm form) {
        DonNhap donNhap = findById(form.getMaDonNhap());
        HangHoa hangHoaCu = donNhap.getHangHoa();
        int soLuongCu = donNhap.getSoLuong();
        hangHoaCu.setSoLuongTon(hangHoaCu.getSoLuongTon() - soLuongCu);
        HangHoa hangHoa = timHangHoa(form.getMaHangHoa());
        hangHoa.setSoLuongTon(hangHoa.getSoLuongTon() + form.getSoLuong());
        kiemTraTonKhongAm(hangHoaCu, "sửa", donNhap.getMaDonNhap(), soLuongCu);
        ganDuLieu(donNhap, form, hangHoa);
        return donNhap;
    }

    @Override
    @Transactional
    public DonNhap delete(String maDonNhap) {
        DonNhap donNhap = findById(maDonNhap);
        HangHoa hangHoa = donNhap.getHangHoa();
        hangHoa.setSoLuongTon(hangHoa.getSoLuongTon() - donNhap.getSoLuong());
        kiemTraTonKhongAm(hangHoa, "xóa", maDonNhap, donNhap.getSoLuong());
        donNhapRepository.delete(donNhap);
        return donNhap;
    }

    private void kiemTraTonKhongAm(HangHoa hangHoa, String thaoTac, String maDonNhap, int soLuongDaNhap) {
        if (hangHoa.getSoLuongTon() < 0) {
            throw new BusinessException("Không thể " + thaoTac + " phiếu nhập " + maDonNhap
                    + " vì " + hangHoa.getTenHangHoa() + " đã được xuất bớt: tồn kho sẽ âm "
                    + hangHoa.getSoLuongTon() + " (phiếu này đã nhập " + soLuongDaNhap + ").");
        }
    }

    private void ganDuLieu(DonNhap donNhap, DonNhapForm form, HangHoa hangHoa) {
        ThietBi noiBaoQuan = thietBiRepository.findById(form.getMaThietBi())
                .orElseThrow(() -> new BusinessException("Nơi bảo quản không tồn tại."));
        donNhap.setHangHoa(hangHoa);
        donNhap.setThietBi(noiBaoQuan);
        donNhap.setNgayNhap(form.getNgayNhap());
        donNhap.setSoLuong(form.getSoLuong());
        donNhap.setTongTien(form.getGiaNhap().multiply(BigDecimal.valueOf(form.getSoLuong())));
    }

    private HangHoa timHangHoa(String maHangHoa) {
        return hangHoaRepository.findById(maHangHoa)
                .orElseThrow(() -> new BusinessException("Hàng hóa không tồn tại."));
    }
}
