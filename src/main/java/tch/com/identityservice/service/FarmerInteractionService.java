package tch.com.identityservice.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tch.com.identityservice.dto.request.consumer.SendMessageRequest;
import tch.com.identityservice.dto.response.consumer.FarmerResponse;
import tch.com.identityservice.dto.response.consumer.MessageResponse;
import tch.com.identityservice.dto.response.consumer.FarmerChatListResponse;

public interface FarmerInteractionService {
    MessageResponse sendMessage(Long consumerId, Long farmerId, SendMessageRequest request);

    Page<MessageResponse> getConversation(Long consumerId, Long farmerId, Pageable pageable);

    FarmerResponse getFarmerInfo(Long farmerId);

    long getUnreadMessageCount(Long consumerId, Long farmerId);

    void markMessagesAsRead(Long consumerId, Long farmerId);

    FarmerChatListResponse getFarmerChatList(Long consumerId, Pageable pageable);
}