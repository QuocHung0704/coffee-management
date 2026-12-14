package coffeemanagement.controller;

import coffeemanagement.dto.ChucVuForm;
import coffeemanagement.entity.ChucVu;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.ChucVuService;
import coffeemanagement.util.PhanTrang;
import coffeemanagement.util.TrangTruoc;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/nhan-vien/chuc-vu")
@RequiredArgsConstructor
public class ChucVuController {

    private final ChucVuService chucVuService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "nhan-vien";
    }

    @ModelAttribute("quayVe")
    public String quayVe(HttpServletRequest request) {
        return TrangTruoc.ghiNho(request, "/admin/nhan-vien/chuc-vu");
    }

    @GetMapping
    public String list(@RequestParam(required = false) String sua,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        boolean editMode = sua != null;
        model.addAttribute("form", editMode ? ChucVuForm.from(chucVuService.findById(sua)) : new ChucVuForm());
        return hienThi(editMode, page, model);
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") ChucVuForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return hienThi(editMode, 0, model);
        }
        try {
            ChucVu chucVu = editMode ? chucVuService.update(form) : chucVuService.create(form);
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật chức vụ " : "Đã thêm chức vụ ") + chucVu.getTenChucVu() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return hienThi(editMode, 0, model);
        }
        return "redirect:/admin/nhan-vien/chuc-vu";
    }

    @PostMapping("/{maChucVu}/delete")
    public String delete(@PathVariable String maChucVu, RedirectAttributes redirectAttributes) {
        String tenChucVu = chucVuService.delete(maChucVu);
        redirectAttributes.addFlashAttribute("success", "Đã xóa chức vụ " + tenChucVu + ".");
        return "redirect:/admin/nhan-vien/chuc-vu";
    }

    private String hienThi(boolean editMode, int page, Model model) {
        List<ChucVu> danhSach = chucVuService.findAll();
        model.addAttribute("trang", PhanTrang.cat(danhSach, page));
        model.addAttribute("soNhanVien", chucVuService.demNhanVienTheoChucVu(danhSach));
        model.addAttribute("editMode", editMode);
        return "chucvu/list";
    }
}
