package coffeemanagement.controller;

import coffeemanagement.dto.DangKyForm;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.TaiKhoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final TaiKhoanService taiKhoanService;

    @GetMapping("/login")
    public String login(Authentication authentication) {
        return daDangNhap(authentication) ? "redirect:/" : "auth/login";
    }

    @GetMapping("/dang-ky")
    public String dangKyForm(Authentication authentication, Model model) {
        if (daDangNhap(authentication)) {
            return "redirect:/";
        }
        model.addAttribute("form", new DangKyForm());
        return "auth/register";
    }

    @PostMapping("/dang-ky")
    public String dangKy(@Valid @ModelAttribute("form") DangKyForm form, BindingResult bindingResult,
                         Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            taiKhoanService.dangKy(form);
        } catch (BusinessException ex) {
            bindingResult.rejectValue("tenDangNhap", "trung", ex.getMessage());
            return "auth/register";
        }
        redirectAttributes.addFlashAttribute("success",
                "Đăng ký thành công. Tài khoản sẽ dùng được sau khi Quản lý duyệt.");
        return "redirect:/login";
    }

    private boolean daDangNhap(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
