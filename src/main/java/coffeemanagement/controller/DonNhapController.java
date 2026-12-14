package coffeemanagement.controller;

import coffeemanagement.constant.TrangThaiThietBi;
import coffeemanagement.dto.DonNhapForm;
import coffeemanagement.entity.DonNhap;
import coffeemanagement.entity.HangHoa;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.DonNhapService;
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
@RequestMapping("/admin/kho/nhap")
@RequiredArgsConstructor
public class DonNhapController {

    private final DonNhapService donNhapService;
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
        List<DonNhap> danhSach = donNhapService.search(tuNgay, denNgay, maHangHoa);
        model.addAttribute("trang", PhanTrang.cat(danhSach, page));
        model.addAttribute("tongTien", danhSach.stream().map(DonNhap::getTongTien).reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("maHangHoa", maHangHoa);
        return "donnhap/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        DonNhapForm form = new DonNhapForm();
        form.setNgayNhap(LocalDate.now());
        model.addAttribute("form", form);
        return hienThiForm(form, false, model);
    }

    @GetMapping("/{maDonNhap}/edit")
    public String editForm(@PathVariable String maDonNhap, Model model) {
        DonNhapForm form = DonNhapForm.from(donNhapService.findById(maDonNhap));
        model.addAttribute("form", form);
        return hienThiForm(form, true, model);
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") DonNhapForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Authentication authentication, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return hienThiForm(form, editMode, model);
        }
        try {
            DonNhap donNhap = editMode ? donNhapService.update(form) : donNhapService.create(form, authentication.getName());
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật phiếu nhập " : "Đã nhập kho ") + donNhap.getSoLuong() + " "
                            + donNhap.getHangHoa().getDonViTinh().getTenDonVi() + " " + donNhap.getHangHoa().getTenHangHoa() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return hienThiForm(form, editMode, model);
        }
        return "redirect:/admin/kho/nhap";
    }

    @PostMapping("/{maDonNhap}/delete")
    public String delete(@PathVariable String maDonNhap, RedirectAttributes redirectAttributes) {
        DonNhap donNhap = donNhapService.delete(maDonNhap);
        redirectAttributes.addFlashAttribute("success", "Đã xóa phiếu nhập và trừ " + donNhap.getSoLuong() + " "
                + donNhap.getHangHoa().getTenHangHoa() + " khỏi tồn kho.");
        return "redirect:/admin/kho/nhap";
    }

    private String hienThiForm(DonNhapForm form, boolean editMode, Model model) {
        model.addAttribute("editMode", editMode);
        model.addAttribute("dsThietBi", donNhapService.dsNoiBaoQuan(form.getMaThietBi()));
        model.addAttribute("dangSuDung", TrangThaiThietBi.DANG_SU_DUNG);
        return "donnhap/form";
    }
}
