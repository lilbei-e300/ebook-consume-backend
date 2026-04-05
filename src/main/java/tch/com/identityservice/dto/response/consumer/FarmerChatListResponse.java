package tch.com.identityservice.dto.response.consumer;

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
public class FarmerChatListResponse {
    private List<FarmerChatItem> farmers;
    private long totalUnread;
    private long totalFarmers;
    private int currentPage;
    private int totalPages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FarmerChatItem {
        private Long id;
        private String fullName;
        private String avatarUrl;
        private String farmName;
        private String lastMessage;
        private LocalDateTime lastMessageTime;
        private Boolean isRead;
        private Long unreadCount;
    }
}