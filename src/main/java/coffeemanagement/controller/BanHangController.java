package coffeemanagement.controller;

import coffeemanagement.constant.KhoGiay;
import coffeemanagement.constant.LoaiKhuyenMai;
import coffeemanagement.constant.QuyDinhDatBan;
import coffeemanagement.constant.TrangThaiBan;
import coffeemanagement.dto.BanTheoNgay;
import coffeemanagement.dto.BanView;
import coffeemanagement.dto.CaiDatInForm;
import coffeemanagement.dto.DatBanForm;
import coffeemanagement.dto.TachBanForm;
import coffeemanagement.dto.ThemMonForm;
import coffeemanagement.entity.Ban;
import coffeemanagement.entity.CaiDatIn;
import coffeemanagement.entity.HoaDon;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.BanHangService;
import coffeemanagement.service.CaiDatInService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Controller
@RequestMapping("/ban-hang")
@RequiredArgsConstructor
public class BanHangController {

    private final BanHangService banHangService;
    private final CaiDatInService caiDatInService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "ban-hang";
    }

    @GetMapping
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) String trangThai,
                        @RequestParam(required = false) String ban,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay,
                        @RequestParam(defaultValue = "false") boolean caiDatIn,
                        Model model) {
        LocalDate homNay = LocalDate.now();
        LocalDate ngayXem = ngay == null ? homNay : ngay;
        if (!model.containsAttribute("caiDatInForm")) {
            model.addAttribute("caiDatInForm", CaiDatInForm.from(caiDatInService.layCaiDat()));
        }
        model.addAttribute("dsKhoGiay", KhoGiay.ALL);
        model.addAttribute("moCaiDatIn", caiDatIn);
        model.addAttribute("danhSach", banHangService.danhSachBan(keyword, trangThai, ngayXem));
        model.addAttribute("keyword", keyword);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("ngay", ngayXem);
        model.addAttribute("laHomNay", ngayXem.equals(homNay));
        model.addAttribute("laQuaKhu", ngayXem.isBefore(homNay));
        model.addAttribute("ngayTruoc", ngayXem.minusDays(1));
        model.addAttribute("ngaySau", ngayXem.plusDays(1));
        model.addAttribute("soGioGiuBan", QuyDinhDatBan.SO_GIO_GIU_BAN);
        model.addAttribute("dsTrangThai", TrangThaiBan.ALL);
        model.addAttribute("trong", TrangThaiBan.TRONG);
        model.addAttribute("coKhach", TrangThaiBan.CO_KHACH);
        model.addAttribute("daDat", TrangThaiBan.DA_DAT);
        if (StringUtils.hasText(ban)) {
            BanView banChon = banHangService.xemBan(ban, ngayXem);
            model.addAttribute("banChon", banChon);
            model.addAttribute("banTrong", banKhac(homNay, TrangThaiBan.TRONG, ban));
            model.addAttribute("banKhac", banHangService.danhSachBan(null, null, ngayXem).stream()
                    .map(BanTheoNgay::ban).filter(b -> !b.getMaBan().equals(ban)).toList());
            model.addAttribute("banCoKhach", banKhac(homNay, TrangThaiBan.CO_KHACH, ban));
            DatBanForm datBanForm = new DatBanForm();
            datBanForm.setGioDen(gioDenGoiY(ngayXem));
            model.addAttribute("datBanForm", datBanForm);
        }
        return "banhang/index";
    }

    @GetMapping("/{maBan}/thuc-don")
    public String thucDon(@PathVariable String maBan, Model model) {
        model.addAttribute("banChon", banHangService.xemBan(maBan, LocalDate.now()));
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

    @PostMapping("/{maBan}/huy-dat")
    public String huyDat(@PathVariable String maBan, @RequestParam String maHoaDon,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay,
                         RedirectAttributes redirectAttributes) {
        banHangService.huyDatBan(maBan, maHoaDon);
        redirectAttributes.addFlashAttribute("success", "Đã hủy lượt đặt " + maHoaDon + ".");
        return chonBan(maBan, ngay == null ? LocalDate.now() : ngay, redirectAttributes);
    }

    @PostMapping("/{maBan}/dat-ban")
    public String datBan(@PathVariable String maBan, @Valid @ModelAttribute DatBanForm form,
                         BindingResult bindingResult, Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        if (baoLoi(bindingResult, redirectAttributes)) {
            return chonBan(maBan, redirectAttributes);
        }
        banHangService.datBan(maBan, form, authentication.getName());
        redirectAttributes.addFlashAttribute("success", "Đã đặt bàn " + maBan + " cho " + form.getTenKhachHang().trim()
                + " lúc " + form.getGioDen().format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy")) + ".");
        return chonBan(maBan, form.getGioDen().toLocalDate(), redirectAttributes);
    }

    @PostMapping("/{maBan}/chuyen")
    public String chuyen(@PathVariable String maBan, @RequestParam(required = false) String maBanDich,
                         @RequestParam(required = false) String maHoaDonDat,
                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay,
                         RedirectAttributes redirectAttributes) {
        LocalDate ngayChuyen = ngay == null ? LocalDate.now() : ngay;
        banHangService.chuyenBan(maBan, maBanDich, maHoaDonDat);
        redirectAttributes.addFlashAttribute("success", "Đã chuyển bàn " + maBan + " sang " + maBanDich + ".");
        return chonBan(maBanDich, ngayChuyen, redirectAttributes);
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
        CaiDatIn caiDat = caiDatInService.layCaiDat();
        model.addAttribute("caiDatIn", caiDat);
        try {
            model.addAttribute("soLanIn", caiDatInService.ghiNhanLanIn(maHoaDon));
        } catch (BusinessException ex) {
            model.addAttribute("loiIn", ex.getMessage());
        }
        return "banhang/in-hoa-don";
    }

    private String chonBan(String maBan, RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("ban", maBan);
        return "redirect:/ban-hang";
    }

    private String chonBan(String maBan, LocalDate ngay, RedirectAttributes redirectAttributes) {
        if (!ngay.equals(LocalDate.now())) {
            redirectAttributes.addAttribute("ngay", ngay.toString());
        }
        return chonBan(maBan, redirectAttributes);
    }

    private boolean baoLoi(BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (!bindingResult.hasErrors()) {
            return false;
        }
        redirectAttributes.addFlashAttribute("error", bindingResult.getAllErrors().getFirst().getDefaultMessage());
        return true;
    }

    private List<Ban> banKhac(LocalDate ngay, String trangThai, String maBan) {
        return banHangService.danhSachBan(null, trangThai, ngay).stream()
                .map(BanTheoNgay::ban)
                .filter(b -> !b.getMaBan().equals(maBan))
                .toList();
    }

    private LocalDateTime gioDenGoiY(LocalDate ngay) {
        if (!ngay.equals(LocalDate.now())) {
            return ngay.atTime(18, 0);
        }
        return LocalDateTime.now().truncatedTo(ChronoUnit.HOURS).plusHours(1);
    }
}
