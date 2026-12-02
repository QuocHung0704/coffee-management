package coffeemanagement.controller;

import coffeemanagement.constant.TrangThaiHoaDon;
import coffeemanagement.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("activeMenu", "dashboard");
        model.addAttribute("view", dashboardService.tongQuan());
        model.addAttribute("daThanhToan", TrangThaiHoaDon.DA_THANH_TOAN);
        model.addAttribute("daHuy", TrangThaiHoaDon.DA_HUY);
        return "dashboard";
    }
}
