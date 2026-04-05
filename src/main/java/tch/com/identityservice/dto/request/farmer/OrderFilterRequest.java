package tch.com.identityservice.dto.request.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.Order.OrderStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderFilterRequest {
    private String orderCode;
    private OrderStatus status;
    private Boolean isHistory; // true = lịch sử (đã hoàn thành hoặc hủy), false = đang xử lý
    private String keyword; // Tìm kiếm theo tên người tiêu dùng
    private Integer page;
    private Integer size;
}