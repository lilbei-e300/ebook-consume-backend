package tch.com.identityservice.controller.consumer;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.consumer.SendMessageRequest;
import tch.com.identityservice.dto.response.consumer.FarmerResponse;
import tch.com.identityservice.dto.response.consumer.MessageResponse;
import tch.com.identityservice.dto.response.consumer.FarmerChatListResponse;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.FarmerInteractionService;

@RestController
@RequestMapping("/consumer/farmers")
@RequiredArgsConstructor
public class ConsumerFarmerInteractionController {
    private final FarmerInteractionService farmerInteractionService;

    @PostMapping("/{farmerId}/messages")
    public ResponseEntity<MessageResponse> sendMessage(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long farmerId,
            @Valid @RequestBody SendMessageRequest request) {
        Long consumerId = ((User) userDetails).getId().longValue();
        return ResponseEntity.ok(farmerInteractionService.sendMessage(consumerId, farmerId, request));
    }

    @GetMapping("/{farmerId}/messages")
    public ResponseEntity<Page<MessageResponse>> getConversation(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long farmerId,
            Pageable pageable) {
        Long consumerId = ((User) userDetails).getId().longValue();
        return ResponseEntity.ok(farmerInteractionService.getConversation(consumerId, farmerId, pageable));
    }

    @GetMapping("/{farmerId}")
    public ResponseEntity<FarmerResponse> getFarmerInfo(@PathVariable Long farmerId) {
        return ResponseEntity.ok(farmerInteractionService.getFarmerInfo(farmerId));
    }

    @GetMapping("/{farmerId}/messages/unread")
    public ResponseEntity<Long> getUnreadMessageCount(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long farmerId) {
        Long consumerId = ((User) userDetails).getId().longValue();
        return ResponseEntity.ok(farmerInteractionService.getUnreadMessageCount(consumerId, farmerId));
    }

    @PutMapping("/{farmerId}/messages/read")
    public ResponseEntity<Void> markMessagesAsRead(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long farmerId) {
        Long consumerId = ((User) userDetails).getId().longValue();
        farmerInteractionService.markMessagesAsRead(consumerId, farmerId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/chat")
    public ResponseEntity<FarmerChatListResponse> getFarmerChatList(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long consumerId = ((User) userDetails).getId().longValue();
        Pageable pageable = PageRequest.of(page, size, Sort.by("sentAt").descending());
        return ResponseEntity.ok(farmerInteractionService.getFarmerChatList(consumerId, pageable));
    }
}