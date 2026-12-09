package coffeemanagement.controller;

import coffeemanagement.constant.NguongTonKho;
import coffeemanagement.dto.HangHoaForm;
import coffeemanagement.entity.DonViTinh;
import coffeemanagement.entity.HangHoa;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.DonViTinhService;
import coffeemanagement.service.HangHoaService;
import coffeemanagement.util.PhanTrang;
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

import java.util.List;

@Controller
@RequestMapping("/admin/hang-hoa")
@RequiredArgsConstructor
public class HangHoaController {

    private final HangHoaService hangHoaService;
    private final DonViTinhService donViTinhService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "hang-hoa";
    }

    @ModelAttribute("dsDonViTinh")
    public List<DonViTinh> dsDonViTinh() {
        return donViTinhService.findAll();
    }

    @ModelAttribute("nguongSapHet")
    public int nguongSapHet() {
        return NguongTonKho.SAP_HET;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String maDonViTinh,
                       @RequestParam(defaultValue = "false") boolean sapHet,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("trang", PhanTrang.cat(hangHoaService.search(keyword, maDonViTinh, sapHet), page));
        model.addAttribute("keyword", keyword);
        model.addAttribute("maDonViTinh", maDonViTinh);
        model.addAttribute("sapHet", sapHet);
        return "hanghoa/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        HangHoaForm form = new HangHoaForm();
        form.setSoLuongTon(0);
        model.addAttribute("form", form);
        model.addAttribute("editMode", false);
        return "hanghoa/form";
    }

    @GetMapping("/{maHangHoa}/edit")
    public String editForm(@PathVariable String maHangHoa, Model model) {
        model.addAttribute("form", HangHoaForm.from(hangHoaService.findById(maHangHoa)));
        model.addAttribute("editMode", true);
        return "hanghoa/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") HangHoaForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("editMode", editMode);
        if (hangHoaService.trungTen(form.getTenHangHoa(), editMode ? form.getMaHangHoa() : null)) {
            bindingResult.rejectValue("tenHangHoa", "duplicate",
                    "Hàng hóa " + form.getTenHangHoa().trim() + " đã tồn tại");
        }
        if (bindingResult.hasErrors()) {
            return "hanghoa/form";
        }
        try {
            HangHoa hangHoa = editMode ? hangHoaService.update(form) : hangHoaService.create(form);
            redirectAttributes.addFlashAttribute("success",
                    (editMode ? "Đã cập nhật hàng hóa " : "Đã thêm hàng hóa ") + hangHoa.getTenHangHoa() + ".");
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "hanghoa/form";
        }
        return "redirect:/admin/hang-hoa";
    }

    @PostMapping("/{maHangHoa}/delete")
    public String delete(@PathVariable String maHangHoa, RedirectAttributes redirectAttributes) {
        String tenHangHoa = hangHoaService.delete(maHangHoa);
        redirectAttributes.addFlashAttribute("success", "Đã xóa hàng hóa " + tenHangHoa + ".");
        return "redirect:/admin/hang-hoa";
    }
}
