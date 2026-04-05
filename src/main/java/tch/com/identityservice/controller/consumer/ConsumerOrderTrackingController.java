package tch.com.identityservice.controller.consumer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.order.CancelOrderRequest;
import tch.com.identityservice.dto.order.OrderListDto;
import tch.com.identityservice.dto.order.OrderTrackingDto;
import tch.com.identityservice.dto.response.ApiResponse;
import tch.com.identityservice.entity.Order;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.OrderTrackingService;

/**
 * Controller để xử lý các request theo dõi đơn hàng của người tiêu dùng
 */
@RestController
@RequestMapping("/track")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Consumer Order Tracking API", description = "API để theo dõi đơn hàng của người tiêu dùng")
public class ConsumerOrderTrackingController {

    private final OrderTrackingService orderTrackingService;

    /**
     * Lấy danh sách đơn hàng của người tiêu dùng
     */
    @GetMapping("/orders")
    @Operation(summary = "Lấy danh sách đơn hàng của người tiêu dùng", description = "Lấy danh sách đơn hàng của người tiêu dùng đã đăng nhập, có thể lọc theo trạng thái và từ khóa")
    public ResponseEntity<ApiResponse<OrderListDto.OrderListResponse>> getConsumerOrders(
            @AuthenticationPrincipal User user,
            @RequestParam(value = "status", required = false) String statusStr,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {

        // Convert status string to enum if provided
        Order.OrderStatus status = null;
        if (statusStr != null && !statusStr.isEmpty()) {
            try {
                status = Order.OrderStatus.valueOf(statusStr.toLowerCase());
            } catch (IllegalArgumentException e) {
                log.warn("Invalid status: {}", statusStr);
                // Ignore invalid status
            }
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        OrderListDto.OrderListResponse orders = orderTrackingService.getConsumerOrders(user, status, keyword, pageable);

        return ResponseEntity.ok(ApiResponse.success(orders, "Lấy danh sách đơn hàng thành công"));
    }

    /**
     * Lấy thông tin chi tiết của một đơn hàng
     */
    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Lấy thông tin chi tiết của một đơn hàng", description = "Lấy thông tin chi tiết của một đơn hàng bao gồm các sản phẩm và trạng thái vận chuyển")
    public ResponseEntity<ApiResponse<OrderTrackingDto>> getOrderDetails(
            @AuthenticationPrincipal User user,
            @PathVariable Integer orderId) {

        OrderTrackingDto orderDetails = orderTrackingService.getOrderDetails(user, orderId);

        return ResponseEntity.ok(ApiResponse.success(orderDetails, "Lấy thông tin chi tiết đơn hàng thành công"));
    }

    /**
     * Hủy đơn hàng
     */
    @PostMapping("/orders/{orderId}/cancel")
    @Operation(summary = "Hủy đơn hàng", description = "Hủy đơn hàng nếu vẫn còn trong thời gian cho phép (pending hoặc confirmed + trong 10 phút)")
    public ResponseEntity<ApiResponse<OrderTrackingDto>> cancelOrder(
            @AuthenticationPrincipal User user,
            @PathVariable Integer orderId,
            @Valid @RequestBody CancelOrderRequest request) {

        OrderTrackingDto cancelledOrder = orderTrackingService.cancelOrder(user, orderId, request);

        return ResponseEntity.ok(ApiResponse.success(cancelledOrder, "Hủy đơn hàng thành công"));
    }

    /**
     * Lấy danh sách đơn hàng đang hoạt động
     */
    @GetMapping("/active-orders")
    @Operation(summary = "Lấy danh sách đơn hàng đang hoạt động", description = "Lấy danh sách đơn hàng đang hoạt động (chưa hoàn thành hoặc hủy)")
    public ResponseEntity<ApiResponse<OrderListDto.OrderListResponse>> getActiveOrders(
            @AuthenticationPrincipal User user,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        OrderListDto.OrderListResponse orders = orderTrackingService.getActiveOrders(user, pageable);

        return ResponseEntity.ok(ApiResponse.success(orders, "Lấy danh sách đơn hàng đang hoạt động thành công"));
    }

    /**
     * Lấy lịch sử đơn hàng
     */
    @GetMapping("/order-history")
    @Operation(summary = "Lấy lịch sử đơn hàng", description = "Lấy lịch sử đơn hàng (đã hoàn thành hoặc đã hủy)")
    public ResponseEntity<ApiResponse<OrderListDto.OrderListResponse>> getOrderHistory(
            @AuthenticationPrincipal User user,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        OrderListDto.OrderListResponse orders = orderTrackingService.getOrderHistory(user, pageable);

        return ResponseEntity.ok(ApiResponse.success(orders, "Lấy lịch sử đơn hàng thành công"));
    }
}