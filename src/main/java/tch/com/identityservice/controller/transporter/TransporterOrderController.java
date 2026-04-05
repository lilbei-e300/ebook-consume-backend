package tch.com.identityservice.controller.transporter;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.transporter.UpdateTransportStatusRequest;
import tch.com.identityservice.dto.response.transporter.OrderDetailResponse;
import tch.com.identityservice.service.TransporterOrderService;

import java.util.List;

@RestController
@RequestMapping("/transporter/orders")
@RequiredArgsConstructor
public class TransporterOrderController {

    private final TransporterOrderService transporterOrderService;

    @GetMapping
    public ResponseEntity<List<OrderDetailResponse>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(transporterOrderService.getAllOrders(status, page, size));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailResponse> getOrderDetail(@PathVariable Integer orderId) {
        return ResponseEntity.ok(transporterOrderService.getOrderDetail(orderId));
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderDetailResponse> updateTransportStatus(
            @PathVariable Integer orderId,
            @Valid @RequestBody UpdateTransportStatusRequest request) {
        request.setOrderId(orderId);
        return ResponseEntity.ok(transporterOrderService.updateTransportStatus(request));
    }
}