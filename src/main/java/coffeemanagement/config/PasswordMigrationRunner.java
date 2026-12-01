package coffeemanagement.config;

import coffeemanagement.entity.TaiKhoan;
import coffeemanagement.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordMigrationRunner implements ApplicationRunner {

    private final TaiKhoanRepository taiKhoanRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int count = 0;
        for (TaiKhoan tk : taiKhoanRepository.findAll()) {
            String mk = tk.getMatKhau();
            if (mk != null && !mk.startsWith("$2")) {
                tk.setMatKhau(passwordEncoder.encode(mk));
                count++;
            }
        }
        if (count > 0) {
            log.info("Da ma hoa BCrypt {} mat khau plaintext trong TAIKHOAN", count);
        }
    }
}
