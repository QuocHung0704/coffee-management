package coffeemanagement.controller;

import coffeemanagement.dto.MonBanChay;
import coffeemanagement.dto.ThongKeGio;
import coffeemanagement.dto.ThongKeNgay;
import coffeemanagement.dto.ThongKeView;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.ThongKeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/thong-ke")
@RequiredArgsConstructor
public class ThongKeController {

    private static final DateTimeFormatter NGAY_THANG = DateTimeFormatter.ofPattern("dd/MM");

    private final ThongKeService thongKeService;

    public record KhoangNhanh(String nhan, LocalDate tuNgay, LocalDate denNgay) {
    }

    @GetMapping
    public String index(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                        Model model) {
        LocalDate homNay = LocalDate.now();
        List<KhoangNhanh> dsKhoangNhanh = List.of(
                new KhoangNhanh("Hôm nay", homNay, homNay),
                new KhoangNhanh("7 ngày qua", homNay.minusDays(6), homNay),
                new KhoangNhanh("30 ngày qua", homNay.minusDays(29), homNay),
                new KhoangNhanh("Tháng này", homNay.withDayOfMonth(1), homNay),
                new KhoangNhanh("Tháng trước", homNay.minusMonths(1).withDayOfMonth(1), homNay.withDayOfMonth(1).minusDays(1)));
        KhoangNhanh macDinh = dsKhoangNhanh.get(2);

        ThongKeView thongKe;
        try {
            thongKe = thongKeService.thongKe(tuNgay != null ? tuNgay : macDinh.tuNgay(),
                    denNgay != null ? denNgay : macDinh.denNgay());
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            thongKe = thongKeService.thongKe(macDinh.tuNgay(), macDinh.denNgay());
        }

        model.addAttribute("activeMenu", "thong-ke");
        model.addAttribute("dsKhoangNhanh", dsKhoangNhanh);
        model.addAttribute("thongKe", thongKe);
        model.addAttribute("chartData", chartData(thongKe));
        return "thongke/index";
    }

    private Map<String, Object> chartData(ThongKeView thongKe) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("dayLabels", thongKe.theoNgay().stream().map(n -> n.ngay().format(NGAY_THANG)).toList());
        data.put("revenueByDay", thongKe.theoNgay().stream().map(ThongKeNgay::doanhThu).toList());
        data.put("expenseByDay", thongKe.theoNgay().stream().map(ThongKeNgay::chi).toList());
        data.put("invoiceCountByDay", thongKe.theoNgay().stream().map(ThongKeNgay::soHoaDon).toList());
        data.put("topItemNames", thongKe.monBanChay().stream().map(MonBanChay::tenMon).toList());
        data.put("topItemQuantities", thongKe.monBanChay().stream().map(MonBanChay::soLuong).toList());
        data.put("topItemRevenue", thongKe.monBanChay().stream().map(MonBanChay::doanhThu).toList());
        data.put("hourLabels", thongKe.theoGio().stream().map(g -> g.gio() + "h").toList());
        data.put("revenueByHour", thongKe.theoGio().stream().map(ThongKeGio::doanhThu).toList());
        data.put("invoiceCountByHour", thongKe.theoGio().stream().map(ThongKeGio::soHoaDon).toList());
        return data;
    }
}
