package coffeemanagement.controller;

import coffeemanagement.constant.LoaiKhuyenMai;
import coffeemanagement.constant.TrangThaiBan;
import coffeemanagement.dto.BanView;
import coffeemanagement.dto.DatBanForm;
import coffeemanagement.dto.TachBanForm;
import coffeemanagement.dto.ThemMonForm;
import coffeemanagement.entity.Ban;
import coffeemanagement.entity.HoaDon;
import coffeemanagement.service.BanHangService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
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
@RequestMapping("/ban-hang")
@RequiredArgsConstructor
public class BanHangController {

    private final BanHangService banHangService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "ban-hang";
    }

    @GetMapping
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String trangThai,
                        @RequestParam(required = false) String ban,
                        Model model) {
        model.addAttribute("danhSach", banHangService.danhSachBan(keyword, trangThai));
        model.addAttribute("keyword", keyword);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("dsTrangThai", TrangThaiBan.ALL);
        model.addAttribute("trong", TrangThaiBan.TRONG);
        model.addAttribute("coKhach", TrangThaiBan.CO_KHACH);
        model.addAttribute("daDat", TrangThaiBan.DA_DAT);
        if (StringUtils.hasText(ban)) {
            BanView banChon = banHangService.xemBan(ban);
            model.addAttribute("banChon", banChon);
            List<Ban> banTrong = loaiBanHienTai(banHangService.danhSachBanTheoTrangThai(TrangThaiBan.TRONG), ban);
            List<Ban> banCoKhach = loaiBanHienTai(banHangService.danhSachBanTheoTrangThai(TrangThaiBan.CO_KHACH), ban);
            model.addAttribute("banTrong", banTrong);
            model.addAttribute("banCoKhach", banCoKhach);
            model.addAttribute("datBanForm", new DatBanForm());
        }
        return "banhang/index";
    }

    @GetMapping("/{maBan}/thuc-don")
    public String thucDon(@PathVariable String maBan, Model model) {
        model.addAttribute("banChon", banHangService.xemBan(maBan));
        model.addAttribute("dsMon", banHangService.danhSachMonDangBan());
        model.addAttribute("dsKhuyenMai", banHangService.danhSachKhuyenMaiHieuLuc());
        model.addAttribute("phanTram", LoaiKhuyenMai.PHAN_TRAM);
        return "banhang/thuc-don";
    }

    @PostMapping("/{maBan}/them-mon")
    public String themMon(@PathVariable String maBan, @Valid @ModelAttribute ThemMonForm form,
                          BindingResult bindingResult, Authentication authentication,
                          RedirectAttributes redirectAttributes) {
        if (!baoLoi(bindingResult, redirectAttributes)) {
            banHangService.themMon(maBan, form, authentication.getName());
            redirectAttributes.addFlashAttribute("success", "Đã thêm món vào hóa đơn.");
        }
        return "redirect:/ban-hang/{maBan}/thuc-don";
    }

    @PostMapping("/{maBan}/cap-nhat-mon")
    public String capNhatMon(@PathVariable String maBan, @RequestParam String maThucDon,
                             @RequestParam(defaultValue = "0") int soLuong,
                             RedirectAttributes redirectAttributes) {
        banHangService.capNhatSoLuong(maBan, maThucDon, soLuong);
        redirectAttributes.addFlashAttribute("success", soLuong <= 0 ? "Đã xóa món khỏi hóa đơn." : "Đã cập nhật số lượng.");
        return "redirect:/ban-hang/{maBan}/thuc-don";
    }

    @PostMapping("/{maBan}/khuyen-mai")
    public String khuyenMai(@PathVariable String maBan, @RequestParam(required = false) String maKhuyenMai,
                            RedirectAttributes redirectAttributes) {
        banHangService.apKhuyenMai(maBan, maKhuyenMai);
        redirectAttributes.addFlashAttribute("success",
                StringUtils.hasText(maKhuyenMai) ? "Đã áp dụng khuyến mãi." : "Đã bỏ khuyến mãi.");
        return "redirect:/ban-hang/{maBan}/thuc-don";
    }

    @PostMapping("/{maBan}/thanh-toan")
    public String thanhToan(@PathVariable String maBan, RedirectAttributes redirectAttributes) {
        HoaDon hoaDon = banHangService.thanhToan(maBan);
        redirectAttributes.addFlashAttribute("success", "Đã thanh toán hóa đơn " + hoaDon.getMaHoaDon() + ".");
        redirectAttributes.addFlashAttribute("hoaDonVuaThanhToan", hoaDon.getMaHoaDon());
        return chonBan(maBan, redirectAttributes);
    }

    @PostMapping("/{maBan}/huy")
    public String huy(@PathVariable String maBan, RedirectAttributes redirectAttributes) {
        banHangService.huyBan(maBan);
        redirectAttributes.addFlashAttribute("success", "Đã hủy bàn " + maBan + ".");
        return chonBan(maBan, redirectAttributes);
    }

    @PostMapping("/{maBan}/dat-ban")
    public String datBan(@PathVariable String maBan, @Valid @ModelAttribute DatBanForm form,
                         BindingResult bindingResult, Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        if (!baoLoi(bindingResult, redirectAttributes)) {
            banHangService.datBan(maBan, form, authentication.getName());
            redirectAttributes.addFlashAttribute("success", "Đã đặt bàn " + maBan + " cho " + form.getTenKhachHang().trim() + ".");
        }
        return chonBan(maBan, redirectAttributes);
    }

    @PostMapping("/{maBan}/chuyen")
    public String chuyen(@PathVariable String maBan, @RequestParam(required = false) String maBanDich,
                         RedirectAttributes redirectAttributes) {
        banHangService.chuyenBan(maBan, maBanDich);
        redirectAttributes.addFlashAttribute("success", "Đã chuyển bàn " + maBan + " sang " + maBanDich + ".");
        return chonBan(maBanDich, redirectAttributes);
    }

    @PostMapping("/{maBan}/tach")
    public String tach(@PathVariable String maBan, @Valid @ModelAttribute TachBanForm form,
                       BindingResult bindingResult, Authentication authentication,
                       RedirectAttributes redirectAttributes) {
        if (!baoLoi(bindingResult, redirectAttributes)) {
            banHangService.tachBan(maBan, form, authentication.getName());
            redirectAttributes.addFlashAttribute("success", "Đã tách món từ bàn " + maBan + " sang " + form.getMaBanDich() + ".");
        }
        return chonBan(maBan, redirectAttributes);
    }

    @PostMapping("/{maBan}/gop")
    public String gop(@PathVariable String maBan, @RequestParam(required = false) String maBanDich,
                      RedirectAttributes redirectAttributes) {
        banHangService.gopBan(maBan, maBanDich);
        redirectAttributes.addFlashAttribute("success", "Đã gộp bàn " + maBan + " vào " + maBanDich + ".");
        return chonBan(maBanDich, redirectAttributes);
    }

    @GetMapping("/hoa-don/{maHoaDon}/in")
    public String inHoaDon(@PathVariable String maHoaDon, Model model) {
        model.addAttribute("hd", banHangService.xemHoaDon(maHoaDon));
        return "banhang/in-hoa-don";
    }

    private String chonBan(String maBan, RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("ban", maBan);
        return "redirect:/ban-hang";
    }

    private boolean baoLoi(BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            return false;
        }
        redirectAttributes.addFlashAttribute("error", bindingResult.getAllErrors().getFirst().getDefaultMessage());
        return true;
    }

    private List<Ban> loaiBanHienTai(List<Ban> danhSach, String maBan) {
        return danhSach.stream().filter(b -> !b.getMaBan().equals(maBan)).toList();
    }
}
