package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tch.com.identityservice.entity.Notification;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.repository.NotificationRepository;
import tch.com.identityservice.service.interfaces.NotificationService;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@Slf4j
public class NotificationServiceImpl implements NotificationService {

    NotificationRepository notificationRepository;

    @Override
    public void sendNotification(User from, User to, String title, String message) {
        try {
            Notification notification = Notification.builder()
                    .user(to)
                    .title("Thông báo hệ thống")
                    .content("Đã xảy ra lỗi khi xử lý yêu cầu của bạn")
                    .type(Notification.NotificationType.system)
                    .build();

            notificationRepository.save(notification);

            log.info("Đã gửi thông báo từ {} tới {}: {}",
                    from.getUsername(), to.getUsername(), title);
        } catch (Exception e) {
            log.error("Lỗi khi gửi thông báo: {}", e.getMessage());
        }
    }
}