package coffeemanagement.service.impl;

import coffeemanagement.constant.TrangThaiBan;
import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.dto.BanForm;
import coffeemanagement.entity.Ban;
import coffeemanagement.entity.ChiTietDatBan;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.BanRepository;
import coffeemanagement.repository.ChiTietDatBanRepository;
import coffeemanagement.repository.ChiTietHoaDonRepository;
import coffeemanagement.service.BanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BanServiceImpl implements BanService {

    private final BanRepository banRepository;
    private final ChiTietDatBanRepository chiTietDatBanRepository;
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Ban> search(String keyword, String trangThai) {
        String tuKhoa = StringUtils.hasText(keyword) ? keyword.trim() : null;
        String loc = StringUtils.hasText(trangThai) ? trangThai : null;
        return banRepository.search(tuKhoa, loc);
    }

    @Override
    @Transactional(readOnly = true)
    public Ban findById(String maBan) {
        return banRepository.findById(maBan)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy bàn " + maBan));
    }

    @Override
    @Transactional
    public Ban create(BanForm form) {
        String maBan = form.getMaBan().trim().toUpperCase();
        if (banRepository.existsById(maBan)) {
            throw new BusinessException("Mã bàn " + maBan + " đã tồn tại.");
        }
        Ban ban = new Ban(maBan, form.getTenBan().trim(), TrangThaiBan.TRONG);
        return banRepository.save(ban);
    }

    @Override
    @Transactional
    public Ban update(String maBan, BanForm form, boolean laQuanLy) {
        Ban ban = findById(maBan);
        kiemTraTrangThai(form.getTrangThai());
        if (dangPhucVu(maBan) && !form.getTrangThai().equals(ban.getTrangThai())) {
            throw new BusinessException(ban.getTenBan() + " đang phục vụ khách (hóa đơn chưa thanh toán), không thể đổi trạng thái."
                    + " Hãy thanh toán hoặc hủy bàn trước.");
        }
        if (laQuanLy) {
            ban.setTenBan(form.getTenBan().trim());
        }
        ban.setTrangThai(form.getTrangThai());
        return ban;
    }

    @Override
    @Transactional
    public void delete(String maBan) {
        Ban ban = findById(maBan);
        List<ChiTietDatBan> dangMo = chiTietDatBanRepository
                .findByBanMaBanAndHoaDonTrangThai(maBan, TrangThaiHoaDon.CHUA_THANH_TOAN);
        for (ChiTietDatBan dong : dangMo) {
            if (chiTietHoaDonRepository.existsByHoaDonMaHoaDon(dong.getHoaDon().getMaHoaDon())) {
                throw new BusinessException("Không thể xóa " + ban.getTenBan()
                        + " vì bàn đã gọi món. Hãy thanh toán hoặc bỏ hết món trước.");
            }
            if (dong.getTenKhachHang() == null) {
                throw new BusinessException("Không thể xóa " + ban.getTenBan()
                        + " vì bàn đang có khách. Hãy hủy bàn trước.");
            }
            LocalDate ngayDat = dong.getNgayGioDatBan().toLocalDate();
            if (!ngayDat.isBefore(LocalDate.now())) {
                throw new BusinessException("Không thể xóa " + ban.getTenBan() + " vì có khách đặt ngày "
                        + ngayDat.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ". Hãy hủy lượt đặt trước.");
            }
        }
        dangMo.forEach(dong -> dong.getHoaDon().setTrangThai(TrangThaiHoaDon.DA_HUY));
        chiTietDatBanRepository.deleteByBanMaBan(maBan);
        banRepository.delete(ban);
    }

    private boolean dangPhucVu(String maBan) {
        LocalDate homNay = LocalDate.now();
        return chiTietDatBanRepository.findByBanMaBanAndHoaDonTrangThai(maBan, TrangThaiHoaDon.CHUA_THANH_TOAN).stream()
                .filter(dong -> dong.getNgayGioDatBan().toLocalDate().equals(homNay))
                .anyMatch(dong -> dong.getTenKhachHang() == null
                        || chiTietHoaDonRepository.existsByHoaDonMaHoaDon(dong.getHoaDon().getMaHoaDon()));
    }

    private void kiemTraTrangThai(String trangThai) {
        if (trangThai == null || !TrangThaiBan.CHON_TAY.contains(trangThai)) {
            throw new BusinessException("Vui lòng chọn trạng thái Trống hoặc Có khách.");
        }
    }
}
