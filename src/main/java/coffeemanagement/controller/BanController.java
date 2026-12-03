package coffeemanagement.controller;

import coffeemanagement.constant.TrangThaiBan;
import coffeemanagement.dto.BanForm;
import coffeemanagement.entity.Ban;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.BanService;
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
@RequestMapping("/admin/ban")
@RequiredArgsConstructor
public class BanController {

    private final BanService banService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "ban";
    }

    @ModelAttribute("dsTrangThai")
    public List<String> dsTrangThai() {
        return TrangThaiBan.ALL;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String trangThai,
                       Model model) {
        model.addAttribute("danhSach", banService.search(keyword, trangThai));
        model.addAttribute("keyword", keyword);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("coKhach", TrangThaiBan.CO_KHACH);
        model.addAttribute("daDat", TrangThaiBan.DA_DAT);
        return "ban/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        BanForm form = new BanForm();
        form.setTrangThai(TrangThaiBan.TRONG);
        model.addAttribute("form", form);
        model.addAttribute("editMode", false);
        return "ban/form";
    }

    @GetMapping("/{maBan}/edit")
    public String editForm(@PathVariable String maBan, Model model) {
        Ban ban = banService.findById(maBan);
        model.addAttribute("form", BanForm.from(ban));
        model.addAttribute("editMode", true);
        return "ban/form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") BanForm form, BindingResult bindingResult,
                       @RequestParam(defaultValue = "false") boolean editMode,
                       Model model, RedirectAttributes redirectAttributes) {
        model.addAttribute("editMode", editMode);
        if (bindingResult.hasErrors()) {
            return "ban/form";
        }
        try {
            if (editMode) {
                Ban ban = banService.update(form.getMaBan(), form);
                redirectAttributes.addFlashAttribute("success", "Đã cập nhật bàn " + ban.getMaBan() + ".");
            } else {
                Ban ban = banService.create(form);
                redirectAttributes.addFlashAttribute("success", "Đã thêm bàn " + ban.getMaBan() + ".");
            }
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            return "ban/form";
        }
        return "redirect:/admin/ban";
    }

    @PostMapping("/{maBan}/delete")
    public String delete(@PathVariable String maBan, RedirectAttributes redirectAttributes) {
        banService.delete(maBan);
        redirectAttributes.addFlashAttribute("success", "Đã xóa bàn " + maBan + ".");
        return "redirect:/admin/ban";
    }
}
