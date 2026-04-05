package tch.com.identityservice.controller.farmer;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.ApiResponse;
import tch.com.identityservice.dto.request.farmer.OrderConfirmDeliveryRequest;
import tch.com.identityservice.dto.request.farmer.OrderFilterRequest;
import tch.com.identityservice.dto.response.farmer.OrderDetailResponse;
import tch.com.identityservice.dto.response.farmer.OrderListResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.interfaces.FarmerOrderService;
import tch.com.identityservice.service.interfaces.FarmerOrderService.OrderCountSummary;

@RestController
@RequestMapping("/farmer/orders")
@RequiredArgsConstructor
@Slf4j
public class FarmerOrderController {

    private final FarmerOrderService farmerOrderService;

    /**
     * Lấy danh sách đơn hàng của nông dân, hỗ trợ lọc và phân trang
     */
    @GetMapping
    public ResponseEntity<ApiResponse<OrderListResponse>> getOrders(
            @AuthenticationPrincipal User farmer,
            @RequestParam(required = false) String orderCode,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Boolean isHistory,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {

        OrderFilterRequest filterRequest = OrderFilterRequest.builder()
                .orderCode(orderCode)
                .status(status != null && !status.isEmpty()
                        ? Enum.valueOf(tch.com.identityservice.entity.Order.OrderStatus.class, status)
                        : null)
                .isHistory(isHistory)
                .keyword(keyword)
                .page(page)
                .size(size)
                .build();

        OrderListResponse response = farmerOrderService.getOrders(farmer, filterRequest);

        ApiResponse<OrderListResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy danh sách đơn hàng thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Lấy chi tiết đơn hàng
     */
    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> getOrderDetail(
            @AuthenticationPrincipal User farmer,
            @PathVariable Integer orderId) {

        OrderDetailResponse response = farmerOrderService.getOrderDetail(farmer, orderId);

        ApiResponse<OrderDetailResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy thông tin chi tiết đơn hàng thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Lấy thông tin vận chuyển của đơn hàng
     */
    @GetMapping("/{orderId}/transport")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> getOrderTransportDetail(
            @AuthenticationPrincipal User farmer,
            @PathVariable Integer orderId) {

        OrderDetailResponse response = farmerOrderService.getOrderTransportDetail(farmer, orderId);

        ApiResponse<OrderDetailResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy thông tin vận chuyển đơn hàng thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Xác nhận đơn hàng đã giao thành công
     */
    @PostMapping("/confirm-delivery")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> confirmOrderDelivery(
            @AuthenticationPrincipal User farmer,
            @Valid @RequestBody OrderConfirmDeliveryRequest request) {

        OrderDetailResponse response = farmerOrderService.confirmOrderDelivery(farmer, request);

        ApiResponse<OrderDetailResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Xác nhận giao hàng thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Lấy số lượng đơn hàng theo từng trạng thái
     */
    @GetMapping("/counts")
    public ResponseEntity<ApiResponse<OrderCountSummary>> getOrderCounts(
            @AuthenticationPrincipal User farmer) {

        OrderCountSummary response = farmerOrderService.getOrderCounts(farmer);

        ApiResponse<OrderCountSummary> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy số lượng đơn hàng theo trạng thái thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }
}