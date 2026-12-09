package coffeemanagement.controller;

import coffeemanagement.constant.QuyenHan;
import coffeemanagement.constant.TrangThaiTaiKhoan;
import coffeemanagement.dto.NhanVienForm;
import coffeemanagement.entity.ChucVu;
import coffeemanagement.entity.NhanVien;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.NhanVienService;
import coffeemanagement.util.PhanTrang;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/nhan-vien")
@RequiredArgsConstructor
public class NhanVienController {

    private static final int SO_DONG_MOI_TRANG = 5;

    private final NhanVienService nhanVienService;

    @ModelAttribute
    public void thongTinChung(Model model) {
        model.addAttribute("activeMenu", "nhan-vien");
        model.addAttribute("dsTrangThai", TrangThaiTaiKhoan.ALL);
        model.addAttribute("quyenQuanLy", QuyenHan.QUAN_LY);
        model.addAttribute("quyenNhanVien", QuyenHan.NHAN_VIEN);
        model.addAttribute("hoatDong", TrangThaiTaiKhoan.HOAT_DONG);
    }

    @ModelAttribute("dsChucVu")
    public List<ChucVu> dsChucVu() {
        return nhanVienService.danhSachChucVu();
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String maChucVu,
                       @RequestParam(required = false) String trangThai,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        if (trangThai == null) {
            trangThai = TrangThaiTaiKhoan.HOAT_DONG;
        }
        model.addAttribute("trang", PhanTrang.cat(nhanVienService.search(keyword, maChucVu, trangThai), page, SO_DONG_MOI_TRANG));
        model.addAttribute("keyword", keyword);
        model.addAttribute("maChucVu", maChucVu);
        model.addAttribute("trangThai", trangThai);
        return "nhanvien/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        NhanVienForm form = new NhanVienForm();
        form.setQuyenHan(QuyenHan.NHAN_VIEN);
        form.setTrangThai(TrangThaiTaiKhoan.HOAT_DONG);
        model.addAttribute("form", form);
        model.addAttribute("editMode", false);
        return "nhanvien/form";
    }

    @GetMapping("/{maNhanVien}/edit")
    public String editForm(@PathVariable String maNhanVien, Model model) {
        NhanVien nhanVien = nhanVienService.findById(maNhanVien);
        model.addAttribute("form", NhanVienForm.from(nhanVien));
        model.addAttribute("anhHienTai", nhanVien.getTaiKhoan().getAnh());
        model.addAttribute("editMode", true);
        return "nhanvien/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") NhanVienForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       @RequestParam(required = false) MultipartFile anh,
                       Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("editMode", editMode);
        if (editMode) {
            model.addAttribute("anhHienTai", nhanVienService.findById(form.getMaNhanVien()).getTaiKhoan().getAnh());
        }
        if (!editMode && !StringUtils.hasText(form.getMatKhau())) {
            bindingResult.rejectValue("matKhau", "required", "Vui lòng nhập mật khẩu");
        }
        if (bindingResult.hasErrors()) {
            return "nhanvien/form";
        }
        try {
            NhanVien nhanVien = editMode
                    ? nhanVienService.update(form, anh, authentication.getName())
                    : nhanVienService.create(form, anh);
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật nhân viên " : "Đã thêm nhân viên ") + nhanVien.getHoVaTen() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "nhanvien/form";
        }
        return "redirect:/admin/nhan-vien";
    }

    @PostMapping("/{maNhanVien}/toggle-lock")
    public String toggleLock(@PathVariable String maNhanVien, Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        NhanVien nhanVien = nhanVienService.doiTrangThai(maNhanVien, authentication.getName());
        boolean daKhoa = TrangThaiTaiKhoan.DA_KHOA.equals(nhanVien.getTaiKhoan().getTrangThai());
        redirectAttributes.addFlashAttribute("success",
                (daKhoa ? "Đã khóa tài khoản của " : "Đã mở khóa tài khoản của ") + nhanVien.getHoVaTen() + ".");
        return "redirect:/admin/nhan-vien";
    }

    @PostMapping("/{maNhanVien}/delete")
    public String delete(@PathVariable String maNhanVien, Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        String hoVaTen = nhanVienService.delete(maNhanVien, authentication.getName());
        redirectAttributes.addFlashAttribute("success", "Đã xóa nhân viên " + hoVaTen + ".");
        return "redirect:/admin/nhan-vien";
    }
}
