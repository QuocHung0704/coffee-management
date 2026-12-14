package coffeemanagement.controller;

import coffeemanagement.dto.CaiDatInForm;
import coffeemanagement.entity.Ban;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.BanService;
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

import java.util.List;

@Controller
@RequestMapping("/admin/cai-dat")
@RequiredArgsConstructor
public class CaiDatController {

    private final CaiDatInService caiDatInService;
    private final BanService banService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "cai-dat";
    }

    @ModelAttribute("dsBan")
    public List<Ban> dsBan() {
        return banService.search(null, null);
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("form", CaiDatInForm.from(caiDatInService.layCaiDat()));
        return "caidat/index";
    }

    @PostMapping("/in/save")
    public String luuCaiDatIn(@Valid @ModelAttribute("form") CaiDatInForm form, BindingResult bindingResult,
                              Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "caidat/index";
        }
        try {
            caiDatInService.luu(form);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "caidat/index";
        }
        redirectAttributes.addFlashAttribute("success", "Đã lưu cài đặt in ấn.");
        return "redirect:/admin/cai-dat";
    }
}
