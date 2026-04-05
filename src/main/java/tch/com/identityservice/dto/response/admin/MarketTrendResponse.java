package tch.com.identityservice.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarketTrendResponse {
    // Sản phẩm bán chạy
    private List<TopProductData> topProducts;

    // Xu hướng theo mùa
    private List<SeasonalTrendData> seasonalTrends;

    // Xu hướng theo danh mục
    private List<CategoryTrendData> categoryTrends;

    // Dự báo
    private List<ForecastData> forecasts;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopProductData {
        private Integer productId;
        private String productName;
        private Long quantitySold;
        private BigDecimal revenue;
        private Double growthRate;
        private String category;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SeasonalTrendData {
        private String period;
        private String popularCategory;
        private Long quantitySold;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryTrendData {
        private String category;
        private Long quantitySold;
        private BigDecimal revenue;
        private Double growthRate;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ForecastData {
        private String forecastPeriod;
        private BigDecimal estimatedRevenue;
        private String popularCategory;
        private Double confidence;
    }
}