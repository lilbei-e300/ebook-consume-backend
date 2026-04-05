package tch.com.identityservice.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class ProductRatingRequest {
    @NotNull(message = "Product ID is required")
    private Integer productId;

    @NotNull(message = "Order ID is required")
    private Integer orderId;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    @Size(max = 500, message = "Comment must not exceed 500 characters")
    private String comment;

    @Size(max = 3, message = "Maximum 3 images allowed")
    private List<String> imageUrls;
}