package coffeemanagement.util;

import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;

public final class NgayLoc {

    private NgayLoc() {}

    public static LocalDate homNayNeuChuaChon(HttpServletRequest request, String tenThamSo, LocalDate giaTri) {
        return request.getParameterMap().containsKey(tenThamSo) ? giaTri : LocalDate.now();
    }
}
