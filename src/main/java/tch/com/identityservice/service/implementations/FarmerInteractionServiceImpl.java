package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.request.consumer.SendMessageRequest;
import tch.com.identityservice.dto.response.consumer.FarmerResponse;
import tch.com.identityservice.dto.response.consumer.MessageResponse;
import tch.com.identityservice.dto.response.consumer.FarmerChatListResponse;
import tch.com.identityservice.entity.Consumer;
import tch.com.identityservice.entity.Farmer;
import tch.com.identityservice.entity.Message;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.BadRequestException;
import tch.com.identityservice.exception.ResourceNotFoundException;
import tch.com.identityservice.repository.ConsumerRepository;
import tch.com.identityservice.repository.FarmerRepository;
import tch.com.identityservice.repository.MessageRepository;
import tch.com.identityservice.repository.UserRepository;
import tch.com.identityservice.service.FarmerInteractionService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FarmerInteractionServiceImpl implements FarmerInteractionService {
        private final MessageRepository messageRepository;
        private final FarmerRepository farmerRepository;
        private final ConsumerRepository consumerRepository;
        private final UserRepository userRepository;

        @Override
        @Transactional
        public MessageResponse sendMessage(Long consumerId, Long farmerId, SendMessageRequest request) {
                // Lấy thông tin người dùng
                User consumerUser = userRepository.findById(consumerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

                User farmerUser = userRepository.findById(farmerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nông dân"));

                // Kiểm tra role của người dùng
                if (consumerUser.getRole() != User.UserRole.consumer) {
                        throw new BadRequestException("Người dùng không phải là người tiêu dùng");
                }

                // Kiểm tra xem người dùng có phải là farmer không
                Farmer farmer = farmerRepository.findById(farmerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nông dân"));

                // Tạo tin nhắn mới
                Message message = new Message();
                message.setSender(consumerUser);
                message.setReceiver(farmerUser);
                message.setContent(request.getContent());
                message.setImageUrl(request.getAttachmentUrls() != null && !request.getAttachmentUrls().isEmpty()
                                ? request.getAttachmentUrls().get(0)
                                : null);
                message.setIsRead(false);

                Message savedMessage = messageRepository.save(message);
                return mapToMessageResponse(savedMessage);
        }

        @Override
        public Page<MessageResponse> getConversation(Long consumerId, Long farmerId, Pageable pageable) {
                User consumerUser = userRepository.findById(consumerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

                User farmerUser = userRepository.findById(farmerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nông dân"));

                return messageRepository.findMessagesBetweenUsers(consumerUser.getId(), farmerUser.getId(), pageable)
                                .map(this::mapToMessageResponse);
        }

        @Override
        public FarmerResponse getFarmerInfo(Long farmerId) {
                Farmer farmer = farmerRepository.findById(farmerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nông dân"));

                User farmerUser = farmer.getUser();

                return FarmerResponse.builder()
                                .id(farmer.getId().longValue())
                                .fullName(farmerUser.getFullName())
                                .avatarUrl(farmerUser.getImageUrl())
                                .farmName(farmer.getFarmName())
                                .farmAddress(farmer.getFarmAddress())
                                .farmDescription(farmer.getBio())
                                .isVerified(farmer.getCertification() != null && !farmer.getCertification().isEmpty())
                                .allowInteraction(true) // Mặc định cho phép tương tác
                                .build();
        }

        @Override
        public long getUnreadMessageCount(Long consumerId, Long farmerId) {
                User consumerUser = userRepository.findById(consumerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

                User farmerUser = userRepository.findById(farmerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nông dân"));

                return messageRepository.countUnreadMessagesFromUser(consumerUser.getId(), farmerUser.getId());
        }

        @Override
        @Transactional
        public void markMessagesAsRead(Long consumerId, Long farmerId) {
                User consumerUser = userRepository.findById(consumerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

                User farmerUser = userRepository.findById(farmerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nông dân"));

                messageRepository.markAllMessagesAsRead(consumerUser.getId(), farmerUser.getId());
        }

        @Override
        public FarmerChatListResponse getFarmerChatList(Long consumerId, Pageable pageable) {
                // Lấy thông tin người tiêu dùng
                User consumerUser = userRepository.findById(consumerId.intValue())
                                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

                // Lấy danh sách tin nhắn của người tiêu dùng
                List<Message> messages = messageRepository.findUserConversations(
                                consumerUser.getId(),
                                pageable.getPageSize(),
                                (int) pageable.getOffset());

                // Đếm tổng số cuộc hội thoại
                long totalConversations = messageRepository.countUserConversations(consumerUser.getId());

                // Chuyển đổi sang DTO
                List<FarmerChatListResponse.FarmerChatItem> farmerItems = messages.stream()
                                .map(message -> {
                                        // Xác định người dùng cần lấy thông tin
                                        User otherUser = message.getSender().getId().equals(consumerUser.getId())
                                                        ? message.getReceiver()
                                                        : message.getSender();

                                        // Lấy thông tin nông dân
                                        Farmer farmer = farmerRepository.findByUser(otherUser)
                                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                                        "Không tìm thấy thông tin nông dân"));

                                        // Đếm số tin nhắn chưa đọc
                                        long unreadCount = messageRepository.countUnreadMessagesFromUser(
                                                        otherUser.getId(),
                                                        consumerUser.getId());

                                        return FarmerChatListResponse.FarmerChatItem.builder()
                                                        .id(farmer.getId().longValue())
                                                        .fullName(otherUser.getFullName())
                                                        .avatarUrl(otherUser.getImageUrl())
                                                        .farmName(farmer.getFarmName())
                                                        .lastMessage(message.getContent())
                                                        .lastMessageTime(message.getSentAt())
                                                        .isRead(message.getIsRead())
                                                        .unreadCount(unreadCount)
                                                        .build();
                                })
                                .collect(Collectors.toList());

                // Tính tổng số tin nhắn chưa đọc
                long totalUnread = messageRepository.countByReceiverAndIsReadFalse(consumerUser);

                // Tính toán thông tin phân trang
                int totalPages = (int) Math.ceil((double) totalConversations / pageable.getPageSize());

                return FarmerChatListResponse.builder()
                                .farmers(farmerItems)
                                .totalUnread(totalUnread)
                                .totalFarmers(totalConversations)
                                .currentPage(pageable.getPageNumber())
                                .totalPages(totalPages)
                                .build();
        }

        private MessageResponse mapToMessageResponse(Message message) {
                return MessageResponse.builder()
                                .id(message.getId().longValue())
                                .senderId(message.getSender().getId().longValue())
                                .senderName(message.getSender().getFullName())
                                .senderAvatar(message.getSender().getImageUrl())
                                .farmerId(message.getReceiver().getId().longValue())
                                .farmerName(message.getReceiver().getFullName())
                                .farmerAvatar(message.getReceiver().getImageUrl())
                                .content(message.getContent())
                                .attachmentUrls(
                                                message.getImageUrl() != null
                                                                ? java.util.Collections
                                                                                .singletonList(message.getImageUrl())
                                                                : null)
                                .isRead(message.getIsRead())
                                .createdAt(message.getSentAt())
                                .build();
        }
}