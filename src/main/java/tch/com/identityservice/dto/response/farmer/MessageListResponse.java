package tch.com.identityservice.dto.response.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageListResponse {
    private List<MessageResponse> messages;
    private long totalUnread;
    private long totalMessages;
    private int currentPage;
    private int totalPages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MessageResponse {
        private Integer id;
        private Integer senderId;
        private String senderName;
        private String senderAvatar;
        private String content;
        private String imageUrl;
        private LocalDateTime sentAt;
        private Boolean isRead;
        private Boolean isFarmerMessage;
    }
}