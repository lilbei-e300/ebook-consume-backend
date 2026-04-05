package tch.com.identityservice.dto.response.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.User.AccountStatus;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FarmerProfileResponse {
    private Integer id;
    private String username;
    private String email;
    private String fullName;
    private String phone;
    private String address;
    private String farmName;
    private String farmAddress;
    private String certification;
    private String bio;
    private String imageUrl; // URL ảnh đại diện
    private AccountStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private ProfileStatistics statistics;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProfileStatistics {
        private Long totalProducts;
        private Long totalOrders;
        private Long totalReviews;
        private Double averageRating;
    }
}