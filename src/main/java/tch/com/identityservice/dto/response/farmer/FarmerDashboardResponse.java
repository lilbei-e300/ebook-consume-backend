package tch.com.identityservice.dto.response.farmer;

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
public class FarmerDashboardResponse {
    private BigDecimal totalRevenue; // Tổng doanh thu
    private Integer totalOrders; // Tổng số đơn hàng
    private Integer totalProducts; // Tổng số sản phẩm
    private Integer totalCustomers; // Tổng số khách hàng
    private List<RecentOrderDTO> recentOrders; // Danh sách đơn hàng gần đây
    private List<TopProductDTO> topProducts; // Danh sách sản phẩm bán chạy
    private List<RevenueByMonthDTO> revenueByMonth; // Doanh thu theo tháng

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecentOrderDTO {
        private String orderId;
        private String customerName;
        private BigDecimal totalAmount;
        private String status;
        private String createdAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopProductDTO {
        private String productId;
        private String productName;
        private Integer quantitySold;
        private BigDecimal revenue;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RevenueByMonthDTO {
        private String month;
        private BigDecimal revenue;
    }
}