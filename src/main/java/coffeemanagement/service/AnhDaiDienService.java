package coffeemanagement.service;

import org.springframework.web.multipart.MultipartFile;

public interface AnhDaiDienService {

    String luu(MultipartFile file, String tienTo);

    void xoa(String tenFile);
}
