package coffeemanagement.service.impl;

import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.constant.TrangThaiMon;
import coffeemanagement.dto.ThucDonForm;
import coffeemanagement.entity.NhanVien;
import coffeemanagement.entity.ThucDon;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.ChiTietHoaDonRepository;
import coffeemanagement.repository.ChiTietThucDonRepository;
import coffeemanagement.repository.NhanVienRepository;
import coffeemanagement.repository.ThucDonRepository;
import coffeemanagement.service.ThucDonService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ThucDonServiceImpl implements ThucDonService {

    private final ThucDonRepository thucDonRepository;
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;
    private final ChiTietThucDonRepository chiTietThucDonRepository;
    private final NhanVienRepository nhanVienRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ThucDon> search(String keyword, String trangThai) {
        String tuKhoa = StringUtils.hasText(keyword) ? keyword.trim() : null;
        String loc = StringUtils.hasText(trangThai) ? trangThai : null;
        return thucDonRepository.search(tuKhoa, loc, TrangThaiMon.CON_MON, TrangThaiMon.DA_XOA);
    }

    @Override
    @Transactional(readOnly = true)
    public ThucDon findById(String maThucDon) {
        return thucDonRepository.findById(maThucDon)
                .filter(thucDon -> !TrangThaiMon.DA_XOA.equals(thucDon.getTrangThai()))
                .orElseThrow(() -> new NotFoundException("Không tìm thấy món " + maThucDon));
    }

    @Override
    @Transactional
    public ThucDon create(ThucDonForm form, String tenDangNhap) {
        String tenMon = form.getTenMon().trim();
        kiemTraTrangThai(form.getTrangThai());
        if (thucDonRepository.existsTenMonChuaXoa(tenMon, null, TrangThaiMon.DA_XOA)) {
            throw new BusinessException("Món " + tenMon + " đã có trong thực đơn.");
        }
        NhanVien nguoiTao = nhanVienRepository.findByTaiKhoanTenDangNhap(tenDangNhap)
                .orElseThrow(() -> new BusinessException("Tài khoản chưa gắn với nhân viên nào, không thể thêm món."));
        ThucDon thucDon = new ThucDon();
        thucDon.setMaThucDon(CodeGenerator.generate("TD"));
        thucDon.setNhanVien(nguoiTao);
        thucDon.setTenMon(tenMon);
        thucDon.setGiaTien(form.getGiaTien());
        thucDon.setTrangThai(form.getTrangThai());
        return thucDonRepository.save(thucDon);
    }

    @Override
    @Transactional
    public ThucDon update(ThucDonForm form) {
        ThucDon thucDon = findById(form.getMaThucDon());
        String tenMon = form.getTenMon().trim();
        kiemTraTrangThai(form.getTrangThai());
        if (thucDonRepository.existsTenMonChuaXoa(tenMon, thucDon.getMaThucDon(), TrangThaiMon.DA_XOA)) {
            throw new BusinessException("Món " + tenMon + " đã có trong thực đơn.");
        }
        thucDon.setTenMon(tenMon);
        thucDon.setGiaTien(form.getGiaTien());
        thucDon.setTrangThai(form.getTrangThai());
        return thucDon;
    }

    @Override
    @Transactional
    public String delete(String maThucDon) {
        ThucDon thucDon = findById(maThucDon);
        if (chiTietHoaDonRepository.existsByThucDonMaThucDonAndHoaDonTrangThai(maThucDon, TrangThaiHoaDon.CHUA_THANH_TOAN)) {
            throw new BusinessException("Không thể xóa món " + thucDon.getTenMon()
                    + " vì đang có trong hóa đơn " + TrangThaiHoaDon.CHUA_THANH_TOAN.toLowerCase()
                    + ". Hãy thanh toán hoặc bỏ món khỏi hóa đơn trước.");
        }
        chiTietThucDonRepository.deleteByThucDonMaThucDon(maThucDon);
        if (chiTietHoaDonRepository.existsByThucDonMaThucDon(maThucDon)) {
            thucDon.setTrangThai(TrangThaiMon.DA_XOA);
        } else {
            thucDonRepository.delete(thucDon);
        }
        return thucDon.getTenMon();
    }

    @Override
    @Transactional
    public ThucDon doiTrangThai(String maThucDon) {
        ThucDon thucDon = findById(maThucDon);
        boolean dangBan = thucDon.getTrangThai() == null || TrangThaiMon.CON_MON.equals(thucDon.getTrangThai());
        thucDon.setTrangThai(dangBan ? TrangThaiMon.HET_MON : TrangThaiMon.CON_MON);
        return thucDon;
    }

    private void kiemTraTrangThai(String trangThai) {
        if (!TrangThaiMon.ALL.contains(trangThai)) {
            throw new BusinessException("Trạng thái món không hợp lệ.");
        }
    }
}
