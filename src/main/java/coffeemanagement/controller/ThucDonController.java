package coffeemanagement.controller;

import coffeemanagement.constant.TrangThaiMon;
import coffeemanagement.dto.ThucDonForm;
import coffeemanagement.entity.ThucDon;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.ThucDonService;
import jakarta.validation.Valid;
import coffeemanagement.util.PhanTrang;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/admin/thuc-don")
@RequiredArgsConstructor
public class ThucDonController {

    private final ThucDonService thucDonService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "thuc-don";
    }

    @ModelAttribute("dsTrangThai")
    public List<String> dsTrangThai() {
        return TrangThaiMon.ALL;
    }

    @ModelAttribute("conMon")
    public String conMon() {
        return TrangThaiMon.CON_MON;
    }

    @ModelAttribute("hetMon")
    public String hetMon() {
        return TrangThaiMon.HET_MON;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String trangThai,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("trang", PhanTrang.cat(thucDonService.search(keyword, trangThai), page));
        model.addAttribute("keyword", keyword);
        model.addAttribute("trangThai", trangThai);
        return "thucdon/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        ThucDonForm form = new ThucDonForm();
        form.setTrangThai(TrangThaiMon.CON_MON);
        model.addAttribute("form", form);
        model.addAttribute("editMode", false);
        return "thucdon/form";
    }

    @GetMapping("/{maThucDon}/edit")
    public String editForm(@PathVariable String maThucDon, Model model) {
        model.addAttribute("form", ThucDonForm.from(thucDonService.findById(maThucDon)));
        model.addAttribute("editMode", true);
        return "thucdon/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") ThucDonForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("editMode", editMode);
        if (bindingResult.hasErrors()) {
            return "thucdon/form";
        }
        try {
            ThucDon thucDon = editMode ? thucDonService.update(form) : thucDonService.create(form, authentication.getName());
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật món " : "Đã thêm món ") + thucDon.getTenMon() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "thucdon/form";
        }
        return "redirect:/admin/thuc-don";
    }

    @PostMapping("/{maThucDon}/toggle")
    public String toggle(@PathVariable String maThucDon, RedirectAttributes redirectAttributes) {
        ThucDon thucDon = thucDonService.doiTrangThai(maThucDon);
        redirectAttributes.addFlashAttribute("success",
                "Món " + thucDon.getTenMon() + " chuyển sang " + thucDon.getTrangThai() + ".");
        return "redirect:/admin/thuc-don";
    }

    @PostMapping("/{maThucDon}/delete")
    public String delete(@PathVariable String maThucDon, RedirectAttributes redirectAttributes) {
        String tenMon = thucDonService.delete(maThucDon);
        redirectAttributes.addFlashAttribute("success", "Đã xóa món " + tenMon + ".");
        return "redirect:/admin/thuc-don";
    }
}
