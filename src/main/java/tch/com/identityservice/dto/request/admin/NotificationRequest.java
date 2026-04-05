package tch.com.identityservice.dto.request.admin;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.Notification.NotificationType;
import tch.com.identityservice.entity.User.UserRole;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationRequest {

    @NotBlank(message = "Tiêu đề không được để trống")
    private String title;

    @NotBlank(message = "Nội dung không được để trống")
    private String content;

    private NotificationType type = NotificationType.system;

    private List<Integer> userIds; // Danh sách ID người dùng cụ thể (nếu có)

    private UserRole targetRole; // Nhóm người dùng nhận thông báo (nếu gửi cho cả nhóm)

    private boolean sendToAll = false; // Gửi cho tất cả người dùng

    private boolean sendEmail = true; // Gửi email kèm theo
}