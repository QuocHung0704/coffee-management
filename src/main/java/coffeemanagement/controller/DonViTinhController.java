package coffeemanagement.controller;

import coffeemanagement.dto.DonViTinhForm;
import coffeemanagement.entity.DonViTinh;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.DonViTinhService;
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
@RequestMapping("/admin/hang-hoa/don-vi-tinh")
@RequiredArgsConstructor
public class DonViTinhController {

    private final DonViTinhService donViTinhService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "hang-hoa";
    }

    @ModelAttribute("quayVe")
    public String quayVe(HttpServletRequest request) {
        return TrangTruoc.ghiNho(request, "/admin/hang-hoa/don-vi-tinh");
    }

    @GetMapping
    public String list(@RequestParam(required = false) String sua,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        boolean editMode = sua != null;
        model.addAttribute("form", editMode ? DonViTinhForm.from(donViTinhService.findById(sua)) : new DonViTinhForm());
        return hienThi(editMode ? sua : null, page, model);
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") DonViTinhForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Model model, RedirectAttributes redirectAttributes) {
        if (donViTinhService.trungTen(form.getTenDonVi(), editMode ? form.getMaDonViTinh() : null)) {
            bindingResult.rejectValue("tenDonVi", "duplicate", "Đơn vị " + form.getTenDonVi().trim() + " đã tồn tại");
        }
        if (bindingResult.hasErrors()) {
            return hienThi(editMode ? form.getMaDonViTinh() : null, 0, model);
        }
        try {
            DonViTinh donViTinh = editMode ? donViTinhService.update(form) : donViTinhService.create(form);
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật đơn vị " : "Đã thêm đơn vị ") + donViTinh.getTenDonVi() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return hienThi(editMode ? form.getMaDonViTinh() : null, 0, model);
        }
        return "redirect:/admin/hang-hoa/don-vi-tinh";
    }

    @PostMapping("/{maDonViTinh}/delete")
    public String delete(@PathVariable String maDonViTinh, RedirectAttributes redirectAttributes) {
        String tenDonVi = donViTinhService.delete(maDonViTinh);
        redirectAttributes.addFlashAttribute("success", "Đã xóa đơn vị " + tenDonVi + ".");
        return "redirect:/admin/hang-hoa/don-vi-tinh";
    }

    private String hienThi(String maDangSua, int page, Model model) {
        List<DonViTinh> danhSach = donViTinhService.findAll();
        model.addAttribute("trang", PhanTrang.cat(danhSach, page));
        model.addAttribute("tenDaCo", danhSach.stream()
                .filter(donVi -> !donVi.getMaDonViTinh().equals(maDangSua))
                .map(DonViTinh::getTenDonVi)
                .toList());
        model.addAttribute("soHangHoa", donViTinhService.demHangHoaTheoDonVi());
        model.addAttribute("editMode", maDangSua != null);
        return "donvitinh/list";
    }
}
