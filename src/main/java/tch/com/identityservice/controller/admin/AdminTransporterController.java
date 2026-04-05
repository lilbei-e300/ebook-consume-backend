package tch.com.identityservice.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.admin.TransporterAllocationRequest;
import tch.com.identityservice.dto.request.admin.TransporterFilterRequest;
import tch.com.identityservice.dto.request.admin.TransporterReviewRequest;
import tch.com.identityservice.dto.request.admin.TransporterUpdateRequest;
import tch.com.identityservice.dto.response.admin.OrderDeliveryStatusResponse;
import tch.com.identityservice.dto.response.admin.TransporterDetailResponse;
import tch.com.identityservice.dto.response.admin.TransporterListResponse;
import tch.com.identityservice.service.interfaces.AdminTransporterService;

import java.util.List;

@RestController
@RequestMapping("/admin/transporters")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@PreAuthorize("hasRole('ADMIN')")
public class AdminTransporterController {

    AdminTransporterService adminTransporterService;

    @PostMapping("/list")
    public ResponseEntity<TransporterListResponse> getTransporters(
            @RequestBody TransporterFilterRequest filterRequest) {
        return ResponseEntity.ok(adminTransporterService.getTransporters(filterRequest));
    }

    @GetMapping("/{transporterId}")
    public ResponseEntity<TransporterDetailResponse> getTransporterDetail(@PathVariable Integer transporterId) {
        return ResponseEntity.ok(adminTransporterService.getTransporterDetail(transporterId));
    }

    @PutMapping("/update")
    public ResponseEntity<TransporterDetailResponse> updateTransporter(
            @Valid @RequestBody TransporterUpdateRequest updateRequest) {
        return ResponseEntity.ok(adminTransporterService.updateTransporter(updateRequest));
    }

    @PostMapping("/allocate")
    public ResponseEntity<TransporterDetailResponse> allocateOrderToTransporter(
            @Valid @RequestBody TransporterAllocationRequest allocationRequest) {
        return ResponseEntity.ok(adminTransporterService.allocateOrderToTransporter(allocationRequest));
    }

    @PostMapping("/review")
    public ResponseEntity<Long> reviewTransporter(@Valid @RequestBody TransporterReviewRequest reviewRequest) {
        Long reviewId = adminTransporterService.reviewTransporter(reviewRequest);
        return ResponseEntity.ok(reviewId);
    }

    @GetMapping("/order-status/{orderId}")
    public ResponseEntity<OrderDeliveryStatusResponse> getOrderDeliveryStatus(@PathVariable Integer orderId) {
        return ResponseEntity.ok(adminTransporterService.getOrderDeliveryStatus(orderId));
    }

    @GetMapping("/{transporterId}/delivery-history")
    public ResponseEntity<List<OrderDeliveryStatusResponse>> getTransporterDeliveryHistory(
            @PathVariable Integer transporterId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminTransporterService.getTransporterDeliveryHistory(transporterId, page, size));
    }

    @GetMapping("/top-rated")
    public ResponseEntity<List<TransporterListResponse.TransporterSummary>> getTopRatedTransporters(
            @RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(adminTransporterService.getTopRatedTransporters(limit));
    }

    @GetMapping("/available")
    public ResponseEntity<List<TransporterListResponse.TransporterSummary>> getAvailableTransportersByArea(
            @RequestParam(required = false) String serviceArea) {
        return ResponseEntity.ok(adminTransporterService.getAvailableTransportersByArea(serviceArea));
    }
}