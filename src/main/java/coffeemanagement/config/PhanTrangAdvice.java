package coffeemanagement.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.util.UriComponentsBuilder;

@ControllerAdvice
public class PhanTrangAdvice {

    @ModelAttribute("phanTrangUrl")
    public String phanTrangUrl(HttpServletRequest request) {
        String urlKhongCoTrang = UriComponentsBuilder.fromPath(request.getRequestURI())
                .query(request.getQueryString())
                .replaceQueryParam("page")
                .build(true)
                .toUriString();
        return urlKhongCoTrang + (urlKhongCoTrang.contains("?") ? "&" : "?") + "page=";
    }
}
