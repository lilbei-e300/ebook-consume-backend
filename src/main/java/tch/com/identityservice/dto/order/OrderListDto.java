package tch.com.identityservice.dto.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO để hiển thị thông tin tóm tắt về đơn hàng trong danh sách
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderListDto {
    private Integer id;
    private String orderNumber; // Mã đơn hàng hiển thị cho người dùng (có thể là "ORD-" + id)
    private String status; // pending, confirmed, shipping, delivered, cancelled
    private String statusDescription; // Mô tả trạng thái bằng tiếng Việt
    private BigDecimal totalAmount;
    private int itemCount; // Số lượng sản phẩm trong đơn hàng
    private String primaryProductName; // Tên sản phẩm chính trong đơn hàng
    private String primaryProductImage; // Hình ảnh sản phẩm chính
    private String farmerName; // Tên nông dân
    private String farmName; // Tên trang trại
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean canCancel; // Có thể hủy đơn hàng không

    /**
     * DTO phản hồi cho danh sách đơn hàng có phân trang
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderListResponse {
        private List<OrderListDto> orders;
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
        private boolean hasNext;
        private boolean hasPrevious;

        // Thống kê số lượng đơn hàng theo trạng thái
        private long pendingCount; // Số đơn hàng đang chờ xử lý
        private long confirmedCount; // Số đơn hàng đã xác nhận
        private long shippingCount; // Số đơn hàng đang giao
        private long deliveredCount; // Số đơn hàng đã giao
        private long cancelledCount; // Số đơn hàng đã hủy
    }
}