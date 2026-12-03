package coffeemanagement.security;

import coffeemanagement.constant.QuyenHan;
import coffeemanagement.constant.TrangThaiTaiKhoan;
import coffeemanagement.entity.TaiKhoan;
import coffeemanagement.repository.TaiKhoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final TaiKhoanRepository taiKhoanRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        TaiKhoan tk = taiKhoanRepository.findByTenDangNhap(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản: " + username));
        return User.withUsername(tk.getTenDangNhap())
                .password(tk.getMatKhau())
                .roles(QuyenHan.toRole(tk.getQuyenHan()))
                .disabled(!TrangThaiTaiKhoan.HOAT_DONG.equals(tk.getTrangThai()))
                .build();
    }
}
