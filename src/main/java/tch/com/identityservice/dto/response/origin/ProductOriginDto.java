package tch.com.identityservice.dto.response.origin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO cho thông tin nguồn gốc sản phẩm
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOriginDto {
    private Integer productId;
    private String productName;
    private String productCategory;
    private String imageUrl;

    // Thông tin nguồn gốc
    private String originInfo;
    private String farmingArea;
    private String certification; // VietGAP, hữu cơ, v.v.
    private LocalDateTime plantingDate;
    private LocalDateTime harvestDate;

    // Thông tin nông dân
    private Integer farmerId;
    private String farmerName;
    private String farmName;
    private String farmAddress;
    private String farmerDescription;
    private String farmerImageUrl;

    // Thông tin hành trình sản phẩm
    private List<ProductJourneyDto> journey = new ArrayList<>();

    /**
     * DTO cho hành trình sản phẩm
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductJourneyDto {
        private String stage; // Trồng trọt, Thu hoạch, Đóng gói, Vận chuyển, Đến tay người dùng
        private String description;
        private LocalDateTime timestamp;
        private List<String> imageUrls;
        private String location;
    }
}