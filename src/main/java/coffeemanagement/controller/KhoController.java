package coffeemanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class KhoController {

    @GetMapping("/admin/kho")
    public String index() {
        return "redirect:/admin/kho/nhap";
    }
}
