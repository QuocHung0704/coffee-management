package coffeemanagement.controller;

import coffeemanagement.dto.ChiTieuForm;
import coffeemanagement.entity.ChiTieu;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.ChiTieuService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import coffeemanagement.util.PhanTrang;
import coffeemanagement.util.NgayLoc;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin/chi-tieu")
@RequiredArgsConstructor
public class ChiTieuController {

    private final ChiTieuService chiTieuService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "chi-tieu";
    }

    @ModelAttribute("dsNguonTien")
    public List<String> dsNguonTien() {
        return chiTieuService.goiYNguonTien();
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                       @RequestParam(required = false) String nguonTien,
                       @RequestParam(defaultValue = "0") int page,
                       HttpServletRequest request, Model model) {
        tuNgay = NgayLoc.homNayNeuChuaChon(request, "tuNgay", tuNgay);
        denNgay = NgayLoc.homNayNeuChuaChon(request, "denNgay", denNgay);
        List<ChiTieu> danhSach = chiTieuService.search(keyword, tuNgay, denNgay, nguonTien);
        model.addAttribute("trang", PhanTrang.cat(danhSach, page));
        model.addAttribute("tongTien", danhSach.stream().map(ChiTieu::getSoTien).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("keyword", keyword);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("nguonTien", nguonTien);
        return "chitieu/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        ChiTieuForm form = new ChiTieuForm();
        form.setNgayChi(LocalDate.now());
        model.addAttribute("form", form);
        model.addAttribute("editMode", false);
        return "chitieu/form";
    }

    @GetMapping("/{maChiTieu}/edit")
    public String editForm(@PathVariable String maChiTieu, Model model) {
        model.addAttribute("form", ChiTieuForm.from(chiTieuService.findById(maChiTieu)));
        model.addAttribute("editMode", true);
        return "chitieu/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") ChiTieuForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("editMode", editMode);
        if (bindingResult.hasErrors()) {
            return "chitieu/form";
        }
        try {
            ChiTieu chiTieu = editMode ? chiTieuService.update(form) : chiTieuService.create(form, authentication.getName());
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật khoản chi " : "Đã ghi khoản chi ") + chiTieu.getKhoanChi() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "chitieu/form";
        }
        return "redirect:/admin/chi-tieu";
    }

    @PostMapping("/{maChiTieu}/delete")
    public String delete(@PathVariable String maChiTieu, RedirectAttributes redirectAttributes) {
        ChiTieu chiTieu = chiTieuService.delete(maChiTieu);
        String noiDung = chiTieu.getKhoanChi() != null ? chiTieu.getKhoanChi() : chiTieu.getMaChiTieu();
        redirectAttributes.addFlashAttribute("success", "Đã xóa khoản chi " + noiDung + ".");
        return "redirect:/admin/chi-tieu";
    }
}
