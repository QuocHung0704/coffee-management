package coffeemanagement.controller;

import coffeemanagement.dto.DonXuatForm;
import coffeemanagement.entity.DonXuat;
import coffeemanagement.entity.HangHoa;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.DonXuatService;
import coffeemanagement.service.HangHoaService;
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
@RequestMapping("/admin/kho/xuat")
@RequiredArgsConstructor
public class DonXuatController {

    private final DonXuatService donXuatService;
    private final HangHoaService hangHoaService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "kho";
    }

    @ModelAttribute("dsHangHoa")
    public List<HangHoa> dsHangHoa() {
        return hangHoaService.search(null, null, false);
    }

    @GetMapping
    public String list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                       @RequestParam(required = false) String maHangHoa,
                       @RequestParam(defaultValue = "0") int page,
                       HttpServletRequest request, Model model) {
        tuNgay = NgayLoc.homNayNeuChuaChon(request, "tuNgay", tuNgay);
        denNgay = NgayLoc.homNayNeuChuaChon(request, "denNgay", denNgay);
        List<DonXuat> danhSach = donXuatService.search(tuNgay, denNgay, maHangHoa);
        model.addAttribute("trang", PhanTrang.cat(danhSach, page));
        model.addAttribute("tongTien", danhSach.stream().map(DonXuat::getTongTienXuat).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("maHangHoa", maHangHoa);
        return "donxuat/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        DonXuatForm form = new DonXuatForm();
        form.setNgayXuat(LocalDate.now());
        model.addAttribute("form", form);
        model.addAttribute("editMode", false);
        return "donxuat/form";
    }

    @GetMapping("/{maDonXuat}/edit")
    public String editForm(@PathVariable String maDonXuat, Model model) {
        model.addAttribute("form", DonXuatForm.from(donXuatService.findById(maDonXuat)));
        model.addAttribute("editMode", true);
        return "donxuat/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") DonXuatForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("editMode", editMode);
        if (bindingResult.hasErrors()) {
            return "donxuat/form";
        }
        try {
            DonXuat donXuat = editMode ? donXuatService.update(form) : donXuatService.create(form, authentication.getName());
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật phiếu xuất " : "Đã xuất kho ") + donXuat.getSoLuong() + " "
                            + donXuat.getHangHoa().getDonViTinh().getTenDonVi() + " " + donXuat.getHangHoa().getTenHangHoa() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "donxuat/form";
        }
        return "redirect:/admin/kho/xuat";
    }

    @PostMapping("/{maDonXuat}/delete")
    public String delete(@PathVariable String maDonXuat, RedirectAttributes redirectAttributes) {
        DonXuat donXuat = donXuatService.delete(maDonXuat);
        redirectAttributes.addFlashAttribute("success", "Đã xóa phiếu xuất và hoàn " + donXuat.getSoLuong() + " "
                + donXuat.getHangHoa().getTenHangHoa() + " vào tồn kho.");
        return "redirect:/admin/kho/xuat";
    }
}
