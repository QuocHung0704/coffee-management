package coffeemanagement.service.impl;

import coffeemanagement.exception.BusinessException;
import coffeemanagement.service.AnhDaiDienService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
public class AnhDaiDienServiceImpl implements AnhDaiDienService {

    private static final long KICH_THUOC_TOI_DA = 2L * 1024 * 1024;
    private static final Map<String, String> DUOI_FILE_THEO_LOAI = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif");

    private final Path thuMucLuu;

    public AnhDaiDienServiceImpl(@Value("${app.upload-dir}") String uploadDir) {
        this.thuMucLuu = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    @Override
    public String luu(MultipartFile file, String tienTo) {
        String duoiFile = DUOI_FILE_THEO_LOAI.get(file.getContentType());
        if (duoiFile == null) {
            throw new BusinessException("Ảnh chỉ nhận định dạng JPG, PNG, WEBP hoặc GIF.");
        }
        if (file.getSize() > KICH_THUOC_TOI_DA) {
            throw new BusinessException("Ảnh tối đa 2MB.");
        }
        String tenFile = tienTo + "-" + UUID.randomUUID().toString().substring(0, 8) + duoiFile;
        try (InputStream input = file.getInputStream()) {
            Files.createDirectories(thuMucLuu);
            Files.copy(input, thuMucLuu.resolve(tenFile), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BusinessException("Không lưu được ảnh, vui lòng thử lại.");
        }
        return tenFile;
    }

    @Override
    public void xoa(String tenFile) {
        if (!StringUtils.hasText(tenFile)) {
            return;
        }
        Path duongDan = thuMucLuu.resolve(tenFile).normalize();
        if (!duongDan.startsWith(thuMucLuu)) {
            return;
        }
        try {
            Files.deleteIfExists(duongDan);
        } catch (IOException ex) {
            log.warn("Khong xoa duoc anh {}", duongDan, ex);
        }
    }
}
