package coffeemanagement.service;

import coffeemanagement.dto.DangKyForm;
import coffeemanagement.entity.NhanVien;

import java.util.List;

public interface TaiKhoanService {

    void dangKy(DangKyForm form);

    List<NhanVien> danhSachChoDuyet();

    long demChoDuyet();

    String duyet(String maTaiKhoan);

    String tuChoi(String maTaiKhoan);
}
