package coffeemanagement.controller;

import coffeemanagement.dto.CaiDatInForm;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.CaiDatInService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/cai-dat-in")
@RequiredArgsConstructor
public class CaiDatInController {

    private final CaiDatInService caiDatInService;

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("caiDatInForm") CaiDatInForm form, BindingResult bindingResult,
                       RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", bindingResult.getAllErrors().getFirst().getDefaultMessage());
            redirectAttributes.addFlashAttribute("caiDatInForm", form);
            return "redirect:/ban-hang?caiDatIn=true";
        }
        try {
            caiDatInService.luu(form);
            redirectAttributes.addFlashAttribute("success", "Đã lưu cài đặt in ấn.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("caiDatInForm", form);
            return "redirect:/ban-hang?caiDatIn=true";
        }
        return "redirect:/ban-hang";
    }
}
