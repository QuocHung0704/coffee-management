package coffeemanagement.service.impl;

import coffeemanagement.dto.CongThucForm;
import coffeemanagement.entity.ChiTietThucDon;
import coffeemanagement.entity.HangHoa;
import coffeemanagement.entity.ThucDon;
import coffeemanagement.exception.BusinessException;
import coffeemanagement.exception.NotFoundException;
import coffeemanagement.repository.ChiTietThucDonRepository;
import coffeemanagement.repository.HangHoaRepository;
import coffeemanagement.service.CongThucService;
import coffeemanagement.service.ThucDonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CongThucServiceImpl implements CongThucService {

    private static final List<String> DON_VI_GOI_Y = List.of("gram", "ml", "cái", "lát", "muỗng", "gói");

    private final ChiTietThucDonRepository chiTietThucDonRepository;
    private final HangHoaRepository hangHoaRepository;
    private final ThucDonService thucDonService;

    @Override
    @Transactional(readOnly = true)
    public List<ChiTietThucDon> findByThucDon(String maThucDon) {
        return chiTietThucDonRepository.findByThucDonMaThucDonOrderByHangHoaTenHangHoaAsc(maThucDon);
    }

    @Override
    @Transactional(readOnly = true)
    public ChiTietThucDon findById(String maThucDon, String maHangHoa) {
        return chiTietThucDonRepository.findById(new ChiTietThucDon.Id(maHangHoa, maThucDon))
                .orElseThrow(() -> new NotFoundException("Không tìm thấy nguyên liệu " + maHangHoa + " trong công thức món " + maThucDon));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HangHoa> findAllHangHoa() {
        return hangHoaRepository.findAllByOrderByTenHangHoaAsc();
    }

    @Override
    public List<String> goiYDonViTinh() {
        return DON_VI_GOI_Y;
    }

    @Override
    @Transactional
    public ChiTietThucDon create(String maThucDon, CongThucForm form) {
        ThucDon thucDon = thucDonService.findById(maThucDon);
        HangHoa hangHoa = hangHoaRepository.findById(form.getMaHangHoa())
                .orElseThrow(() -> new BusinessException("Nguyên liệu không tồn tại."));
        if (chiTietThucDonRepository.existsById(new ChiTietThucDon.Id(hangHoa.getMaHangHoa(), maThucDon))) {
            throw new BusinessException("Nguyên liệu " + hangHoa.getTenHangHoa()
                    + " đã có trong công thức món " + thucDon.getTenMon() + ". Hãy sửa dòng đó thay vì thêm mới.");
        }
        ChiTietThucDon chiTiet = new ChiTietThucDon();
        chiTiet.setThucDon(thucDon);
        chiTiet.setHangHoa(hangHoa);
        chiTiet.setKhoiLuong(form.getKhoiLuong());
        chiTiet.setDonViTinh(form.getDonViTinh().trim());
        return chiTietThucDonRepository.save(chiTiet);
    }

    @Override
    @Transactional
    public ChiTietThucDon update(String maThucDon, CongThucForm form) {
        ChiTietThucDon chiTiet = findById(maThucDon, form.getMaHangHoa());
        chiTiet.setKhoiLuong(form.getKhoiLuong());
        chiTiet.setDonViTinh(form.getDonViTinh().trim());
        return chiTiet;
    }

    @Override
    @Transactional
    public void delete(String maThucDon, String maHangHoa) {
        chiTietThucDonRepository.delete(findById(maThucDon, maHangHoa));
    }
}
