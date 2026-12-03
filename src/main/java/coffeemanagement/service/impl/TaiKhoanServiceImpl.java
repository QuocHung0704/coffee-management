package coffeemanagement.service.impl;

import coffeemanagement.constant.QuyenHan;
import coffeemanagement.constant.TrangThaiTaiKhoan;
import coffeemanagement.dto.DangKyForm;
import coffeemanagement.entity.NhanVien;
import coffeemanagement.entity.TaiKhoan;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.NhanVienRepository;
import coffeemanagement.repository.TaiKhoanRepository;
import coffeemanagement.service.TaiKhoanService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaiKhoanServiceImpl implements TaiKhoanService {

    private final TaiKhoanRepository taiKhoanRepository;
    private final NhanVienRepository nhanVienRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void dangKy(DangKyForm form) {
        String tenDangNhap = form.getTenDangNhap().trim();
        if (taiKhoanRepository.existsByTenDangNhap(tenDangNhap)) {
            throw new BusinessException("Tên đăng nhập đã tồn tại, vui lòng chọn tên khác.");
        }

        TaiKhoan taiKhoan = new TaiKhoan();
        taiKhoan.setMaTaiKhoan(CodeGenerator.generate("TK"));
        taiKhoan.setTenDangNhap(tenDangNhap);
        taiKhoan.setSoDienThoai(form.getSoDienThoai());
        taiKhoan.setQuyenHan(QuyenHan.NHAN_VIEN);
        taiKhoan.setMatKhau(passwordEncoder.encode(form.getMatKhau()));
        taiKhoan.setTrangThai(TrangThaiTaiKhoan.CHO_DUYET);
        taiKhoanRepository.save(taiKhoan);

        NhanVien nhanVien = new NhanVien();
        nhanVien.setMaNhanVien(CodeGenerator.generate("NV"));
        nhanVien.setTaiKhoan(taiKhoan);
        nhanVien.setHoVaTen(form.getHoVaTen().trim());
        nhanVien.setSoDienThoai(form.getSoDienThoai());
        nhanVienRepository.save(nhanVien);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NhanVien> danhSachChoDuyet() {
        return nhanVienRepository.findByTaiKhoanTrangThaiOrderByMaNhanVienAsc(TrangThaiTaiKhoan.CHO_DUYET);
    }

    @Override
    @Transactional(readOnly = true)
    public long demChoDuyet() {
        return taiKhoanRepository.countByTrangThai(TrangThaiTaiKhoan.CHO_DUYET);
    }

    @Override
    @Transactional
    public String duyet(String maTaiKhoan) {
        TaiKhoan taiKhoan = timTaiKhoanChoDuyet(maTaiKhoan);
        taiKhoan.setTrangThai(TrangThaiTaiKhoan.HOAT_DONG);
        return taiKhoan.getTenDangNhap();
    }

    @Override
    @Transactional
    public String tuChoi(String maTaiKhoan) {
        TaiKhoan taiKhoan = timTaiKhoanChoDuyet(maTaiKhoan);
        nhanVienRepository.findByTaiKhoanMaTaiKhoan(maTaiKhoan).ifPresent(nhanVienRepository::delete);
        taiKhoanRepository.delete(taiKhoan);
        return taiKhoan.getTenDangNhap();
    }

    private TaiKhoan timTaiKhoanChoDuyet(String maTaiKhoan) {
        TaiKhoan taiKhoan = taiKhoanRepository.findById(maTaiKhoan)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy tài khoản " + maTaiKhoan));
        if (!TrangThaiTaiKhoan.CHO_DUYET.equals(taiKhoan.getTrangThai())) {
            throw new BusinessException("Tài khoản " + taiKhoan.getTenDangNhap() + " không ở trạng thái chờ duyệt.");
        }
        return taiKhoan;
    }
}
