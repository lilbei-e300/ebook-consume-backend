package tch.com.identityservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.ApiResponse;
import tch.com.identityservice.dto.request.user.CreateTicketRequest;
import tch.com.identityservice.dto.request.user.TicketReplyRequest;
import tch.com.identityservice.dto.response.user.NotificationListResponse;
import tch.com.identityservice.dto.response.user.TicketDetailResponse;
import tch.com.identityservice.dto.response.user.TicketListResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.interfaces.UserSupportService;

@RestController
@RequestMapping("/support")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class UserSupportController {

    UserSupportService userSupportService;

    @PostMapping("/tickets")
    public ResponseEntity<ApiResponse<Void>> createTicket(
            @Valid @RequestBody CreateTicketRequest request,
            @AuthenticationPrincipal User user) {

        userSupportService.createTicket(request, user);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Tạo yêu cầu hỗ trợ thành công");

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/tickets")
    public ResponseEntity<ApiResponse<TicketListResponse>> getUserTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User user) {

        TicketListResponse response = userSupportService.getUserTickets(user, page, size);

        ApiResponse<TicketListResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Lấy danh sách yêu cầu hỗ trợ thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/tickets/{ticketId}")
    public ResponseEntity<ApiResponse<TicketDetailResponse>> getTicketDetail(
            @PathVariable Integer ticketId,
            @AuthenticationPrincipal User user) {

        TicketDetailResponse response = userSupportService.getTicketDetail(ticketId, user);

        ApiResponse<TicketDetailResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Lấy chi tiết yêu cầu hỗ trợ thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    @PostMapping("/tickets/reply")
    public ResponseEntity<ApiResponse<Void>> replyToTicket(
            @Valid @RequestBody TicketReplyRequest request,
            @AuthenticationPrincipal User user) {

        userSupportService.replyToTicket(request, user);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Phản hồi yêu cầu hỗ trợ thành công");

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/notifications")
    public ResponseEntity<ApiResponse<NotificationListResponse>> getUserNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal User user) {

        NotificationListResponse response = userSupportService.getUserNotifications(user, page, size);

        ApiResponse<NotificationListResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Lấy danh sách thông báo thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    @PutMapping("/notifications/{notificationId}/read")
    public ResponseEntity<ApiResponse<Void>> markNotificationAsRead(
            @PathVariable Integer notificationId,
            @AuthenticationPrincipal User user) {

        userSupportService.markNotificationAsRead(notificationId, user);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Đánh dấu thông báo đã đọc thành công");

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadNotificationCount(
            @AuthenticationPrincipal User user) {

        Long count = userSupportService.getUnreadNotificationCount(user);

        ApiResponse<Long> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Lấy số lượng thông báo chưa đọc thành công");
        apiResponse.setData(count);

        return ResponseEntity.ok(apiResponse);
    }
}