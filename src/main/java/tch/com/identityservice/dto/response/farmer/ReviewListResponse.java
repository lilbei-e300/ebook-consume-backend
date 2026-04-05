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
public class ReviewListResponse {
    private List<ReviewResponse> reviews;
    private long totalUnreplied;
    private long totalReviews;
    private int currentPage;
    private int totalPages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReviewResponse {
        private Integer id;
        private Integer customerId;
        private String customerName;
        private String customerAvatar;
        private Integer orderId;
        private Integer rating;
        private String comment;
        private LocalDateTime reviewDate;
        private Integer productId;
        private String productName;
        private String productImage;
        private ReviewReplyResponse reply;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReviewReplyResponse {
        private Integer id;
        private String replyContent;
        private LocalDateTime repliedAt;
        private Boolean isHighlighted;
    }
}