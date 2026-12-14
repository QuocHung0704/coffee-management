package coffeemanagement.controller;

import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.dto.HoaDonView;
import coffeemanagement.entity.HoaDon;
import coffeemanagement.service.BanHangService;
import coffeemanagement.service.HoaDonService;
import coffeemanagement.util.NgayLoc;
import coffeemanagement.util.TrangTruoc;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/hoa-don")
@RequiredArgsConstructor
public class HoaDonController {

    private final HoaDonService hoaDonService;
    private final BanHangService banHangService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "hoa-don";
    }

    @ModelAttribute("chuaThanhToan")
    public String chuaThanhToan() {
        return TrangThaiHoaDon.CHUA_THANH_TOAN;
    }

    @ModelAttribute("daThanhToan")
    public String daThanhToan() {
        return TrangThaiHoaDon.DA_THANH_TOAN;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String trangThai,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                       @RequestParam(defaultValue = "0") int page,
                       HttpServletRequest request, Model model) {
        tuNgay = NgayLoc.homNayNeuChuaChon(request, "tuNgay", tuNgay);
        denNgay = NgayLoc.homNayNeuChuaChon(request, "denNgay", denNgay);
        if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
            model.addAttribute("error", "Từ ngày phải trước hoặc bằng đến ngày.");
            LocalDate tam = tuNgay;
            tuNgay = denNgay;
            denNgay = tam;
        }
        Page<HoaDon> ketQua = hoaDonService.search(keyword, trangThai, tuNgay, denNgay, page);
        model.addAttribute("ketQua", ketQua);
        model.addAttribute("tenBan", hoaDonService.tenBanTheoHoaDon(ketQua.getContent()));
        model.addAttribute("tongDoanhThu", hoaDonService.tongDoanhThu(keyword, trangThai, tuNgay, denNgay));
        model.addAttribute("keyword", keyword);
        model.addAttribute("trangThai", trangThai);
        model.addAttribute("tuNgay", tuNgay);
        model.addAttribute("denNgay", denNgay);
        model.addAttribute("dsTrangThai", TrangThaiHoaDon.ALL);
        return "hoadon/list";
    }

    @GetMapping("/{maHoaDon}")
    public String detail(@PathVariable String maHoaDon, HttpServletRequest request, Model model) {
        model.addAttribute("quayVe", TrangTruoc.ghiNho(request, "/hoa-don/"));
        HoaDonView hd = hoaDonService.chiTiet(maHoaDon);
        LocalDate ngayPhien = hd.datBan() == null ? null : hd.datBan().getNgayGioDatBan().toLocalDate();
        model.addAttribute("hd", hd);
        model.addAttribute("ngayPhien", ngayPhien);
        model.addAttribute("laHoaDonCu", ngayPhien != null && ngayPhien.isBefore(LocalDate.now()));
        return "hoadon/detail";
    }

    @PostMapping("/{maHoaDon}/thanh-toan")
    public String thanhToan(@PathVariable String maHoaDon, RedirectAttributes redirectAttributes) {
        banHangService.thanhToanHoaDonCu(maHoaDon);
        redirectAttributes.addFlashAttribute("success", "Đã thanh toán hóa đơn " + maHoaDon + ".");
        return "redirect:/hoa-don/{maHoaDon}";
    }
}
