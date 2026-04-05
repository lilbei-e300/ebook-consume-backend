package tch.com.identityservice.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Integer id;
    private String orderCode;
    private String qrCode; // Base64 encoded QR code image
    private String consumerName;
    private String farmerName;
    private String farmName;
    private String farmAddress;
    private BigDecimal totalAmount;
    private String status;
    private String shippingAddress;
    private String phone;
    private List<OrderItemResponse> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemResponse {
        private Integer id;
        private String productName;
        private String productImage;
        private String originInfo; // Thông tin nguồn gốc sản phẩm
        private Integer quantity;
        private BigDecimal price;
        private BigDecimal subTotal;
    }
}