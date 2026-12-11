package coffeemanagement.controller;

import coffeemanagement.dto.CaiDatInForm;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.CaiDatInService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/cai-dat-in")
@RequiredArgsConstructor
public class CaiDatInController {

    private final CaiDatInService caiDatInService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "cai-dat-in";
    }

    @GetMapping
    public String form(Model model) {
        model.addAttribute("form", CaiDatInForm.from(caiDatInService.layCaiDat()));
        return "caidatin/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") CaiDatInForm form, BindingResult bindingResult,
                       Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "caidatin/form";
        }
        try {
            caiDatInService.luu(form);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "caidatin/form";
        }
        redirectAttributes.addFlashAttribute("success", "Đã lưu cài đặt in ấn.");
        return "redirect:/admin/cai-dat-in";
    }
}
