package coffeemanagement.controller;

import coffeemanagement.service.TaiKhoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/tai-khoan/cho-duyet")
@RequiredArgsConstructor
public class TaiKhoanDuyetController {

    private final TaiKhoanService taiKhoanService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("activeMenu", "duyet-tai-khoan");
        model.addAttribute("danhSach", taiKhoanService.danhSachChoDuyet());
        return "taikhoan/cho-duyet";
    }

    @PostMapping("/{maTaiKhoan}/duyet")
    public String duyet(@PathVariable String maTaiKhoan, RedirectAttributes redirectAttributes) {
        String tenDangNhap = taiKhoanService.duyet(maTaiKhoan);
        redirectAttributes.addFlashAttribute("success", "Đã duyệt tài khoản " + tenDangNhap + ".");
        return "redirect:/admin/tai-khoan/cho-duyet";
    }

    @PostMapping("/{maTaiKhoan}/tu-choi")
    public String tuChoi(@PathVariable String maTaiKhoan, RedirectAttributes redirectAttributes) {
        String tenDangNhap = taiKhoanService.tuChoi(maTaiKhoan);
        redirectAttributes.addFlashAttribute("success", "Đã từ chối và xóa tài khoản " + tenDangNhap + ".");
        return "redirect:/admin/tai-khoan/cho-duyet";
    }
}
