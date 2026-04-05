package tch.com.identityservice.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tch.com.identityservice.entity.BlacklistedToken;
import tch.com.identityservice.repository.BlacklistedTokenRepository;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TokenCleanupScheduler {

    private final BlacklistedTokenRepository blacklistedTokenRepository;

    // Chạy mỗi ngày lúc 2 giờ sáng
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupExpiredTokens() {
        log.info("Bắt đầu dọn dẹp token hết hạn");

        LocalDateTime now = LocalDateTime.now();
        List<BlacklistedToken> expiredTokens = blacklistedTokenRepository.findExpiredTokens(now);

        if (!expiredTokens.isEmpty()) {
            blacklistedTokenRepository.deleteAll(expiredTokens);
            log.info("Đã xóa {} token hết hạn", expiredTokens.size());
        } else {
            log.info("Không có token hết hạn cần xóa");
        }
    }
}