package coffeemanagement.controller;

import coffeemanagement.dto.ThietBiForm;
import coffeemanagement.entity.ThietBi;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.ThietBiService;
import jakarta.validation.Valid;
import coffeemanagement.util.PhanTrang;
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

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/admin/thiet-bi")
@RequiredArgsConstructor
public class ThietBiController {

    private final ThietBiService thietBiService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "thiet-bi";
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        List<ThietBi> danhSach = thietBiService.search(keyword);
        model.addAttribute("trang", PhanTrang.cat(danhSach, page));
        model.addAttribute("soPhieuNhap", thietBiService.demPhieuNhapTheoThietBi(danhSach));
        model.addAttribute("tongGiaTri", danhSach.stream()
                .filter(tb -> tb.getDonGiaMua() != null)
                .map(tb -> tb.getDonGiaMua().multiply(BigDecimal.valueOf(tb.getSoLuong())))
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("keyword", keyword);
        return "thietbi/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        ThietBiForm form = new ThietBiForm();
        form.setSoLuong(1);
        model.addAttribute("form", form);
        model.addAttribute("editMode", false);
        return "thietbi/form";
    }

    @GetMapping("/{maThietBi}/edit")
    public String editForm(@PathVariable String maThietBi, Model model) {
        model.addAttribute("form", ThietBiForm.from(thietBiService.findById(maThietBi)));
        model.addAttribute("editMode", true);
        return "thietbi/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") ThietBiForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("editMode", editMode);
        if (bindingResult.hasErrors()) {
            return "thietbi/form";
        }
        try {
            ThietBi thietBi = editMode ? thietBiService.update(form) : thietBiService.create(form);
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật thiết bị " : "Đã thêm thiết bị ") + thietBi.getTenThietBi() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "thietbi/form";
        }
        return "redirect:/admin/thiet-bi";
    }

    @PostMapping("/{maThietBi}/delete")
    public String delete(@PathVariable String maThietBi, RedirectAttributes redirectAttributes) {
        String tenThietBi = thietBiService.delete(maThietBi);
        redirectAttributes.addFlashAttribute("success", "Đã xóa thiết bị " + tenThietBi + ".");
        return "redirect:/admin/thiet-bi";
    }
}
