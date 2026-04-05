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
public class DashboardSummaryResponse {
    // Thống kê doanh số và đơn hàng
    private SalesSummary salesSummary;

    // Thống kê người dùng
    private UserSummary userSummary;

    // Thống kê sản phẩm
    private ProductSummary productSummary;

    // Thông tin cần chú ý (cảnh báo, thông báo)
    private List<AlertInfo> alerts;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SalesSummary {
        // Tổng doanh thu
        private BigDecimal totalRevenue;

        // Tỷ lệ tăng trưởng doanh thu (%)
        private Double revenueGrowth;

        // Tổng số đơn hàng
        private Long totalOrders;

        // Tỷ lệ tăng trưởng đơn hàng (%)
        private Double orderGrowth;

        // Giá trị đơn hàng trung bình
        private BigDecimal averageOrderValue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserSummary {
        // Tổng số người dùng
        private Long totalUsers;

        // Số người dùng mới
        private Long newUsers;

        // Số người dùng hoạt động
        private Long activeUsers;

        // Thống kê theo loại người dùng
        private Long farmerCount;
        private Long consumerCount;
        private Long transporterCount;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductSummary {
        // Tổng số sản phẩm
        private Long totalProducts;

        // Sản phẩm mới
        private Long newProducts;

        // Sản phẩm chờ duyệt
        private Long pendingProducts;

        // Sản phẩm đã duyệt
        private Long approvedProducts;

        // Sản phẩm bị từ chối
        private Long rejectedProducts;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AlertInfo {
        // Loại cảnh báo (info, warning, error)
        private String type;

        // Nội dung cảnh báo
        private String message;

        // Thời gian cảnh báo
        private String timestamp;

        // Mức độ ưu tiên (low, medium, high)
        private String priority;
    }
}