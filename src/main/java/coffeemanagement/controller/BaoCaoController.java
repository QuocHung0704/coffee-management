package coffeemanagement.controller;

import coffeemanagement.constant.DinhDangFile;
import coffeemanagement.constant.KhoGiay;
import coffeemanagement.constant.MucBaoCao;
import coffeemanagement.dto.BaoCaoView;
import coffeemanagement.dto.FileBaoCao;
import coffeemanagement.dto.InBaoCaoForm;
import coffeemanagement.entity.CaiDatIn;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.BaoCaoService;
import coffeemanagement.service.CaiDatInService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Controller
@RequestMapping("/admin/thong-ke/bao-cao")
@RequiredArgsConstructor
public class BaoCaoController {

    private static final int SO_NGAY_MAC_DINH = 7;

    private final BaoCaoService baoCaoService;
    private final CaiDatInService caiDatInService;

    @ModelAttribute("activeMenu")
    public String activeMenu() {
        return "thong-ke";
    }

    @GetMapping
    public String index(@RequestParam(defaultValue = "TAT_CA") MucBaoCao muc,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                        Model model) {
        LocalDate den = denNgay != null ? denNgay : LocalDate.now();
        LocalDate tu = tuNgay != null ? tuNgay : den.minusDays(SO_NGAY_MAC_DINH - 1);
        BaoCaoView baoCao;
        try {
            baoCao = baoCaoService.lapBaoCao(muc, tu, den);
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            den = LocalDate.now();
            tu = den.minusDays(SO_NGAY_MAC_DINH - 1);
            baoCao = baoCaoService.lapBaoCao(muc, tu, den);
        }
        CaiDatIn caiDatIn = caiDatInService.layCaiDat();
        InBaoCaoForm inForm = new InBaoCaoForm();
        inForm.setKhoGiay(caiDatIn.getKhoGiay());
        inForm.setMayIn(caiDatIn.getMayIn());
        inForm.setSoLuong(1);

        model.addAttribute("baoCao", baoCao);
        model.addAttribute("dsMuc", MucBaoCao.values());
        model.addAttribute("dsDinhDang", DinhDangFile.values());
        model.addAttribute("dsKhoGiay", KhoGiay.ALL);
        model.addAttribute("inForm", inForm);
        return "thongke/bao-cao";
    }

    @GetMapping("/xuat")
    public ResponseEntity<byte[]> xuat(@RequestParam MucBaoCao muc,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                                       @RequestParam(defaultValue = "XLSX") DinhDangFile dinhDang) {
        FileBaoCao file = baoCaoService.xuatFile(baoCaoService.lapBaoCao(muc, tuNgay, denNgay), dinhDang);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(file.tenFile(), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.parseMediaType(file.contentType()))
                .body(file.noiDung());
    }

    @GetMapping("/in")
    public String in(@RequestParam MucBaoCao muc,
                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                     @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                     @Valid @ModelAttribute("inForm") InBaoCaoForm inForm, BindingResult bindingResult,
                     Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("loiIn", bindingResult.getAllErrors().getFirst().getDefaultMessage());
        } else if (!KhoGiay.ALL.contains(inForm.getKhoGiay())) {
            model.addAttribute("loiIn", "Khổ giấy không hợp lệ.");
        }
        model.addAttribute("baoCao", baoCaoService.lapBaoCao(muc, tuNgay, denNgay));
        return "thongke/in-bao-cao";
    }
}
