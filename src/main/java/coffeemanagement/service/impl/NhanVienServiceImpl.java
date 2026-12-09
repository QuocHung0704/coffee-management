package coffeemanagement.service.impl;

import coffeemanagement.constant.QuyenHan;
import coffeemanagement.constant.TrangThaiTaiKhoan;
import coffeemanagement.dto.NhanVienForm;
import coffeemanagement.entity.ChucVu;
import coffeemanagement.entity.NhanVien;
import coffeemanagement.entity.TaiKhoan;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.ChiTietDatBanRepository;
import coffeemanagement.repository.ChiTieuRepository;
import coffeemanagement.repository.ChucVuRepository;
import coffeemanagement.repository.DonNhapRepository;
import coffeemanagement.repository.DonXuatRepository;
import coffeemanagement.repository.NhanVienRepository;
import coffeemanagement.repository.TaiKhoanRepository;
import coffeemanagement.repository.ThucDonRepository;
import coffeemanagement.service.AnhDaiDienService;
import coffeemanagement.service.NhanVienService;
import coffeemanagement.util.CodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NhanVienServiceImpl implements NhanVienService {

    private final NhanVienRepository nhanVienRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final ChucVuRepository chucVuRepository;
    private final ThucDonRepository thucDonRepository;
    private final ChiTietDatBanRepository chiTietDatBanRepository;
    private final DonNhapRepository donNhapRepository;
    private final DonXuatRepository donXuatRepository;
    private final ChiTieuRepository chiTieuRepository;
    private final AnhDaiDienService anhDaiDienService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<NhanVien> search(String keyword, String maChucVu, String trangThai) {
        return nhanVienRepository.search(
                StringUtils.hasText(keyword) ? keyword.trim() : null,
                StringUtils.hasText(maChucVu) ? maChucVu : null,
                StringUtils.hasText(trangThai) ? trangThai : null);
    }

    @Override
    @Transactional(readOnly = true)
    public NhanVien findById(String maNhanVien) {
        return nhanVienRepository.findById(maNhanVien)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy nhân viên " + maNhanVien));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChucVu> danhSachChucVu() {
        return chucVuRepository.findAllByOrderByTenChucVuAsc();
    }

    @Override
    @Transactional
    public NhanVien create(NhanVienForm form, MultipartFile anh) {
        String tenDangNhap = form.getTenDangNhap().trim();
        if (taiKhoanRepository.existsByTenDangNhap(tenDangNhap)) {
            throw new BusinessException("Tên đăng nhập " + tenDangNhap + " đã tồn tại.");
        }
        if (!StringUtils.hasText(form.getMatKhau())) {
            throw new BusinessException("Vui lòng nhập mật khẩu.");
        }
        ChucVu chucVu = timChucVu(form.getMaChucVu());
        kiemTraQuyenVaTrangThai(form);

        TaiKhoan taiKhoan = new TaiKhoan();
        taiKhoan.setMaTaiKhoan(CodeGenerator.generate("TK"));
        taiKhoan.setTenDangNhap(tenDangNhap);
        taiKhoan.setMatKhau(passwordEncoder.encode(form.getMatKhau()));
        ganThongTinTaiKhoan(taiKhoan, form);
        if (coAnh(anh)) {
            taiKhoan.setAnh(anhDaiDienService.luu(anh, taiKhoan.getMaTaiKhoan()));
        }
        taiKhoanRepository.save(taiKhoan);

        NhanVien nhanVien = new NhanVien();
        nhanVien.setMaNhanVien(CodeGenerator.generate("NV"));
        nhanVien.setTaiKhoan(taiKhoan);
        ganThongTinNhanVien(nhanVien, form, chucVu);
        return nhanVienRepository.save(nhanVien);
    }

    @Override
    @Transactional
    public NhanVien update(NhanVienForm form, MultipartFile anh, String nguoiThucHien) {
        NhanVien nhanVien = findById(form.getMaNhanVien());
        TaiKhoan taiKhoan = nhanVien.getTaiKhoan();
        String tenDangNhap = form.getTenDangNhap().trim();
        boolean laChinhMinh = taiKhoan.getTenDangNhap().equals(nguoiThucHien);

        if (taiKhoanRepository.existsByTenDangNhapAndMaTaiKhoanNot(tenDangNhap, taiKhoan.getMaTaiKhoan())) {
            throw new BusinessException("Tên đăng nhập " + tenDangNhap + " đã tồn tại.");
        }
        ChucVu chucVu = timChucVu(form.getMaChucVu());
        kiemTraQuyenVaTrangThai(form);
        if (laChinhMinh) {
            if (!tenDangNhap.equals(taiKhoan.getTenDangNhap())) {
                throw new BusinessException("Không thể đổi tên đăng nhập của chính bạn.");
            }
            if (!QuyenHan.QUAN_LY.equals(form.getQuyenHan())) {
                throw new BusinessException("Không thể tự hạ quyền Quản lý của chính bạn.");
            }
            if (!TrangThaiTaiKhoan.HOAT_DONG.equals(form.getTrangThai())) {
                throw new BusinessException("Không thể tự khóa tài khoản của chính bạn.");
            }
        }

        taiKhoan.setTenDangNhap(tenDangNhap);
        if (StringUtils.hasText(form.getMatKhau())) {
            taiKhoan.setMatKhau(passwordEncoder.encode(form.getMatKhau()));
        }
        ganThongTinTaiKhoan(taiKhoan, form);
        if (coAnh(anh)) {
            String anhCu = taiKhoan.getAnh();
            taiKhoan.setAnh(anhDaiDienService.luu(anh, taiKhoan.getMaTaiKhoan()));
            anhDaiDienService.xoa(anhCu);
        }
        ganThongTinNhanVien(nhanVien, form, chucVu);
        return nhanVien;
    }

    @Override
    @Transactional
    public String delete(String maNhanVien, String nguoiThucHien) {
        NhanVien nhanVien = findById(maNhanVien);
        TaiKhoan taiKhoan = nhanVien.getTaiKhoan();
        if (taiKhoan.getTenDangNhap().equals(nguoiThucHien)) {
            throw new BusinessException("Không thể xóa tài khoản đang đăng nhập.");
        }
        boolean coDuLieuLienQuan = thucDonRepository.existsByNhanVienMaNhanVien(maNhanVien)
                || chiTietDatBanRepository.existsByNhanVienMaNhanVien(maNhanVien)
                || donNhapRepository.existsByNhanVienMaNhanVien(maNhanVien)
                || donXuatRepository.existsByNhanVienMaNhanVien(maNhanVien)
                || chiTieuRepository.existsByTaiKhoanMaTaiKhoan(taiKhoan.getMaTaiKhoan());
        if (coDuLieuLienQuan) {
            throw new BusinessException("Không thể xóa " + nhanVien.getHoVaTen()
                    + " vì đã có dữ liệu bán hàng, kho hoặc chi tiêu. Hãy khóa tài khoản thay vì xóa.");
        }
        String anh = taiKhoan.getAnh();
        nhanVienRepository.delete(nhanVien);
        taiKhoanRepository.delete(taiKhoan);
        anhDaiDienService.xoa(anh);
        return nhanVien.getHoVaTen();
    }

    @Override
    @Transactional
    public NhanVien doiTrangThai(String maNhanVien, String nguoiThucHien) {
        NhanVien nhanVien = findById(maNhanVien);
        TaiKhoan taiKhoan = nhanVien.getTaiKhoan();
        if (taiKhoan.getTenDangNhap().equals(nguoiThucHien)) {
            throw new BusinessException("Không thể tự khóa tài khoản của chính bạn.");
        }
        boolean dangHoatDong = TrangThaiTaiKhoan.HOAT_DONG.equals(taiKhoan.getTrangThai());
        taiKhoan.setTrangThai(dangHoatDong ? TrangThaiTaiKhoan.DA_KHOA : TrangThaiTaiKhoan.HOAT_DONG);
        return nhanVien;
    }

    private ChucVu timChucVu(String maChucVu) {
        return chucVuRepository.findById(maChucVu)
                .orElseThrow(() -> new BusinessException("Chức vụ không hợp lệ."));
    }

    private void kiemTraQuyenVaTrangThai(NhanVienForm form) {
        if (!QuyenHan.ALL.contains(form.getQuyenHan())) {
            throw new BusinessException("Quyền không hợp lệ.");
        }
        if (!TrangThaiTaiKhoan.ALL.contains(form.getTrangThai())) {
            throw new BusinessException("Trạng thái tài khoản không hợp lệ.");
        }
    }

    private void ganThongTinTaiKhoan(TaiKhoan taiKhoan, NhanVienForm form) {
        taiKhoan.setSoDienThoai(form.getSoDienThoai());
        taiKhoan.setQuyenHan(form.getQuyenHan());
        taiKhoan.setTrangThai(form.getTrangThai());
    }

    private void ganThongTinNhanVien(NhanVien nhanVien, NhanVienForm form, ChucVu chucVu) {
        nhanVien.setHoVaTen(form.getHoVaTen().trim());
        nhanVien.setDiaChi(StringUtils.hasText(form.getDiaChi()) ? form.getDiaChi().trim() : null);
        nhanVien.setSoDienThoai(form.getSoDienThoai());
        nhanVien.setChucVu(chucVu);
    }

    private boolean coAnh(MultipartFile anh) {
        return anh != null && !anh.isEmpty();
    }
}
