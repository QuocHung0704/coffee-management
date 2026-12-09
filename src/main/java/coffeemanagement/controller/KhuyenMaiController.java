package coffeemanagement.controller;

import coffeemanagement.constant.LoaiKhuyenMai;
import coffeemanagement.constant.TrangThaiKhuyenMai;
import coffeemanagement.dto.KhuyenMaiForm;
import coffeemanagement.entity.KhuyenMai;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.KhuyenMaiService;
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

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin/khuyen-mai")
@RequiredArgsConstructor
public class KhuyenMaiController {

    private final KhuyenMaiService khuyenMaiService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "khuyen-mai";
    }

    @ModelAttribute("dsLoai")
    public List<String> dsLoai() {
        return LoaiKhuyenMai.ALL;
    }

    @ModelAttribute("dsTrangThai")
    public List<String> dsTrangThai() {
        return TrangThaiKhuyenMai.ALL;
    }

    @ModelAttribute("phanTram")
    public String phanTram() {
        return LoaiKhuyenMai.PHAN_TRAM;
    }

    @ModelAttribute("dangApDung")
    public String dangApDung() {
        return TrangThaiKhuyenMai.DANG_AP_DUNG;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String loai,
                       @RequestParam(required = false) String trangThai,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("trang", PhanTrang.cat(khuyenMaiService.search(keyword, loai, trangThai), page));
        model.addAttribute("keyword", keyword);
        model.addAttribute("loai", loai);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("homNay", LocalDate.now());
        return "khuyenmai/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        KhuyenMaiForm form = new KhuyenMaiForm();
        form.setLoaiKhuyenMai(LoaiKhuyenMai.PHAN_TRAM);
        form.setTrangThai(TrangThaiKhuyenMai.DANG_AP_DUNG);
        form.setNgayBatDau(LocalDate.now());
        model.addAttribute("form", form);
        model.addAttribute("editMode", false);
        return "khuyenmai/form";
    }

    @GetMapping("/{maKhuyenMai}/edit")
    public String editForm(@PathVariable String maKhuyenMai, Model model) {
        model.addAttribute("form", KhuyenMaiForm.from(khuyenMaiService.findById(maKhuyenMai)));
        model.addAttribute("editMode", true);
        return "khuyenmai/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") KhuyenMaiForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("editMode", editMode);
        if (bindingResult.hasErrors()) {
            return "khuyenmai/form";
        }
        try {
            KhuyenMai khuyenMai = editMode ? khuyenMaiService.update(form) : khuyenMaiService.create(form);
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật khuyến mãi " : "Đã thêm khuyến mãi ") + khuyenMai.getTenKhuyenMai() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "khuyenmai/form";
        }
        return "redirect:/admin/khuyen-mai";
    }

    @PostMapping("/{maKhuyenMai}/toggle")
    public String toggle(@PathVariable String maKhuyenMai, RedirectAttributes redirectAttributes) {
        KhuyenMai khuyenMai = khuyenMaiService.doiTrangThai(maKhuyenMai);
        redirectAttributes.addFlashAttribute("success",
                "Khuyến mãi " + khuyenMai.getTenKhuyenMai() + " chuyển sang " + khuyenMai.getTrangThai() + ".");
        return "redirect:/admin/khuyen-mai";
    }

    @PostMapping("/{maKhuyenMai}/delete")
    public String delete(@PathVariable String maKhuyenMai, RedirectAttributes redirectAttributes) {
        String ten = khuyenMaiService.findById(maKhuyenMai).getTenKhuyenMai();
        khuyenMaiService.delete(maKhuyenMai);
        redirectAttributes.addFlashAttribute("success", "Đã xóa khuyến mãi " + ten + ".");
        return "redirect:/admin/khuyen-mai";
    }
}
