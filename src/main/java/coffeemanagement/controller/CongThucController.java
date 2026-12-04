package coffeemanagement.controller;

import coffeemanagement.dto.CongThucForm;
import coffeemanagement.entity.ChiTietThucDon;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.CongThucService;
import coffeemanagement.service.ThucDonService;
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
@RequestMapping("/admin/thuc-don/{maThucDon}/cong-thuc")
@RequiredArgsConstructor
public class CongThucController {

    private final CongThucService congThucService;
    private final ThucDonService thucDonService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "thuc-don";
    }

    @GetMapping
    public String list(@PathVariable String maThucDon,
                       @RequestParam(required = false) String sua,
                       Model model) {
        boolean editMode = sua != null;
        CongThucForm form = editMode
                ? CongThucForm.from(congThucService.findById(maThucDon, sua))
                : new CongThucForm();
        model.addAttribute("form", form);
        return hienThi(maThucDon, editMode, model);
    }

    @PostMapping("/save")
    public String save(@PathVariable String maThucDon,
                       @Valid @ModelAttribute("form") CongThucForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return hienThi(maThucDon, editMode, model);
        }
        try {
            ChiTietThucDon chiTiet = editMode
                    ? congThucService.update(maThucDon, form)
                    : congThucService.create(maThucDon, form);
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật nguyên liệu " : "Đã thêm nguyên liệu ")
                            + chiTiet.getHangHoa().getTenHangHoa() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return hienThi(maThucDon, editMode, model);
        }
        return "redirect:/admin/thuc-don/" + maThucDon + "/cong-thuc";
    }

    @PostMapping("/{maHangHoa}/delete")
    public String delete(@PathVariable String maThucDon, @PathVariable String maHangHoa,
                         RedirectAttributes redirectAttributes) {
        String tenHangHoa = congThucService.findById(maThucDon, maHangHoa).getHangHoa().getTenHangHoa();
        congThucService.delete(maThucDon, maHangHoa);
        redirectAttributes.addFlashAttribute("success", "Đã xóa nguyên liệu " + tenHangHoa + " khỏi công thức.");
        return "redirect:/admin/thuc-don/" + maThucDon + "/cong-thuc";
    }

    private String hienThi(String maThucDon, boolean editMode, Model model) {
        model.addAttribute("mon", thucDonService.findById(maThucDon));
        model.addAttribute("danhSach", congThucService.findByThucDon(maThucDon));
        model.addAttribute("dsHangHoa", congThucService.findAllHangHoa());
        model.addAttribute("dsDonViGoiY", congThucService.goiYDonViTinh());
        model.addAttribute("editMode", editMode);
        return "congthuc/list";
    }
}
