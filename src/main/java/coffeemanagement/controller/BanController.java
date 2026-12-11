package coffeemanagement.controller;

import coffeemanagement.constant.QuyenHan;
import coffeemanagement.constant.TrangThaiBan;
import coffeemanagement.dto.BanForm;
import coffeemanagement.entity.Ban;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.BanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class BanController {

    private final BanService banService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "ban-hang";
    }

    @ModelAttribute("dsTrangThai")
    public List<String> dsTrangThai() {
        return TrangThaiBan.CHON_TAY;
    }

    @GetMapping("/admin/ban")
    public String list() {
        return "redirect:/ban-hang";
    }

    @GetMapping("/admin/ban/new")
    public String createForm(Model model) {
        model.addAttribute("form", new BanForm());
        return hienThiForm(false, true, model);
    }

    @PostMapping("/admin/ban/save")
    public String create(@Valid @ModelAttribute("form") BanForm form, BindingResult bindingResult,
                         Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return hienThiForm(false, true, model);
        }
        try {
            Ban ban = banService.create(form);
            redirectAttributes.addFlashAttribute("success", "Đã thêm bàn " + ban.getMaBan() + ".");
            redirectAttributes.addAttribute("ban", ban.getMaBan());
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return hienThiForm(false, true, model);
        }
        return "redirect:/ban-hang";
    }

    @GetMapping("/ban-hang/{maBan}/sua")
    public String editForm(@PathVariable String maBan, Authentication authentication, Model model) {
        model.addAttribute("form", BanForm.from(banService.findById(maBan)));
        return hienThiForm(true, laQuanLy(authentication), model);
    }

    @PostMapping("/ban-hang/{maBan}/sua")
    public String update(@PathVariable String maBan, @Valid @ModelAttribute("form") BanForm form,
                         BindingResult bindingResult, Authentication authentication,
                         Model model, RedirectAttributes redirectAttributes) {
        boolean quanLy = laQuanLy(authentication);
        form.setMaBan(maBan);
        if (!quanLy) {
            form.setTenBan(banService.findById(maBan).getTenBan());
        }
        if (bindingResult.hasErrors()) {
            return hienThiForm(true, quanLy, model);
        }
        try {
            Ban ban = banService.update(maBan, form, quanLy);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật " + ban.getTenBan() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return hienThiForm(true, quanLy, model);
        }
        redirectAttributes.addAttribute("ban", maBan);
        return "redirect:/ban-hang";
    }

    @PostMapping("/admin/ban/{maBan}/delete")
    public String delete(@PathVariable String maBan, RedirectAttributes redirectAttributes) {
        banService.delete(maBan);
        redirectAttributes.addFlashAttribute("success", "Đã xóa bàn " + maBan + ".");
        return "redirect:/ban-hang";
    }

    private String hienThiForm(boolean editMode, boolean quanLy, Model model) {
        model.addAttribute("editMode", editMode);
        model.addAttribute("laQuanLy", quanLy);
        return "ban/form";
    }

    private boolean laQuanLy(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(quyen -> ("ROLE_" + QuyenHan.ROLE_QUAN_LY).equals(quyen.getAuthority()));
    }
}
