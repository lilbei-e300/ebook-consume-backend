package tch.com.identityservice.dto.response.consumer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO chứa thông tin chi tiết của sản phẩm
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDetailResponse {
    // Thông tin sản phẩm
    private Integer id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String category;
    private String originInfo;
    private List<String> imageUrls;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isAvailable;

    // Thông tin đánh giá
    private Double averageRating;
    private Long totalReviews;
    private List<ReviewSummary> reviews;

    // Thông tin nông dân
    private FarmerInfo farmer;

    // Sản phẩm gợi ý
    private List<RelatedProduct> relatedProducts;

    /**
     * Thông tin đánh giá sản phẩm
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReviewSummary {
        private Integer id;
        private String consumerName;
        private String consumerAvatar;
        private Integer rating;
        private String comment;
        private LocalDateTime createdAt;
        private FarmerReply farmerReply;
    }

    /**
     * Phản hồi của nông dân với đánh giá
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FarmerReply {
        private String content;
        private LocalDateTime repliedAt;
        private boolean isHighlighted;
    }

    /**
     * Thông tin nông dân
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FarmerInfo {
        private Integer id;
        private String fullName;
        private String farmName;
        private String farmAddress;
        private String certification;
        private String bio;
        private String imageUrl;
        private Double averageRating;
        private Long totalProducts;
    }

    /**
     * Sản phẩm liên quan
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RelatedProduct {
        private Integer id;
        private String name;
        private BigDecimal price;
        private String category;
        private String imageUrl;
        private Double averageRating;
    }
}