package coffeemanagement.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.support.SessionFlashMapManager;

import java.io.IOException;

@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

    private final SessionFlashMapManager flashMapManager = new SessionFlashMapManager();

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        FlashMap flashMap = new FlashMap();
        flashMap.put("error", thongBaoLoi(username, password, exception));
        flashMap.put("username", username == null ? "" : username.trim());
        flashMap.setTargetRequestPath(request.getContextPath() + "/login");
        flashMapManager.saveOutputFlashMap(flashMap, request, response);

        response.sendRedirect(request.getContextPath() + "/login");
    }

    private String thongBaoLoi(String username, String password, AuthenticationException exception) {
        boolean thieuTenDangNhap = username == null || username.isBlank();
        boolean thieuMatKhau = password == null || password.isBlank();
        if (thieuTenDangNhap && thieuMatKhau) {
            return "Vui lòng nhập tên đăng nhập và mật khẩu.";
        }
        if (thieuTenDangNhap) {
            return "Vui lòng nhập tên đăng nhập.";
        }
        if (thieuMatKhau) {
            return "Vui lòng nhập mật khẩu.";
        }
        if (exception instanceof DisabledException) {
            return "Tài khoản đang chờ Quản lý duyệt, vui lòng thử lại sau.";
        }
        if (exception instanceof LockedException) {
            return "Tài khoản đã bị khóa, vui lòng liên hệ Quản lý.";
        }
        return "Sai tên đăng nhập hoặc mật khẩu.";
    }
}
