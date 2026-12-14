package coffeemanagement.config;

import coffeemanagement.service.BanHangService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class DonBanQuaNgayScheduler {

    private final BanHangService banHangService;

    @EventListener(ApplicationReadyEvent.class)
    public void donBanKhiKhoiDong() {
        banHangService.donBanQuaNgay();
    }

    @Scheduled(cron = "0 0 0 * * *")
    public void donBanLucNuaDem() {
        banHangService.donBanQuaNgay();
    }
}
