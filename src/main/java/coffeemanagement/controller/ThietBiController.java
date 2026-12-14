package coffeemanagement.controller;

import coffeemanagement.constant.TrangThaiThietBi;
import coffeemanagement.dto.ThietBiForm;
import coffeemanagement.entity.ThietBi;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.ThietBiService;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin/thiet-bi")
@RequiredArgsConstructor
public class ThietBiController {

    private final ThietBiService thietBiService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "thiet-bi";
    }

    @ModelAttribute("dsTrangThai")
    public List<String> dsTrangThai() {
        return TrangThaiThietBi.ALL;
    }

    @ModelAttribute
    public void trangThaiThietBi(Model model) {
        model.addAttribute("dangSuDung", TrangThaiThietBi.DANG_SU_DUNG);
        model.addAttribute("dangSuaChua", TrangThaiThietBi.DANG_SUA_CHUA);
        model.addAttribute("hong", TrangThaiThietBi.HONG);
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String trangThai,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        List<ThietBi> danhSach = thietBiService.search(keyword, trangThai);
        model.addAttribute("trang", PhanTrang.cat(danhSach, page));
        model.addAttribute("soPhieuNhap", thietBiService.demPhieuNhapTheoThietBi(danhSach));
        model.addAttribute("tongGiaTri", danhSach.stream()
                .filter(tb -> tb.getDonGiaMua() != null)
                .map(ThietBi::getDonGiaMua)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        model.addAttribute("keyword", keyword);
        model.addAttribute("trangThai", trangThai);
        return "thietbi/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        ThietBiForm form = new ThietBiForm();
        form.setTrangThai(TrangThaiThietBi.DANG_SU_DUNG);
        form.setMaThietBi(thietBiService.maKeTiep());
        form.setSoLuong(1);
        form.setNgayMua(LocalDate.now());
        model.addAttribute("form", form);
        model.addAttribute("editMode", false);
        return "thietbi/form";
    }

    @GetMapping("/{maThietBi}/edit")
    public String editForm(@PathVariable String maThietBi, Model model) {
        model.addAttribute("form", ThietBiForm.from(thietBiService.findById(maThietBi)));
        model.addAttribute("editMode", true);
        return "thietbi/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") ThietBiForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("editMode", editMode);
        if (!editMode && form.getSoLuong() == null) {
            bindingResult.rejectValue("soLuong", "required", "Vui lòng nhập số lượng");
        }
        if (bindingResult.hasErrors()) {
            return "thietbi/form";
        }
        try {
            redirectAttributes.addFlashAttribute("success", editMode ? thongBaoCapNhat(thietBiService.update(form))
                    : thongBaoThem(thietBiService.create(form)));
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "thietbi/form";
        }
        return "redirect:/admin/thiet-bi";
    }

    @PostMapping("/{maThietBi}/delete")
    public String delete(@PathVariable String maThietBi, RedirectAttributes redirectAttributes) {
        String tenThietBi = thietBiService.delete(maThietBi);
        redirectAttributes.addFlashAttribute("success", "Đã xóa thiết bị " + tenThietBi + ".");
        return "redirect:/admin/thiet-bi";
    }

    private String thongBaoCapNhat(ThietBi thietBi) {
        return "Đã cập nhật thiết bị " + thietBi.getTenThietBi() + " (" + thietBi.getMaThietBi() + ").";
    }

    private String thongBaoThem(List<ThietBi> dsThietBi) {
        ThietBi dau = dsThietBi.getFirst();
        if (dsThietBi.size() == 1) {
            return "Đã thêm thiết bị " + dau.getTenThietBi() + " (" + dau.getMaThietBi() + ").";
        }
        return "Đã thêm " + dsThietBi.size() + " thiết bị " + dau.getTenThietBi() + " (" + dau.getMaThietBi()
                + " – " + dsThietBi.getLast().getMaThietBi() + ").";
    }
}
