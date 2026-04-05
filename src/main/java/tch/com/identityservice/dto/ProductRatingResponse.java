package tch.com.identityservice.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ProductRatingResponse {
    private Integer id;
    private Integer userId;
    private Integer productId;
    private Integer orderId;
    private Integer rating;
    private String comment;
    private List<String> imageUrls;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean isApproved;
}