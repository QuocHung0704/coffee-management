package coffeemanagement.controller;

import coffeemanagement.dto.DonViTinhForm;
import coffeemanagement.entity.DonViTinh;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.DonViTinhService;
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

@Controller
@RequestMapping("/admin/hang-hoa/don-vi-tinh")
@RequiredArgsConstructor
public class DonViTinhController {

    private final DonViTinhService donViTinhService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "hang-hoa";
    }

    @GetMapping
    public String list(@RequestParam(required = false) String sua, Model model) {
        boolean editMode = sua != null;
        model.addAttribute("form", editMode ? DonViTinhForm.from(donViTinhService.findById(sua)) : new DonViTinhForm());
        return hienThi(editMode, model);
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") DonViTinhForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return hienThi(editMode, model);
        }
        try {
            DonViTinh donViTinh = editMode ? donViTinhService.update(form) : donViTinhService.create(form);
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật đơn vị " : "Đã thêm đơn vị ") + donViTinh.getTenDonVi() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return hienThi(editMode, model);
        }
        return "redirect:/admin/hang-hoa/don-vi-tinh";
    }

    @PostMapping("/{maDonViTinh}/delete")
    public String delete(@PathVariable String maDonViTinh, RedirectAttributes redirectAttributes) {
        String tenDonVi = donViTinhService.delete(maDonViTinh);
        redirectAttributes.addFlashAttribute("success", "Đã xóa đơn vị " + tenDonVi + ".");
        return "redirect:/admin/hang-hoa/don-vi-tinh";
    }

    private String hienThi(boolean editMode, Model model) {
        model.addAttribute("danhSach", donViTinhService.findAll());
        model.addAttribute("soHangHoa", donViTinhService.demHangHoaTheoDonVi());
        model.addAttribute("editMode", editMode);
        return "donvitinh/list";
    }
}
