package tch.com.identityservice.controller.admin;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.ApiResponse;
import tch.com.identityservice.dto.request.admin.NotificationRequest;
import tch.com.identityservice.dto.request.admin.TicketResponseRequest;
import tch.com.identityservice.dto.request.admin.TicketSearchRequest;
import tch.com.identityservice.dto.response.admin.TicketDetailResponse;
import tch.com.identityservice.dto.response.admin.TicketListResponse;
import tch.com.identityservice.entity.SupportTicket;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.AppException;
import tch.com.identityservice.exception.ErrorCode;
import tch.com.identityservice.service.interfaces.AdminSupportService;

@RestController
@RequestMapping("/admin/support")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class AdminSupportController {

    AdminSupportService adminSupportService;

    @PostMapping("/tickets/search")
    public ResponseEntity<ApiResponse<TicketListResponse>> searchTickets(
            @RequestBody TicketSearchRequest request,
            @AuthenticationPrincipal User admin) {

        try {
            // Kiểm tra quyền admin
            validateAdmin(admin);

            TicketListResponse response = adminSupportService.getTickets(request);

            ApiResponse<TicketListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy danh sách yêu cầu hỗ trợ thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<TicketListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(400);
            apiResponse.setMessage("Lỗi: " + e.getMessage());
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }

    @GetMapping("/tickets/{ticketId}")
    public ResponseEntity<ApiResponse<TicketDetailResponse>> getTicketDetail(
            @PathVariable Integer ticketId,
            @AuthenticationPrincipal User admin) {

        // Kiểm tra quyền admin
        validateAdmin(admin);

        TicketDetailResponse response = adminSupportService.getTicketDetail(ticketId);

        ApiResponse<TicketDetailResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Lấy chi tiết yêu cầu hỗ trợ thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/tickets/respond")
    public ResponseEntity<ApiResponse<Void>> respondToTicket(
            @Valid @RequestBody TicketResponseRequest request,
            @AuthenticationPrincipal User admin) {

        // Kiểm tra quyền admin
        validateAdmin(admin);

        adminSupportService.respondToTicket(request, admin);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Phản hồi yêu cầu hỗ trợ thành công");

        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/tickets/{ticketId}/status")
    public ResponseEntity<ApiResponse<Void>> updateTicketStatus(
            @PathVariable Integer ticketId,
            @RequestParam SupportTicket.TicketStatus status,
            @AuthenticationPrincipal User admin) {

        // Kiểm tra quyền admin
        validateAdmin(admin);

        adminSupportService.updateTicketStatus(ticketId, status, admin);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Cập nhật trạng thái yêu cầu hỗ trợ thành công");

        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/tickets/{ticketId}/assign")
    public ResponseEntity<ApiResponse<Void>> assignTicket(
            @PathVariable Integer ticketId,
            @RequestParam Integer adminId,
            @AuthenticationPrincipal User admin) {

        // Kiểm tra quyền admin
        validateAdmin(admin);

        adminSupportService.assignTicket(ticketId, adminId, admin);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Gán yêu cầu hỗ trợ cho admin thành công");

        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/tickets/{ticketId}/priority")
    public ResponseEntity<ApiResponse<Void>> updateTicketPriority(
            @PathVariable Integer ticketId,
            @RequestParam Integer priorityLevel,
            @AuthenticationPrincipal User admin) {

        // Kiểm tra quyền admin
        validateAdmin(admin);

        adminSupportService.updateTicketPriority(ticketId, priorityLevel, admin);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Cập nhật mức độ ưu tiên yêu cầu hỗ trợ thành công");

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/notifications/send")
    public ResponseEntity<ApiResponse<Void>> sendNotification(
            @Valid @RequestBody NotificationRequest request,
            @AuthenticationPrincipal User admin) {

        // Kiểm tra quyền admin
        validateAdmin(admin);

        adminSupportService.sendNotification(request, admin);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Gửi thông báo thành công");

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/users/{userId}/history")
    public ResponseEntity<ApiResponse<TicketListResponse>> getUserSupportHistory(
            @PathVariable Integer userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User admin) {

        // Kiểm tra quyền admin
        validateAdmin(admin);

        TicketListResponse response = adminSupportService.getUserSupportHistory(userId, page, size);

        ApiResponse<TicketListResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Lấy lịch sử hỗ trợ của người dùng thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/tickets")
    public ResponseEntity<ApiResponse<TicketListResponse>> getTickets(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) SupportTicket.TicketType type,
            @RequestParam(required = false) SupportTicket.TicketStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "DESC") String sortDirection,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @AuthenticationPrincipal User admin) {

        try {
            // Kiểm tra quyền admin
            validateAdmin(admin);

            // Tạo request object từ các tham số query
            TicketSearchRequest request = TicketSearchRequest.builder()
                    .keyword(keyword)
                    .type(type)
                    .status(status)
                    .page(page)
                    .size(size)
                    .sortDirection(sortDirection)
                    .sortBy(sortBy)
                    .build();

            TicketListResponse response = adminSupportService.getTickets(request);

            ApiResponse<TicketListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(200);
            apiResponse.setMessage("Lấy danh sách yêu cầu hỗ trợ thành công");
            apiResponse.setData(response);

            return ResponseEntity.ok(apiResponse);
        } catch (Exception e) {
            ApiResponse<TicketListResponse> apiResponse = new ApiResponse<>();
            apiResponse.setCode(400);
            apiResponse.setMessage("Lỗi: " + e.getMessage());
            return ResponseEntity.badRequest().body(apiResponse);
        }
    }

    // Helper method để xác thực admin
    private void validateAdmin(User admin) {
        if (admin == null || admin.getRole() != User.UserRole.admin) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }
}