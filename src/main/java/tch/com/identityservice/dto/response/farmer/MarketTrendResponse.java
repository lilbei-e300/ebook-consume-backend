package tch.com.identityservice.dto.response.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketTrendResponse {
    // Thông tin giai đoạn phân tích
    private LocalDate startDate;
    private LocalDate endDate;
    private String period; // day, week, month, year

    // Xu hướng sản phẩm
    private List<ProductTrend> topTrendingProducts;
    private List<ProductTrend> decliningProducts;

    // Xu hướng thị trường theo thời gian
    private Map<String, List<ProductDemand>> seasonalDemand; // key: mùa/quý, value: nhu cầu theo sản phẩm
    private Map<String, BigDecimal> priceFluctuation; // key: thời gian, value: giá trung bình

    // Dự báo thị trường
    private Map<String, MarketForecast> marketForecast; // key: sản phẩm, value: dự báo

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductTrend {
        private Integer productId;
        private String productName;
        private String imageUrl;
        private Integer soldQuantity;
        private BigDecimal revenue;
        private BigDecimal growthRate; // % tăng trưởng so với kỳ trước
        private List<PricePoint> priceHistory; // lịch sử giá
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PricePoint {
        private String date;
        private BigDecimal price;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductDemand {
        private Integer productId;
        private String productName;
        private Integer demandQuantity;
        private BigDecimal averagePrice;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MarketForecast {
        private String productName;
        private BigDecimal predictedDemand;
        private BigDecimal predictedPrice;
        private String recommendation; // Gợi ý: tăng/giảm sản xuất
    }
}