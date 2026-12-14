package coffeemanagement.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.net.URI;

public final class TrangTruoc {

    private TrangTruoc() {}

    public static String ghiNho(HttpServletRequest request, String duongDanTrang) {
        HttpSession session = request.getSession();
        String khoa = "trangTruoc:" + duongDanTrang;
        String referer = request.getHeader("Referer");
        if (referer == null) {
            if ("GET".equals(request.getMethod())) {
                session.removeAttribute(khoa);
            }
            return null;
        }
        URI uri;
        try {
            uri = URI.create(referer);
        } catch (IllegalArgumentException ex) {
            return (String) session.getAttribute(khoa);
        }
        String path = uri.getRawPath();
        if (path != null && !path.startsWith(request.getContextPath() + duongDanTrang)) {
            session.setAttribute(khoa, uri.getRawQuery() == null ? path : path + "?" + uri.getRawQuery());
        }
        return (String) session.getAttribute(khoa);
    }
}
