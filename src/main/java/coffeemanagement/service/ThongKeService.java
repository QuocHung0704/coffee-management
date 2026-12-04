package coffeemanagement.service;

import coffeemanagement.dto.ThongKeView;

import java.time.LocalDate;

public interface ThongKeService {

    ThongKeView thongKe(LocalDate tuNgay, LocalDate denNgay);
}
