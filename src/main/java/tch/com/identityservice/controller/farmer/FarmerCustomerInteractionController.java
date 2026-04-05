package tch.com.identityservice.controller.farmer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.ApiResponse;
import tch.com.identityservice.dto.request.farmer.MessageRequest;
import tch.com.identityservice.dto.request.farmer.ReplyCommentRequest;
import tch.com.identityservice.dto.response.farmer.CustomerInteractionResponse;
import tch.com.identityservice.dto.response.farmer.CustomerListResponse;
import tch.com.identityservice.dto.response.farmer.MessageListResponse;
import tch.com.identityservice.dto.response.farmer.ReviewListResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.interfaces.FarmerCustomerInteractionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/farmer/customer-interaction")
@RequiredArgsConstructor
@Slf4j
public class FarmerCustomerInteractionController {

    private final FarmerCustomerInteractionService customerInteractionService;

    /**
     * Lấy danh sách tương tác chưa đọc/chưa trả lời
     */
    @GetMapping("/unread")
    public ResponseEntity<ApiResponse<CustomerInteractionResponse>> getUnreadInteractions(
            @AuthenticationPrincipal User farmer,
            @RequestParam(required = false) String type) { // messages, comments, all

        CustomerInteractionResponse response = customerInteractionService.getUnreadInteractions(farmer, type);

        ApiResponse<CustomerInteractionResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy danh sách tương tác chưa đọc thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Lấy danh sách tin nhắn theo khách hàng
     */
    @GetMapping("/messages")
    public ResponseEntity<ApiResponse<MessageListResponse>> getMessagesByCustomer(
            @AuthenticationPrincipal User farmer,
            @RequestParam(required = true) Integer customerId,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {

        MessageListResponse response = customerInteractionService.getMessagesByCustomer(farmer, customerId, page, size);

        ApiResponse<MessageListResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy danh sách tin nhắn thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Lấy danh sách bình luận sản phẩm
     */
    @GetMapping("/reviews")
    public ResponseEntity<ApiResponse<ReviewListResponse>> getProductReviews(
            @AuthenticationPrincipal User farmer,
            @RequestParam(required = false) Integer productId,
            @RequestParam(required = false) Boolean replied,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {

        ReviewListResponse response = customerInteractionService.getProductReviews(farmer, productId, replied, page,
                size);

        ApiResponse<ReviewListResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy danh sách bình luận sản phẩm thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Lấy danh sách khách hàng đã tương tác
     */
    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<CustomerListResponse>> getCustomers(
            @AuthenticationPrincipal User farmer,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "0") Integer page,
            @RequestParam(required = false, defaultValue = "20") Integer size) {

        CustomerListResponse response = customerInteractionService.getCustomers(farmer, keyword, page, size);

        ApiResponse<CustomerListResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Lấy danh sách khách hàng thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Gửi tin nhắn mới cho khách hàng
     */
    @PostMapping("/send-message")
    public ResponseEntity<ApiResponse<Void>> sendMessage(
            @AuthenticationPrincipal User farmer,
            @Valid @RequestBody MessageRequest request) {

        customerInteractionService.sendMessage(farmer, request);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Gửi tin nhắn thành công");

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Phản hồi bình luận sản phẩm
     */
    @PostMapping("/reply-review")
    public ResponseEntity<ApiResponse<Void>> replyReview(
            @AuthenticationPrincipal User farmer,
            @Valid @RequestBody ReplyCommentRequest request) {

        customerInteractionService.replyReview(farmer, request);

        ApiResponse<Void> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Phản hồi bình luận thành công");

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Đánh dấu tin nhắn đã đọc
     */
    @PostMapping("/mark-read/{messageId}")
    public ResponseEntity<ApiResponse<Boolean>> markMessageAsRead(
            @AuthenticationPrincipal User farmer,
            @PathVariable Integer messageId) {

        Boolean result = customerInteractionService.markMessageAsRead(farmer, messageId);

        ApiResponse<Boolean> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Đánh dấu tin nhắn đã đọc thành công");
        apiResponse.setData(result);

        return ResponseEntity.ok(apiResponse);
    }

    /**
     * Đánh dấu tất cả tin nhắn từ khách hàng đã đọc
     */
    @PostMapping("/mark-all-read/{customerId}")
    public ResponseEntity<ApiResponse<Boolean>> markAllMessagesAsRead(
            @AuthenticationPrincipal User farmer,
            @PathVariable Integer customerId) {

        Boolean result = customerInteractionService.markAllMessagesAsRead(farmer, customerId);

        ApiResponse<Boolean> apiResponse = new ApiResponse<>();
        apiResponse.setCode(HttpStatus.OK.value());
        apiResponse.setMessage("Đánh dấu tất cả tin nhắn đã đọc thành công");
        apiResponse.setData(result);

        return ResponseEntity.ok(apiResponse);
    }
}