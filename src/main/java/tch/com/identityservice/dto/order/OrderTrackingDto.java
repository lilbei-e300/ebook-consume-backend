package tch.com.identityservice.dto.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO để hiển thị thông tin chi tiết về theo dõi đơn hàng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderTrackingDto {
    private Integer id;
    private String orderNumber; // Mã đơn hàng hiển thị cho người dùng (có thể là "ORD-" + id)
    private String status; // pending, confirmed, shipping, delivered, cancelled
    private String statusDescription; // Mô tả trạng thái bằng tiếng Việt
    private BigDecimal totalAmount;
    private String shippingAddress;
    private String consumerPhone;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Thông tin về nông dân
    private Integer farmerId;
    private String farmerName;
    private String farmName;
    private String farmerPhone;

    // Thông tin vận chuyển
    private Integer transporterId;
    private String transporterName;
    private String transporterPhone;
    private String currentLocation; // Vị trí hiện tại của đơn hàng (nếu có)
    private LocalDateTime estimatedDeliveryTime; // Thời gian dự kiến giao hàng (nếu có)

    // Danh sách cập nhật vận chuyển
    private List<TransportUpdateDto> transportUpdates = new ArrayList<>();

    // Danh sách sản phẩm trong đơn hàng
    private List<OrderItemDto> items = new ArrayList<>();

    // Cờ kiểm tra xem đơn hàng có thể hủy không
    private boolean canCancel;

    /**
     * DTO cho cập nhật vận chuyển
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransportUpdateDto {
        private Integer id;
        private String status; // shipping, delivered, issue_reported
        private String statusDescription; // Mô tả trạng thái bằng tiếng Việt
        private LocalDateTime updateTime;
        private String transporterName;
        private String issueDescription; // Mô tả vấn đề (nếu có)
        private String issueImages; // URL hình ảnh vấn đề (nếu có)
    }

    /**
     * DTO cho item trong đơn hàng
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemDto {
        private Integer id;
        private Integer productId;
        private String productName;
        private String productImage; // URL hình ảnh sản phẩm
        private Integer quantity;
        private BigDecimal price;
        private BigDecimal subtotal; // price * quantity
    }
}