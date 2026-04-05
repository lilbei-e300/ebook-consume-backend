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
public class CustomerInteractionResponse {
    private Long totalUnreadMessages;
    private Long totalUnrepliedReviews;
    private List<RecentInteraction> recentInteractions;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentInteraction {
        private String type; // "message" hoặc "review"
        private Integer id; // messageId hoặc reviewId
        private Integer customerId;
        private String customerName;
        private String customerAvatar;
        private String content;
        private LocalDateTime timestamp;
        private Integer relatedEntityId; // orderId hoặc productId
        private String relatedEntityName; // orderCode hoặc productName
        private String status; // "unread", "read", "replied"
    }
}